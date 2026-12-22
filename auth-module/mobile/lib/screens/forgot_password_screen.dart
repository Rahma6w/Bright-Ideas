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

class ForgotPasswordScreen extends StatefulWidget {
  const ForgotPasswordScreen({super.key});

  @override
  State<ForgotPasswordScreen> createState() => _ForgotPasswordScreenState();
}

class _ForgotPasswordScreenState extends State<ForgotPasswordScreen> {
  final _formKey = GlobalKey<FormState>();
  final _email = TextEditingController();

  AutovalidateMode _autovalidate = AutovalidateMode.disabled;
  bool _loading = false;
  String? _error;
  String? _confirmation;

  @override
  void dispose() {
    _email.dispose();
    super.dispose();
  }

  Future<void> _sendLink() async {
    setState(() => _autovalidate = AutovalidateMode.onUserInteraction);
    if (!_formKey.currentState!.validate()) return;
    final repository = context.read<AuthRepository>();

    setState(() {
      _loading = true;
      _error = null;
    });
    try {
      final message = await repository.requestPasswordReset(_email.text.trim());
      if (!mounted) return;
      setState(() {
        _confirmation = message;
        _loading = false;
      });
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
    final confirmation = _confirmation;
    return AuthScaffold(
      child: AuthCard(
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.stretch,
          children: [
            if (confirmation != null) ...[
              MessageBanner.success(confirmation),
              const SizedBox(height: 16),
              PrimaryButton(
                label: 'I have a reset code',
                onPressed: () =>
                    Navigator.of(context).pushReplacementNamed(AppRoutes.resetPassword),
              ),
            ] else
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
                    AppTextField(
                      label: 'Email',
                      controller: _email,
                      hint: 'you@example.com',
                      keyboardType: TextInputType.emailAddress,
                      textInputAction: TextInputAction.done,
                      autofillHints: const [AutofillHints.email],
                      validator: Validators.email,
                      onSubmitted: (_) => _sendLink(),
                      enabled: !_loading,
                    ),
                    const SizedBox(height: 20),
                    PrimaryButton(
                      label: 'Send reset link',
                      loading: _loading,
                      onPressed: _sendLink,
                    ),
                  ],
                ),
              ),
            const SizedBox(height: 8),
            TextLinkButton(
              label: 'Back to sign in',
              onPressed: () => Navigator.of(context).maybePop(),
            ),
          ],
        ),
      ),
    );
  }
}
