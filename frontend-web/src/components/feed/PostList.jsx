// Bright Ideas — Composant React (PostList) du domaine feed.
import PostCard from './PostCard';

// Fonction / Composant PostList.
export default function PostList({ posts, isRefreshing = false }) {
  return (
    <ul className={`idea-list ${isRefreshing ? 'is-refreshing' : ''}`} aria-busy={isRefreshing}>
      {posts.map((post) => (
        <li key={post.postId}>
          <PostCard post={post} />
        </li>
      ))}
    </ul>
  );
}
