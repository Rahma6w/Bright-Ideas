// Bright Ideas — Widget Flutter réutilisable (category_badge) de l'interface mobile.
import 'package:flutter/material.dart';

import '../config/app_theme.dart';
import '../config/categories.dart';

// Classe CategoryBadge : gère l'affichage ou la logique associée.
class CategoryBadge extends StatelessWidget {
  const CategoryBadge(this.category, {super.key});
  final String category;

  @override
  // Méthode build : traite cette action ou construit l'interface.
  Widget build(BuildContext context) {
    return Container(
      padding: const EdgeInsets.symmetric(horizontal: 12, vertical: 5),
      decoration: BoxDecoration(color: AppColors.banner, borderRadius: BorderRadius.circular(999)),
      child: Text(
        categoryLabel(category).toUpperCase(),
        style: const TextStyle(color: AppColors.primary, fontWeight: FontWeight.w700, fontSize: 11, letterSpacing: 0.4),
      ),
    );
  }
}
