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

class _SettingsScreenState extends State<SettingsScreen> {
  final _password = TextEditingController();
  final _confirmation = TextEditingController();
  String? _error;
  bool _busy = false;

  @override
  void dispose() {
    _password.dispose();
    _confirmation.dispose();
    super.dispose();
  }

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
