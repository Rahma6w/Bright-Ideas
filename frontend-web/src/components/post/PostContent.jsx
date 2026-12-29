// Bright Ideas — Composant React (PostContent) du domaine post.
export default function PostContent({ titleId, title, description }) {
  return (
    <div className="idea-content">
      <h2 className="idea-content__title" id={titleId}>
        {title}
      </h2>
      <p className="idea-content__description">{description}</p>
    </div>
  );
}
