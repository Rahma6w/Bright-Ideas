import { Search } from 'lucide-react';
import { useCallback, useEffect, useState } from 'react';
import { api } from '../../api';
import { formatRelativeTime } from '../../utils/format';

const PAGE_SIZE = 8;
const FILTERS = [
  { id: 'all', label: 'All' },
  { id: 'OPEN', label: 'Open' },
  { id: 'IN_REVIEW', label: 'In review' },
  { id: 'RESOLVED', label: 'Resolved' },
];
const STATUS_LABEL = { OPEN: 'Open', IN_REVIEW: 'In review', RESOLVED: 'Resolved' };
const NEXT_STEP = {
  OPEN: { label: 'Start review', status: 'IN_REVIEW' },
  IN_REVIEW: { label: 'Resolve', status: 'RESOLVED' },
  RESOLVED: { label: 'Reopen', status: 'OPEN' },
};

export default function ModerationTable({ onChanged, onError }) {
  const [status, setStatus] = useState('all');
  const [search, setSearch] = useState('');
  const [query, setQuery] = useState('');
  const [page, setPage] = useState(0);
  const [result, setResult] = useState({ items: [], total: 0 });
  const [state, setState] = useState('loading'); // loading | ready | error
  const [busyId, setBusyId] = useState(null);

  // Wait for a pause in typing before asking the server.
  useEffect(() => {
    const timer = setTimeout(() => {
      setQuery(search);
      setPage(0);
    }, 300);
    return () => clearTimeout(timer);
  }, [search]);

  const load = useCallback(async () => {
    try {
      setResult(await api.getReports({ status, search: query, page, size: PAGE_SIZE }));
      setState('ready');
    } catch (error) {
      setState('error');
      onError(error.message);
    }
  }, [status, query, page, onError]);

  useEffect(() => {
    load();
  }, [load]);

  const decide = async (report) => {
    setBusyId(report.reportId);
    try {
      await api.decideReport(report.reportId, NEXT_STEP[report.status].status);
      await load();
      onChanged();
    } catch (error) {
      onError(error.message);
    } finally {
      setBusyId(null);
    }
  };

  const first = result.total === 0 ? 0 : page * PAGE_SIZE + 1;
  const last = Math.min(result.total, page * PAGE_SIZE + result.items.length);

  return (
    <section className="staff-card" aria-labelledby="moderation-title">
      <div className="staff-card__head staff-card__head--wrap">
        <h2 id="moderation-title" className="staff-card__title">Recent moderation activity</h2>
        <div className="staff-tools">
          <label className="staff-search">
            <Search size={15} aria-hidden="true" />
            <input
              type="search"
              value={search}
              onChange={(event) => setSearch(event.target.value)}
              placeholder="Search reports…"
              aria-label="Search reports"
            />
          </label>
          <select
            className="staff-select"
            value={status}
            onChange={(event) => { setStatus(event.target.value); setPage(0); }}
            aria-label="Filter by status"
          >
            {FILTERS.map(({ id, label }) => <option key={id} value={id}>{label}</option>)}
          </select>
        </div>
      </div>

      {state === 'loading' && <p className="staff-empty">Loading reports…</p>}
      {state === 'error' && <p className="staff-empty">Reports could not be loaded.</p>}
      {state === 'ready' && result.items.length === 0 && <p className="staff-empty">No report matches these filters.</p>}
      {state === 'ready' && result.items.length > 0 && (
        <div className="staff-table-wrap">
          <table className="staff-table">
            <thead>
              <tr>
                <th scope="col">Item</th>
                <th scope="col">Reason</th>
                <th scope="col">Reported by</th>
                <th scope="col">Status</th>
                <th scope="col">Updated</th>
                <th scope="col" className="staff-table__actions-head">Action</th>
              </tr>
            </thead>
            <tbody>
              {result.items.map((report) => (
                <tr key={report.reportId}>
                  <td>
                    <p className="staff-person__name">{report.itemLabel}</p>
                    <p className="staff-muted staff-clamp">{report.targetTitle}</p>
                  </td>
                  <td>
                    <p className="staff-muted">{report.reason}</p>
                    {report.details && <p className="staff-muted staff-clamp">{report.details}</p>}
                  </td>
                  <td className="staff-muted">{report.reporterName}</td>
                  <td>
                    <span className={`staff-chip staff-chip--${report.status.toLowerCase()}`}>{STATUS_LABEL[report.status]}</span>
                    {report.reviewerName && report.status !== 'OPEN' && (
                      <p className="staff-muted">by {report.reviewerName}</p>
                    )}
                  </td>
                  <td className="staff-muted">{formatRelativeTime(report.updatedAt)}</td>
                  <td>
                    <div className="staff-actions">
                      <button type="button" className="staff-btn" disabled={busyId === report.reportId} onClick={() => decide(report)}>
                        {NEXT_STEP[report.status].label}
                      </button>
                    </div>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      <div className="staff-pager">
        <span className="staff-muted">
          {result.total === 0 ? 'No reports' : `Showing ${first}–${last} of ${result.total}`}
        </span>
        <div className="staff-actions">
          <button type="button" className="staff-btn" disabled={page === 0} onClick={() => setPage(page - 1)}>Previous</button>
          <button type="button" className="staff-btn" disabled={last >= result.total} onClick={() => setPage(page + 1)}>Next</button>
        </div>
      </div>
    </section>
  );
}
