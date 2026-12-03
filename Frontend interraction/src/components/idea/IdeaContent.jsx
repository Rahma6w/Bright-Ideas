export default function IdeaContent({ titleId, title, description }) {
  return (
    <div className="idea-content">
      <h2 className="idea-content__title" id={titleId}>
        {title}
      </h2>
      <p className="idea-content__description">{description}</p>
    </div>
  );
}
