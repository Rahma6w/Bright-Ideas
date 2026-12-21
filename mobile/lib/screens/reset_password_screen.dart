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

/// Le lien reçu par e-mail ouvre le site web. Dans l'application, l'utilisateur colle
/// le code du lien (la partie après "token=") ou le lien complet.
class ResetPasswordScreen extends StatefulWidget {
  const ResetPasswordScreen({super.key});

  @override
  State<ResetPasswordScreen> createState() => _ResetPasswordScreenState();
}

class _ResetPasswordScreenState extends State<ResetPasswordScreen> {
  final _formKey = GlobalKey<FormState>();
  final _code = TextEditingController();
  final _password = TextEditingController();
  final _confirmation = TextEditingController();

  AutovalidateMode _autovalidate = AutovalidateMode.disabled;
  bool _loading = false;
  String? _error;

  @override
  void dispose() {
    _code.dispose();
    _password.dispose();
    _confirmation.dispose();
    super.dispose();
  }

  Future<void> _resetPassword() async {
    setState(() => _autovalidate = AutovalidateMode.onUserInteraction);
    if (!_formKey.currentState!.validate()) return;
    final repository = context.read<AuthRepository>();
    final navigator = Navigator.of(context);

    setState(() {
      _loading = true;
      _error = null;
    });
    try {
      final message = await repository.resetPassword(
        token: extractResetToken(_code.text)!,
        password: _password.text,
      );
      if (!mounted) return;
      navigator.pushNamedAndRemoveUntil(
        AppRoutes.login,
        (route) => false,
        arguments: LoginArguments(notice: message),
      );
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
    return AuthScaffold(
      child: AuthCard(
        child: AutofillGroup(
          child: Form(
            key: _formKey,
            autovalidateMode: _autovalidate,
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.stretch,
              children: [
                if (_error != null) ...[
                  MessageBanner.error(_error!),
                  const SizedBox(height: 16),
                ],
                AppTextField(
                  label: 'Reset code',
                  controller: _code,
                  hint: 'Paste the code from your email',
                  textInputAction: TextInputAction.next,
                  validator: Validators.resetCode,
                  enabled: !_loading,
                ),
                const SizedBox(height: 16),
                PasswordField(
                  label: 'New password',
                  controller: _password,
                  hint: 'At least 8 characters',
                  textInputAction: TextInputAction.next,
                  autofillHints: const [AutofillHints.newPassword],
                  validator: Validators.newPassword,
                  enabled: !_loading,
                ),
                const SizedBox(height: 16),
                PasswordField(
                  label: 'Confirm new password',
                  controller: _confirmation,
                  hint: 'Repeat your password',
                  textInputAction: TextInputAction.done,
                  autofillHints: const [AutofillHints.newPassword],
                  validator: (value) => Validators.confirmation(value, _password.text),
                  onSubmitted: (_) => _resetPassword(),
                  enabled: !_loading,
                ),
                const SizedBox(height: 20),
                PrimaryButton(
                  label: 'Update password',
                  loading: _loading,
                  onPressed: _resetPassword,
                ),
                const SizedBox(height: 8),
                TextLinkButton(
                  label: 'Request a new link',
                  onPressed: _loading
                      ? null
                      : () => Navigator.of(context)
                          .pushReplacementNamed(AppRoutes.forgotPassword),
                ),
              ],
            ),
          ),
        ),
      ),
    );
  }
}
