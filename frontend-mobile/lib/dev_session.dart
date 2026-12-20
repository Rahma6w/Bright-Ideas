import 'api_client.dart';

/// TEST ONLY, DELETE WHEN MERGED.
/// Signs in silently as a demo user so Create idea can be tested alone.
/// The merged app uses the teammates' login page, which sets ApiClient.instance.token itself.
///
///   flutter run -d windows --dart-define=DEV_EMAIL=alex@example.test --dart-define=DEV_PASSWORD=<DEMO_PASSWORD>
class DevSession {
  static const String email = String.fromEnvironment('DEV_EMAIL', defaultValue: 'alex@example.test');
  static const String password = String.fromEnvironment('DEV_PASSWORD');

  /// Returns null when signed in, otherwise a message to show on screen.
  static Future<String?> start() async {
    if (password.isEmpty) {
      return 'No test password given. Run the app with --dart-define=DEV_PASSWORD=<your DEMO_PASSWORD> '
          '(and optionally --dart-define=DEV_EMAIL=<email of an account>).';
    }
    try {
      ApiClient.instance.token = await ApiClient.instance.loginForToken(email, password);
      return null;
    } on ApiException catch (error) {
      return 'Test login failed: ${error.message}';
    }
  }
}
