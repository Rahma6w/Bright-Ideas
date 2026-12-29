// Bright Ideas — Écran Flutter (login_screen) de l'application mobile Android.
import 'package:flutter/material.dart';
import '../config/strings.dart';
import 'package:provider/provider.dart';

import '../config/app_theme.dart';
import '../services/api_client.dart';
import '../state/session_controller.dart';
import '../widgets/auth_form_bits.dart';
import 'forgot_password_screen.dart';
import 'register_screen.dart';

// Classe LoginScreen : gère l'affichage ou la logique associée.
class LoginScreen extends StatefulWidget {
  const LoginScreen({super.key});

  @override
  State<LoginScreen> createState() => _LoginScreenState();
}

// Classe _LoginScreenState : gère l'affichage ou la logique associée.
class _LoginScreenState extends State<LoginScreen> {
  final _email = TextEditingController();
  final _password = TextEditingController();
  bool _showPassword = false;
  bool _sending = false;
  String? _message;
  Map<String, String> _errors = const {};

  @override
  // Méthode dispose : traite cette action ou construit l'interface.
  void dispose() {
    _email.dispose();
    _password.dispose();
    super.dispose();
  }

  // Méthode _submit : traite cette action ou construit l'interface.
  Future<void> _submit() async {
    if (_sending) return;
    final email = _email.text.trim();
    final password = _password.text;
    final problems = <String, String>{
      if (email.isEmpty) 'email': 'Enter your email.',
      if (password.isEmpty) 'password': 'Enter your password.',
    };
    if (problems.isNotEmpty) {
      setState(() {
        _errors = problems;
        _message = null;
      });
      return;
    }
    final session = context.read<SessionController>();
    final navigator = Navigator.of(context);
    setState(() {
      _sending = true;
      _errors = const {};
      _message = null;
    });
    try {
      await session.signIn(email: email, password: password);
      navigator.pop();
    } on ApiException catch (exception) {
      if (!mounted) return;
      setState(() {
        _sending = false;
        _message = exception.message;
        _errors = exception.errors;
      });
    }
  }

  @override
  // Méthode build : traite cette action ou construit l'interface.
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppTheme.appBar(),
      body: SafeArea(
        child: ListView(
          padding: const EdgeInsets.fromLTRB(24, 8, 24, 32),
          children: [
            Text(tr('Welcome back'), style: TextStyle(color: AppColors.heading, fontWeight: FontWeight.w700, fontSize: 28)),
            const SizedBox(height: 6),
            Text(tr('Sign in to react, reply and save ideas.'), style: TextStyle(color: AppColors.muted)),
            const SizedBox(height: 24),
            if (_message != null) FormAlert(_message!),
            LabeledField(
              label: 'Email',
              controller: _email,
              error: _errors['email'],
              keyboardType: TextInputType.emailAddress,
              autofillHints: const [AutofillHints.email],
            ),
            LabeledField(
              label: 'Password',
              controller: _password,
              error: _errors['password'],
              obscure: !_showPassword,
              textInputAction: TextInputAction.done,
              onSubmitted: _submit,
              suffix: IconButton(
                tooltip: _showPassword ? 'Hide password' : 'Show password',
                icon: Icon(_showPassword ? Icons.visibility_off : Icons.visibility, color: AppColors.muted),
                onPressed: () => setState(() => _showPassword = !_showPassword),
              ),
            ),
            const SizedBox(height: 4),
            FilledButton(onPressed: _sending ? null : _submit, child: Text(_sending ? 'Signing in…' : 'Sign in')),
            const SizedBox(height: 12),
            TextButton(
              onPressed: () => Navigator.of(context).push(MaterialPageRoute<void>(builder: (_) => const ForgotPasswordScreen())),
              child: Text(tr('Forgot password?')),
            ),
            TextButton(
              onPressed: () => Navigator.of(context).pushReplacement(
                MaterialPageRoute<void>(builder: (_) => const RegisterScreen()),
              ),
              child: Text(tr('No account yet? Create one')),
            ),
          ],
        ),
      ),
    );
  }
}
