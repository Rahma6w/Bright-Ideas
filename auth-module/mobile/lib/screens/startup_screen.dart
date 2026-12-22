import 'package:flutter/material.dart';
import 'package:provider/provider.dart';

import '../core/routes.dart';
import '../data/api_client.dart';
import '../state/auth_controller.dart';
import '../widgets/app_buttons.dart';
import '../widgets/auth_scaffold.dart';
import '../widgets/message_banner.dart';

/// Premier écran : vérifie si une session est déjà ouverte (cookie enregistré) puis redirige.
class StartupScreen extends StatefulWidget {
  const StartupScreen({super.key});

  @override
  State<StartupScreen> createState() => _StartupScreenState();
}

class _StartupScreenState extends State<StartupScreen> {
  String? _error;

  @override
  void initState() {
    super.initState();
    _restoreSession();
  }

  Future<void> _restoreSession() async {
    setState(() => _error = null);
    final auth = context.read<AuthController>();
    try {
      final user = await auth.restoreSession();
      if (!mounted) return;
      Navigator.of(context).pushReplacementNamed(user == null ? AppRoutes.login : AppRoutes.home);
    } on ApiException catch (error) {
      if (!mounted) return;
      setState(() => _error = error.message);
    }
  }

  @override
  Widget build(BuildContext context) {
    final error = _error;
    return AuthScaffold(
      child: Padding(
        padding: const EdgeInsets.only(top: 80),
        child: error == null
            ? const Center(child: CircularProgressIndicator())
            : Column(
                crossAxisAlignment: CrossAxisAlignment.stretch,
                children: [
                  MessageBanner.error(error),
                  const SizedBox(height: 16),
                  PrimaryButton(label: 'Try again', onPressed: _restoreSession),
                ],
              ),
      ),
    );
  }
}
