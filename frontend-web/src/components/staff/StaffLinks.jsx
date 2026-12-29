// Bright Ideas — Composant React (StaffLinks) du domaine staff.
import { PROFILE_ROUTE, STAFF_ROUTE } from '../../config/navigation';

/** Names in the staff tables that open the idea or the member they stand for. */
export function IdeaLink({ postId, children }) {
  return <a className="staff-link" href={`#/${STAFF_ROUTE}/idea?id=${encodeURIComponent(postId)}`}>{children}</a>;
}

// Fonction / Composant MemberLink.
export function MemberLink({ userId, children }) {
  return <a className="staff-link" href={`#/${PROFILE_ROUTE}/${encodeURIComponent(userId)}`}>{children}</a>;
}
