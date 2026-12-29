// Bright Ideas — Widget Flutter réutilisable (profile_stats) de l'interface mobile.
import 'package:flutter/material.dart';
import 'package:provider/provider.dart';

import '../config/app_theme.dart';
import '../config/strings.dart';
import '../services/bright_ideas_api.dart';

/// The numbers under a profile picture: ideas, likes received, supporting, replies.
class ProfileStats extends StatelessWidget {
  const ProfileStats({super.key, required this.profile});
  final Map<String, dynamic> profile;

  Widget _stat(String value, String label) => Expanded(
        child: Column(
          children: [
            Text(value, style: const TextStyle(color: AppColors.heading, fontWeight: FontWeight.w800, fontSize: 20)),
            Text(label, style: const TextStyle(color: AppColors.muted, fontSize: 12)),
          ],
        ),
      );

  @override
  // Méthode build : traite cette action ou construit l'interface.
  Widget build(BuildContext context) {
    return Row(
      children: [
        _stat('${profile['postCount'] ?? 0}', tr('Ideas')),
        _stat('${profile['likesReceived'] ?? 0}', tr('Likes received')),
        _stat('${profile['supportingCount'] ?? 0}', tr('Supporting')),
        _stat('${profile['commentCount'] ?? 0}', tr('Replies')),
      ],
    );
  }
}

/// Loads the public profile of a member and shows its numbers.
class ProfileStatsLoader extends StatefulWidget {
  const ProfileStatsLoader({super.key, required this.userId});
  final String userId;

  @override
  State<ProfileStatsLoader> createState() => _ProfileStatsLoaderState();
}

// Classe _ProfileStatsLoaderState : gère l'affichage ou la logique associée.
class _ProfileStatsLoaderState extends State<ProfileStatsLoader> {
  Map<String, dynamic>? _profile;

  @override
  // Méthode initState : traite cette action ou construit l'interface.
  void initState() {
    super.initState();
    context.read<BrightIdeasApi>().profile(widget.userId).then((value) {
      if (mounted) setState(() => _profile = value);
    }, onError: (_) {});
  }

  @override
  Widget build(BuildContext context) => _profile == null ? const SizedBox(height: 40) : ProfileStats(profile: _profile!);
}
