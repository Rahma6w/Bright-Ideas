import 'package:flutter/material.dart';

/// Same colours and font as the web app (frontend-web/src/styles/variables.css).
class AppColors {
  static const background = Color(0xFFF3F2EE);
  static const surface = Color(0xFFFFFFFF);
  static const primary = Color(0xFF193447);
  static const heading = Color(0xFF172F45);
  static const text = Color(0xFF3F484D);
  static const muted = Color(0xFF6C6D68);
  static const border = Color(0xFFE5E2DB);
  static const borderStrong = Color(0xFFD6D2C9);
  static const tint = Color(0xFFEBF3F6);
  static const banner = Color(0xFFEDF2F5);
  static const error = Color(0xFFB3261E);
}

ThemeData buildTheme() {
  final scheme = ColorScheme.fromSeed(seedColor: AppColors.primary).copyWith(
    primary: AppColors.primary,
    surface: AppColors.surface,
    error: AppColors.error,
  );
  final inputBorder = OutlineInputBorder(
    borderRadius: BorderRadius.circular(8),
    borderSide: const BorderSide(color: AppColors.borderStrong),
  );
  return ThemeData(
    useMaterial3: true,
    colorScheme: scheme,
    fontFamily: 'Instrument Sans',
    scaffoldBackgroundColor: AppColors.background,
    appBarTheme: const AppBarTheme(
      backgroundColor: AppColors.surface,
      foregroundColor: AppColors.heading,
      elevation: 0,
      scrolledUnderElevation: 0,
      centerTitle: false,
    ),
    inputDecorationTheme: InputDecorationTheme(
      filled: true,
      fillColor: AppColors.surface,
      border: inputBorder,
      enabledBorder: inputBorder,
      focusedBorder: inputBorder.copyWith(borderSide: const BorderSide(color: AppColors.primary, width: 1.5)),
    ),
    filledButtonTheme: FilledButtonThemeData(
      style: FilledButton.styleFrom(
        minimumSize: const Size.fromHeight(48),
        shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(8)),
      ),
    ),
    dividerColor: AppColors.border,
  );
}
