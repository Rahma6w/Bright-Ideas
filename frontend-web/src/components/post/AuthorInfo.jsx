// Bright Ideas — Composant React (AuthorInfo) du domaine post.
import { useApp } from '../../context/AppContext';
import { formatRelativeTime } from '../../utils/format';
import Avatar from '../common/Avatar';

/** Avatar, clickable author name and publication time. */
export default function AuthorInfo({ author, createdAt }) {
  const { openProfile } = useApp();

  return (
    <div className="author">
      <button
        type="button"
        className="author__button"
        onClick={() => openProfile(author.userId)}
        aria-label={`View ${author.name}’s profile`}
      >
        <Avatar user={author} />
        <span className="author__name">{author.name}</span>
      </button>
      <span aria-hidden="true">·</span>
      <time className="author__time" dateTime={createdAt}>
        {formatRelativeTime(createdAt)}
      </time>
    </div>
  );
}
