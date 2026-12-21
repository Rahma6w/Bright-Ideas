import 'package:flutter_secure_storage/flutter_secure_storage.dart';

/// Keeps the login token in the phone's secure storage (Keychain / Keystore).
/// If storage is unavailable the token lives in memory until the app is closed.
class TokenStore {
  static const _key = 'brightIdeasToken';
  final FlutterSecureStorage _storage;
  String? _memory;

  TokenStore([FlutterSecureStorage? storage]) : _storage = storage ?? const FlutterSecureStorage();

  Future<String?> read() async {
    try {
      return await _storage.read(key: _key) ?? _memory;
    } catch (_) {
      return _memory;
    }
  }

  Future<void> save(String? token) async {
    _memory = token;
    try {
      if (token == null) {
        await _storage.delete(key: _key);
      } else {
        await _storage.write(key: _key, value: token);
      }
    } catch (_) {
      // Storage is blocked: the session lasts until the app is closed.
    }
  }
}
