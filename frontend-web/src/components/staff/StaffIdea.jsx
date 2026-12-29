// Bright Ideas — Composant React (StaffIdea) du domaine staff.
import { ArrowLeft } from 'lucide-react';
import { useCallback } from 'react';
import { useTranslation } from 'react-i18next';
import { api } from '../../api';
import { useAsync } from '../../hooks/useAsync';
import { fetchAll } from '../../utils/fetchAll';
import LoadingSpinner from '../common/LoadingSpinner';
import PostCard from '../feed/PostCard';
import { MemberLink } from './StaffLinks';

/**
 * The server only gives the full post for published public ideas. For a hidden or private one,
 * staff get what the moderation list knows: title, author and the start of the text.
 */
async function loadIdea(postId) {
  try {
    return { post: await api.getPost(postId) };
  } catch (error) {
    if (error.status !== 404) throw error;
    const rows = await fetchAll((page) => api.getAdminPosts({ page, size: 50 }));
    const summary = rows.find((row) => row.postId === postId);
    if (!summary) throw error;
    return { summary };
  }
}

// Fonction / Composant StaffIdea.
export default function StaffIdea({ postId }) {
  const { t } = useTranslation();
  const load = useCallback(() => loadIdea(postId), [postId]);
  const { data, error, isLoading } = useAsync(load);
  const summary = data?.summary;

  return (
    <div className="page staff staff-idea">
      <header className="staff__header">
        <div>
          <p className="staff__crumb">{t('Staff dashboard')}</p>
          <h1 className="page__title">{t('Idea')}</h1>
        </div>
        <button type="button" className="button button--secondary staff__export" onClick={() => window.history.back()}>
          <ArrowLeft size={16} aria-hidden="true" /> {t('Back')}
        </button>
      </header>
      {isLoading && <LoadingSpinner label={t('Loading…')} />}
      {error && <p className="staff-alert" role="alert">{t('This idea could not be loaded.')}</p>}
      {data?.post && <PostCard post={data.post} />}
      {summary && (
        <>
          <p className="staff-alert" role="status">{t('This idea is hidden or private, so only a preview is available.')}</p>
          <article className="staff-card">
            <h2 className="staff-card__title">{summary.title}</h2>
            <p className="staff-muted"><MemberLink userId={summary.authorId}>{summary.authorName}</MemberLink></p>
            <p>{summary.excerpt}</p>
          </article>
        </>
      )}
    </div>
  );
}
