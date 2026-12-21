import 'package:bright_ideas/widgets/auth_card.dart';
import 'package:bright_ideas/widgets/password_field.dart';
import 'package:flutter/material.dart';
import 'package:flutter_test/flutter_test.dart';

void main() {
  testWidgets('AuthCard shows the title and both tabs', (tester) async {
    await tester.pumpWidget(
      const MaterialApp(
        home: Scaffold(
          body: SingleChildScrollView(
            child: AuthCard(selectedTab: AuthTab.signIn, child: SizedBox()),
          ),
        ),
      ),
    );

    expect(find.text('Good ideas start here.'), findsOneWidget);
    expect(find.text('Sign in'), findsOneWidget);
    expect(find.text('Create account'), findsOneWidget);
  });

  testWidgets('PasswordField hides the text until Show is tapped', (tester) async {
    final controller = TextEditingController();
    addTearDown(controller.dispose);
    await tester.pumpWidget(
      MaterialApp(
        home: Scaffold(body: PasswordField(label: 'Password', controller: controller)),
      ),
    );

    bool isObscured() => tester.widget<TextField>(find.byType(TextField)).obscureText;

    expect(isObscured(), isTrue);
    await tester.tap(find.text('Show'));
    await tester.pump();
    expect(isObscured(), isFalse);
    expect(find.text('Hide'), findsOneWidget);
  });
}
