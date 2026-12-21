import 'dart:convert';

/// Same rules as the backend (RegisterRequest) and the web app, so mistakes show up before a request is sent.
/// Each function returns an error message, or null when the value is fine.
class Validators {
  static final RegExp _username = RegExp(r'^[A-Za-z0-9_.-]{3,30}$');
  static final RegExp _email = RegExp(r'^[^@\s]+@[^@\s]+\.[^@\s]+$');
  static final RegExp _letter = RegExp(r'\p{L}', unicode: true);
  static final RegExp _digit = RegExp(r'\d');

  static String? name(String? value) {
    final text = (value ?? '').trim();
    if (text.length < 2) return 'Enter your full name.';
    if (text.length > 80) return 'Use between 2 and 80 characters.';
    return null;
  }

  static String? username(String? value) =>
      _username.hasMatch(value ?? '') ? null : 'Use 3 to 30 letters, numbers, dots, dashes or underscores.';

  static String? email(String? value) {
    final text = (value ?? '').trim();
    if (text.isEmpty) return 'Enter your email.';
    if (text.length > 120) return 'This email is too long.';
    return _email.hasMatch(text) ? null : 'Enter a valid email address.';
  }

  static String? password(String? value) {
    final text = value ?? '';
    final tooLong = utf8.encode(text).length > 72; // BCrypt ignores everything after 72 bytes.
    if (text.length < 8 || tooLong || !_letter.hasMatch(text) || !_digit.hasMatch(text)) {
      return 'Use at least 8 characters, with a letter and a number (72 bytes maximum).';
    }
    return null;
  }

  static String? confirmation(String? value, String password) =>
      value == password ? null : 'The passwords don’t match.';

  /// For sign-in the server decides; only an empty field is stopped here.
  static String? required(String? value, String message) => (value ?? '').trim().isEmpty ? message : null;
}
