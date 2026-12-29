// Bright Ideas — Tests Flutter (format_test) vérifiant le comportement mobile.
import 'package:bright_ideas_mobile/utils/format.dart';
import 'package:flutter_test/flutter_test.dart';

void main() {
  final now = DateTime.utc(2026, 12, 17, 12);

  test('formatRelativeTime matches the web app', () {
    expect(formatRelativeTime(now.subtract(const Duration(seconds: 20)), now: now), 'just now');
    expect(formatRelativeTime(now.subtract(const Duration(minutes: 5)), now: now), '5m ago');
    expect(formatRelativeTime(now.subtract(const Duration(hours: 2)), now: now), '2h ago');
    expect(formatRelativeTime(now.subtract(const Duration(days: 3)), now: now), '3d ago');
    expect(formatRelativeTime(now.subtract(const Duration(days: 15)), now: now), '2w ago');
    expect(formatRelativeTime(now.subtract(const Duration(days: 120)), now: now), '4mo ago');
    expect(formatRelativeTime(now.subtract(const Duration(days: 800)), now: now), '2y ago');
  });

  test('pluralise and initialsOf', () {
    expect(pluralise(1, 'reply', 'replies'), '1 reply');
    expect(pluralise(3, 'reply', 'replies'), '3 replies');
    expect(initialsOf('Alex Morgan'), 'AM');
    expect(initialsOf('  '), '?');
  });
}
