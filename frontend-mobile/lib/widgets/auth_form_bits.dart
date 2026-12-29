// Bright Ideas — Widget Flutter réutilisable (auth_form_bits) de l'interface mobile.
import 'package:flutter/material.dart';

import '../config/app_theme.dart';

/// The red message above an auth form.
class FormAlert extends StatelessWidget {
  const FormAlert(this.message, {super.key});
  final String message;

  @override
  // Méthode build : traite cette action ou construit l'interface.
  Widget build(BuildContext context) {
    return Container(
      width: double.infinity,
      margin: const EdgeInsets.only(bottom: 16),
      padding: const EdgeInsets.all(12),
      decoration: BoxDecoration(color: AppColors.dangerSoft, borderRadius: BorderRadius.circular(10)),
      child: Text(message, style: const TextStyle(color: AppColors.danger, fontSize: 14)),
    );
  }
}

/// A labelled text field that shows the error the API sent for it (errors["email"], ...).
class LabeledField extends StatelessWidget {
  const LabeledField({
    super.key,
    required this.label,
    required this.controller,
    this.error,
    this.obscure = false,
    this.keyboardType,
    this.autofillHints,
    this.suffix,
    this.textInputAction = TextInputAction.next,
    this.onSubmitted,
  });

  final String label;
  final TextEditingController controller;
  final String? error;
  final bool obscure;
  final TextInputType? keyboardType;
  final Iterable<String>? autofillHints;
  final Widget? suffix;
  final TextInputAction textInputAction;
  final VoidCallback? onSubmitted;

  @override
  // Méthode build : traite cette action ou construit l'interface.
  Widget build(BuildContext context) {
    return Padding(
      padding: const EdgeInsets.only(bottom: 16),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Text(label, style: const TextStyle(color: AppColors.heading, fontWeight: FontWeight.w700, fontSize: 14)),
          const SizedBox(height: 6),
          TextField(
            controller: controller,
            obscureText: obscure,
            keyboardType: keyboardType,
            autofillHints: autofillHints,
            textInputAction: textInputAction,
            onSubmitted: onSubmitted == null ? null : (_) => onSubmitted!(),
            autocorrect: false,
            decoration: AppTheme.inputDecoration(error: error, suffix: suffix),
          ),
        ],
      ),
    );
  }
}
