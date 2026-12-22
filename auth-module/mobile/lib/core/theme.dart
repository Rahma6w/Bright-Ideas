import 'package:flutter/material.dart';
import 'package:google_fonts/google_fonts.dart';

/// Couleurs relevées sur la maquette (identiques au site web).
class AppColors {
  const AppColors._();

  static const Color navy = Color(0xFF18354D);
  static const Color navyDisabled = Color(0xFF7F92A2);
  static const Color page = Color(0xFFF4F3EF);
  static const Color surface = Colors.white;
  static const Color border = Color(0xFFE3E2DD);
  static const Color cardBorder = Color(0xFFECEBE7);
  static const Color muted = Color(0xFF6B6B68);
  static const Color error = Color(0xFFA3261B);
  static const Color errorBackground = Color(0xFFFCEFED);
  static const Color success = Color(0xFF1D6240);
  static const Color successBackground = Color(0xFFEBF5EF);
}

class AppTheme {
  const AppTheme._();

  static ThemeData light() {
    final base = ThemeData(
      useMaterial3: true,
      colorScheme: ColorScheme.fromSeed(
        seedColor: AppColors.navy,
        primary: AppColors.navy,
        surface: AppColors.surface,
      ),
      scaffoldBackgroundColor: AppColors.page,
    );
    // Instrument Sans est téléchargée au premier lancement ; sinon la police par défaut est utilisée.
    final textTheme = GoogleFonts.instrumentSansTextTheme(base.textTheme).apply(
      bodyColor: AppColors.navy,
      displayColor: AppColors.navy,
    );
    return base.copyWith(textTheme: textTheme);
  }
}
