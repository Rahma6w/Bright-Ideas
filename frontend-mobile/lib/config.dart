import 'package:flutter/foundation.dart';

// Where is the Spring Boot back end?
//  - Android emulator: the PC is reachable at 10.0.2.2 (localhost would be the phone itself).
//  - Windows / iOS simulator / Chrome: localhost works.
//  - Real phone: run with  --dart-define=API_URL=http://<PC IP address>:8080/api
const String _apiFromCommandLine = String.fromEnvironment('API_URL');

String get apiUrl {
  if (_apiFromCommandLine.isNotEmpty) return _apiFromCommandLine;
  if (!kIsWeb && defaultTargetPlatform == TargetPlatform.android) {
    return 'http://10.0.2.2:8080/api';
  }
  return 'http://localhost:8080/api';
}

/// The server address without "/api". Uploaded files live here ("/uploads/...").
String get apiOrigin => apiUrl.replaceFirst(RegExp(r'/api/?$'), '');
