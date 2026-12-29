// Bright Ideas — Composant React (Avatar) du domaine common.
import { mediaSrc } from '../../api';

/** Decorative: the person's name is always written next to it. */
export default function Avatar({ user, size = 32 }) {
  if (user.avatarUrl) {
    return <img className="avatar" src={mediaSrc(user.avatarUrl)} alt="" width={size} height={size} />;
  }
  return (
    <span className="avatar avatar--initial" style={{ width: size, height: size }} aria-hidden="true">
      {user.name.charAt(0).toUpperCase()}
    </span>
  );
}
