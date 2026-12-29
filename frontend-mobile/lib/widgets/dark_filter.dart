// Bright Ideas — Widget Flutter réutilisable (dark_filter) de l'interface mobile.
import 'package:flutter/material.dart';

/// Dark mode without touching every colour in the app: the whole screen is inverted, then the hues are turned
/// back by 180 degrees so blue stays blue. Pictures are inverted a second time (see [ReInvert]) so they look normal.
class DarkMode {
  DarkMode._();

  /// Set by SettingsController.
  static bool on = false;
}

const List<double> _darkMatrix = <double>[
  0.574, -1.430, -0.144, 0, 255, //
  -0.426, -0.430, -0.144, 0, 255,
  -0.426, -1.430, 0.856, 0, 255,
  0, 0, 0, 1, 0,
];

const List<double> _identity = <double>[
  1, 0, 0, 0, 0, //
  0, 1, 0, 0, 0,
  0, 0, 1, 0, 0,
  0, 0, 0, 1, 0,
];

/// Wraps the whole app (MaterialApp.builder).
class DarkFilter extends StatelessWidget {
  const DarkFilter({super.key, required this.enabled, required this.child});

  final bool enabled;
  final Widget child;

  @override
  // Méthode build : traite cette action ou construit l'interface.
  Widget build(BuildContext context) {
    return ColorFiltered(colorFilter: ColorFilter.matrix(enabled ? _darkMatrix : _identity), child: child);
  }
}

/// Puts a picture back to its real colours while dark mode is on.
class ReInvert extends StatelessWidget {
  const ReInvert({super.key, required this.child});

  final Widget child;

  @override
  // Méthode build : traite cette action ou construit l'interface.
  Widget build(BuildContext context) {
    if (!DarkMode.on) return child;
    return ColorFiltered(colorFilter: const ColorFilter.matrix(_darkMatrix), child: child);
  }
}
