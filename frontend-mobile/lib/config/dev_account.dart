// Bright Ideas — Configuration mobile (dev_account) (thème, URL d'API, traductions).
/// DEVELOPMENT ONLY: a test member the app signs in as by itself, so you can react, reply and save
/// without using the sign-in screens. If the account does not exist yet, the app creates it on the first run.
///
/// Turn it on with:  flutter run --dart-define=DEV_AUTO_LOGIN=true
/// Remove this file's use (SessionController) before a real release.
class DevAccount {
  DevAccount._();

  static const bool enabled = bool.fromEnvironment('DEV_AUTO_LOGIN', defaultValue: false);

  static const String name = 'Mobile Tester';
  static const String username = 'mobile.tester';
  static const String email = 'mobile.tester@example.test';

  /// At least 8 characters with a letter and a digit (the backend's password rule).
  static const String password = 'MobileTester2026';
}
