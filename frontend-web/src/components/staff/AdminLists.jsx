// Bright Ideas — Composant React (AdminLists) du domaine staff.
import { api } from '../../api';
import ManageTable, { when } from './ManageTable';
import { IdeaLink, MemberLink } from './StaffLinks';

const MEMBER_FILTERS = [
  { id: '', label: 'All members' },
  { id: 'ACTIVE', label: 'Active' },
  { id: 'SUSPENDED', label: 'Suspended' },
];
const IDEA_FILTERS = [
  { id: '', label: 'All ideas' },
  { id: 'ACTIVE', label: 'Visible' },
  { id: 'HIDDEN', label: 'Hidden' },
];

const memberColumns = [
  { label: 'Member', render: (row) => (<><p className="staff-person__name"><MemberLink userId={row.userId}>{row.name}</MemberLink></p><p className="staff-muted">@{row.username}</p></>) },
  { label: 'Email', field: 'email', muted: true },
  { label: 'Role', field: 'role', muted: true },
  { label: 'Status', render: (row, t) => <span className={`staff-chip staff-chip--${row.status === 'ACTIVE' ? 'resolved' : 'open'}`}>{t(row.status === 'ACTIVE' ? 'Active' : 'Suspended')}</span> },
  { label: 'Joined', render: (row) => when(row.createdAt), muted: true },
];

const ideaColumns = [
  { label: 'Idea', render: (row) => (<><p className="staff-person__name"><IdeaLink postId={row.postId}>{row.title}</IdeaLink></p><p className="staff-muted staff-clamp">{row.excerpt}</p></>) },
  { label: 'Author', field: 'authorName', muted: true },
  { label: 'Category', field: 'category', muted: true },
  { label: 'Status', render: (row, t) => <span className={`staff-chip staff-chip--${row.status === 'ACTIVE' ? 'resolved' : 'open'}`}>{t(row.status === 'ACTIVE' ? 'Visible' : 'Hidden')}</span> },
  { label: 'Posted', render: (row) => when(row.createdAt), muted: true },
];

/** Elaa's administration: manage members (suspend, reactivate) and ideas (hide, restore). */
export function MembersTable({ onError }) {
  return (
    <ManageTable
      title="Members" searchLabel="Search members…" filters={MEMBER_FILTERS} columns={memberColumns} rowKey="userId"
      load={api.getAdminUsers} onError={onError}
      action={(row) => {
        if (row.status === 'DELETED' || row.role === 'ADMIN') return null;
        return row.status === 'ACTIVE'
          ? { label: 'Suspend', run: (r) => api.suspendUser(r.userId) }
          : { label: 'Reactivate', run: (r) => api.reactivateUser(r.userId) };
      }}
    />
  );
}

// Fonction / Composant IdeasTable.
export function IdeasTable({ onError }) {
  return (
    <ManageTable
      title="Ideas" searchLabel="Search ideas…" filters={IDEA_FILTERS} columns={ideaColumns} rowKey="postId"
      load={api.getAdminPosts} onError={onError}
      action={(row) => (row.status === 'ACTIVE'
        ? { label: 'Hide', run: (r) => api.hidePost(r.postId) }
        : { label: 'Restore', run: (r) => api.restorePost(r.postId) })}
    />
  );
}

const HISTORY_FILTERS = [
  { id: '', label: 'All actions' },
  { id: 'SUSPEND_MEMBER', label: 'Suspensions' },
  { id: 'REACTIVATE_MEMBER', label: 'Reactivations' },
  { id: 'HIDE_IDEA', label: 'Hidden ideas' },
  { id: 'RESTORE_IDEA', label: 'Restored ideas' },
  { id: 'REPORT_DECISION', label: 'Report decisions' },
  { id: 'BADGE_DECISION', label: 'Badge decisions' },
];

const historyColumns = [
  { label: 'Action', field: 'summary' },
  { label: 'Staff member', field: 'adminName', muted: true },
  { label: 'When', render: (row) => when(row.createdAt), muted: true },
];

/** Everything the team did, newest first (read only). */
export function HistoryTable({ onError }) {
  return (
    <ManageTable
      title="Staff history" searchLabel="Search…" filters={HISTORY_FILTERS} columns={historyColumns} rowKey="actionId"
      load={api.getAdminHistory} onError={onError} action={() => null} hideSearch
    />
  );
}
