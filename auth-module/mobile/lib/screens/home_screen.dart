import 'package:flutter/material.dart';
import 'package:provider/provider.dart';

import '../core/routes.dart';
import '../data/api_client.dart';
import '../data/auth_repository.dart';
import '../state/auth_controller.dart';
import '../widgets/app_buttons.dart';
import '../widgets/auth_card.dart';
import '../widgets/auth_scaffold.dart';
import '../widgets/message_banner.dart';

/// Page d'arrivée provisoire, à remplacer par l'écran d'accueil de l'application.
/// "Open member area" appelle une route réservée aux membres : un invité reçoit un refus.
class HomeScreen extends StatefulWidget {
  const HomeScreen({super.key});

  @override
  State<HomeScreen> createState() => _HomeScreenState();
}

class _HomeScreenState extends State<HomeScreen> {
  bool _busy = false;
  String? _error;
  String? _info;

  Future<void> _openMemberArea() async {
    final repository = context.read<AuthRepository>();
    setState(() {
      _busy = true;
      _error = null;
      _info = null;
    });
    try {
      final since = await repository.memberSince();
      if (!mounted) return;
      final date = since.toLocal().toString().substring(0, 10);
      setState(() {
        _info = 'Member since $date.';
        _busy = false;
      });
    } on ApiException catch (error) {
      if (!mounted) return;
      setState(() {
        _error = error.message;
        _busy = false;
      });
    }
  }

  Future<void> _leave(String nextRoute) async {
    final auth = context.read<AuthController>();
    final navigator = Navigator.of(context);
    setState(() {
      _busy = true;
      _error = null;
      _info = null;
    });
    try {
      await auth.signOut();
      navigator.pushNamedAndRemoveUntil(nextRoute, (route) => false);
    } on ApiException catch (error) {
      if (!mounted) return;
      setState(() {
        _error = error.message;
        _busy = false;
      });
    }
  }

  @override
  Widget build(BuildContext context) {
    final user = context.read<AuthController>().user;
    final isGuest = user?.isGuest ?? true;

    return AuthScaffold(
      child: AuthCard(
        showTabs: false,
        showTerms: false,
        title: isGuest ? 'You’re exploring as a guest' : 'Welcome, ${user?.fullName}',
        description: isGuest
            ? 'Create an account to access member features.'
            : '${user?.email}',
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.stretch,
          children: [
            if (_error != null) ...[
              MessageBanner.error(_error!),
              const SizedBox(height: 16),
            ],
            if (_info != null) ...[
              MessageBanner.success(_info!),
              const SizedBox(height: 16),
            ],
            PrimaryButton(label: 'Open member area', onPressed: _busy ? null : _openMemberArea),
            if (user?.role == 'MEMBER') ...[
              const SizedBox(height: 12),
              SecondaryButton(
                label: 'Delete my account',
                onPressed: _busy ? null : () => Navigator.of(context).pushNamed(AppRoutes.deleteAccount),
              ),
            ],
            if (isGuest) ...[
              const SizedBox(height: 12),
              SecondaryButton(
                label: 'Create account',
                onPressed: _busy ? null : () => _leave(AppRoutes.register),
              ),
            ],
            const SizedBox(height: 12),
            SecondaryButton(
              label: isGuest ? 'Leave guest mode' : 'Sign out',
              onPressed: _busy ? null : () => _leave(AppRoutes.login),
            ),
          ],
        ),
      ),
    );
  }
}
