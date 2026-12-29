// Bright Ideas — Composant React (ActivityFeed) du domaine profile.
import { useCallback, useState } from 'react';
import { api } from '../../api';
import { useApp } from '../../context/AppContext';
import { useAsync } from '../../hooks/useAsync';
import { formatRelativeTime } from '../../utils/format';
import LoadingSpinner from '../common/LoadingSpinner';
import PostList from '../feed/PostList';
import { useTranslation } from 'react-i18next';

const TABS = [
  { id: 'posts', label: 'Posts', count: 'postCount', load: 'getUserPosts', empty: 'No published ideas yet.' },
  { id: 'comments', label: 'Comments', count: 'commentCount', load: 'getUserComments', empty: 'No replies yet.' },
  { id: 'supporting', label: 'Supporting', count: 'supportingCount', load: 'getUserSupporting', empty: 'Not supporting any idea yet.' },
];

// Fonction / Composant TabContent.
function TabContent({ tab, userId }) {
  const { t } = useTranslation();
  const { openComments, showToast } = useApp();
  const load = useCallback(() => api[tab.load](userId), [tab, userId]);
  const { data, error, isLoading } = useAsync(load);

  if (isLoading) return <LoadingSpinner />;
  if (error) return <p role="alert">{t('This activity could not be loaded.')}</p>;
  if (data.length === 0) return <p className="muted">{t(tab.empty)}</p>;
  if (tab.id !== 'comments') return <PostList posts={data} />;

  const showConversation = (postId) =>
    api.getPost(postId).then(openComments, (failure) => showToast(failure.message));
  return (
    <ul className="row-list card">
      {data.map((comment) => (
        <li key={comment.commentId}>
          <button type="button" onClick={() => showConversation(comment.postId)}>
            <span>
              <small>On “{comment.postTitle}” · {formatRelativeTime(comment.createdAt)}</small>
              {comment.body}
            </span>
          </button>
        </li>
      ))}
    </ul>
  );
}

// Fonction / Composant ActivityFeed.
export default function ActivityFeed({ profile }) {
  const { t } = useTranslation();
  const [activeTab, setActiveTab] = useState(TABS[0]);

  return (
    <section aria-label={t('Activity')}>
      <div className="activity-tabs" role="group" aria-label={t('Activity type')}>
        {TABS.map((tab) => (
          <button
            key={tab.id}
            type="button"
            className={`pill ${activeTab.id === tab.id ? 'is-active' : ''}`}
            aria-pressed={activeTab.id === tab.id}
            onClick={() => setActiveTab(tab)}
          >
            {t(tab.label)} {profile[tab.count]}
          </button>
        ))}
      </div>
      <TabContent key={activeTab.id} tab={activeTab} userId={profile.userId} />
    </section>
  );
}
