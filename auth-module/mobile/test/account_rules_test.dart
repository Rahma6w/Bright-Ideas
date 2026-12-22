import 'package:bright_ideas/core/account_rules.dart';
import 'package:flutter_test/flutter_test.dart';

void main() {
  group('deletePassword', () {
    test('asks for the password', () {
      expect(AccountRules.deletePassword(null), 'Enter your password.');
      expect(AccountRules.deletePassword(''), 'Enter your password.');
    });

    test('accepts any non-empty value (the server checks it)', () {
      expect(AccountRules.deletePassword('whatever'), isNull);
    });
  });

  group('deleteConfirmation', () {
    test('accepts the word whatever the case and the spaces', () {
      expect(AccountRules.deleteConfirmation('DELETE'), isNull);
      expect(AccountRules.deleteConfirmation('  delete '), isNull);
    });

    test('refuses anything else', () {
      const message = 'Type DELETE to confirm.';
      expect(AccountRules.deleteConfirmation(null), message);
      expect(AccountRules.deleteConfirmation(''), message);
      expect(AccountRules.deleteConfirmation('DELET'), message);
      expect(AccountRules.deleteConfirmation('DELETE ME'), message);
    });
  });
}
