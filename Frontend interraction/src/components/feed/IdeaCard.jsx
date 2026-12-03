import { memo } from 'react';
import AuthorInfo from '../idea/AuthorInfo';
import IdeaActions from '../idea/IdeaActions';
import IdeaContent from '../idea/IdeaContent';
import IdeaMedia from '../idea/IdeaMedia';

function IdeaCard({ idea }) {
  const titleId = `idea-${idea.id}-title`;

  return (
    <article className="idea-card" aria-labelledby={titleId}>
      <header className="idea-card__header">
        <AuthorInfo author={idea.author} createdAt={idea.createdAt} />
        <span className="badge">{idea.category}</span>
      </header>
      <IdeaContent titleId={titleId} title={idea.title} description={idea.description} />
      {idea.media && <IdeaMedia media={idea.media} />}
      <IdeaActions idea={idea} />
    </article>
  );
}

export default memo(IdeaCard);
