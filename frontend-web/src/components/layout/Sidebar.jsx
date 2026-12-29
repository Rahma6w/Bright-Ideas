// Bright Ideas — Composant React (Sidebar) du domaine layout.
import { X } from 'lucide-react';
import { useRef } from 'react';
import { NAV_ITEMS, STAFF_ROUTE } from '../../config/navigation';
import { useApp } from '../../context/AppContext';
import { useDialog } from '../../hooks/useDialog';
import CreditsCard from './CreditsCard';
import { useTranslation } from 'react-i18next';

/** Static column on desktop; slide-in navigation (overlay) on smaller screens. */
export default function Sidebar({ isOverlay, isOpen, onClose }) {
  const { t } = useTranslation();
  const { route, navigate, savedIds, unreadMessages, unreadNotifications, unreadBadges, currentUser, signOut } = useApp();
  const ref = useRef(null);
  useDialog(ref, onClose, isOpen);

  // Gestionnaire handleSelect.
  const handleSelect = (id) => {
    navigate(id);
    onClose();
  };

  return (
    <>
      {isOpen && <div className="backdrop backdrop--nav" onClick={onClose} />}
      <aside
        ref={ref}
        id="sidebar"
        className={`sidebar ${isOpen ? 'is-open' : ''}`}
        tabIndex={-1}
        {...(isOverlay && { role: 'dialog', 'aria-modal': true, 'aria-label': t('Navigation') })}
      >
        <div className="sidebar__head">
          <p className="sidebar__label">{t('Your workshop')}</p>
          <button
            type="button"
            className="icon-button sidebar__close"
            onClick={onClose}
            aria-label={t('Close navigation')}
            data-autofocus
          >
            <X size={18} aria-hidden="true" />
          </button>
        </div>

        <nav aria-label={t('Main')}>
          <ul className="sidebar__list">
            {NAV_ITEMS.filter(({ id }) => id !== STAFF_ROUTE || currentUser?.role === 'ADMIN').map(({ id, label, icon: Icon }) => (
              <li key={id}>
                <button
                  type="button"
                  className={`nav-item ${route === id ? 'is-active' : ''}`}
                  aria-current={route === id ? 'page' : undefined}
                  onClick={() => handleSelect(id)}
                >
                  <Icon size={16} aria-hidden="true" />
                  <span>{t(label)}</span>
                  {id === 'saved' && savedIds.length > 0 && (
                    <span className="nav-item__count">{savedIds.length}</span>
                  )}
                  {id === 'notifications' && unreadNotifications > 0 && (
                    <span className="nav-item__count" aria-label={t('{{count}} unread', { count: unreadNotifications })}>{unreadNotifications > 99 ? '99+' : unreadNotifications}</span>
                  )}
                  {id === 'reputation' && unreadBadges > 0 && (
                    <span className="nav-item__count" aria-label={t('{{count}} new', { count: unreadBadges })}>{unreadBadges}</span>
                  )}
                  {id === 'messages' && unreadMessages > 0 && (
                    <span className="nav-item__count" aria-label={t('{{count}} unread', { count: unreadMessages })}>{unreadMessages > 99 ? '99+' : unreadMessages}</span>
                  )}
                </button>
              </li>
            ))}
          </ul>
        </nav>

        <CreditsCard />

        <button
          type="button"
          className="button button--secondary sidebar__session"
          onClick={() => {
            onClose();
            if (currentUser) signOut();
            else navigate('signin');
          }}
        >
          {currentUser ? t('Sign out') : t('Sign in')}
        </button>
      </aside>
    </>
  );
}
