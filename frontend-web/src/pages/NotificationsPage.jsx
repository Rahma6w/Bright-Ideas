// Bright Ideas — Page React (NotificationsPage) représentant un écran principal de l'interface Web.
import { useCallback, useEffect, useState } from 'react';
import { Bell } from 'lucide-react';
import { api } from '../api';
import EmptyState from '../components/common/EmptyState';
import LoadingSpinner from '../components/common/LoadingSpinner';
import { TEAM_ROUTE } from '../config/navigation';
import { useApp } from '../context/AppContext';
import { useTranslation } from 'react-i18next';

const ICONS = { LIKE: '🔥', COMMENT: '💬', GIFT: '🎁', TEAM: '🤝', BADGE: '🏅', MODERATION: '🛡️' };
const TABS = [
  { id: 'all', label: 'All activity' },
  { id: 'unread', label: 'Unread' },
  { id: 'team', label: 'Team invitations' },
];

/** Everything that happened around the member's ideas, newest first. New ones appear live. */
export default function NotificationsPage() {
  const { t } = useTranslation();
  const { refreshNotifications, navigate } = useApp();
  const [items, setItems] = useState(null);
  const [error, setError] = useState('');
  const [tab, setTab] = useState('all');

  const load = useCallback(() => {
    api.getNotifications().then(setItems, (problem) => setError(problem.message));
  }, []);

  useEffect(() => {
    load();
    window.addEventListener('brightideas:notification', load);
    return () => window.removeEventListener('brightideas:notification', load);
  }, [load]);

  // Gestionnaire readAll.
  const readAll = async () => {
    await api.markAllNotificationsRead();
    setItems((list) => list?.map((item) => ({ ...item, read: true })));
    refreshNotifications();
  };
  // Gestionnaire readOne.
  const readOne = async (item) => {
    if (item.read) return;
    await api.markNotificationRead(item.notificationId);
    setItems((list) => list.map((entry) => (entry.notificationId === item.notificationId ? { ...entry, read: true } : entry)));
    refreshNotifications();
  };
  // Gestionnaire openTeam.
  const openTeam = async (item) => {
    await readOne(item);
    navigate(`${TEAM_ROUTE}/${item.postId}`);
  };

  const shown = items?.filter((item) => (tab === 'unread' ? !item.read : tab === 'team' ? item.type === 'TEAM' : true));
  const unreadCount = items?.filter((item) => !item.read).length ?? 0;

  return (
    <div className="page">
      <header className="page__header">
        <h1 className="page__title">{t('Notifications')}</h1>
        <p className="muted">{unreadCount > 0 ? `${unreadCount} ${t('new')}` : t('You are all caught up.')}</p>
        {unreadCount > 0 && (
          <button type="button" className="button button--secondary" onClick={readAll}>{t('Mark all as read')}</button>
        )}
      </header>
      <div className="notif-tabs" role="tablist">
        {TABS.map(({ id, label }) => (
          <button key={id} type="button" role="tab" aria-selected={tab === id} className={`notif-tabs__tab ${tab === id ? 'is-active' : ''}`} onClick={() => setTab(id)}>{t(label)}</button>
        ))}
      </div>
      {error && <p className="field__error" role="alert">{error}</p>}
      {!error && items === null && <LoadingSpinner />}
      {shown?.length === 0 && <EmptyState title="Nothing yet" message="Likes, replies, gifts and team invitations will show up here." />}
      <ul className="notification-list">
        {shown?.map((item) => (
          <li key={item.notificationId} className="notification-wrap">
            <button type="button" className={`notification ${item.read ? '' : 'is-unread'}`} onClick={() => readOne(item)}>
              <span className="notification__icon" aria-hidden="true">{ICONS[item.type] ?? <Bell size={16} />}</span>
              <span className="notification__text">
                {item.actorName && <strong>{item.actorName} </strong>}{item.text}
                <span className="muted notification__time">{new Date(item.createdAt).toLocaleString()}</span>
              </span>
            </button>
            {item.type === 'TEAM' && item.postId && (
              <button type="button" className="button button--primary notification__open" onClick={() => openTeam(item)}>{t('Open team space')}</button>
            )}
          </li>
        ))}
      </ul>
    </div>
  );
}
