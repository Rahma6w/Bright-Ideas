// Bright Ideas — Configuration mobile (app_theme) (thème, URL d'API, traductions).
import 'package:flutter/material.dart';
import '../widgets/dark_filter.dart';
/// "Mural" palette (purple, pink, gold). Dark mode inverts it (see widgets/dark_filter.dart): the result is the purple-black "Neon Night".
class AppColors {
  AppColors._();

  static const bg = Color(0xFFF6F0FB);
  static const surface = Color(0xFFFDFAFF);
  static const primary = Color(0xFF6A35C9);
  static const heading = Color(0xFF2B1654);
  static const text = Color(0xFF3E3556);
  static const muted = Color(0xFF766C8E);
  static const border = Color(0xFFE4DAF3);
  static const borderStrong = Color(0xFFD3C4EA);
  static const banner = Color(0xFFF1E8FF);
  static const bannerBorder = Color(0xFFDCCBF7);
  static const tint = Color(0xFFF1E8FF);
  static const fire = Color(0xFFE4540B);
  static const fireSoft = Color(0xFFFFE6D3);
  static const ice = Color(0xFF12859C);
  static const iceSoft = Color(0xFFD8F1F5);
  static const saved = Color(0xFFC2410C);
  // Dark mode inverts colours, so in dark mode we start from a different colour to end up with a soft amber (about #3A2C14).
  static Color get warmSoft => DarkMode.on ? const Color(0xFFDED0B8) : const Color(0xFFFFF0CF);
  static const danger = Color(0xFFB3261E);
  static const dangerSoft = Color(0xFFFDECEA);
}

// Classe AppTheme : gère l'affichage ou la logique associée.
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
