import AuthorInfo from '../post/AuthorInfo';

export default function CommentItem({ comment }) {
  return (
    <li className="comment">
      <AuthorInfo author={comment.author} createdAt={comment.createdAt} />
      <p className="comment__body">{comment.body}</p>
    </li>
  );
}
