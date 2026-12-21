import PostCard from './PostCard';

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
