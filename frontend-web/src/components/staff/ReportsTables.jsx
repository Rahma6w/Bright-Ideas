import { Search } from 'lucide-react';
import { useCallback, useEffect, useState } from 'react';
import { useTranslation } from 'react-i18next';
import { api } from '../../api';
import { fetchAll } from '../../utils/fetchAll';
import { IdeaLink, MemberLink } from './StaffLinks';

const PAGE_SIZE = 8;
const FETCH_SIZE = 50; // the largest page the server gives
const FILTERS = [
  { id: '', label: 'All' },
  { id: 'open', label: 'Not resolved' },
  { id: 'resolved', label: 'Resolved' },
];
// Members choose one of these codes when reporting. Any other text is shown as it is.
const REASONS = {
  SPAM: 'Spam or misleading promotion',
  HARASSMENT: 'Harassment or hate',
  INAPPROPRIATE: 'Inappropriate content',
  MISLEADING: 'False or misleading information',
  OTHER: 'Something else',
};

// Fonction / Composant ReportTable.
function ReportTable({ title, itemHeading, searchLabel, reports, describe, renderAction, busyId, onStatus }) {
  const { t } = useTranslation();
  const [search, setSearch] = useState('');
  const [filter, setFilter] = useState('');
  const [page, setPage] = useState(0);

  const needle = search.trim().toLowerCase();
  const matching = reports.filter((report) => {
    const resolved = report.status === 'RESOLVED';
    if (filter && resolved !== (filter === 'resolved')) return false;
    const text = [report.itemLabel, report.targetTitle, report.reason, t(REASONS[report.reason] ?? report.reason),
      report.reporterName, report.reviewerName ?? ''].join(' ').toLowerCase();
    return text.includes(needle);
  });
  const totalPages = Math.ceil(matching.length / PAGE_SIZE);
  const current = Math.min(page, Math.max(totalPages - 1, 0));
  const rows = matching.slice(current * PAGE_SIZE, (current + 1) * PAGE_SIZE);

  return (
    <section className="staff-card" aria-label={t(title)}>
      <div className="staff-card__head staff-card__head--wrap">
        <h2 className="staff-card__title">{t(title)}</h2>
        <div className="staff-tools">
          <label className="staff-search">
            <Search size={15} aria-hidden="true" />
            <input type="search" value={search} onChange={(event) => { setSearch(event.target.value); setPage(0); }}
              placeholder={t(searchLabel)} aria-label={t(searchLabel)} />
          </label>
          <select className="staff-select" value={filter} onChange={(event) => { setFilter(event.target.value); setPage(0); }} aria-label={t('Filter by status')}>
            {FILTERS.map(({ id, label }) => <option key={id} value={id}>{t(label)}</option>)}
          </select>
        </div>
      </div>

      {rows.length === 0 ? <p className="staff-empty">{t('No report matches these filters.')}</p> : (
        <div className="staff-table-wrap">
          <table className="staff-table">
            <thead>
              <tr>
                <th scope="col">{t(itemHeading)}</th>
                <th scope="col">{t('Reason')}</th>
                <th scope="col">{t('Reported by')}</th>
                <th scope="col">{t('Action')}</th>
                <th scope="col">{t('Status')}</th>
              </tr>
            </thead>
            <tbody>
              {rows.map((report) => {
                const resolved = report.status === 'RESOLVED';
                return (
                  <tr key={report.reportId}>
                    <td>{describe(report)}</td>
                    <td className="staff-muted">{t(REASONS[report.reason] ?? report.reason)}</td>
                    <td className="staff-muted">{report.reporterName}</td>
                    <td>{renderAction(report) ?? <span className="staff-muted">—</span>}</td>
                    <td>
                      <select
                        className={`staff-status staff-chip--${resolved ? 'resolved' : 'open'}`}
                        value={resolved ? 'RESOLVED' : 'OPEN'}
                        disabled={busyId !== null}
                        onChange={(event) => onStatus(report, event.target.value)}
                        aria-label={`${t('Status')}: ${report.targetTitle}`}
                      >
                        <option value="OPEN">{t('Not resolved')}</option>
                        <option value="RESOLVED">{t('Resolved')}</option>
                      </select>
                      {resolved && report.reviewerName && <p className="staff-muted">{t('by {{name}}', { name: report.reviewerName })}</p>}
                    </td>
                  </tr>
                );
              })}
            </tbody>
          </table>
        </div>
      )}

      {totalPages > 1 && (
        <div className="staff-pager">
          <button type="button" className="button button--secondary" disabled={current === 0} onClick={() => setPage(current - 1)}>{t('Previous')}</button>
          <span className="staff-muted">{t('Page {{page}} of {{total}}', { page: current + 1, total: totalPages })}</span>
          <button type="button" className="button button--secondary" disabled={current + 1 >= totalPages} onClick={() => setPage(current + 1)}>{t('Next')}</button>
        </div>
      )}
    </section>
  );
}

/** Idea reports and member reports. Taking an action also marks that report as resolved. */
/**
 * Sprint 2 - Liste des signalements (Idées et Membres) dans le panneau Staff.
 * Permet de filtrer, rechercher, masquer/restaurer une idée ou suspendre/réactiver un compte en 1 clic.
 */
export default function ReportsTables({ onError }) {
  const { t } = useTranslation();
  const [data, setData] = useState(null);
  const [failed, setFailed] = useState(false);
  const [busyId, setBusyId] = useState(null);

  const load = useCallback(async () => {
    try {
      const [reports, posts, users] = await Promise.all([
        fetchAll((page) => api.getReports({ status: 'all', search: '', page, size: FETCH_SIZE })),
        fetchAll((page) => api.getAdminPosts({ page, size: FETCH_SIZE })),
        fetchAll((page) => api.getAdminUsers({ page, size: FETCH_SIZE })),
      ]);
      // Newest report first; rows keep their place when a decision is taken.
      reports.sort((a, b) => String(b.createdAt).localeCompare(String(a.createdAt)));
      setData({
        reports,
        posts: new Map(posts.map((post) => [post.postId, post])),
        users: new Map(users.map((user) => [user.userId, user])),
      });
      setFailed(false);
    } catch (error) {
      setFailed(true);
      onError(error.message);
    }
  }, [onError]);

  useEffect(() => { load(); }, [load]);

  // Gestionnaire act.
  const act = async (report, step) => {
    setBusyId(report.reportId);
    onError('');
    try {
      await step();
    } catch (error) {
      onError(error.message);
    } finally {
      await load();
      setBusyId(null);
    }
  };

  const setStatus = (report, status) => act(report, () => api.decideReport(report.reportId, status));

  const decide = (report, change) => act(report, async () => {
    if (change) await change();
    if (report.status !== 'RESOLVED') await api.decideReport(report.reportId, 'RESOLVED');
  });

  if (!data) {
    return <p className="staff-empty">{t(failed ? 'Reports could not be loaded.' : 'Loading…')}</p>;
  }

  // Gestionnaire ideaAction.
  const ideaAction = (report) => {
    const post = report.targetType === 'POST' && data.posts.get(report.targetId);
    if (!post) return null; // replies and removed ideas can't be hidden here
    const hidden = post.status === 'HIDDEN';
    const kept = !hidden && report.status === 'RESOLVED';
    return (
      <div className="staff-choice">
        <button type="button" className={`staff-btn${hidden ? ' staff-btn--reject' : ''}`} aria-pressed={hidden} disabled={busyId !== null}
          onClick={() => decide(report, hidden ? null : () => api.hidePost(post.postId))}>
          {t('Hide')}
        </button>
        <button type="button" className={`staff-btn${kept ? ' staff-btn--approve' : ''}`} aria-pressed={kept} disabled={busyId !== null}
          onClick={() => decide(report, hidden ? () => api.restorePost(post.postId) : null)}>
          {t('Keep')}
        </button>
      </div>
    );
  };

  // Gestionnaire memberAction.
  const memberAction = (report) => {
    const user = data.users.get(report.targetId);
    if (!user || user.role === 'ADMIN') return null;
    const active = user.status === 'ACTIVE';
    return (
      <button type="button" className="button button--secondary" disabled={busyId !== null}
        onClick={() => decide(report, () => (active ? api.suspendUser(user.userId) : api.reactivateUser(user.userId)))}>
        {t(active ? 'Suspend' : 'Reactivate')}
      </button>
    );
  };

  return (
    <>
      <ReportTable
        title="Idea reports" itemHeading="Idea" searchLabel="Search reports…" busyId={busyId} onStatus={setStatus}
        reports={data.reports.filter((report) => report.targetType !== 'PROFILE')}
        describe={(report) => (
          <>
            <p className="staff-person__name">
              {report.targetType === 'POST' && data.posts.has(report.targetId)
                ? <IdeaLink postId={report.targetId}>{report.targetTitle}</IdeaLink>
                : report.targetTitle}
            </p>
            <p className="staff-muted">{report.itemLabel}</p>
          </>
        )}
        renderAction={ideaAction}
      />
      <ReportTable
        title="Member reports" itemHeading="Member" searchLabel="Search reports…" busyId={busyId} onStatus={setStatus}
        reports={data.reports.filter((report) => report.targetType === 'PROFILE')}
        describe={(report) => {
          const user = data.users.get(report.targetId);
          return user ? (
            <>
              <p className="staff-person__name"><MemberLink userId={user.userId}>{user.name}</MemberLink></p>
              <p className="staff-muted">@{user.username}</p>
            </>
          ) : <p className="staff-person__name">{report.targetTitle}</p>;
        }}
        renderAction={memberAction}
      />
    </>
  );
}
