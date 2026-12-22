import 'package:flutter/material.dart';

import '../core/theme.dart';

final RoundedRectangleBorder _shape = RoundedRectangleBorder(
  borderRadius: BorderRadius.circular(10),
);

const TextStyle _buttonText = TextStyle(fontSize: 15, fontWeight: FontWeight.w700);

/// Bouton bleu foncé (Sign in, Create account...). En chargement, un cercle remplace le texte.
class PrimaryButton extends StatelessWidget {
  const PrimaryButton({
    super.key,
    required this.label,
    required this.onPressed,
    this.loading = false,
  });

  final String label;
  final VoidCallback? onPressed;
  final bool loading;

  @override
  Widget build(BuildContext context) {
    return FilledButton(
      // Pendant le chargement, le bouton garde sa couleur mais ignore les appuis.
      onPressed: loading ? () {} : onPressed,
      style: FilledButton.styleFrom(
        minimumSize: const Size.fromHeight(48),
        backgroundColor: AppColors.navy,
        foregroundColor: Colors.white,
        disabledBackgroundColor: AppColors.navyDisabled,
        disabledForegroundColor: Colors.white,
        shape: _shape,
        textStyle: _buttonText,
      ),
      child: loading
          ? const SizedBox(
              width: 20,
              height: 20,
              child: CircularProgressIndicator(strokeWidth: 2.5, color: Colors.white),
            )
          : Text(label),
    );
  }
}

/// Bouton blanc à bordure fine (Enter without an account).
class SecondaryButton extends StatelessWidget {
  const SecondaryButton({
    super.key,
    required this.label,
    required this.onPressed,
    this.loading = false,
  });

  final String label;
  final VoidCallback? onPressed;
  final bool loading;

  @override
  Widget build(BuildContext context) {
    return OutlinedButton(
      onPressed: loading ? () {} : onPressed,
      style: OutlinedButton.styleFrom(
        minimumSize: const Size.fromHeight(48),
        backgroundColor: AppColors.surface,
        foregroundColor: AppColors.navy,
        side: const BorderSide(color: AppColors.border),
        shape: _shape,
        textStyle: _buttonText,
      ),
      child: loading
          ? const SizedBox(
              width: 20,
              height: 20,
              child: CircularProgressIndicator(strokeWidth: 2.5, color: AppColors.navy),
            )
          : Text(label),
    );
  }
}

/// Petit lien en gras (Forgot password?, Back to sign in...).
class TextLinkButton extends StatelessWidget {
  const TextLinkButton({super.key, required this.label, required this.onPressed});

  final String label;
  final VoidCallback? onPressed;

  @override
  Widget build(BuildContext context) {
    return Align(
      alignment: Alignment.centerLeft,
      child: TextButton(
        onPressed: onPressed,
        style: TextButton.styleFrom(
          foregroundColor: AppColors.navy,
          padding: const EdgeInsets.symmetric(vertical: 8),
          minimumSize: const Size(0, 40),
          tapTargetSize: MaterialTapTargetSize.shrinkWrap,
          textStyle: const TextStyle(fontSize: 12, fontWeight: FontWeight.w700),
        ),
        child: Text(label),
      ),
    );
  }
}
