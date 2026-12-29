// Bright Ideas — Composant React (CommentItem) du domaine comments.
import AuthorInfo from '../post/AuthorInfo';

// Fonction / Composant CommentItem.
export default function CommentItem({ comment }) {
  return (
    <li className="comment">
      <AuthorInfo author={comment.author} createdAt={comment.createdAt} />
      <p className="comment__body">{comment.body}</p>
    </li>
  );
}
