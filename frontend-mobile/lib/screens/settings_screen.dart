// Bright Ideas — Écran Flutter (settings_screen) de l'application mobile Android.
import 'package:flutter/material.dart';
import 'package:provider/provider.dart';

import '../config/app_theme.dart';
import '../config/strings.dart';
import '../services/api_client.dart';
import '../services/bright_ideas_api.dart';
import '../state/session_controller.dart';
import '../state/settings_controller.dart';
import '../widgets/auth_form_bits.dart';

/// Language (English / Français), dark mode, and "Delete my account".
class SettingsScreen extends StatefulWidget {
  const SettingsScreen({super.key});

  @override
  State<SettingsScreen> createState() => _SettingsScreenState();
}

// Classe _SettingsScreenState : gère l'affichage ou la logique associée.
class _SettingsScreenState extends State<SettingsScreen> {
  final _password = TextEditingController();
  final _confirmation = TextEditingController();
  final _currentPassword = TextEditingController();
  final _newPassword = TextEditingController();
  final _newPasswordAgain = TextEditingController();
  String? _passwordError;
  bool _changingPassword = false;
  String? _error;
  bool _busy = false;

  @override
  // Méthode dispose : traite cette action ou construit l'interface.
  void dispose() {
    _password.dispose();
    _confirmation.dispose();
    _currentPassword.dispose();
    _newPassword.dispose();
    _newPasswordAgain.dispose();
    super.dispose();
  }

  // Méthode _changePassword : traite cette action ou construit l'interface.
  Future<void> _changePassword() async {
    final api = context.read<BrightIdeasApi>();
    final session = context.read<SessionController>();
    final navigator = Navigator.of(context);
    String? problem;
    if (_currentPassword.text.isEmpty) {
      problem = tr('Enter your current password.');
    } else if (_newPassword.text.length < 8) {
      problem = tr('Use at least 8 characters.');
    } else if (_newPassword.text != _newPasswordAgain.text) {
      problem = tr('The two passwords are not the same.');
    }
    if (problem != null) {
      setState(() => _passwordError = problem);
      return;
    }
    setState(() {
      _changingPassword = true;
      _passwordError = null;
    });
    try {
      await api.changePassword(_currentPassword.text, _newPassword.text);
      // The server signs the member out everywhere after a password change.
      await session.signOut();
      navigator.popUntil((route) => route.isFirst);
    } on ApiException catch (failure) {
      setState(() {
        _passwordError = failure.errors['newPassword'] ?? failure.errors['currentPassword'] ?? failure.message;
        _changingPassword = false;
      });
    }
  }

  // Méthode _delete : traite cette action ou construit l'interface.
  Future<void> _delete() async {
    final api = context.read<BrightIdeasApi>();
    final session = context.read<SessionController>();
    final navigator = Navigator.of(context);
    if (_confirmation.text.trim().toUpperCase() != 'DELETE') {
      setState(() => _error = tr('Type DELETE to confirm'));
      return;
    }
    setState(() {
      _busy = true;
      _error = null;
    });
    try {
      await api.deleteAccount(_password.text, _confirmation.text.trim());
      await session.signOut();
      navigator.popUntil((route) => route.isFirst);
    } on ApiException catch (problem) {
      setState(() {
        _error = problem.errors['password'] ?? problem.errors['confirmation'] ?? problem.message;
        _busy = false;
      });
    }
  }

  @override
  // Méthode build : traite cette action ou construit l'interface.
  Widget build(BuildContext context) {
    final settings = context.watch<SettingsController>();
    final user = context.watch<SessionController>().user;
    return Scaffold(
      appBar: AppTheme.appBar(title: tr('Settings')),
      body: SafeArea(
        child: ListView(
          padding: const EdgeInsets.all(20),
          children: [
            Text(tr('Language'), style: const TextStyle(color: AppColors.heading, fontWeight: FontWeight.w700, fontSize: 16)),
            const SizedBox(height: 8),
            SegmentedButton<String>(
              segments: const [
                ButtonSegment<String>(value: 'en', label: Text('English')),
                ButtonSegment<String>(value: 'fr', label: Text('Français')),
              ],
              selected: {settings.language},
              onSelectionChanged: (value) => settings.setLanguage(value.first),
            ),
            const SizedBox(height: 16),
            SwitchListTile(
              contentPadding: EdgeInsets.zero,
              title: Text(tr('Dark mode')),
              value: settings.dark,
              onChanged: settings.setDark,
            ),
            if (user != null) ...[
              const Divider(height: 40),
              Text(tr('Your account'), style: const TextStyle(color: AppColors.heading, fontWeight: FontWeight.w700, fontSize: 16)),
              const SizedBox(height: 8),
              Text(user.name, style: const TextStyle(fontWeight: FontWeight.w600)),
              Text('@${user.username}', style: const TextStyle(color: AppColors.muted)),
              Text(user.email, style: const TextStyle(color: AppColors.muted)),
              const Divider(height: 40),
              Text(tr('Change password'), style: const TextStyle(color: AppColors.heading, fontWeight: FontWeight.w700, fontSize: 16)),
              const SizedBox(height: 12),
              if (_passwordError != null) FormAlert(_passwordError!),
              LabeledField(label: tr('Current password'), controller: _currentPassword, obscure: true),
              LabeledField(label: tr('New password'), controller: _newPassword, obscure: true),
              LabeledField(label: tr('Confirm the new password'), controller: _newPasswordAgain, obscure: true),
              FilledButton(onPressed: _changingPassword ? null : _changePassword, child: Text(tr('Change password'))),
              const Divider(height: 40),
              Text(tr('Delete my account'), style: const TextStyle(color: AppColors.danger, fontWeight: FontWeight.w700, fontSize: 16)),
              const SizedBox(height: 6),
              if (user.role == 'ADMIN')
                Text(tr('Administrator accounts can’t be deleted here.'), style: const TextStyle(color: AppColors.muted))
              else ...[
                Text(tr('This erases your profile and removes your ideas. It cannot be undone.'), style: const TextStyle(color: AppColors.muted)),
                const SizedBox(height: 12),
                if (_error != null) FormAlert(_error!),
                LabeledField(label: tr('Password'), controller: _password, obscure: true),
                LabeledField(label: tr('Type DELETE to confirm'), controller: _confirmation),
                FilledButton(
                  style: FilledButton.styleFrom(backgroundColor: AppColors.danger),
                  onPressed: _busy ? null : _delete,
                  child: Text(tr('Delete my account')),
                ),
              ],
            ],
          ],
        ),
      ),
    );
  }
}
