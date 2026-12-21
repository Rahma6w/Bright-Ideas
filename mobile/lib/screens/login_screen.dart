import 'package:flutter/material.dart';
import 'package:provider/provider.dart';

import '../core/routes.dart';
import '../core/theme.dart';
import '../core/validators.dart';
import '../data/api_client.dart';
import '../state/auth_controller.dart';
import '../widgets/app_buttons.dart';
import '../widgets/app_text_field.dart';
import '../widgets/auth_card.dart';
import '../widgets/auth_scaffold.dart';
import '../widgets/message_banner.dart';
import '../widgets/password_field.dart';

/// Données transmises au Login Screen par un autre écran
/// (message de succès après une inscription, e-mail déjà saisi).
class LoginArguments {
  const LoginArguments({this.notice, this.email});

  final String? notice;
  final String? email;
}

class LoginScreen extends StatefulWidget {
  const LoginScreen({super.key, this.arguments});

  final LoginArguments? arguments;

  @override
  State<LoginScreen> createState() => _LoginScreenState();
}

class _LoginScreenState extends State<LoginScreen> {
  final _formKey = GlobalKey<FormState>();
  late final TextEditingController _email =
      TextEditingController(text: widget.arguments?.email);
  final _password = TextEditingController();

  AutovalidateMode _autovalidate = AutovalidateMode.disabled;
  bool _loading = false;
  String? _error;

  @override
  void dispose() {
    _email.dispose();
    _password.dispose();
    super.dispose();
  }

  Future<void> _signIn() async {
    // Après le premier essai, les erreurs se mettent à jour pendant la saisie.
    setState(() => _autovalidate = AutovalidateMode.onUserInteraction);
    if (!_formKey.currentState!.validate()) return;
    final auth = context.read<AuthController>();
    await _run(() => auth.signIn(email: _email.text.trim(), password: _password.text));
  }

  Future<void> _enterAsGuest() async {
    final auth = context.read<AuthController>();
    await _run(auth.enterAsGuest);
  }

  Future<void> _run(Future<void> Function() action) async {
    setState(() {
      _loading = true;
      _error = null;
    });
    try {
      await action();
      if (!mounted) return;
      Navigator.of(context).pushNamedAndRemoveUntil(AppRoutes.home, (route) => false);
    } on ApiException catch (error) {
      if (!mounted) return;
      setState(() {
        _error = error.message;
        _loading = false;
      });
    }
  }

  @override
  Widget build(BuildContext context) {
    final notice = widget.arguments?.notice;
    return AuthScaffold(
      child: AuthCard(
        selectedTab: AuthTab.signIn,
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.stretch,
          children: [
            AutofillGroup(
              child: Form(
                key: _formKey,
                autovalidateMode: _autovalidate,
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.stretch,
                  children: [
                    if (_error != null) ...[
                      MessageBanner.error(_error!),
                      const SizedBox(height: 16),
                    ] else if (notice != null) ...[
                      MessageBanner.success(notice),
                      const SizedBox(height: 16),
                    ],
                    AppTextField(
                      label: 'Email',
                      controller: _email,
                      hint: 'you@example.com',
                      keyboardType: TextInputType.emailAddress,
                      textInputAction: TextInputAction.next,
                      autofillHints: const [AutofillHints.email],
                      validator: Validators.email,
                      enabled: !_loading,
                    ),
                    const SizedBox(height: 16),
                    PasswordField(
                      label: 'Password',
                      controller: _password,
                      hint: 'Enter your password',
                      textInputAction: TextInputAction.done,
                      autofillHints: const [AutofillHints.password],
                      validator: Validators.password,
                      onSubmitted: (_) => _signIn(),
                      enabled: !_loading,
                    ),
                    const SizedBox(height: 8),
                    TextLinkButton(
                      label: 'Forgot password?',
                      onPressed: _loading
                          ? null
                          : () => Navigator.of(context).pushNamed(AppRoutes.forgotPassword),
                    ),
                    const SizedBox(height: 8),
                    PrimaryButton(label: 'Sign in', loading: _loading, onPressed: _signIn),
                  ],
                ),
              ),
            ),
            const SizedBox(height: 16),
            const Text(
              'or keep exploring',
              style: TextStyle(fontSize: 11, color: AppColors.muted),
            ),
            const SizedBox(height: 12),
            SecondaryButton(
              label: 'Enter without an account',
              onPressed: _loading ? null : _enterAsGuest,
            ),
          ],
        ),
      ),
    );
  }
}
