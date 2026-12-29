// Bright Ideas — Widget Flutter réutilisable (post_card) de l'interface mobile.
import 'package:flutter/material.dart';
import 'package:provider/provider.dart';

import '../config/app_theme.dart';
import '../models/post.dart';
import '../utils/format.dart';
import '../screens/member_profile_screen.dart';
import 'avatar.dart';
import 'category_badge.dart';
import 'net_image.dart';
import '../state/post_sync.dart';
import 'post_actions_bar.dart';

/// One idea in the feed. Tapping it opens the detail screen.
class PostCard extends StatelessWidget {
  const PostCard({super.key, required this.post, required this.onTap});

  final Post post;
  final VoidCallback onTap;

  @override
  // Méthode build : traite cette action ou construit l'interface.
  Widget build(BuildContext context) {
    final cover = post.coverImage;
    final sync = context.read<PostSync>();
    return Material(
      color: AppColors.surface,
      shape: RoundedRectangleBorder(
        borderRadius: BorderRadius.circular(18),
        side: const BorderSide(color: AppColors.border),
      ),
      clipBehavior: Clip.antiAlias,
      child: InkWell(
        onTap: onTap,
        child: Column(mainAxisSize: MainAxisSize.min, crossAxisAlignment: CrossAxisAlignment.stretch, children: [
          // A coloured stripe on top of each idea, a different colour from card to card.
          Container(height: 6, color: _stripes[post.postId.hashCode.abs() % _stripes.length]),
          Padding(
          padding: const EdgeInsets.all(16),
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              Row(
                children: [
                  GestureDetector(
                    onTap: () => Navigator.of(context).push(MaterialPageRoute<void>(builder: (_) => MemberProfileScreen(userId: post.author.userId))),
                    child: Avatar(name: post.author.name, url: post.author.avatarUrl),
                  ),
                  const SizedBox(width: 10),
                  Expanded(
                    child: Text(
                      '${post.author.name} · ${formatRelativeTime(post.publishedAt)}',
                      maxLines: 1,
                      overflow: TextOverflow.ellipsis,
                      style: const TextStyle(color: AppColors.muted, fontSize: 13),
                    ),
                  ),
                  const SizedBox(width: 8),
                  if (post.isTrending) ...[
                    const _TrendingBadge(),
                    const SizedBox(width: 6),
                  ],
                  CategoryBadge(post.category),
                ],
              ),
              const SizedBox(height: 14),
              Text(
                post.title,
                style: const TextStyle(color: AppColors.heading, fontWeight: FontWeight.w700, fontSize: 21, height: 1.25),
              ),
              const SizedBox(height: 8),
              Text(
                post.description,
                maxLines: 3,
                overflow: TextOverflow.ellipsis,
                style: const TextStyle(color: AppColors.muted, fontSize: 15, height: 1.45),
              ),
              if (cover != null) ...[
                const SizedBox(height: 14),
                ClipRRect(
                  borderRadius: BorderRadius.circular(12),
                  child: AspectRatio(aspectRatio: 16 / 10, child: NetImage(cover)),
                ),
              ],
              const SizedBox(height: 14),
              PostActionsBar(post: post, onChanged: sync.apply, onRepliesTap: onTap),
            ],
          ),
        ),
        ]),
      ),
    );
  }
}

const _stripes = [Color(0xFF6A35C9), Color(0xFFE8449A), Color(0xFFF5B82E), Color(0xFF12A8C4), Color(0xFFE4540B)];

/// Shown once gifts have pushed the idea up.
class _TrendingBadge extends StatelessWidget {
  const _TrendingBadge();

  @override
  // Méthode build : traite cette action ou construit l'interface.
  Widget build(BuildContext context) {
    return Container(
      padding: const EdgeInsets.symmetric(horizontal: 8, vertical: 5),
      decoration: BoxDecoration(color: AppColors.fireSoft, borderRadius: BorderRadius.circular(999)),
      child: const Row(
        mainAxisSize: MainAxisSize.min,
        children: [
          Icon(Icons.local_fire_department, size: 14, color: AppColors.fire),
          SizedBox(width: 3),
          Text('Trending', style: TextStyle(color: AppColors.fire, fontWeight: FontWeight.w700, fontSize: 11)),
        ],
      ),
    );
  }
}
