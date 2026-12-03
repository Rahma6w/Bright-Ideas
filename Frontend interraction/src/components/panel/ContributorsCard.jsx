import { useApp } from '../../context/AppContext';
import { useAsync } from '../../hooks/useAsync';
import { getTopContributors } from '../../services/userService';
import { formatNumber } from '../../utils/format';

export default function ContributorsCard() {
  const { data: people } = useAsync(getTopContributors);
  const { openProfile } = useApp();

  return (
    <section className="panel-card">
      <h2 className="panel-card__title">People who lift us up</h2>
      <ul className="panel-list">
        {(people ?? []).map((person) => (
          <li key={person.id}>
            <button type="button" className="contributor" onClick={() => openProfile(person.id)}>
              <span className="contributor__name">{person.name}</span>
              <span className="contributor__points">
                {formatNumber(person.reputation)}
                <span className="visually-hidden"> reputation points</span>
              </span>
            </button>
          </li>
        ))}
      </ul>
    </section>
  );
}
