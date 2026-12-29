// Bright Ideas — Écran Flutter (reputation_screen) de l'application mobile Android.
import 'package:flutter/material.dart';
import 'package:provider/provider.dart';

import '../config/app_theme.dart';
import '../config/strings.dart';
import '../services/api_client.dart';
import '../services/bright_ideas_api.dart';
import '../state/session_controller.dart';
import '../widgets/state_messages.dart';

/// Your badges: what you earned, what is in progress, and which (up to 3) are shown on your profile.
class ReputationScreen extends StatefulWidget {
  const ReputationScreen({super.key});

  @override
  State<ReputationScreen> createState() => _ReputationScreenState();
}

// Classe _ReputationScreenState : gère l'affichage ou la logique associée.
class _ReputationScreenState extends State<ReputationScreen> {
  static const int _maxShown = 3;
  List<Map<String, dynamic>>? _badges;
  String? _error;

  @override
  // Méthode initState : traite cette action ou construit l'interface.
  void initState() {
    super.initState();
    _load();
  }

  // Méthode _load : traite cette action ou construit l'interface.
  Future<void> _load() async {
    try {
      final list = await context.read<BrightIdeasApi>().myBadges();
      if (mounted) setState(() => _badges = list);
      // Looking at the badges clears the new-badge counter in the menu.
      context.read<BrightIdeasApi>().markBadgeNotificationsRead().catchError((_) {});
    } on ApiException catch (problem) {
      if (mounted) setState(() => _error = problem.message);
    }
  }

  // Méthode _toggle : traite cette action ou construit l'interface.
  Future<void> _toggle(Map<String, dynamic> badge) async {
    final badges = _badges!;
    final shown = [for (final b in badges) if (b['displayed'] == true) '${b['name']}'];
    final name = '${badge['name']}';
    if (shown.contains(name)) {
      shown.remove(name);
    } else {
      if (shown.length >= _maxShown) {
        ScaffoldMessenger.of(context).showSnackBar(SnackBar(content: Text(tr('You can show up to 3 badges on your profile.'))));
        return;
      }
      shown.add(name);
    }
    try {
      final api = context.read<BrightIdeasApi>();
      final session = context.read<SessionController>();
      final list = await api.setDisplayedBadges(shown);
      if (mounted) setState(() => _badges = list);
      session.reload();
    } on ApiException catch (problem) {
      if (mounted) ScaffoldMessenger.of(context).showSnackBar(SnackBar(content: Text(problem.message)));
    }
  }

  @override
  // Méthode build : traite cette action ou construit l'interface.
  Widget build(BuildContext context) {
    final badges = _badges;
    return Scaffold(
      appBar: AppTheme.appBar(title: tr('Reputation and badges')),
      body: SafeArea(
        child: badges == null
            ? (_error != null ? Padding(padding: const EdgeInsets.all(16), child: ErrorMessage(message: _error!, onRetry: _load)) : const Loading())
            : ListView(
                padding: const EdgeInsets.all(16),
                children: [for (final badge in badges) _card(badge)],
              ),
      ),
    );
  }

  // Méthode _card : traite cette action ou construit l'interface.
  Widget _card(Map<String, dynamic> badge) {
    final earned = badge['earned'] == true;
    final progress = (badge['progress'] as num?)?.toInt() ?? 0;
    final target = (badge['target'] as num?)?.toInt() ?? 1;
    return Container(
      margin: const EdgeInsets.only(bottom: 12),
      padding: const EdgeInsets.all(14),
      decoration: BoxDecoration(
        color: earned ? AppColors.warmSoft : AppColors.surface,
        borderRadius: BorderRadius.circular(14),
        border: Border.all(color: AppColors.border),
      ),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Text('✦ ${badge['name']}', style: const TextStyle(color: AppColors.heading, fontWeight: FontWeight.w700, fontSize: 16)),
          const SizedBox(height: 4),
          Text('${badge['description']}', style: const TextStyle(color: AppColors.muted)),
          const SizedBox(height: 8),
          LinearProgressIndicator(value: (progress / (target == 0 ? 1 : target)).clamp(0.0, 1.0), minHeight: 6, borderRadius: BorderRadius.circular(3)),
          const SizedBox(height: 6),
          Text('$progress / $target · ${earned ? tr('Earned') : tr('In progress')}', style: const TextStyle(color: AppColors.text, fontSize: 13)),
          if (earned)
            Align(
              alignment: Alignment.centerRight,
              child: TextButton.icon(
                onPressed: () => _toggle(badge),
                icon: Icon(badge['displayed'] == true ? Icons.push_pin : Icons.push_pin_outlined, size: 18),
                label: Text(badge['displayed'] == true ? tr('Shown on profile') : tr('Show on profile')),
              ),
            ),
        ],
      ),
    );
  }
}
