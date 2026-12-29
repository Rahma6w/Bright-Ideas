// Bright Ideas — Composant React (BadgeQueue) du domaine staff.
import { Search } from 'lucide-react';
import { useState } from 'react';
import { formatRelativeTime } from '../../utils/format';
import Avatar from '../common/Avatar';

const TABS = [
  { id: 'PENDING', label: 'Pending' },
  { id: 'APPROVED', label: 'Approved' },
  { id: 'REJECTED', label: 'Rejected' },
];

const EMPTY_TEXT = {
  PENDING: 'No badge requests are waiting.',
  APPROVED: 'No approved requests yet.',
  REJECTED: 'No rejected requests.',
};

// Fonction / Composant BadgeQueue.
export default function BadgeQueue({ items, busyId, onDecide }) {
  const [tab, setTab] = useState('PENDING');
  const [search, setSearch] = useState('');
  const counts = Object.fromEntries(TABS.map(({ id }) => [id, items.filter((item) => item.status === id).length]));
  const needle = search.trim().toLowerCase();
  const visible = items.filter((item) => item.status === tab
    && (!needle || `${item.user.name} ${item.user.username} ${item.badge}`.toLowerCase().includes(needle)));

  return (
    <section className="staff-card" aria-labelledby="badge-queue-title">
      <div className="staff-card__head staff-card__head--wrap">
        <h2 id="badge-queue-title" className="staff-card__title">Badge approval queue</h2>
        <label className="staff-search">
          <Search size={15} aria-hidden="true" />
          <input
            type="search"
            value={search}
            onChange={(event) => setSearch(event.target.value)}
            placeholder="Filter applicants…"
            aria-label="Filter applicants"
          />
        </label>
      </div>

      <div className="staff-tabs" role="tablist" aria-label="Request status">
        {TABS.map(({ id, label }) => (
          <button
            key={id}
            type="button"
            role="tab"
            aria-selected={tab === id}
            className={`staff-tabs__tab${tab === id ? ' staff-tabs__tab--active' : ''}`}
            onClick={() => setTab(id)}
          >
            {label} <span className="staff-tabs__count">{counts[id]}</span>
          </button>
        ))}
      </div>

      {visible.length === 0 ? (
        <p className="staff-empty">{needle ? 'No applicant matches this search.' : EMPTY_TEXT[tab]}</p>
      ) : (
        <div className="staff-table-wrap">
          <table className="staff-table">
            <thead>
              <tr>
                <th scope="col">Applicant</th>
                <th scope="col">Badge</th>
                <th scope="col">Evidence</th>
                <th scope="col">{tab === 'PENDING' ? 'Submitted' : 'Reviewed'}</th>
                <th scope="col" className="staff-table__actions-head">Actions</th>
              </tr>
            </thead>
            <tbody>
              {visible.map((item) => (
                <tr key={item.requestId}>
                  <td>
                    <div className="staff-person">
                      <Avatar user={item.user} size={32} />
                      <div>
                        <p className="staff-person__name">{item.user.name}</p>
                        <p className="staff-muted">@{item.user.username}</p>
                      </div>
                    </div>
                  </td>
                  <td><span className="staff-chip staff-chip--badge">{item.badge}</span></td>
                  <td className="staff-muted staff-table__wide">{item.evidence}</td>
                  <td className="staff-muted">
                    {formatRelativeTime(tab === 'PENDING' ? item.submittedAt : item.reviewedAt ?? item.submittedAt)}
                  </td>
                  <td>
                    <div className="staff-actions">
                      {tab === 'PENDING' ? (
                        <>
                          <button type="button" className="staff-btn staff-btn--approve" disabled={busyId === item.requestId} onClick={() => onDecide(item, 'APPROVED')}>Approve</button>
                          <button type="button" className="staff-btn staff-btn--reject" disabled={busyId === item.requestId} onClick={() => onDecide(item, 'REJECTED')}>Reject</button>
                        </>
                      ) : (
                        <button type="button" className="staff-btn" disabled={busyId === item.requestId} onClick={() => onDecide(item, 'PENDING')}>Move to pending</button>
                      )}
                    </div>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </section>
  );
}
