// Named widget_test.dart so that `flutter create .` does not add its sample counter test here.
import 'package:flutter_test/flutter_test.dart';

import 'package:bright_ideas_mobile/models/message.dart';
import 'package:bright_ideas_mobile/utils/format.dart';
import 'package:bright_ideas_mobile/utils/merge_messages.dart';
import 'package:bright_ideas_mobile/utils/validators.dart';

Message _message(String id, int minute) => Message(
      messageId: id,
      conversationId: 'c1',
      senderId: 'u1',
      body: 'text $id',
      createdAt: DateTime.utc(2026, 12, 19, 10, minute),
    );

void main() {
  group('sign-up rules (same as the backend)', () {
    test('name', () {
      expect(Validators.name('A'), isNotNull);
      expect(Validators.name('Al'), isNull);
    });
    test('username', () {
      expect(Validators.username('ab'), isNotNull);
      expect(Validators.username('has space'), isNotNull);
      expect(Validators.username('alex_makes.1'), isNull);
    });
    test('email', () {
      expect(Validators.email(''), isNotNull);
      expect(Validators.email('nope'), isNotNull);
      expect(Validators.email(' you@example.com '), isNull);
    });
    test('password needs 8 characters, a letter and a number, 72 bytes at most', () {
      expect(Validators.password('short1'), isNotNull);
      expect(Validators.password('onlyletters'), isNotNull);
      expect(Validators.password('12345678'), isNotNull);
      expect(Validators.password('first-pass-1'), isNull);
      expect(Validators.password('${'a' * 72}1'), isNotNull);
    });
    test('confirmation', () {
      expect(Validators.confirmation('a', 'b'), isNotNull);
      expect(Validators.confirmation('a', 'a'), isNull);
    });
  });

  test('mergeMessages drops messages that are already shown', () {
    final current = [_message('a', 1), _message('b', 2)];
    final merged = mergeMessages(current, [_message('b', 2), _message('c', 3)]);
    expect(merged.map((m) => m.messageId), ['a', 'b', 'c']);
    expect(identical(mergeMessages(current, [_message('a', 1)]), current), isTrue);
  });

  test('relative time', () {
    final now = DateTime.utc(2026, 12, 19, 12);
    expect(formatRelativeTime(now.subtract(const Duration(seconds: 20)), now: now), 'just now');
    expect(formatRelativeTime(now.subtract(const Duration(minutes: 5)), now: now), '5m ago');
    expect(formatRelativeTime(now.subtract(const Duration(hours: 3)), now: now), '3h ago');
    expect(formatRelativeTime(now.subtract(const Duration(days: 9)), now: now), '1w ago');
  });
}
