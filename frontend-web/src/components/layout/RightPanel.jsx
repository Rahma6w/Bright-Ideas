// Bright Ideas — Composant React (RightPanel) du domaine layout.
import ContributorsCard from '../panel/ContributorsCard';
import PanelFooter from '../panel/PanelFooter';
import SparkCard from '../panel/SparkCard';
import TopicsCard from '../panel/TopicsCard';
import { useTranslation } from 'react-i18next';

// Fonction / Composant RightPanel.
export default function RightPanel() {
  const { t } = useTranslation();
  return (
    <aside className="right-panel" aria-label={t('About the workshop')}>
      <SparkCard />
      <TopicsCard />
      <ContributorsCard />
      <PanelFooter />
    </aside>
  );
}
