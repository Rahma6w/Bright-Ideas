// Bright Ideas — Écran Flutter (saved_screen) de l'application mobile Android.
import 'package:flutter/material.dart';
import '../config/strings.dart';
import 'package:provider/provider.dart';

import '../config/app_theme.dart';
import '../state/saved_controller.dart';
import '../state/session_controller.dart';
import '../widgets/post_card.dart';
import '../widgets/state_messages.dart';
import 'login_screen.dart';
import 'post_detail_screen.dart';

/// The "Saved" tab: the ideas this member saved. Saving or unsaving anywhere updates this list at once.
class SavedScreen extends StatelessWidget {
  const SavedScreen({super.key});

  @override
  // Méthode build : traite cette action ou construit l'interface.
  Widget build(BuildContext context) {
    final saved = context.watch<SavedController>();
    final session = context.watch<SessionController>();
    return SafeArea(
      bottom: false,
      child: RefreshIndicator(
        onRefresh: () async {
          if (session.isSignedIn) await saved.load();
        },
        child: ListView(
          physics: const AlwaysScrollableScrollPhysics(),
          padding: const EdgeInsets.fromLTRB(16, 16, 16, 24),
          children: [
            Text(tr('Saved ideas'), style: TextStyle(color: AppColors.heading, fontWeight: FontWeight.w700, fontSize: 28)),
            const SizedBox(height: 4),
            Text(tr('Ideas you want to come back to.'), style: TextStyle(color: AppColors.muted)),
            const SizedBox(height: 16),
            if (!session.isSignedIn) ...[
              const EmptyMessage(title: 'Sign in to see your saved ideas', text: 'Saved ideas belong to your account.'),
              FilledButton(
                onPressed: () => Navigator.of(context).push(MaterialPageRoute<void>(builder: (_) => const LoginScreen())),
                child: Text(tr('Sign in')),
              ),
            ] else if (saved.isLoading && saved.items.isEmpty)
              const Loading()
            else if (saved.error != null)
              ErrorMessage(message: saved.error!, onRetry: saved.load)
            else if (saved.items.isEmpty)
              const EmptyMessage(title: 'Nothing saved yet', text: 'Tap Save on an idea and it will appear here.')
            else
              for (final post in saved.items)
                Padding(
                  padding: const EdgeInsets.only(bottom: 16),
                  child: PostCard(
                    post: post,
                    onTap: () => Navigator.of(context).push(
                      MaterialPageRoute<void>(builder: (_) => PostDetailScreen(post: post)),
                    ),
                  ),
                ),
          ],
        ),
      ),
    );
  }
}
