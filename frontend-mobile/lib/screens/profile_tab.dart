import 'package:flutter/material.dart';
import 'package:provider/provider.dart';

import '../config/app_theme.dart';
import '../state/session_controller.dart';
import '../widgets/avatar.dart';
import 'login_screen.dart';
import 'register_screen.dart';

/// The "You" tab. For now it shows the session (who is signed in) and lets the person sign in or out.
class ProfileTab extends StatelessWidget {
  const ProfileTab({super.key});

  @override
  Widget build(BuildContext context) {
    final session = context.watch<SessionController>();
    final user = session.user;
    return SafeArea(
      child: ListView(
        padding: const EdgeInsets.all(24),
        children: [
          const SizedBox(height: 16),
          if (user == null) ...[
            const Text('You are browsing as a guest',
                style: TextStyle(color: AppColors.heading, fontWeight: FontWeight.w700, fontSize: 24)),
            const SizedBox(height: 8),
            const Text('Sign in to react to ideas, reply and save them.', style: TextStyle(color: AppColors.muted, fontSize: 15)),
            if (session.autoSignInProblem != null) ...[
              const SizedBox(height: 12),
              Text(session.autoSignInProblem!, style: const TextStyle(color: AppColors.danger, fontSize: 13)),
            ],
            const SizedBox(height: 24),
            FilledButton(
              onPressed: () => Navigator.of(context).push(MaterialPageRoute<void>(builder: (_) => const LoginScreen())),
              child: const Text('Sign in'),
            ),
            const SizedBox(height: 12),
            OutlinedButton(
              onPressed: () => Navigator.of(context).push(MaterialPageRoute<void>(builder: (_) => const RegisterScreen())),
              child: const Text('Create an account'),
            ),
          ] else ...[
            Center(child: Avatar(name: user.name, url: user.avatarUrl, size: 84)),
            const SizedBox(height: 16),
            Center(
              child: Text(user.name, style: const TextStyle(color: AppColors.heading, fontWeight: FontWeight.w700, fontSize: 24)),
            ),
            Center(child: Text('@${user.username}', style: const TextStyle(color: AppColors.muted))),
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
                    const Text('Administrator', style: TextStyle(color: AppColors.primary, fontWeight: FontWeight.w700)),
                  ],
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
            OutlinedButton(onPressed: session.signOut, child: const Text('Sign out')),
          ],
        ],
      ),
    );
  }
}
