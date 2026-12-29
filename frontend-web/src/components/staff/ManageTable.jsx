// Bright Ideas — Composant React (ManageTable) du domaine staff.
import { Search } from 'lucide-react';
import { useCallback, useEffect, useState } from 'react';
import { useTranslation } from 'react-i18next';
import { formatRelativeTime } from '../../utils/format';

const PAGE_SIZE = 8;

/**
 * A searchable, filterable, paged table with one action button per row. Used for the members list and the ideas list.
 * `load({ query, status, page, size })` returns { items, totalItems, totalPages }.
 */
export default function ManageTable({ title, searchLabel, filters, columns, rowKey, load, action, onError, hideSearch = false }) {
  const { t } = useTranslation();
  const [status, setStatus] = useState('');
  const [search, setSearch] = useState('');
  const [query, setQuery] = useState('');
  const [page, setPage] = useState(0);
  const [result, setResult] = useState({ items: [], totalItems: 0, totalPages: 0 });
  const [state, setState] = useState('loading');
  const [busyId, setBusyId] = useState(null);

  useEffect(() => {
    const timer = setTimeout(() => { setQuery(search); setPage(0); }, 300);
    return () => clearTimeout(timer);
  }, [search]);

  const refresh = useCallback(async () => {
    try {
      setResult(await load({ query, status, page, size: PAGE_SIZE }));
      setState('ready');
    } catch (error) {
      setState('error');
      onError(error.message);
    }
  }, [load, query, status, page, onError]);

  useEffect(() => { refresh(); }, [refresh]);

  // Gestionnaire run.
  const run = async (row) => {
    const step = action(row);
    if (!step) return;
    setBusyId(row[rowKey]);
    try {
      await step.run(row);
      await refresh();
    } catch (error) {
      onError(error.message);
    } finally {
      setBusyId(null);
    }
  };

  return (
    <section className="staff-card" aria-label={t(title)}>
      <div className="staff-card__head staff-card__head--wrap">
        <h2 className="staff-card__title">{t(title)}</h2>
        <div className="staff-tools">
          {!hideSearch && <label className="staff-search">
            <Search size={15} aria-hidden="true" />
            <input type="search" value={search} onChange={(event) => setSearch(event.target.value)}
              placeholder={t(searchLabel)} aria-label={t(searchLabel)} />
          </label>}
          <select className="staff-select" value={status} onChange={(event) => { setStatus(event.target.value); setPage(0); }} aria-label={t('Filter by status')}>
            {filters.map(({ id, label }) => <option key={id} value={id}>{t(label)}</option>)}
          </select>
        </div>
      </div>

      {state === 'loading' && <p className="staff-empty">{t('Loading…')}</p>}
      {state === 'error' && <p className="staff-empty">{t('The list could not be loaded.')}</p>}
      {state === 'ready' && result.items.length === 0 && <p className="staff-empty">{t('Nothing matches these filters.')}</p>}
      {state === 'ready' && result.items.length > 0 && (
        <div className="staff-table-wrap">
          <table className="staff-table">
            <thead>
              <tr>
                {columns.map((column) => <th key={column.label} scope="col">{t(column.label)}</th>)}
                <th scope="col" className="staff-table__actions-head">{t('Action')}</th>
              </tr>
            </thead>
            <tbody>
              {result.items.map((row) => {
                const step = action(row);
                return (
                  <tr key={row[rowKey]}>
                    {columns.map((column) => (
                      <td key={column.label} className={column.muted ? 'staff-muted' : undefined}>
                        {column.render ? column.render(row, t) : row[column.field]}
                      </td>
                    ))}
                    <td className="staff-table__actions">
                      {step ? (
                        <button type="button" className="button button--secondary" disabled={busyId === row[rowKey]} onClick={() => run(row)}>
                          {t(step.label)}
                        </button>
                      ) : <span className="staff-muted">—</span>}
                    </td>
                  </tr>
                );
              })}
            </tbody>
          </table>
        </div>
      )}

      {state === 'ready' && result.totalPages > 1 && (
        <div className="staff-pager">
          <button type="button" className="button button--secondary" disabled={page === 0} onClick={() => setPage(page - 1)}>{t('Previous')}</button>
          <span className="staff-muted">{t('Page {{page}} of {{total}}', { page: page + 1, total: result.totalPages })}</span>
          <button type="button" className="button button--secondary" disabled={page + 1 >= result.totalPages} onClick={() => setPage(page + 1)}>{t('Next')}</button>
        </div>
      )}
    </section>
  );
}

export const when = (iso) => (iso ? formatRelativeTime(iso) : '');
