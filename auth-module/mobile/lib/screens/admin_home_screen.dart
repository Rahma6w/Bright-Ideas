import 'package:flutter/material.dart';
import 'package:provider/provider.dart';

import '../core/routes.dart';
import '../core/theme.dart';
import '../state/auth_controller.dart';
import '../widgets/message_banner.dart';

/// Accueil de l'administration : un accès vers les comptes, un autre vers les publications.
/// Les statistiques et le tableau de bord appartiennent à un autre module et se brancheront ici.
class AdminHomeScreen extends StatelessWidget {
  const AdminHomeScreen({super.key});

  @override
  Widget build(BuildContext context) {
    final isAdmin = context.read<AuthController>().user?.role == 'ADMIN';
    return Scaffold(
      appBar: AppBar(
        title: const Text('Administration', style: TextStyle(fontWeight: FontWeight.w700)),
        backgroundColor: AppColors.page,
        foregroundColor: AppColors.navy,
        elevation: 0,
        scrolledUnderElevation: 0,
      ),
      body: SafeArea(
        child: Padding(
          padding: const EdgeInsets.all(16),
          child: isAdmin
              ? Column(
                  crossAxisAlignment: CrossAxisAlignment.stretch,
                  children: [
                    _SectionTile(
                      title: 'Users',
                      description: 'Search accounts, see their details, suspend or reactivate them.',
                      onTap: () => Navigator.of(context).pushNamed(AppRoutes.adminUsers),
                    ),
                    const SizedBox(height: 12),
                    _SectionTile(
                      title: 'Publications',
                      description: 'Review ideas, hide the ones that break the rules, restore them later.',
                      onTap: () => Navigator.of(context).pushNamed(AppRoutes.adminPublications),
                    ),
                  ],
                )
              : const MessageBanner.error('This area is for administrators.'),
        ),
      ),
    );
  }
}

class _SectionTile extends StatelessWidget {
  const _SectionTile({required this.title, required this.description, required this.onTap});

  final String title;
  final String description;
  final VoidCallback onTap;

  @override
  Widget build(BuildContext context) {
    return Material(
      color: AppColors.surface,
      shape: RoundedRectangleBorder(
        borderRadius: BorderRadius.circular(16),
        side: const BorderSide(color: AppColors.border),
      ),
      child: InkWell(
        borderRadius: BorderRadius.circular(16),
        onTap: onTap,
        child: Padding(
          padding: const EdgeInsets.all(20),
          child: Row(
            children: [
              Expanded(
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    Text(title, style: const TextStyle(fontSize: 18, fontWeight: FontWeight.w700)),
                    const SizedBox(height: 6),
                    Text(description, style: const TextStyle(color: AppColors.muted, fontSize: 14, height: 1.4)),
                  ],
                ),
              ),
              const Icon(Icons.chevron_right, color: AppColors.muted),
            ],
          ),
        ),
      ),
    );
  }
}
