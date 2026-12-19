import 'package:flutter/material.dart';
import 'package:google_fonts/google_fonts.dart';

/// Colors copied from the web app (frontend-web/src/styles/variables.css)
/// and from the Figma frame "04 · Create idea / Mobile".
class AppColors {
  static const Color bg = Color(0xFFF4F3EF);
  static const Color surface = Color(0xFFFFFFFF);
  static const Color primary = Color(0xFF193447);
  static const Color heading = Color(0xFF172F45);
  static const Color text = Color(0xFF3F484D);
  static const Color muted = Color(0xFF6C6D68);
  static const Color border = Color(0xFFE5E2DB);
  static const Color borderStrong = Color(0xFFD6D2C9);
  static const Color banner = Color(0xFFEDF2F5);
  static const Color tint = Color(0xFFEBF3F6);
  static const Color fire = Color(0xFFC75F24);
  static const Color fireSoft = Color(0xFFFFF0E6);
  static const Color iceSoft = Color(0xFFE4F2F9);
  static const Color saved = Color(0xFFA8591D);
  static const Color error = Color(0xFFB3261E);
  static const Color errorSoft = Color(0xFFFDECEA);
  static const Color successSoft = Color(0xFFE8F4EA);
  static const Color success = Color(0xFF2E6B3A);
}

ThemeData buildTheme() {
  final ThemeData base = ThemeData(
    useMaterial3: true,
    scaffoldBackgroundColor: AppColors.bg,
    colorScheme: ColorScheme.fromSeed(
      seedColor: AppColors.primary,
      primary: AppColors.primary,
      surface: AppColors.surface,
    ),
  );
  TextTheme textTheme = base.textTheme.apply(
    bodyColor: AppColors.text,
    displayColor: AppColors.heading,
  );
  try {
    // Downloads the font the first time (needs internet). If it fails, the default font is used.
    textTheme = GoogleFonts.getTextTheme('Instrument Sans', textTheme);
  } catch (_) {}
  return base.copyWith(textTheme: textTheme);
}
