// Bright Ideas — Page React (StaffDashboardPage) représentant un écran principal de l'interface Web.
import { ArrowLeft, Download, History } from 'lucide-react';
import { useCallback, useEffect, useState } from 'react';
import { api } from '../api';
import CategoryBars from '../components/staff/CategoryBars';
import GiftStats from '../components/staff/GiftStats';
import KpiCard from '../components/staff/KpiCard';
import { HistoryTable, IdeasTable, MembersTable } from '../components/staff/AdminLists';
import ReportsTables from '../components/staff/ReportsTables';
import StaffIdea from '../components/staff/StaffIdea';
import VelocityChart from '../components/staff/VelocityChart';
import EmptyState from '../components/common/EmptyState';
import LoadingSpinner from '../components/common/LoadingSpinner';
import { HOME_ROUTE, STAFF_ROUTE } from '../config/navigation';
import { useApp } from '../context/AppContext';
import { downloadCsv, overviewToCsv } from '../utils/exportCsv';
import { useTranslation } from 'react-i18next';

const RANGES = [
  { id: '30d', label: 'Last 30 days' },
  { id: '90d', label: 'Last 90 days' },
  { id: 'ytd', label: 'Year to date' },
];

// Each of these is its own page: #/staff/ideas, #/staff/members…
const SECTIONS = {
  ideas: { title: 'Total ideas', Content: IdeasTable },
  members: { title: 'Total members', Content: MembersTable },
  reports: { title: 'Reports', Content: ReportsTables },
  history: { title: 'Staff history', Content: HistoryTable },
};

// Fonction / Composant StaffSection.
function StaffSection({ title, Content }) {
  const { t } = useTranslation();
  const [problem, setProblem] = useState('');

  return (
    <div className="page staff">
      <header className="staff__header">
        <div>
          <p className="staff__crumb">{t('Staff dashboard')}</p>
          <h1 className="page__title">{t(title)}</h1>
        </div>
        <a className="button button--secondary staff__export" href={`#/${STAFF_ROUTE}`}>
          <ArrowLeft size={16} aria-hidden="true" /> {t('Operations overview')}
        </a>
      </header>
      {problem && <p className="staff-alert" role="alert">{problem}</p>}
      <Content onError={setProblem} />
    </div>
  );
}

// Fonction / Composant StaffOverview.
function StaffOverview() {
  const { t } = useTranslation();
  const [range, setRange] = useState('30d');
  const [overview, setOverview] = useState(null);
  const [overviewError, setOverviewError] = useState('');
  const [totalMembers, setTotalMembers] = useState(null);

  // Numbers: keep showing the previous ones while new ones load.
  // The member total is the size of the members list (the overview only counts active members).
  const loadOverview = useCallback(() => Promise.all([api.getAdminOverview(range), api.getAdminUsers({ size: 1 })]).then(
    ([data, members]) => { setOverview(data); setTotalMembers(members.totalItems); setOverviewError(''); },
    (error) => setOverviewError(error.message),
  ), [range]);
  useEffect(() => { loadOverview(); }, [loadOverview]);

  // Gestionnaire exportCsv.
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
          <a className="button button--secondary staff__export" href={`#/${STAFF_ROUTE}/history`}>
            <History size={16} aria-hidden="true" /> {t('Staff history')}
          </a>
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

      {overviewError && !overview && (
        <EmptyState title={t('The numbers could not be loaded')} message={overviewError} actionLabel={t('Try again')} onAction={loadOverview} />
      )}
      {!overview && !overviewError && <LoadingSpinner label={t('Counting ideas…')} />}

      {overview && (
        <>
          <div className="staff__kpis">
            <KpiCard label={t('Total ideas')} value={kpis.totalIdeas} growth={kpis.ideasGrowthPercent} href={`#/${STAFF_ROUTE}/ideas`} />
            <KpiCard label={t('Total members')} value={totalMembers} href={`#/${STAFF_ROUTE}/members`} />
            <KpiCard label={t('Active members')} value={kpis.activeMembers} growth={kpis.membersGrowthPercent} />
            <KpiCard
              label={t('Open reports')}
              value={kpis.openReports}
              href={`#/${STAFF_ROUTE}/reports`}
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
    </div>
  );
}

// Fonction / Composant StaffDashboardPage.
export default function StaffDashboardPage() {
  const { t } = useTranslation();
  const { currentUser, navigate, param, query } = useApp();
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
  if (param === 'idea') return <StaffIdea key={query.get('id')} postId={query.get('id')} />;
  const section = Object.hasOwn(SECTIONS, param) ? SECTIONS[param] : null;
  return section ? <StaffSection key={param} {...section} /> : <StaffOverview />;
}
