import { HOME_ROUTE } from '../../config/navigation';
import { useApp } from '../../context/AppContext';
import { useAsync } from '../../hooks/useAsync';
import { getTopics } from '../../services/ideaService';

export default function TopicsCard() {
  const { data: topics } = useAsync(getTopics);
  const { updateFilters, navigate } = useApp();

  const openTopic = (category) => {
    updateFilters({ category, search: '' });
    navigate(HOME_ROUTE);
    window.scrollTo({ top: 0, behavior: 'smooth' });
  };

  return (
    <section className="panel-card">
      <h2 className="panel-card__title">Around the workshop</h2>
      <ol className="panel-list">
        {(topics ?? []).map((topic, index) => (
          <li key={topic.id}>
            <button type="button" className="topic" onClick={() => openTopic(topic.category)}>
              <span className="topic__number">{String(index + 1).padStart(2, '0')}</span>
              {topic.label}
            </button>
          </li>
        ))}
      </ol>
    </section>
  );
}
