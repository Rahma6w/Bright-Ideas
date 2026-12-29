// Bright Ideas — Configuration mobile (app_config) (thème, URL d'API, traductions).
import 'package:flutter/foundation.dart';

/// Where the Spring Boot API lives. Override it with:
///   flutter run --dart-define=API_URL=http://192.168.1.20:8080/api
class AppConfig {
  AppConfig._();

  static const String _fromEnvironment = String.fromEnvironment('API_URL');

  /// The Android emulator reaches the computer's "localhost" through 10.0.2.2.
  static String get apiUrl {
    if (_fromEnvironment.isNotEmpty) return _fromEnvironment;
    if (!kIsWeb && defaultTargetPlatform == TargetPlatform.android) {
      return 'http://10.0.2.2:8080/api';
    }
    return 'http://localhost:8080/api';
  }

  /// "http://10.0.2.2:8080/api" -> "http://10.0.2.2:8080" (uploads and demo images live there).
  static String get origin => apiUrl.replaceFirst(RegExp(r'/api/?$'), '');

  static const int feedPageSize = 6;

  /// Files such as "/uploads/..." and "/assets/..." are served by the API server.
  static String mediaUrl(String url) => url.startsWith('/') ? '$origin$url' : url;
}
