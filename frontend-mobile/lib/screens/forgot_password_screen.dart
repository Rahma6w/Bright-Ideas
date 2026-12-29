// Bright Ideas — Écran Flutter (forgot_password_screen) de l'application mobile Android.
import 'package:flutter/material.dart';
import 'package:provider/provider.dart';

import '../config/app_theme.dart';
import '../config/strings.dart';
import '../services/api_client.dart';
import '../services/bright_ideas_api.dart';
import '../widgets/auth_form_bits.dart';

/// Step 1: ask for a reset link by e-mail. Step 2: paste the code from that e-mail and choose a new password.
class ForgotPasswordScreen extends StatefulWidget {
  const ForgotPasswordScreen({super.key});

  @override
  State<ForgotPasswordScreen> createState() => _ForgotPasswordScreenState();
}

// Classe _ForgotPasswordScreenState : gère l'affichage ou la logique associée.
class _ForgotPasswordScreenState extends State<ForgotPasswordScreen> {
  final _email = TextEditingController();
  final _token = TextEditingController();
  final _password = TextEditingController();
  bool _sent = false;
  bool _busy = false;
  String? _error;
  String? _notice;
  Map<String, String> _fieldErrors = const {};

  @override
  // Méthode dispose : traite cette action ou construit l'interface.
  void dispose() {
    _email.dispose();
    _token.dispose();
    _password.dispose();
    super.dispose();
  }

  // Méthode _request : traite cette action ou construit l'interface.
  Future<void> _request() async {
    final api = context.read<BrightIdeasApi>();
    setState(() {
      _busy = true;
      _error = null;
      _fieldErrors = const {};
    });
    try {
      await api.forgotPassword(_email.text.trim());
      setState(() {
        _sent = true;
        _notice = tr('If this e-mail has an account, a reset link was sent. Paste its code below.');
      });
    } on ApiException catch (problem) {
      setState(() {
        _error = problem.errors.isEmpty ? problem.message : null;
        _fieldErrors = problem.errors;
      });
    } finally {
      if (mounted) setState(() => _busy = false);
    }
  }

  // Méthode _reset : traite cette action ou construit l'interface.
  Future<void> _reset() async {
    final api = context.read<BrightIdeasApi>();
    final navigator = Navigator.of(context);
    final messenger = ScaffoldMessenger.of(context);
    setState(() {
      _busy = true;
      _error = null;
      _fieldErrors = const {};
    });
    try {
      await api.resetPassword(_token.text.trim(), _password.text);
      messenger.showSnackBar(SnackBar(content: Text(tr('Your password was updated. Sign in with it.'))));
      navigator.pop();
    } on ApiException catch (problem) {
      setState(() {
        _error = problem.errors.isEmpty ? problem.message : null;
        _fieldErrors = problem.errors;
        _busy = false;
      });
    }
  }

  @override
  // Méthode build : traite cette action ou construit l'interface.
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppTheme.appBar(title: tr('Forgot password?')),
      body: SafeArea(
        child: ListView(
          padding: const EdgeInsets.all(24),
          children: [
            if (_error != null) FormAlert(_error!),
            if (_notice != null) Padding(padding: const EdgeInsets.only(bottom: 16), child: Text(_notice!, style: const TextStyle(color: AppColors.text))),
            LabeledField(label: tr('Email'), controller: _email, error: _fieldErrors['email'], keyboardType: TextInputType.emailAddress),
            if (!_sent) FilledButton(onPressed: _busy ? null : _request, child: Text(tr('Send reset link'))),
            if (_sent) ...[
              LabeledField(label: tr('Reset code'), controller: _token, error: _fieldErrors['token']),
              LabeledField(label: tr('New password'), controller: _password, obscure: true, error: _fieldErrors['password']),
              FilledButton(onPressed: _busy ? null : _reset, child: Text(tr('Update password'))),
            ],
          ],
        ),
      ),
    );
  }
}
