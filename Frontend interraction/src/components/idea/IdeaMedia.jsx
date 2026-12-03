export default function IdeaMedia({ media }) {
  return (
    <div className="idea-media">
      {media.type === 'video' ? (
        <video controls muted playsInline preload="metadata" poster={media.poster} aria-label={media.alt}>
          <source src={media.src} type="video/mp4" />
          Your browser cannot play this video.
        </video>
      ) : (
        <img src={media.src} alt={media.alt} loading="lazy" />
      )}
    </div>
  );
}
