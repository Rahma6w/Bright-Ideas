// Bright Ideas — Écran Flutter (profile_tab) de l'application mobile Android.
import 'package:flutter/material.dart';
import 'package:provider/provider.dart';

import '../config/app_theme.dart';
import '../config/strings.dart';
import '../state/session_controller.dart';
import '../widgets/avatar.dart';
import '../widgets/mural_art.dart';
import '../widgets/edit_profile_sheet.dart';
import '../widgets/my_ideas_section.dart';
import '../widgets/profile_stats.dart';
import '../widgets/workbench_section.dart';
import 'credits_screen.dart';
import 'gift_shop_screen.dart';
import 'login_screen.dart';
import 'register_screen.dart';
import 'reputation_screen.dart';
import 'settings_screen.dart';

/// The "You" tab. For now it shows the session (who is signed in) and lets the person sign in or out.
class ProfileTab extends StatelessWidget {
  const ProfileTab({super.key});

  @override
  // Méthode build : traite cette action ou construit l'interface.
  Widget build(BuildContext context) {
    final session = context.watch<SessionController>();
    final user = session.user;
    return SafeArea(
      child: ListView(
        padding: const EdgeInsets.all(24),
        children: [
          const SizedBox(height: 16),
          if (user == null) ...[
            Text(tr('You are browsing as a guest'),
                style: TextStyle(color: AppColors.heading, fontWeight: FontWeight.w700, fontSize: 24)),
            const SizedBox(height: 8),
            Text(tr('Sign in to react to ideas, reply and save them.'), style: TextStyle(color: AppColors.muted, fontSize: 15)),
            if (session.autoSignInProblem != null) ...[
              const SizedBox(height: 12),
              Text(session.autoSignInProblem!, style: const TextStyle(color: AppColors.danger, fontSize: 13)),
            ],
            const SizedBox(height: 24),
            FilledButton(
              onPressed: () => Navigator.of(context).push(MaterialPageRoute<void>(builder: (_) => const LoginScreen())),
              child: Text(tr('Sign in')),
            ),
            const SizedBox(height: 12),
            OutlinedButton(
              onPressed: () => Navigator.of(context).push(MaterialPageRoute<void>(builder: (_) => const RegisterScreen())),
              child: Text(tr('Create an account')),
            ),
          ] else ...[
            MuralHeader(
              child: Column(
                children: [
                  Avatar(name: user.name, url: user.avatarUrl, size: 84),
                  const SizedBox(height: 12),
                  Text(user.name, style: const TextStyle(color: AppColors.heading, fontWeight: FontWeight.w800, fontSize: 24)),
                  Text('@${user.username}', style: const TextStyle(color: AppColors.muted)),
                  if (user.location.isNotEmpty) Text(user.location, style: const TextStyle(color: AppColors.muted)),
                  if (user.bio.isNotEmpty) ...[
                    const SizedBox(height: 8),
                    Text(user.bio, textAlign: TextAlign.center, style: const TextStyle(color: AppColors.text)),
                  ],
                ],
              ),
            ),
            const SizedBox(height: 20),
            Container(
              padding: const EdgeInsets.all(16),
              decoration: BoxDecoration(
                color: AppColors.surface,
                borderRadius: BorderRadius.circular(14),
                border: Border.all(color: AppColors.border),
              ),
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  Text(user.email, style: const TextStyle(color: AppColors.text)),
                  const SizedBox(height: 6),
                  Text('Reputation: ${user.reputation}', style: const TextStyle(color: AppColors.text)),
                  if (user.role == 'ADMIN') ...[
                    const SizedBox(height: 6),
                    Text(tr('Administrator'), style: TextStyle(color: AppColors.primary, fontWeight: FontWeight.w700)),
                  ],
                ],
              ),
            ),
            const SizedBox(height: 12),
            OutlinedButton(onPressed: () => showEditProfileSheet(context, user), child: Text(tr('Edit profile'))),
            if (user.badges.isNotEmpty) ...[
              const SizedBox(height: 12),
              Wrap(spacing: 8, runSpacing: 8, children: [for (final badge in user.badges) Chip(label: Text('✦ $badge'))]),
            ],
            const SizedBox(height: 12),
            OutlinedButton(
              onPressed: () => Navigator.of(context).push(MaterialPageRoute<void>(builder: (_) => const ReputationScreen())),
              child: Text(tr('Reputation and badges')),
            ),
            const SizedBox(height: 20),
            ProfileStatsLoader(userId: user.userId),
            const SizedBox(height: 12),
            const MyIdeasSection(),
            const SizedBox(height: 20),
            WorkbenchSection(userId: user.userId, editable: true),
            const SizedBox(height: 12),
            Container(
              padding: const EdgeInsets.all(16),
              decoration: BoxDecoration(
                color: AppColors.warmSoft,
                borderRadius: BorderRadius.circular(14),
                border: Border.all(color: AppColors.border),
              ),
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  Text('${user.credits} Sparks',
                      style: const TextStyle(color: AppColors.heading, fontWeight: FontWeight.w700, fontSize: 22)),
                  const SizedBox(height: 10),
                  Wrap(
                    spacing: 8,
                    children: [
                      OutlinedButton(
                        onPressed: () => Navigator.of(context).push(MaterialPageRoute<void>(builder: (_) => const CreditsScreen())),
                        child: Text(tr('Sparks')),
                      ),
                      OutlinedButton(
                        onPressed: () => Navigator.of(context).push(MaterialPageRoute<void>(builder: (_) => const GiftShopScreen())),
                        child: Text(tr('Gift shop')),
                      ),
                    ],
                  ),
                ],
              ),
            ),
            if (session.isTestAccount) ...[
              const SizedBox(height: 12),
              const Text(
                'Test account: the app signed in by itself (development mode).',
                style: TextStyle(color: AppColors.muted, fontSize: 13),
              ),
            ],
            const SizedBox(height: 24),
            OutlinedButton(
              onPressed: () => Navigator.of(context).push(MaterialPageRoute<void>(builder: (_) => const SettingsScreen())),
              child: Text(tr('Settings')),
            ),
            const SizedBox(height: 12),
            OutlinedButton(onPressed: session.signOut, child: Text(tr('Sign out'))),
          ],
        ],
      ),
    );
  }
}
