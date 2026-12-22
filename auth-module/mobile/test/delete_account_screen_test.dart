import 'package:bright_ideas/data/account_repository.dart';
import 'package:bright_ideas/data/api_client.dart';
import 'package:bright_ideas/data/auth_repository.dart';
import 'package:bright_ideas/screens/delete_account_screen.dart';
import 'package:bright_ideas/state/auth_controller.dart';
import 'package:flutter/material.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:provider/provider.dart';

import 'fake_api.dart';

/// Faux AccountRepository : enregistre les appels, ou lance l'erreur préparée.
class FakeAccountRepository implements AccountRepository {
  final List<(String, String)> calls = [];
  ApiException? error;

  @override
  Future<void> deleteAccount({required String password, required String confirmation}) async {
    calls.add((password, confirmation));
    if (error != null) throw error!;
  }
}

void main() {
  late FakeAccountRepository account;

  Future<void> pumpScreen(WidgetTester tester) async {
    // Écran haut : tous les champs et boutons sont visibles sans défiler.
    tester.view.physicalSize = const Size(800, 1800);
    tester.view.devicePixelRatio = 1;
    addTearDown(tester.view.reset);

    // Après la suppression, la session est introuvable : /api/auth/me répond 401.
    final api = FakeApi()..getError = const ApiException('You need to sign in.', statusCode: 401);
    account = FakeAccountRepository();
    await tester.pumpWidget(
      MultiProvider(
        providers: [
          Provider<AccountRepository>.value(value: account),
          Provider<AuthController>.value(value: AuthController(AuthRepository(api))),
        ],
        child: MaterialApp(
          home: const DeleteAccountScreen(),
          onGenerateRoute: (settings) =>
              MaterialPageRoute<void>(settings: settings, builder: (_) => Text('route ${settings.name}')),
        ),
      ),
    );
  }

  Future<void> fill(WidgetTester tester, {String password = '', String word = ''}) async {
    await tester.enterText(find.byType(TextFormField).at(0), password);
    await tester.enterText(find.byType(TextFormField).at(1), word);
  }

  testWidgets('asks for the password and the word, and deletes nothing when they are missing',
      (tester) async {
    await pumpScreen(tester);
    await tester.tap(find.text('Delete my account'));
    await tester.pump();

    expect(find.text('Enter your password.'), findsOneWidget);
    expect(find.text('Type DELETE to confirm.'), findsOneWidget);
    expect(find.byType(AlertDialog), findsNothing);
    expect(account.calls, isEmpty);
  });

  testWidgets('refuses a wrong confirmation word', (tester) async {
    await pumpScreen(tester);
    await fill(tester, password: 'secret-pass-1', word: 'REMOVE');
    await tester.tap(find.text('Delete my account'));
    await tester.pump();

    expect(find.text('Type DELETE to confirm.'), findsOneWidget);
    expect(find.byType(AlertDialog), findsNothing);
  });

  testWidgets('opens a final confirmation, and Cancel keeps the account', (tester) async {
    await pumpScreen(tester);
    await fill(tester, password: 'secret-pass-1', word: 'delete');
    await tester.tap(find.text('Delete my account'));
    await tester.pumpAndSettle();

    expect(find.text('Delete your account for good?'), findsOneWidget);
    expect(account.calls, isEmpty);

    await tester.tap(find.text('Cancel'));
    await tester.pumpAndSettle();
    expect(find.byType(AlertDialog), findsNothing);
    expect(account.calls, isEmpty);
  });

  testWidgets('deletes the account after the final confirmation and returns to sign in',
      (tester) async {
    await pumpScreen(tester);
    await fill(tester, password: 'secret-pass-1', word: 'delete');
    await tester.tap(find.text('Delete my account'));
    await tester.pumpAndSettle();
    await tester.tap(find.text('Delete account'));
    await tester.pumpAndSettle();

    expect(account.calls, [('secret-pass-1', 'delete')]);
    expect(find.text('route /login'), findsOneWidget);
  });

  testWidgets('shows a wrong password under the field and stays on the screen', (tester) async {
    await pumpScreen(tester);
    account.error = const ApiException(
      'Please check the highlighted fields.',
      statusCode: 400,
      fieldErrors: {'password': 'Incorrect password.'},
    );
    await fill(tester, password: 'wrong-pass-1', word: 'DELETE');
    await tester.tap(find.text('Delete my account'));
    await tester.pumpAndSettle();
    await tester.tap(find.text('Delete account'));
    await tester.pumpAndSettle();

    expect(find.text('Incorrect password.'), findsOneWidget);
    expect(find.text('route /login'), findsNothing);
  });

  testWidgets('shows other errors at the top of the form', (tester) async {
    await pumpScreen(tester);
    account.error = const ApiException('Too many attempts.', statusCode: 429);
    await fill(tester, password: 'secret-pass-1', word: 'DELETE');
    await tester.tap(find.text('Delete my account'));
    await tester.pumpAndSettle();
    await tester.tap(find.text('Delete account'));
    await tester.pumpAndSettle();

    expect(find.text('Too many attempts.'), findsOneWidget);
  });
}
