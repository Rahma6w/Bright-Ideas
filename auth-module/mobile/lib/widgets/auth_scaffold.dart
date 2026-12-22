import 'package:flutter/material.dart';

/// Fond beige commun à tous les écrans : la carte est centrée, avec des marges
/// proportionnelles à la largeur (environ 6 %) et une largeur maximale sur grand écran.
class AuthScaffold extends StatelessWidget {
  const AuthScaffold({super.key, required this.child});

  final Widget child;

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      body: SafeArea(
        child: LayoutBuilder(
          builder: (context, constraints) {
            final margin = (constraints.maxWidth * 0.06).clamp(16.0, 28.0).toDouble();
            return SingleChildScrollView(
              keyboardDismissBehavior: ScrollViewKeyboardDismissBehavior.onDrag,
              padding: EdgeInsets.all(margin),
              child: Center(
                child: ConstrainedBox(
                  constraints: const BoxConstraints(maxWidth: 480),
                  child: child,
                ),
              ),
            );
          },
        ),
      ),
    );
  }
}
