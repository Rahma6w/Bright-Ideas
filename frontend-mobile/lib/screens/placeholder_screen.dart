// Bright Ideas — Écran Flutter (placeholder_screen) de l'application mobile Android.
import 'package:flutter/material.dart';

import '../config/app_theme.dart';

/// Screens that belong to a later sprint. The tab exists so the navigation matches the Figma design.
class PlaceholderScreen extends StatelessWidget {
  const PlaceholderScreen({super.key, required this.title, required this.text, required this.icon});

  final String title;
  final String text;
  final IconData icon;

  @override
  // Méthode build : traite cette action ou construit l'interface.
  Widget build(BuildContext context) {
    return SafeArea(
      child: Center(
        child: Padding(
          padding: const EdgeInsets.all(32),
          child: Column(
            mainAxisSize: MainAxisSize.min,
            children: [
              Icon(icon, size: 40, color: AppColors.muted),
              const SizedBox(height: 14),
              Text(title, style: const TextStyle(color: AppColors.heading, fontWeight: FontWeight.w700, fontSize: 22)),
              const SizedBox(height: 8),
              Text(text, textAlign: TextAlign.center, style: const TextStyle(color: AppColors.muted, fontSize: 15)),
            ],
          ),
        ),
      ),
    );
  }
}
