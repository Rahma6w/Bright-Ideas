import 'package:bright_ideas/data/admin_repository.dart';
import 'package:bright_ideas/data/api_client.dart';
import 'package:bright_ideas/data/auth_repository.dart';
import 'package:bright_ideas/data/models/admin_publication.dart';
import 'package:bright_ideas/screens/admin_home_screen.dart';
import 'package:bright_ideas/screens/admin_publication_detail_screen.dart';
import 'package:bright_ideas/state/auth_controller.dart';
import 'package:flutter/material.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:provider/provider.dart';

import 'fake_api_admin.dart';

/// Faux AdminRepository : renvoie une publication préparée et enregistre les actions de modération.
class FakeAdminRepository implements AdminRepository {
  AdminPublication item = const AdminPublication(
    id: '1',
    title: 'A park bench',
    description: 'The full description of the idea.',
    category: 'Community',
    visibility: 'PUBLIC',
    authorName: 'Alex Morgan',
    hidden: false,
  );
  final List<String> actions = [];
  ApiException? error;

  @override
  Future<AdminPublication> getPublication(String id) async => item;

  @override
  Future<AdminPublication> hidePublication(String id) async {
    actions.add('hide $id');
    if (error != null) throw error!;
    return item = const AdminPublication(id: '1', title: 'A park bench', hidden: true, authorName: 'Alex Morgan');
  }

  @override
  Future<AdminPublication> restorePublication(String id) async {
    actions.add('restore $id');
    return item = const AdminPublication(id: '1', title: 'A park bench', hidden: false, authorName: 'Alex Morgan');
  }

  @override
  dynamic noSuchMethod(Invocation invocation) => super.noSuchMethod(invocation);
}

Future<AuthController> signedIn(String role) async {
  final api = FakeApi()
    ..postResponses['/api/auth/login'] = {
      'id': '1',
      'fullName': 'Test User',
      'email': 'test@example.com',
      'role': role,
    };
  final controller = AuthController(AuthRepository(api));
  await controller.signIn(email: 'test@example.com', password: 'secret-pass-1');
  return controller;
}

void main() {
  testWidgets('publication detail: hiding asks for confirmation, then hides', (tester) async {
    tester.view.physicalSize = const Size(800, 1800);
    tester.view.devicePixelRatio = 1;
    addTearDown(tester.view.reset);
    final repository = FakeAdminRepository();
    await tester.pumpWidget(
      Provider<AdminRepository>.value(
        value: repository,
        child: const MaterialApp(home: AdminPublicationDetailScreen(publicationId: '1')),
      ),
    );
    await tester.pumpAndSettle();
    expect(find.text('The full description of the idea.'), findsOneWidget);
    expect(find.text('Alex Morgan'), findsOneWidget);

    await tester.tap(find.text('Hide publication'));
    await tester.pumpAndSettle();
    expect(find.text('Hide “A park bench”?'), findsOneWidget);
    expect(repository.actions, isEmpty);

    await tester.tap(find.text('Cancel'));
    await tester.pumpAndSettle();
    expect(repository.actions, isEmpty);

    await tester.tap(find.text('Hide publication'));
    await tester.pumpAndSettle();
    await tester.tap(find.widgetWithText(TextButton, 'Hide publication'));
    await tester.pumpAndSettle();

    expect(repository.actions, ['hide 1']);
    expect(find.text('Publication hidden.'), findsOneWidget);
    expect(find.text('Restore publication'), findsOneWidget);
  });

  testWidgets('publication detail: restoring asks for confirmation, then restores', (tester) async {
    tester.view.physicalSize = const Size(800, 1800);
    tester.view.devicePixelRatio = 1;
    addTearDown(tester.view.reset);
    final repository = FakeAdminRepository()
      ..item = const AdminPublication(id: '1', title: 'A park bench', hidden: true, authorName: 'Alex Morgan');
    await tester.pumpWidget(
      Provider<AdminRepository>.value(
        value: repository,
        child: const MaterialApp(home: AdminPublicationDetailScreen(publicationId: '1')),
      ),
    );
    await tester.pumpAndSettle();

    await tester.tap(find.text('Restore publication'));
    await tester.pumpAndSettle();
    expect(repository.actions, isEmpty);
    await tester.tap(find.widgetWithText(TextButton, 'Restore publication'));
    await tester.pumpAndSettle();

    expect(repository.actions, ['restore 1']);
    expect(find.text('Publication restored.'), findsOneWidget);
  });

  testWidgets('publication detail: shows the error when moderation fails', (tester) async {
    tester.view.physicalSize = const Size(800, 1800);
    tester.view.devicePixelRatio = 1;
    addTearDown(tester.view.reset);
    final repository = FakeAdminRepository()..error = const ApiException('Publication not found.', statusCode: 404);
    await tester.pumpWidget(
      Provider<AdminRepository>.value(
        value: repository,
        child: const MaterialApp(home: AdminPublicationDetailScreen(publicationId: '1')),
      ),
    );
    await tester.pumpAndSettle();
    await tester.tap(find.text('Hide publication'));
    await tester.pumpAndSettle();
    await tester.tap(find.widgetWithText(TextButton, 'Hide publication'));
    await tester.pumpAndSettle();

    expect(find.text('Publication not found.'), findsOneWidget);
  });

  testWidgets('admin home: an administrator reaches users and publications', (tester) async {
    final auth = await signedIn('ADMIN');
    await tester.pumpWidget(
      Provider<AuthController>.value(
        value: auth,
        child: MaterialApp(
          home: const AdminHomeScreen(),
          onGenerateRoute: (settings) =>
              MaterialPageRoute<void>(settings: settings, builder: (_) => Text('route ${settings.name}')),
        ),
      ),
    );
    expect(find.text('Users'), findsOneWidget);
    expect(find.text('Publications'), findsOneWidget);

    await tester.tap(find.text('Publications'));
    await tester.pumpAndSettle();
    expect(find.text('route /admin/publications'), findsOneWidget);
  });

  testWidgets('admin home: a member is refused', (tester) async {
    final auth = await signedIn('MEMBER');
    await tester.pumpWidget(
      Provider<AuthController>.value(value: auth, child: const MaterialApp(home: AdminHomeScreen())),
    );
    expect(find.text('This area is for administrators.'), findsOneWidget);
    expect(find.text('Users'), findsNothing);
  });
}
