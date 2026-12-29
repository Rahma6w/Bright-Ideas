// Bright Ideas — Utilitaire Dart (card) pour le formatage et les validations.
import 'package:flutter/services.dart';

String digitsOnly(String value) => value.replaceAll(RegExp(r'\D'), '');

String? cardBrand(String number) {
  final d = digitsOnly(number);
  if (d.startsWith('4')) return 'Visa';
  if (RegExp(r'^(5[1-5]|222[1-9]|22[3-9]\d|2[3-6]\d\d|27[01]\d|2720)').hasMatch(d)) return 'Mastercard';
  if (RegExp(r'^3[47]').hasMatch(d)) return 'American Express';
  return null;
}

/// "4242424242424242" -> "4242 4242 4242 4242" (Amex: 4-6-5).
String formatCardNumber(String value) {
  final d = digitsOnly(value);
  final amex = RegExp(r'^3[47]').hasMatch(d);
  final maxLength = amex ? 15 : 16;
  final digits = d.length > maxLength ? d.substring(0, maxLength) : d;
  final sizes = amex ? [4, 6, 5] : [4, 4, 4, 4];
  final parts = <String>[];
  var start = 0;
  for (final size in sizes) {
    if (start >= digits.length) break;
    final end = start + size > digits.length ? digits.length : start + size;
    parts.add(digits.substring(start, end));
    start += size;
  }
  return parts.join(' ');
}

/// "1227" -> "12/27"
String formatExpiry(String value) {
  var d = digitsOnly(value);
  if (d.length > 4) d = d.substring(0, 4);
  return d.length > 2 ? '${d.substring(0, 2)}/${d.substring(2)}' : d;
}

/// The Luhn check: the last digit of every real card number is a checksum of the others.
bool _passesLuhn(String digits) {
  var sum = 0;
  for (var i = 0; i < digits.length; i++) {
    var n = int.parse(digits[digits.length - 1 - i]);
    if (i % 2 == 1) {
      n *= 2;
      if (n > 9) n -= 9;
    }
    sum += n;
  }
  return sum % 10 == 0;
}

/// Returns a map of error messages (empty when the card is fine).
Map<String, String> validateCard({
  required String number,
  required String expiry,
  required String cvv,
  required String name,
  DateTime? now,
}) {
  final errors = <String, String>{};
  final digits = digitsOnly(number);
  final amex = cardBrand(digits) == 'American Express';
  if (digits.length != (amex ? 15 : 16)) {
    errors['number'] = 'Enter all the digits of your card.';
  } else if (!_passesLuhn(digits)) {
    errors['number'] = 'This card number is not valid.';
  }
  final match = RegExp(r'^(\d{2})/(\d{2})$').firstMatch(expiry);
  final month = match == null ? 0 : int.parse(match.group(1)!);
  if (match == null || month < 1 || month > 12) {
    errors['expiry'] = 'Use the format MM/YY.';
  } else if (!DateTime(2000 + int.parse(match.group(2)!), month + 1, 1).isAfter(now ?? DateTime.now())) {
    errors['expiry'] = 'This card has expired.';
  }
  if (digitsOnly(cvv).length != (amex ? 4 : 3)) errors['cvv'] = 'Enter the security code.';
  if (name.trim().length < 2) errors['name'] = 'Enter the name on the card.';
  return errors;
}

/// Rewrites the text of a field while the member types (spaces in the card number, the slash in the date).
class GroupingFormatter extends TextInputFormatter {
  GroupingFormatter(this.format);
  final String Function(String) format;

  @override
  TextEditingValue formatEditUpdate(TextEditingValue oldValue, TextEditingValue newValue) {
    final text = format(newValue.text);
    return TextEditingValue(text: text, selection: TextSelection.collapsed(offset: text.length));
  }
}