/// Réglages de l'application.
class AppConfig {
  const AppConfig._();

  /// Adresse du backend Spring Boot.
  ///
  /// 10.0.2.2 est l'adresse de votre PC vue depuis l'émulateur Android.
  /// Pour la changer sans modifier le code :
  /// flutter run --dart-define=API_URL=http://192.168.1.20:8080
  static const String apiUrl = String.fromEnvironment(
    'API_URL',
    defaultValue: 'http://10.0.2.2:8080',
  );
}
