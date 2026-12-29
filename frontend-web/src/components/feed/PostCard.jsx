// Bright Ideas — Composant React (PostCard) du domaine feed.
import { memo } from 'react';
import { categoryLabel } from '../../config/categories';
import { TrendingBadge } from '../credits/PostGifts';
import AuthorInfo from '../post/AuthorInfo';
import PostActions from '../post/PostActions';
import PostMenu from '../post/PostMenu';
import PostContent from '../post/PostContent';
import PostMedia from '../post/PostMedia';

// Fonction / Composant PostCard.
function PostCard({ post }) {
  const titleId = `post-${post.postId}-title`;

  return (
    <article className="idea-card" aria-labelledby={titleId}>
      <header className="idea-card__header">
        <AuthorInfo author={post.author} createdAt={post.publishedAt ?? post.createdAt} />
        <span className="idea-card__badges">
          <TrendingBadge post={post} />
          <span className="badge">{categoryLabel(post.category)}</span>
          <PostMenu post={post} />
        </span>
      </header>
      <PostContent titleId={titleId} title={post.title} description={post.description} />
      {post.mediaUrls.length > 0 && <PostMedia mediaUrls={post.mediaUrls} title={post.title} />}
      <PostActions post={post} />
    </article>
  );
}

export default memo(PostCard);
