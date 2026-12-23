import { Download } from 'lucide-react';
import { useCallback, useEffect, useState } from 'react';
import { api } from '../api';
import CategoryBars from '../components/staff/CategoryBars';
import GiftStats from '../components/staff/GiftStats';
import KpiCard from '../components/staff/KpiCard';
import { HistoryTable, IdeasTable, MembersTable } from '../components/staff/AdminLists';
import ModerationTable from '../components/staff/ModerationTable';
import VelocityChart from '../components/staff/VelocityChart';
import EmptyState from '../components/common/EmptyState';
import LoadingSpinner from '../components/common/LoadingSpinner';
import { HOME_ROUTE } from '../config/navigation';
import { useApp } from '../context/AppContext';
import { downloadCsv, overviewToCsv } from '../utils/exportCsv';
import { useTranslation } from 'react-i18next';

const RANGES = [
  { id: '30d', label: 'Last 30 days' },
  { id: '90d', label: 'Last 90 days' },
  { id: 'ytd', label: 'Year to date' },
];

function StaffContent() {
  const { t } = useTranslation();
  const [range, setRange] = useState('30d');
  const [overview, setOverview] = useState(null);
  const [overviewError, setOverviewError] = useState('');
  const [problem, setProblem] = useState('');
  const reportProblem = useCallback((message) => setProblem(message), []);

  // Numbers: keep showing the previous ones while new ones load.
  const loadOverview = useCallback(() => api.getAdminOverview(range).then(
    (data) => { setOverview(data); setOverviewError(''); },
    (error) => setOverviewError(error.message),
  ), [range]);
  useEffect(() => { loadOverview(); }, [loadOverview]);

  const exportCsv = () => {
    if (!overview) return;
    const label = RANGES.find(({ id }) => id === range).label;
    downloadCsv(`bright-ideas-staff-${range}.csv`, overviewToCsv(overview, label));
  };

  const kpis = overview?.kpis;

  return (
    <div className="page staff">
      <header className="staff__header">
        <div>
          <p className="staff__crumb">{t('Staff dashboard')}</p>
          <h1 className="page__title">{t('Operations overview')}</h1>
        </div>
        <div className="staff-tools">
          <select
            className="staff-select"
            value={range}
            onChange={(event) => setRange(event.target.value)}
            aria-label={t('Time range')}
          >
            {RANGES.map(({ id, label }) => <option key={id} value={id}>{t(label)}</option>)}
          </select>
          <button type="button" className="button button--secondary staff__export" onClick={exportCsv} disabled={!overview}>
            <Download size={16} aria-hidden="true" /> Export CSV
          </button>
        </div>
      </header>

      {problem && <p className="staff-alert" role="alert">{problem}</p>}
      {overviewError && !overview && (
        <EmptyState title={t('The numbers could not be loaded')} message={overviewError} actionLabel={t('Try again')} onAction={loadOverview} />
      )}
      {!overview && !overviewError && <LoadingSpinner label={t('Counting ideas…')} />}

      {overview && (
        <>
          <div className="staff__kpis">
            <KpiCard label={t('Total ideas')} value={kpis.totalIdeas} growth={kpis.ideasGrowthPercent} />
            <KpiCard label={t('Active members')} value={kpis.activeMembers} growth={kpis.membersGrowthPercent} />
            <KpiCard
              label={t('Open reports')}
              value={kpis.openReports}
              tone={kpis.reportsNeedingAttention > 0 ? 'warning' : 'default'}
              note={kpis.reportsNeedingAttention > 0 ? `${kpis.reportsNeedingAttention} need attention · open for over 24h` : t('Nothing waiting over 24h')}
            />
          </div>

          <div className="staff__charts">
            <section className="staff-card" aria-labelledby="velocity-title">
              <div className="staff-card__head">
                <h2 id="velocity-title" className="staff-card__title">{t('Submission & publishing velocity')}</h2>
              </div>
              <VelocityChart velocity={overview.velocity} />
            </section>
            <section className="staff-card" aria-labelledby="categories-title">
              <div className="staff-card__head">
                <h2 id="categories-title" className="staff-card__title">{t('Ideas by category')}</h2>
              </div>
              <CategoryBars categories={overview.categories} />
            </section>
            <section className="staff-card" aria-labelledby="gifts-title">
              <div className="staff-card__head">
                <h2 id="gifts-title" className="staff-card__title">{t('Gifts sent')}</h2>
              </div>
              <GiftStats gifts={overview.gifts} />
            </section>
          </div>
        </>
      )}

      <ModerationTable onChanged={loadOverview} onError={reportProblem} />
      <MembersTable onError={reportProblem} />
      <IdeasTable onError={reportProblem} />
      <HistoryTable onError={reportProblem} />
    </div>
  );
}

export default function StaffDashboardPage() {
  const { t } = useTranslation();
  const { currentUser, navigate } = useApp();
  if (currentUser?.role !== 'ADMIN') {
    return (
      <div className="page">
        <EmptyState
          title={t('Staff only')}
          message={t('This dashboard is for staff members. Sign in with a staff account to open it.')}
          actionLabel={t('Back to home feed')}
          onAction={() => navigate(HOME_ROUTE)}
        />
      </div>
    );
  }
  return <StaffContent />;
}
