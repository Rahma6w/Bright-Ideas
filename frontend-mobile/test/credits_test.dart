// Bright Ideas — Tests Flutter (credits_test) vérifiant le comportement mobile.
import 'package:flutter_test/flutter_test.dart';

import 'package:bright_ideas_mobile/models/credits.dart';
import 'package:bright_ideas_mobile/widgets/gift_tiers.dart';

void main() {
  test('formatSparks adds thousands separators', () {
    expect(formatSparks(0), '0');
    expect(formatSparks(200), '200');
    expect(formatSparks(10000), '10,000');
    expect(formatSparks(-1240), '-1,240');
  });

  test('formatDinars shows millimes with three decimals', () {
    expect(formatDinars(4990), '4.990 DT');
    expect(formatDinars(49990), '49.990 DT');
  });

  test('the summary reads the balance and the history', () {
    final summary = CreditSummary.fromJson({
      'balance': 4800,
      'freeGiftsLeftToday': 4,
      'history': [
        {'id': 'a', 'kind': 'GIFT_SENT', 'amount': -200, 'description': 'Campfire sent to Maya', 'createdAt': '2026-12-21T10:00:00Z'},
      ],
    });
    expect(summary.balance, 4800);
    expect(summary.history.single.amount, -200);
  });
}
