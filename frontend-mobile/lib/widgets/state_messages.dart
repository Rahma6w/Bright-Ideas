// Bright Ideas — Widget Flutter réutilisable (state_messages) de l'interface mobile.
import 'package:flutter/material.dart';
import '../config/strings.dart';

import '../config/app_theme.dart';

/// An error with a Retry button.
class ErrorMessage extends StatelessWidget {
  const ErrorMessage({super.key, required this.message, required this.onRetry});

  final String message;
  final VoidCallback onRetry;

  @override
  // Méthode build : traite cette action ou construit l'interface.
  Widget build(BuildContext context) {
    return Container(
      padding: const EdgeInsets.all(16),
      decoration: BoxDecoration(color: AppColors.dangerSoft, borderRadius: BorderRadius.circular(12)),
      child: Column(
        children: [
          Text(message, textAlign: TextAlign.center, style: const TextStyle(color: AppColors.danger)),
          const SizedBox(height: 10),
          OutlinedButton(
            onPressed: onRetry,
            style: OutlinedButton.styleFrom(minimumSize: const Size(120, 40)),
            child: Text(tr('Try again')),
          ),
        ],
      ),
    );
  }
}

// Classe EmptyMessage : gère l'affichage ou la logique associée.
class EmptyMessage extends StatelessWidget {
  const EmptyMessage({super.key, required this.title, required this.text});

  final String title;
  final String text;

  @override
  // Méthode build : traite cette action ou construit l'interface.
  Widget build(BuildContext context) {
    return Padding(
      padding: const EdgeInsets.symmetric(vertical: 32, horizontal: 16),
      child: Column(
        children: [
          Text(title, style: const TextStyle(color: AppColors.heading, fontWeight: FontWeight.w700, fontSize: 18)),
          const SizedBox(height: 6),
          Text(text, textAlign: TextAlign.center, style: const TextStyle(color: AppColors.muted)),
        ],
      ),
    );
  }
}

// Classe Loading : gère l'affichage ou la logique associée.
class Loading extends StatelessWidget {
  const Loading({super.key});

  @override
  // Méthode build : traite cette action ou construit l'interface.
  Widget build(BuildContext context) {
    return const Padding(
      padding: EdgeInsets.all(24),
      child: Center(child: CircularProgressIndicator(strokeWidth: 3)),
    );
  }
}
