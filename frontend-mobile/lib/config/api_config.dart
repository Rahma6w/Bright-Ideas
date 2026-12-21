import 'package:flutter/foundation.dart';

/// Address of the Spring Boot API (the same one the web app uses).
///
/// Override at build time:
///   flutter run --dart-define=API_URL=http://192.168.1.20:8080/api   (a real phone: your computer's address)
class ApiConfig {
  static const String _fromBuild = String.fromEnvironment('API_URL');

  static String get baseUrl {
    if (_fromBuild.isNotEmpty) return _fromBuild;
    // The Android emulator reaches the computer through 10.0.2.2; iOS simulator and desktop use localhost.
    if (!kIsWeb && defaultTargetPlatform == TargetPlatform.android) return 'http://10.0.2.2:8080/api';
    return 'http://localhost:8080/api';
  }

  /// Server root, used for uploaded files such as avatars ("/uploads/...").
  static String get origin => baseUrl.replaceFirst(RegExp(r'/api/?$'), '');

  /// Uploaded files live on the API server. The demo avatars bundled with the web app are not available here.
  static String? mediaUrl(String? url) {
    if (url == null || url.isEmpty) return null;
    if (url.startsWith('/uploads/')) return '$origin$url';
    if (url.startsWith('http://') || url.startsWith('https://')) return url;
    return null;
  }
}
