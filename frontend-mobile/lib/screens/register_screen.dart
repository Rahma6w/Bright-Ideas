import 'package:flutter/material.dart';
import 'package:provider/provider.dart';

import '../services/api_client.dart';
import '../state/auth_controller.dart';
import '../theme/app_theme.dart';
import '../utils/validators.dart';
import '../widgets/app_text_field.dart';
import '../widgets/error_banner.dart';

/// Sign-up. Calls POST /api/auth/register, the same endpoint as the web form; the new member is signed in right away.
class RegisterScreen extends StatefulWidget {
  const RegisterScreen({super.key});

  @override
  State<RegisterScreen> createState() => _RegisterScreenState();
}

class _RegisterScreenState extends State<RegisterScreen> {
  final _formKey = GlobalKey<FormState>();
  final _name = TextEditingController();
  final _username = TextEditingController();
  final _email = TextEditingController();
  final _password = TextEditingController();
  final _confirmation = TextEditingController();

  /// Field errors sent by the server, for example "This username is already taken."
  Map<String, String> _serverErrors = {};
  String? _generalError;
  bool _sending = false;

  @override
  void dispose() {
    for (final controller in [_name, _username, _email, _password, _confirmation]) {
      controller.dispose();
    }
    super.dispose();
  }

  Future<void> _submit() async {
    if (_sending) return;
    setState(() {
      _serverErrors = {};
      _generalError = null;
    });
    if (!_formKey.currentState!.validate()) return;

    final auth = context.read<AuthController>();
    final navigator = Navigator.of(context);
    setState(() => _sending = true);
    try {
      await auth.register(name: _name.text, username: _username.text, email: _email.text, password: _password.text);
      // Signed in: close the sign-up screen so the home screen behind it is visible.
      navigator.popUntil((route) => route.isFirst);
    } on ApiException catch (problem) {
      if (!mounted) return;
      const shown = {'name', 'username', 'email', 'password'};
      setState(() {
        _serverErrors = problem.fieldErrors;
        // Show the general message when no visible field explains the problem.
        _generalError = problem.fieldErrors.keys.any(shown.contains) ? null : problem.message;
      });
      _formKey.currentState!.validate();
    } finally {
      if (mounted) setState(() => _sending = false);
    }
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: const Text('Create your account')),
      body: SafeArea(
        child: Center(
          child: SingleChildScrollView(
            padding: const EdgeInsets.all(24),
            child: ConstrainedBox(
              constraints: const BoxConstraints(maxWidth: 420),
              child: Form(
                key: _formKey,
                child: AutofillGroup(
                  child: Column(
                    crossAxisAlignment: CrossAxisAlignment.stretch,
                    children: [
                      const Text('Good ideas get better when they’re shared',
                          style: TextStyle(color: AppColors.heading, fontSize: 24, fontWeight: FontWeight.bold)),
                      const SizedBox(height: 20),
                      if (_generalError != null) ...[ErrorBanner(_generalError!), const SizedBox(height: 16)],
                      AppTextField(
                        label: 'Full name',
                        controller: _name,
                        maxLength: 80,
                        hint: 'Your full name',
                        textInputAction: TextInputAction.next,
                        autofillHints: const [AutofillHints.name],
                        validator: (v) => Validators.name(v) ?? _serverErrors['name'],
                      ),
                      const SizedBox(height: 16),
                      AppTextField(
                        label: 'Username',
                        controller: _username,
                        maxLength: 30,
                        hint: 'alexmakes',
                        textInputAction: TextInputAction.next,
                        autofillHints: const [AutofillHints.newUsername],
                        validator: (v) => Validators.username(v) ?? _serverErrors['username'],
                      ),
                      const SizedBox(height: 16),
                      AppTextField(
                        label: 'Email',
                        controller: _email,
                        maxLength: 120,
                        hint: 'you@example.com',
                        keyboardType: TextInputType.emailAddress,
                        textInputAction: TextInputAction.next,
                        autofillHints: const [AutofillHints.email],
                        validator: (v) => Validators.email(v) ?? _serverErrors['email'],
                      ),
                      const SizedBox(height: 16),
                      AppTextField(
                        label: 'Password',
                        controller: _password,
                        isPassword: true,
                        hint: 'At least 8 characters',
                        textInputAction: TextInputAction.next,
                        autofillHints: const [AutofillHints.newPassword],
                        validator: (v) => Validators.password(v) ?? _serverErrors['password'],
                      ),
                      const SizedBox(height: 16),
                      AppTextField(
                        label: 'Confirm password',
                        controller: _confirmation,
                        isPassword: true,
                        hint: 'Repeat your password',
                        textInputAction: TextInputAction.done,
                        validator: (v) => Validators.confirmation(v, _password.text),
                        onSubmitted: (_) => _submit(),
                      ),
                      const SizedBox(height: 24),
                      FilledButton(
                        onPressed: _sending ? null : _submit,
                        child: _sending ? const SizedBox(height: 20, width: 20, child: CircularProgressIndicator(strokeWidth: 2)) : const Text('Create account'),
                      ),
                      const SizedBox(height: 12),
                      TextButton(onPressed: () => Navigator.of(context).pop(), child: const Text('I already have an account')),
                    ],
                  ),
                ),
              ),
            ),
          ),
        ),
      ),
    );
  }
}
