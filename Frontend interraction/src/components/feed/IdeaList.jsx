import IdeaCard from './IdeaCard';

export default function IdeaList({ ideas, isRefreshing = false }) {
  return (
    <ul className={`idea-list ${isRefreshing ? 'is-refreshing' : ''}`} aria-busy={isRefreshing}>
      {ideas.map((idea) => (
        <li key={idea.id}>
          <IdeaCard idea={idea} />
        </li>
      ))}
    </ul>
  );
}
