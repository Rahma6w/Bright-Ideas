import 'package:flutter/material.dart';
import 'package:provider/provider.dart';

import '../core/routes.dart';
import '../core/validators.dart';
import '../data/api_client.dart';
import '../data/auth_repository.dart';
import '../widgets/app_buttons.dart';
import '../widgets/app_text_field.dart';
import '../widgets/auth_card.dart';
import '../widgets/auth_scaffold.dart';
import '../widgets/message_banner.dart';
import '../widgets/password_field.dart';
import 'login_screen.dart';

class RegisterScreen extends StatefulWidget {
  const RegisterScreen({super.key});

  @override
  State<RegisterScreen> createState() => _RegisterScreenState();
}

class _RegisterScreenState extends State<RegisterScreen> {
  final _formKey = GlobalKey<FormState>();
  final _fullName = TextEditingController();
  final _email = TextEditingController();
  final _password = TextEditingController();
  final _confirmation = TextEditingController();

  AutovalidateMode _autovalidate = AutovalidateMode.disabled;
  bool _loading = false;
  String? _error;

  /// Erreurs renvoyées par le serveur, par champ (par exemple : e-mail déjà utilisé).
  Map<String, String> _serverErrors = {};

  @override
  void dispose() {
    _fullName.dispose();
    _email.dispose();
    _password.dispose();
    _confirmation.dispose();
    super.dispose();
  }

  /// Efface l'erreur du serveur d'un champ dès que l'utilisateur le modifie.
  void _clearServerError(String field) {
    if (_serverErrors.containsKey(field)) {
      setState(() => _serverErrors = {..._serverErrors}..remove(field));
    }
  }

  Future<void> _register() async {
    setState(() => _autovalidate = AutovalidateMode.onUserInteraction);
    if (!_formKey.currentState!.validate()) return;
    final repository = context.read<AuthRepository>();
    final navigator = Navigator.of(context);
    final email = _email.text.trim();

    setState(() {
      _loading = true;
      _error = null;
      _serverErrors = {};
    });
    try {
      final message = await repository.register(
        fullName: _fullName.text.trim(),
        email: email,
        password: _password.text,
      );
      if (!mounted) return;
      navigator.pushReplacementNamed(
        AppRoutes.login,
        arguments: LoginArguments(notice: message, email: email),
      );
    } on ApiException catch (error) {
      if (!mounted) return;
      setState(() {
        _serverErrors = error.fieldErrors;
        // Une erreur déjà affichée sous un champ n'est pas répétée en haut du formulaire.
        _error = error.fieldErrors.isEmpty ? error.message : null;
        _loading = false;
      });
    }
  }

  @override
  Widget build(BuildContext context) {
    return AuthScaffold(
      child: AuthCard(
        selectedTab: AuthTab.register,
        child: AutofillGroup(
          child: Form(
            autovalidateMode: _autovalidate,
            key: _formKey,
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.stretch,
              children: [
                if (_error != null) ...[
                  MessageBanner.error(_error!),
                  const SizedBox(height: 16),
                ],
                AppTextField(
                  label: 'Full name',
                  controller: _fullName,
                  hint: 'Your full name',
                  keyboardType: TextInputType.name,
                  textInputAction: TextInputAction.next,
                  autofillHints: const [AutofillHints.name],
                  maxLength: 100,
                  validator: Validators.fullName,
                  errorText: _serverErrors['fullName'],
                  onChanged: (_) => _clearServerError('fullName'),
                  enabled: !_loading,
                ),
                const SizedBox(height: 16),
                AppTextField(
                  label: 'Email',
                  controller: _email,
                  hint: 'you@example.com',
                  keyboardType: TextInputType.emailAddress,
                  textInputAction: TextInputAction.next,
                  autofillHints: const [AutofillHints.email],
                  validator: Validators.email,
                  errorText: _serverErrors['email'],
                  onChanged: (_) => _clearServerError('email'),
                  enabled: !_loading,
                ),
                const SizedBox(height: 16),
                PasswordField(
                  label: 'Password',
                  controller: _password,
                  hint: 'At least 8 characters',
                  textInputAction: TextInputAction.next,
                  autofillHints: const [AutofillHints.newPassword],
                  validator: Validators.newPassword,
                  errorText: _serverErrors['password'],
                  onChanged: (_) => _clearServerError('password'),
                  enabled: !_loading,
                ),
                const SizedBox(height: 16),
                PasswordField(
                  label: 'Confirm password',
                  controller: _confirmation,
                  hint: 'Repeat your password',
                  textInputAction: TextInputAction.done,
                  autofillHints: const [AutofillHints.newPassword],
                  validator: (value) => Validators.confirmation(value, _password.text),
                  onSubmitted: (_) => _register(),
                  enabled: !_loading,
                ),
                const SizedBox(height: 20),
                PrimaryButton(label: 'Create account', loading: _loading, onPressed: _register),
              ],
            ),
          ),
        ),
      ),
    );
  }
}
