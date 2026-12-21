import 'package:flutter/gestures.dart';
import 'package:flutter/material.dart';

import '../core/routes.dart';
import '../core/theme.dart';

enum AuthTab { signIn, register }

/// Carte blanche de la maquette : titre, sous-titre, onglets, contenu, mentions légales.
class AuthCard extends StatefulWidget {
  const AuthCard({
    super.key,
    required this.child,
    this.selectedTab,
    this.title = 'Good ideas start here.',
    this.description = 'Join a workshop full of possibilities.',
    this.showTabs = true,
    this.showTerms = true,
  });

  final Widget child;

  /// Onglet actif ; null sur Forgot password et Reset password (aucun onglet actif).
  final AuthTab? selectedTab;
  final String title;
  final String description;
  final bool showTabs;
  final bool showTerms;

  @override
  State<AuthCard> createState() => _AuthCardState();
}

class _AuthCardState extends State<AuthCard> {
  late final TapGestureRecognizer _termsTap = TapGestureRecognizer()
    ..onTap = () => _showLegal('Terms of Service');
  late final TapGestureRecognizer _guidelinesTap = TapGestureRecognizer()
    ..onTap = () => _showLegal('Community Guidelines');

  @override
  void dispose() {
    _termsTap.dispose();
    _guidelinesTap.dispose();
    super.dispose();
  }

  void _openTab(AuthTab tab) {
    if (tab == widget.selectedTab) return;
    Navigator.of(context).pushReplacementNamed(
      tab == AuthTab.signIn ? AppRoutes.login : AppRoutes.register,
    );
  }

  void _showLegal(String title) {
    showDialog<void>(
      context: context,
      builder: (dialogContext) => AlertDialog(
        title: Text(title),
        content: const Text('This text has not been published yet.'),
        actions: [
          TextButton(
            onPressed: () => Navigator.of(dialogContext).pop(),
            child: const Text('Close'),
          ),
        ],
      ),
    );
  }

  @override
  Widget build(BuildContext context) {
    const mutedStyle = TextStyle(color: AppColors.muted);
    const linkStyle = TextStyle(decoration: TextDecoration.underline);

    return Container(
      padding: const EdgeInsets.all(24).copyWith(left: 22, right: 22),
      decoration: BoxDecoration(
        color: AppColors.surface,
        borderRadius: BorderRadius.circular(18),
        border: Border.all(color: AppColors.cardBorder),
      ),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.stretch,
        children: [
          Semantics(
            header: true,
            child: Text(
              widget.title,
              style: const TextStyle(
                fontSize: 28,
                height: 33 / 28,
                fontWeight: FontWeight.w700,
                letterSpacing: -0.5,
              ),
            ),
          ),
          const SizedBox(height: 14),
          Text(
            widget.description,
            style: mutedStyle.copyWith(fontSize: 14, height: 20 / 14),
          ),
          if (widget.showTabs) ...[
            const SizedBox(height: 18),
            Align(
              alignment: Alignment.centerLeft,
              child: Row(
                mainAxisSize: MainAxisSize.min,
                children: [
                  _TabPill(
                    label: 'Sign in',
                    selected: widget.selectedTab == AuthTab.signIn,
                    onTap: () => _openTab(AuthTab.signIn),
                  ),
                  const SizedBox(width: 8),
                  _TabPill(
                    label: 'Create account',
                    selected: widget.selectedTab == AuthTab.register,
                    onTap: () => _openTab(AuthTab.register),
                  ),
                ],
              ),
            ),
            const SizedBox(height: 16),
          ] else
            const SizedBox(height: 20),
          widget.child,
          if (widget.showTerms) ...[
            const SizedBox(height: 16),
            Text.rich(
              TextSpan(
                style: mutedStyle.copyWith(fontSize: 12, height: 17 / 12),
                children: [
                  const TextSpan(text: 'By continuing, you agree to our '),
                  TextSpan(text: 'Terms of Service', style: linkStyle, recognizer: _termsTap),
                  const TextSpan(text: ' and '),
                  TextSpan(
                    text: 'Community Guidelines',
                    style: linkStyle,
                    recognizer: _guidelinesTap,
                  ),
                  const TextSpan(text: '.'),
                ],
              ),
            ),
          ],
        ],
      ),
    );
  }
}

class _TabPill extends StatelessWidget {
  const _TabPill({required this.label, required this.selected, required this.onTap});

  final String label;
  final bool selected;
  final VoidCallback onTap;

  @override
  Widget build(BuildContext context) {
    final radius = BorderRadius.circular(18);
    return Material(
      color: selected ? AppColors.navy : AppColors.page,
      borderRadius: radius,
      child: InkWell(
        borderRadius: radius,
        onTap: onTap,
        child: ConstrainedBox(
          constraints: const BoxConstraints(minHeight: 36),
          child: Padding(
            padding: const EdgeInsets.symmetric(horizontal: 16, vertical: 9),
            child: Text(
              label,
              style: TextStyle(
                fontSize: 12,
                fontWeight: FontWeight.w700,
                color: selected ? Colors.white : AppColors.navy,
              ),
            ),
          ),
        ),
      ),
    );
  }
}
