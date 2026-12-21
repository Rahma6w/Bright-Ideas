import 'package:flutter/material.dart';

import '../models/workshop_models.dart';
import 'report_dialog.dart';

class ActivityFeed extends StatelessWidget {
  const ActivityFeed({
    super.key,
    required this.profile,
    required this.posts,
    required this.activeTab,
    required this.onTabChanged,
    required this.accessToken,
    required this.currentUserId,
  });

  final UserProfile profile;
  final List<PostItem> posts;
  final String activeTab;
  final ValueChanged<String> onTabChanged;
  final String? accessToken;
  final String? currentUserId;

  @override
  Widget build(BuildContext context) {
    return Column(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        SingleChildScrollView(
          scrollDirection: Axis.horizontal,
          child: Row(
            children: [
              _TabChip(
                label: 'Posts ${profile.posts}',
                active: activeTab == 'posts',
                onTap: () => onTabChanged('posts'),
              ),
              const SizedBox(width: 8),
              _TabChip(
                label: 'Comments ${profile.comments}',
                active: activeTab == 'comments',
                onTap: () => onTabChanged('comments'),
              ),
              const SizedBox(width: 8),
              _TabChip(
                label: 'Supporting ${profile.supporting}',
                active: activeTab == 'supporting',
                onTap: () => onTabChanged('supporting'),
              ),
            ],
          ),
        ),
        const SizedBox(height: 12),
        if (activeTab == 'posts')
          ...posts.map(
            (post) => _PostCard(
              post: post,
              accessToken: accessToken,
              currentUserId: currentUserId,
            ),
          ),
        if (activeTab == 'comments')
          const _EmptyTab('142 comments shared across the community.'),
        if (activeTab == 'supporting')
          const _EmptyTab(
            'Currently supporting 63 community ideas and creators.',
          ),
      ],
    );
  }
}

class _PostCard extends StatelessWidget {
  const _PostCard({
    required this.post,
    required this.accessToken,
    required this.currentUserId,
  });

  final PostItem post;
  final String? accessToken;
  final String? currentUserId;

  @override
  Widget build(BuildContext context) {
    return Container(
      width: double.infinity,
      margin: const EdgeInsets.only(bottom: 10),
      padding: const EdgeInsets.all(18),
      decoration: BoxDecoration(
        color: Colors.white,
        borderRadius: BorderRadius.circular(12),
        border: Border.all(color: const Color(0xFFE4DFD6)),
      ),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Row(
            children: [
              Expanded(
                child: Text(
                  '${post.category}  ·  ${_timeAgo(post.createdAt)}',
                  style: const TextStyle(color: Color(0xFF9E9991), fontSize: 12),
                ),
              ),
              if (post.authorId == null || post.authorId != currentUserId)
                PopupMenuButton<String>(
                  tooltip: 'More idea actions',
                  icon: const Icon(Icons.more_vert, size: 20),
                  onSelected: (action) {
                    if (action == 'report') {
                      showReportDialog(
                        context,
                        targetType: 'POST',
                        targetId: post.id,
                        targetLabel: post.title,
                        accessToken: accessToken,
                      );
                    }
                  },
                  itemBuilder: (context) => const [
                    PopupMenuItem(
                      value: 'report',
                      child: Row(
                        children: [
                          Icon(Icons.flag_outlined, size: 17),
                          SizedBox(width: 10),
                          Text('Report idea'),
                        ],
                      ),
                    ),
                  ],
                ),
            ],
          ),
          const SizedBox(height: 6),
          Text(
            post.title,
            style: const TextStyle(fontSize: 15, fontWeight: FontWeight.w600),
          ),
        ],
      ),
    );
  }

  String _timeAgo(String dateString) {
    final date = DateTime.tryParse(dateString);
    if (date == null) return '2 hours ago';
    final hours = DateTime.now().difference(date).inHours;
    if (hours < 1) return 'just now';
    if (hours < 24) return '$hours hour${hours == 1 ? '' : 's'} ago';
    final days = hours ~/ 24;
    return '$days day${days == 1 ? '' : 's'} ago';
  }
}

class _EmptyTab extends StatelessWidget {
  const _EmptyTab(this.text);

  final String text;

  @override
  Widget build(BuildContext context) {
    return Container(
      width: double.infinity,
      padding: const EdgeInsets.all(30),
      decoration: BoxDecoration(
        color: Colors.white,
        borderRadius: BorderRadius.circular(12),
        border: Border.all(color: const Color(0xFFE4DFD6)),
      ),
      child: Text(
        text,
        textAlign: TextAlign.center,
        style: const TextStyle(color: Color(0xFF78736D), fontSize: 13),
      ),
    );
  }
}

class _TabChip extends StatelessWidget {
  const _TabChip({
    required this.label,
    required this.active,
    required this.onTap,
  });

  final String label;
  final bool active;
  final VoidCallback onTap;

  @override
  Widget build(BuildContext context) {
    return GestureDetector(
      onTap: onTap,
      child: Container(
        padding: const EdgeInsets.symmetric(horizontal: 14, vertical: 8),
        decoration: BoxDecoration(
          color: active ? const Color(0xFF122E47) : const Color(0xFFE5E0D7),
          borderRadius: BorderRadius.circular(20),
        ),
        child: Text(
          label,
          style: TextStyle(
            color: active ? Colors.white : const Color(0xFF4C473F),
            fontSize: 12.5,
            fontWeight: active ? FontWeight.w700 : FontWeight.w500,
          ),
        ),
      ),
    );
  }
}
