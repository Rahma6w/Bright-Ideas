/// Règles de la suppression de compte. Mêmes règles que le site web et le backend
/// (le serveur reste l'autorité). Chaque fonction renvoie null si la valeur est valide,
/// sinon le message à afficher : c'est le format attendu par les champs Flutter.
class AccountRules {
  const AccountRules._();

  /// Mot à saisir pour confirmer la suppression.
  static const String deleteWord = 'DELETE';

  static String? deletePassword(String? value) {
    if (value == null || value.isEmpty) return 'Enter your password.';
    return null;
  }

  /// Le mot DELETE, sans tenir compte des majuscules ni des espaces autour.
  static String? deleteConfirmation(String? value) {
    if ((value ?? '').trim().toUpperCase() == deleteWord) return null;
    return 'Type $deleteWord to confirm.';
  }
}
