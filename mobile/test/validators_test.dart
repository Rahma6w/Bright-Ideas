import 'package:bright_ideas/core/validators.dart';
import 'package:flutter_test/flutter_test.dart';

void main() {
  group('email', () {
    test('rejects an empty or malformed address', () {
      expect(Validators.email(''), isNotNull);
      expect(Validators.email('nope'), isNotNull);
      expect(Validators.email('a@b'), isNotNull);
    });

    test('accepts a valid address, with surrounding spaces', () {
      expect(Validators.email('a@b.com'), isNull);
      expect(Validators.email('  a@b.com '), isNull);
    });
  });

  group('newPassword', () {
    test('requires 8 characters, a letter and a number', () {
      expect(Validators.newPassword('abc1'), isNotNull);
      expect(Validators.newPassword('abcdefgh'), isNotNull);
      expect(Validators.newPassword('12345678'), isNotNull);
      expect(Validators.newPassword('abcdefg1'), isNull);
    });

    test('refuses more than 72 bytes', () {
      expect(Validators.newPassword('${'a' * 72}1'), isNotNull);
    });
  });

  test('confirmation must match the password', () {
    expect(Validators.confirmation('', 'abcdefg1'), isNotNull);
    expect(Validators.confirmation('abcdefg2', 'abcdefg1'), isNotNull);
    expect(Validators.confirmation('abcdefg1', 'abcdefg1'), isNull);
  });

  test('fullName needs at least 2 characters', () {
    expect(Validators.fullName(' a '), isNotNull);
    expect(Validators.fullName('Al'), isNull);
  });

  group('extractResetToken', () {
    final token = 'a' * 43;

    test('accepts the bare code', () {
      expect(extractResetToken(' $token '), token);
    });

    test('extracts the code from the full link', () {
      expect(extractResetToken('http://localhost:5173/reset-password#token=$token'), token);
    });

    test('rejects text that is not a code', () {
      expect(extractResetToken('hello'), isNull);
      expect(Validators.resetCode(''), isNotNull);
      expect(Validators.resetCode(token), isNull);
    });
  });
}
