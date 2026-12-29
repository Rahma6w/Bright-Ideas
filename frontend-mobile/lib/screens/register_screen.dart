// Bright Ideas — Écran Flutter (register_screen) de l'application mobile Android.
import 'package:flutter/material.dart';
import '../config/strings.dart';
import 'package:provider/provider.dart';

import '../config/app_theme.dart';
import '../services/api_client.dart';
import '../state/session_controller.dart';
import '../widgets/auth_form_bits.dart';
import 'login_screen.dart';

// Classe RegisterScreen : gère l'affichage ou la logique associée.
class RegisterScreen extends StatefulWidget {
  const RegisterScreen({super.key});

  @override
  State<RegisterScreen> createState() => _RegisterScreenState();
}

// Classe _RegisterScreenState : gère l'affichage ou la logique associée.
class _RegisterScreenState extends State<RegisterScreen> {
  final _name = TextEditingController();
  final _username = TextEditingController();
  final _email = TextEditingController();
  final _password = TextEditingController();
  bool _showPassword = false;
  bool _sending = false;
  String? _message;
  Map<String, String> _errors = const {};

  @override
  // Méthode dispose : traite cette action ou construit l'interface.
  void dispose() {
    _name.dispose();
    _username.dispose();
    _email.dispose();
    _password.dispose();
    super.dispose();
  }

  // Méthode _submit : traite cette action ou construit l'interface.
  Future<void> _submit() async {
    if (_sending) return;
    final session = context.read<SessionController>();
    final navigator = Navigator.of(context);
    setState(() {
      _sending = true;
      _errors = const {};
      _message = null;
    });
    try {
      // The API checks every field and answers with {"message", "errors": {"field": "..."}}.
      await session.register(
        name: _name.text.trim(),
        username: _username.text.trim(),
        email: _email.text.trim(),
        password: _password.text,
      );
      navigator.pop(); // registering also signs the person in
    } on ApiException catch (exception) {
      if (!mounted) return;
      setState(() {
        _sending = false;
        _message = exception.errors.isEmpty ? exception.message : 'Please correct the highlighted fields.';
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
            Text(tr('Create your account'), style: TextStyle(color: AppColors.heading, fontWeight: FontWeight.w700, fontSize: 28)),
            const SizedBox(height: 6),
            Text(tr('Share ideas and help others build theirs.'), style: TextStyle(color: AppColors.muted)),
            const SizedBox(height: 24),
            if (_message != null) FormAlert(_message!),
            LabeledField(label: 'Full name', controller: _name, error: _errors['name'], autofillHints: const [AutofillHints.name]),
            LabeledField(label: 'Username', controller: _username, error: _errors['username'], autofillHints: const [AutofillHints.username]),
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
            FilledButton(onPressed: _sending ? null : _submit, child: Text(_sending ? 'Creating…' : 'Create account')),
            const SizedBox(height: 12),
            TextButton(
              onPressed: () => Navigator.of(context).pushReplacement(
                MaterialPageRoute<void>(builder: (_) => const LoginScreen()),
              ),
              child: Text(tr('Already a member? Sign in')),
            ),
          ],
        ),
      ),
    );
  }
}
