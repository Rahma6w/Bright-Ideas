import 'package:flutter/material.dart';
import 'package:provider/provider.dart';

import '../core/account_rules.dart';
import '../core/routes.dart';
import '../core/theme.dart';
import '../data/account_repository.dart';
import '../data/api_client.dart';
import '../state/auth_controller.dart';
import '../widgets/app_buttons.dart';
import '../widgets/app_text_field.dart';
import '../widgets/auth_card.dart';
import '../widgets/auth_scaffold.dart';
import '../widgets/danger_button.dart';
import '../widgets/message_banner.dart';
import '../widgets/password_field.dart';
import 'login_screen.dart';

/// Suppression de son propre compte, avec trois garde-fous :
/// 1. le mot de passe, 2. le mot DELETE à saisir, 3. une boîte de confirmation finale.
class DeleteAccountScreen extends StatefulWidget {
  const DeleteAccountScreen({super.key});

  @override
  State<DeleteAccountScreen> createState() => _DeleteAccountScreenState();
}

class _DeleteAccountScreenState extends State<DeleteAccountScreen> {
  final _formKey = GlobalKey<FormState>();
  final _password = TextEditingController();
  final _confirmation = TextEditingController();

  AutovalidateMode _autovalidate = AutovalidateMode.disabled;
  bool _loading = false;
  String? _error;
  // Erreurs renvoyées par le serveur, affichées sous le champ concerné.
  String? _passwordError;
  String? _confirmationError;

  @override
  void dispose() {
    _password.dispose();
    _confirmation.dispose();
    super.dispose();
  }

  Future<void> _submit() async {
    setState(() {
      _autovalidate = AutovalidateMode.onUserInteraction;
      _error = null;
    });
    if (!_formKey.currentState!.validate()) return;

    final confirmed = await showDialog<bool>(
      context: context,
      builder: (dialogContext) => AlertDialog(
        title: const Text('Delete your account for good?'),
        content: const Text(
          'This is your last chance to change your mind. Your account will be deleted right away.',
        ),
        actions: [
          // Le focus démarre sur Cancel : Entrée ne supprime jamais le compte par erreur.
          TextButton(
            autofocus: true,
            onPressed: () => Navigator.of(dialogContext).pop(false),
            child: const Text('Cancel'),
          ),
          TextButton(
            style: TextButton.styleFrom(foregroundColor: AppColors.error),
            onPressed: () => Navigator.of(dialogContext).pop(true),
            child: const Text('Delete account'),
          ),
        ],
      ),
    );
    if (confirmed == true && mounted) await _delete();
  }

  Future<void> _delete() async {
    final account = context.read<AccountRepository>();
    final auth = context.read<AuthController>();
    final navigator = Navigator.of(context);
    setState(() {
      _loading = true;
      _error = null;
      _passwordError = null;
      _confirmationError = null;
    });
    try {
      await account.deleteAccount(password: _password.text, confirmation: _confirmation.text);
      try {
        // Le compte n'existe plus : cette demande échoue avec 401 et l'utilisateur courant est effacé.
        await auth.restoreSession();
      } on ApiException {
        // Le compte est supprimé même si cette vérification échoue (réseau coupé par exemple).
      }
      navigator.pushNamedAndRemoveUntil(
        AppRoutes.login,
        (route) => false,
        arguments: const LoginArguments(notice: 'Your account has been deleted.'),
      );
    } on ApiException catch (error) {
      if (!mounted) return;
      setState(() {
        _loading = false;
        _passwordError = error.fieldErrors['password'];
        _confirmationError = error.fieldErrors['confirmation'];
        // Une erreur de champ s'affiche sous le champ, les autres en haut du formulaire.
        _error = error.fieldErrors.isEmpty ? error.message : null;
      });
    }
  }

  @override
  Widget build(BuildContext context) {
    return AuthScaffold(
      child: AuthCard(
        showTabs: false,
        showTerms: false,
        title: 'Delete your account',
        description: 'Deleting your account is permanent. Please read what happens first.',
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.stretch,
          children: [
            Container(
              padding: const EdgeInsets.all(14),
              decoration: BoxDecoration(
                color: AppColors.errorBackground,
                borderRadius: BorderRadius.circular(8),
              ),
              child: const Text(
                '• You won’t be able to sign in with this account again.\n'
                '• You’ll be signed out on all your devices.\n'
                '• This can’t be undone.',
                style: TextStyle(fontSize: 13, height: 1.5, color: AppColors.error),
              ),
            ),
            const SizedBox(height: 16),
            Form(
              key: _formKey,
              autovalidateMode: _autovalidate,
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.stretch,
                children: [
                  if (_error != null) ...[
                    MessageBanner.error(_error!),
                    const SizedBox(height: 16),
                  ],
                  PasswordField(
                    label: 'Your password',
                    controller: _password,
                    hint: 'Enter your password',
                    textInputAction: TextInputAction.next,
                    validator: AccountRules.deletePassword,
                    errorText: _passwordError,
                    onChanged: (_) {
                      if (_passwordError != null) setState(() => _passwordError = null);
                    },
                    enabled: !_loading,
                  ),
                  const SizedBox(height: 16),
                  AppTextField(
                    label: 'Type ${AccountRules.deleteWord} to confirm',
                    controller: _confirmation,
                    hint: AccountRules.deleteWord,
                    textInputAction: TextInputAction.done,
                    validator: AccountRules.deleteConfirmation,
                    errorText: _confirmationError,
                    onChanged: (_) {
                      if (_confirmationError != null) setState(() => _confirmationError = null);
                    },
                    onSubmitted: (_) => _submit(),
                    enabled: !_loading,
                  ),
                  const SizedBox(height: 20),
                  DangerButton(label: 'Delete my account', loading: _loading, onPressed: _submit),
                  const SizedBox(height: 12),
                  SecondaryButton(
                    label: 'Keep my account',
                    onPressed: _loading ? null : () => Navigator.of(context).pop(),
                  ),
                ],
              ),
            ),
          ],
        ),
      ),
    );
  }
}
