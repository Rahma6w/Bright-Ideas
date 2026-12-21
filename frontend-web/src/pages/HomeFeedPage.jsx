import CategoryFilters from '../components/feed/CategoryFilters';
import FeedFilters from '../components/feed/FeedFilters';
import PostFeed from '../components/feed/PostFeed';
import WelcomeBanner from '../components/feed/WelcomeBanner';
import { useApp } from '../context/AppContext';

export default function HomeFeedPage() {
  const { filters, updateFilters, resetFilters } = useApp();

  return (
    <div className="page">
      <WelcomeBanner />
      <FeedFilters sort={filters.sort} timeRange={filters.timeRange} onChange={updateFilters} />
      <CategoryFilters
        selected={filters.category}
        onSelect={(category) => updateFilters({ category })}
      />
      <PostFeed filters={filters} onReset={resetFilters} />
    </div>
  );
}
