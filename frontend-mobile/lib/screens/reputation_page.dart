import 'package:flutter/material.dart';

import '../models/badge_progress.dart';
import '../services/badge_api_service.dart';

const _ideasShared = 'IDEAS_SHARED';
const _supportGiven = 'SUPPORT_GIVEN';
const _ink = Color(0xFF122E47);
const _paper = Color(0xFFF3EFE9);

class ReputationPage extends StatefulWidget {
  const ReputationPage({super.key, required this.accessToken});

  final String? accessToken;

  @override
  State<ReputationPage> createState() => _ReputationPageState();
}

class _ReputationPageState extends State<ReputationPage> {
  late Future<List<BadgeProgress>> _badgesFuture;

  @override
  void initState() {
    super.initState();
    _loadBadges();
  }

  void _loadBadges() {
    _badgesFuture = BadgeApiService(
      accessToken: widget.accessToken,
    ).getMyBadges();
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      backgroundColor: _paper,
      appBar: AppBar(
        backgroundColor: _paper,
        title: const Text('Reputation & badges'),
      ),
      bottomNavigationBar: NavigationBar(
        height: 64,
        backgroundColor: const Color(0xFFF8F5F0),
        selectedIndex: 2,
        indicatorColor: const Color(0xFFE3DED6),
        destinations: const [
          NavigationDestination(icon: Icon(Icons.home_outlined), label: 'Home'),
          NavigationDestination(
            icon: Icon(Icons.explore_outlined),
            label: 'Explore',
          ),
          NavigationDestination(
            icon: Icon(Icons.person_outline),
            label: 'Profile',
          ),
        ],
      ),
      body: FutureBuilder<List<BadgeProgress>>(
        future: _badgesFuture,
        builder: (context, snapshot) {
          if (snapshot.connectionState == ConnectionState.waiting) {
            return const Center(child: CircularProgressIndicator());
          }
          if (snapshot.hasError) {
            final noToken = widget.accessToken == null ||
                widget.accessToken!.trim().isEmpty;
            return _LoadError(
              message: noToken
                  ? 'Sign in to see your badge progress.'
                  : 'Could not load badges: ${snapshot.error}',
              onRetry: noToken ? null : () => setState(_loadBadges),
            );
          }

          final badges = snapshot.data ?? const <BadgeProgress>[];
          final earnedCount = badges.where((badge) => badge.earned).length;
          final growingCount = badges.length - earnedCount;

          return ListView(
            padding: const EdgeInsets.fromLTRB(18, 12, 18, 28),
            children: [
              const Text(
                'YOUR REPUTATION',
                style: TextStyle(
                  color: Color(0xFF77736D),
                  fontSize: 11,
                  fontWeight: FontWeight.w700,
                  letterSpacing: 1.1,
                ),
              ),
              const SizedBox(height: 8),
              const Text(
                'Good contributions leave a mark.',
                style: TextStyle(
                  color: _ink,
                  fontSize: 25,
                  height: 1.12,
                  fontWeight: FontWeight.w800,
                ),
              ),
              const SizedBox(height: 8),
              const Text(
                'Recognition for sharing generously, showing up, and helping others grow.',
                style: TextStyle(color: Color(0xFF66635E), height: 1.4),
              ),
              const SizedBox(height: 18),
              _SummaryCard(earnedCount: earnedCount, growingCount: growingCount),
              const SizedBox(height: 22),
              _BadgeGroup(
                title: 'For the ideas you share',
                badges: badges
                    .where((badge) => badge.category == _ideasShared)
                    .toList(),
              ),
              const SizedBox(height: 22),
              _BadgeGroup(
                title: 'For the support you give',
                badges: badges
                    .where((badge) => badge.category == _supportGiven)
                    .toList(),
              ),
              const SizedBox(height: 22),
              const _NominationCard(),
            ],
          );
        },
      ),
    );
  }
}

class _LoadError extends StatelessWidget {
  const _LoadError({required this.message, this.onRetry});

  final String message;
  final VoidCallback? onRetry;

  @override
  Widget build(BuildContext context) {
    return Center(
      child: Padding(
        padding: const EdgeInsets.all(24),
        child: Column(
          mainAxisSize: MainAxisSize.min,
          children: [
            Text(message, textAlign: TextAlign.center),
            if (onRetry != null) ...[
              const SizedBox(height: 12),
              OutlinedButton(
                onPressed: onRetry,
                child: const Text('Try again'),
              ),
            ],
          ],
        ),
      ),
    );
  }
}

class _SummaryCard extends StatelessWidget {
  const _SummaryCard({required this.earnedCount, required this.growingCount});

  final int earnedCount;
  final int growingCount;

  @override
  Widget build(BuildContext context) {
    return Container(
      padding: const EdgeInsets.all(16),
      decoration: BoxDecoration(
        color: const Color(0xFFE9E2D8),
        borderRadius: BorderRadius.circular(14),
      ),
      child: Row(
        children: [
          const Icon(Icons.workspace_premium_outlined, color: _ink, size: 25),
          const SizedBox(width: 12),
          Expanded(
            child: Text(
              '$earnedCount badges earned · $growingCount growing',
              style: const TextStyle(
                color: _ink,
                fontWeight: FontWeight.w700,
              ),
            ),
          ),
        ],
      ),
    );
  }
}

class _BadgeGroup extends StatelessWidget {
  const _BadgeGroup({required this.title, required this.badges});

  final String title;
  final List<BadgeProgress> badges;

  @override
  Widget build(BuildContext context) {
    if (badges.isEmpty) return const SizedBox.shrink();
    return Column(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        Text(
          title,
          style: const TextStyle(
            color: _ink,
            fontSize: 17,
            fontWeight: FontWeight.w800,
          ),
        ),
        const SizedBox(height: 12),
        GridView.builder(
          itemCount: badges.length,
          shrinkWrap: true,
          physics: const NeverScrollableScrollPhysics(),
          gridDelegate: const SliverGridDelegateWithFixedCrossAxisCount(
            crossAxisCount: 2,
            crossAxisSpacing: 10,
            mainAxisSpacing: 10,
            childAspectRatio: 0.69,
          ),
          itemBuilder: (context, index) => _BadgeCard(badge: badges[index]),
        ),
      ],
    );
  }
}

class _BadgeCard extends StatelessWidget {
  const _BadgeCard({required this.badge});

  final BadgeProgress badge;

  @override
  Widget build(BuildContext context) {
    final color = badge.earned
        ? const Color(0xFFF8F5F0)
        : const Color(0xFFE8ECEF);
    final progress = badge.target > 0
        ? (badge.progress / badge.target).clamp(0.0, 1.0).toDouble()
        : 0.0;
    final status = badge.earned ? 'Earned' : 'In progress';

    return Container(
      padding: const EdgeInsets.all(13),
      decoration: BoxDecoration(
        color: color,
        borderRadius: BorderRadius.circular(14),
        border: Border.all(color: const Color(0xFFE0DDD7)),
      ),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Icon(
            badge.earned ? Icons.star_rounded : Icons.diamond_outlined,
            color: badge.earned ? const Color(0xFFC0883D) : const Color(0xFF738394),
            size: 25,
          ),
          const SizedBox(height: 8),
          Text(
            badge.name,
            maxLines: 2,
            overflow: TextOverflow.ellipsis,
            style: const TextStyle(
              color: _ink,
              fontSize: 14,
              fontWeight: FontWeight.w800,
            ),
          ),
          const SizedBox(height: 6),
          Expanded(
            child: Text(
              badge.description,
              maxLines: 4,
              overflow: TextOverflow.ellipsis,
              style: const TextStyle(
                color: Color(0xFF66635E),
                fontSize: 11,
                height: 1.3,
              ),
            ),
          ),
          ClipRRect(
            borderRadius: BorderRadius.circular(8),
            child: LinearProgressIndicator(
              value: progress,
              minHeight: 5,
              backgroundColor: const Color(0xFFD8D8D4),
              color: badge.earned ? const Color(0xFFC0883D) : _ink,
            ),
          ),
          const SizedBox(height: 7),
          Text(
            '${badge.progress} / ${badge.target} · $status',
            maxLines: 1,
            overflow: TextOverflow.ellipsis,
            style: const TextStyle(
              color: Color(0xFF66635E),
              fontSize: 10,
              fontWeight: FontWeight.w600,
            ),
          ),
        ],
      ),
    );
  }
}

class _NominationCard extends StatelessWidget {
  const _NominationCard();

  @override
  Widget build(BuildContext context) {
    return Container(
      padding: const EdgeInsets.all(16),
      decoration: BoxDecoration(
        color: const Color(0xFFF8F5F0),
        borderRadius: BorderRadius.circular(14),
        border: Border.all(color: const Color(0xFFE0DDD7)),
      ),
      child: const Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Text(
            'Notice someone making a difference?',
            style: TextStyle(
              color: _ink,
              fontWeight: FontWeight.w800,
              fontSize: 15,
            ),
          ),
          SizedBox(height: 6),
          Text(
            'Badge nominations are coming soon.',
            style: TextStyle(color: Color(0xFF66635E)),
          ),
        ],
      ),
    );
  }
}
