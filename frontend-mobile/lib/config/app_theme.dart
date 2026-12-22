import 'package:flutter/material.dart';

/// Same palette as frontend-web/src/styles/variables.css, so web and mobile look alike.
class AppColors {
  AppColors._();

  static const bg = Color(0xFFF3F2EE);
  static const surface = Color(0xFFFFFFFF);
  static const primary = Color(0xFF193447);
  static const heading = Color(0xFF172F45);
  static const text = Color(0xFF3F484D);
  static const muted = Color(0xFF6C6D68);
  static const border = Color(0xFFE5E2DB);
  static const borderStrong = Color(0xFFD6D2C9);
  static const banner = Color(0xFFEDF2F5);
  static const bannerBorder = Color(0xFFDBE3E7);
  static const tint = Color(0xFFEBF3F6);
  static const fire = Color(0xFFC75F24);
  static const fireSoft = Color(0xFFFFF0E6);
  static const ice = Color(0xFF193447);
  static const iceSoft = Color(0xFFE4F2F9);
  static const saved = Color(0xFFA8591D);
  static const warmSoft = Color(0xFFFFF6ED);
  static const danger = Color(0xFFB3261E);
  static const dangerSoft = Color(0xFFFDECEA);
}

class AppTheme {
  AppTheme._();

  static ThemeData get light {
    const radius = BorderRadius.all(Radius.circular(12));
    return ThemeData(
      useMaterial3: true,
      fontFamily: 'InstrumentSans',
      scaffoldBackgroundColor: AppColors.bg,
      colorScheme: const ColorScheme.light(
        primary: AppColors.primary,
        onPrimary: Colors.white,
        surface: AppColors.surface,
        onSurface: AppColors.text,
        error: AppColors.danger,
      ),
      filledButtonTheme: FilledButtonThemeData(
        style: FilledButton.styleFrom(
          backgroundColor: AppColors.primary,
          foregroundColor: Colors.white,
          minimumSize: const Size.fromHeight(48),
          shape: const RoundedRectangleBorder(borderRadius: radius),
          textStyle: const TextStyle(fontWeight: FontWeight.w700, fontSize: 15),
        ),
      ),
      outlinedButtonTheme: OutlinedButtonThemeData(
        style: OutlinedButton.styleFrom(
          foregroundColor: AppColors.primary,
          minimumSize: const Size.fromHeight(48),
          side: const BorderSide(color: AppColors.borderStrong),
          shape: const RoundedRectangleBorder(borderRadius: radius),
          textStyle: const TextStyle(fontWeight: FontWeight.w700, fontSize: 15),
        ),
      ),
    );
  }

  static const BorderRadius _radius = BorderRadius.all(Radius.circular(12));

  /// Style of every text field. Set per field (not in ThemeData) so it works on every Flutter version.
  static InputDecoration inputDecoration({String? hint, String? error, Widget? prefix, Widget? suffix}) {
    OutlineInputBorder border(Color color, [double width = 1]) =>
        OutlineInputBorder(borderRadius: _radius, borderSide: BorderSide(color: color, width: width));
    return InputDecoration(
      hintText: hint,
      errorText: error,
      prefixIcon: prefix,
      suffixIcon: suffix,
      filled: true,
      fillColor: AppColors.surface,
      contentPadding: const EdgeInsets.symmetric(horizontal: 14, vertical: 14),
      border: border(AppColors.borderStrong),
      enabledBorder: border(AppColors.borderStrong),
      focusedBorder: border(AppColors.primary, 1.5),
      errorBorder: border(AppColors.danger),
      focusedErrorBorder: border(AppColors.danger, 1.5),
    );
  }

  /// The top bar of the detail and sign-in screens.
  static AppBar appBar({String? title, List<Widget>? actions}) => AppBar(
        actions: actions,
        title: title == null ? null : Text(title, style: const TextStyle(fontWeight: FontWeight.w700, fontSize: 17)),
        backgroundColor: AppColors.bg,
        foregroundColor: AppColors.heading,
        surfaceTintColor: Colors.transparent,
        elevation: 0,
        scrolledUnderElevation: 0,
      );
}
