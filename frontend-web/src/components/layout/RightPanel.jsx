import ContributorsCard from '../panel/ContributorsCard';
import PanelFooter from '../panel/PanelFooter';
import SparkCard from '../panel/SparkCard';
import TopicsCard from '../panel/TopicsCard';

export default function RightPanel() {
  return (
    <aside className="right-panel" aria-label="About the workshop">
      <SparkCard />
      <TopicsCard />
      <ContributorsCard />
      <PanelFooter />
    </aside>
  );
}
