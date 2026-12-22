import 'package:flutter/material.dart';
import 'package:provider/provider.dart';

import 'core/routes.dart';
import 'core/theme.dart';
import 'data/account_repository.dart';
import 'data/auth_repository.dart';
import 'screens/delete_account_screen.dart';
import 'screens/forgot_password_screen.dart';
import 'screens/home_screen.dart';
import 'screens/login_screen.dart';
import 'screens/register_screen.dart';
import 'screens/reset_password_screen.dart';
import 'screens/startup_screen.dart';
import 'state/auth_controller.dart';

/// Racine de l'application : fournit les objets partagés (Provider) et déclare la navigation.
class BrightIdeasApp extends StatelessWidget {
  const BrightIdeasApp({super.key, required this.repository, required this.accountRepository});

  final AuthRepository repository;
  final AccountRepository accountRepository;

  @override
  Widget build(BuildContext context) {
    return MultiProvider(
      providers: [
        Provider<AuthRepository>.value(value: repository),
        Provider<AuthController>(create: (_) => AuthController(repository)),
        Provider<AccountRepository>.value(value: accountRepository),
      ],
      child: MaterialApp(
        title: 'Bright Ideas',
        debugShowCheckedModeBanner: false,
        theme: AppTheme.light(),
        initialRoute: AppRoutes.startup,
        onGenerateRoute: _onGenerateRoute,
      ),
    );
  }

  Route<dynamic> _onGenerateRoute(RouteSettings settings) {
    final Widget page = switch (settings.name) {
      AppRoutes.login => LoginScreen(arguments: settings.arguments as LoginArguments?),
      AppRoutes.register => const RegisterScreen(),
      AppRoutes.forgotPassword => const ForgotPasswordScreen(),
      AppRoutes.resetPassword => const ResetPasswordScreen(),
      AppRoutes.home => const HomeScreen(),
      AppRoutes.deleteAccount => const DeleteAccountScreen(),
      _ => const StartupScreen(),
    };
    // Fondu rapide : le passage Sign in / Create account ressemble à un changement d'onglet.
    return PageRouteBuilder<void>(
      settings: settings,
      transitionDuration: const Duration(milliseconds: 150),
      reverseTransitionDuration: const Duration(milliseconds: 150),
      pageBuilder: (context, animation, secondaryAnimation) => page,
      transitionsBuilder: (context, animation, secondaryAnimation, child) =>
          FadeTransition(opacity: animation, child: child),
    );
  }
}
