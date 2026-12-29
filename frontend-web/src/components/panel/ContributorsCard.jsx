// Bright Ideas — Composant React (ContributorsCard) du domaine panel.
import { useApp } from '../../context/AppContext';
import { useAsync } from '../../hooks/useAsync';
import { api } from '../../api';
import { formatNumber } from '../../utils/format';
import { useTranslation } from 'react-i18next';

// Fonction / Composant ContributorsCard.
export default function ContributorsCard() {
  const { t } = useTranslation();
  const { data: people } = useAsync(api.getContributors);
  const { openProfile } = useApp();

  return (
    <section className="panel-card">
      <h2 className="panel-card__title">{t('People who lift us up')}</h2>
      <ul className="panel-list">
        {(people ?? []).map((person) => (
          <li key={person.userId}>
            <button type="button" className="contributor" onClick={() => openProfile(person.userId)}>
              <span className="contributor__name">{person.name}</span>
              <span className="contributor__points">
                {formatNumber(person.reputation)}
                <span className="visually-hidden"> {t('reputation points')}</span>
              </span>
            </button>
          </li>
        ))}
      </ul>
    </section>
  );
}
