import 'dart:convert';

/// Règles de validation des champs. Mêmes règles que le site web et le backend
/// (le serveur reste l'autorité). Chaque fonction renvoie null si la valeur est valide,
/// sinon le message à afficher : c'est le format attendu par les champs Flutter.
class Validators {
  const Validators._();

  static final RegExp _email = RegExp(r'^[^@\s]+@[^@\s]+\.[^@\s]+$');
  static final RegExp _letter = RegExp(r'\p{L}', unicode: true);
  static final RegExp _digit = RegExp(r'\d');

  static String? email(String? value) {
    final text = (value ?? '').trim();
    if (text.isEmpty) return 'Enter your email.';
    if (!_email.hasMatch(text) || text.length > 254) {
      return 'Enter a valid email address.';
    }
    return null;
  }

  static String? fullName(String? value) {
    final text = (value ?? '').trim();
    if (text.isEmpty) return 'Enter your full name.';
    if (text.length < 2 || text.length > 100) {
      return 'Your name must be between 2 and 100 characters.';
    }
    return null;
  }

  /// Connexion : on vérifie seulement que le champ n'est pas vide.
  static String? password(String? value) {
    if (value == null || value.isEmpty) return 'Enter your password.';
    return null;
  }

  /// Nouveau mot de passe : 8 caractères minimum, une lettre, un chiffre, 72 octets maximum (limite de bcrypt).
  static String? newPassword(String? value) {
    final text = value ?? '';
    final isValid = text.length >= 8 &&
        utf8.encode(text).length <= 72 &&
        _letter.hasMatch(text) &&
        _digit.hasMatch(text);
    return isValid
        ? null
        : 'Use at least 8 characters, with a letter and a number (72 bytes maximum).';
  }

  static String? confirmation(String? value, String password) {
    if (value == null || value.isEmpty) return 'Confirm your password.';
    if (value != password) return "The passwords don't match.";
    return null;
  }

  static String? resetCode(String? value) {
    if ((value ?? '').trim().isEmpty) return 'Paste the reset code from your email.';
    if (extractResetToken(value!) == null) {
      return 'This code looks incomplete. Copy it again from the reset link.';
    }
    return null;
  }
}

/// Récupère le token de réinitialisation, collé tel quel ou avec tout le lien
/// (https://.../reset-password#token=XXXX). Renvoie null si le texte n'a pas la forme d'un token.
String? extractResetToken(String input) {
  var text = input.trim();
  final marker = text.indexOf('token=');
  if (marker != -1) {
    text = text.substring(marker + 'token='.length);
  }
  text = text.split(RegExp(r'[&\s]')).first;
  return RegExp(r'^[A-Za-z0-9_-]{20,100}$').hasMatch(text) ? text : null;
}
