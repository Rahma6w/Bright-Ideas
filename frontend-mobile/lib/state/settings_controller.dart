// Bright Ideas — Contrôleur d'état Provider (settings_controller) pour la session mobile.
import 'package:flutter/foundation.dart';
import 'package:shared_preferences/shared_preferences.dart';

import '../config/strings.dart';
import '../widgets/dark_filter.dart';

/// Language (English or French) and dark mode. Both are remembered on the phone.
class SettingsController extends ChangeNotifier {
  bool dark = false;
  String language = 'en';

  // Méthode load : traite cette action ou construit l'interface.
  Future<void> load() async {
    try {
      final prefs = await SharedPreferences.getInstance();
      dark = prefs.getBool('dark') ?? false;
      language = prefs.getString('language') ?? 'en';
    } catch (_) {
      // Storage is not available: keep the defaults.
    }
    _apply();
    notifyListeners();
  }

  // Méthode setDark : traite cette action ou construit l'interface.
  Future<void> setDark(bool value) async {
    dark = value;
    _apply();
    notifyListeners();
    await _save();
  }

  // Méthode setLanguage : traite cette action ou construit l'interface.
  Future<void> setLanguage(String code) async {
    language = code;
    _apply();
    notifyListeners();
    await _save();
  }

  // Méthode _apply : traite cette action ou construit l'interface.
  void _apply() {
    Strings.current = language;
    DarkMode.on = dark;
  }

  // Méthode _save : traite cette action ou construit l'interface.
  Future<void> _save() async {
    try {
      final prefs = await SharedPreferences.getInstance();
      await prefs.setBool('dark', dark);
      await prefs.setString('language', language);
    } catch (_) {
      // Not saved: the choice lasts until the app closes.
    }
  }
}
