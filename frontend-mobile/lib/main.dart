import 'package:flutter/material.dart';
import 'package:provider/provider.dart';

import 'screens/home_screen.dart';
import 'screens/login_screen.dart';
import 'screens/splash_screen.dart';
import 'services/api_client.dart';
import 'services/messaging_api.dart';
import 'services/token_store.dart';
import 'state/auth_controller.dart';
import 'theme/app_theme.dart';

void main() => runApp(const BrightIdeasApp());

class BrightIdeasApp extends StatefulWidget {
  const BrightIdeasApp({super.key});

  @override
  State<BrightIdeasApp> createState() => _BrightIdeasAppState();
}

class _BrightIdeasAppState extends State<BrightIdeasApp> {
  late final TokenStore _tokenStore = TokenStore();
  late final ApiClient _client = ApiClient(tokenStore: _tokenStore);
  late final AuthController _auth = AuthController(client: _client, tokenStore: _tokenStore);
  late final MessagingApi _messagingApi = MessagingApi(_client);
  final _navigatorKey = GlobalKey<NavigatorState>();

  @override
  void initState() {
    super.initState();
    _auth.addListener(_closeScreensWhenSignedOut);
    _auth.restore();
  }

  /// A rejected token can end the session while a chat is open: go back to the root, which shows the sign-in screen.
  void _closeScreensWhenSignedOut() {
    if (_auth.status == AuthStatus.signedOut) _navigatorKey.currentState?.popUntil((route) => route.isFirst);
  }

  @override
  void dispose() {
    _auth.removeListener(_closeScreensWhenSignedOut);
    _auth.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    return MultiProvider(
      providers: [
        ChangeNotifierProvider<AuthController>.value(value: _auth),
        Provider<MessagingApi>.value(value: _messagingApi),
      ],
      child: MaterialApp(
        navigatorKey: _navigatorKey,
        title: 'Bright Ideas',
        debugShowCheckedModeBanner: false,
        theme: buildTheme(),
        home: const _Root(),
      ),
    );
  }
}

/// Starting → splash, signed in → inbox, otherwise the sign-in screen (which leads to sign-up).
class _Root extends StatelessWidget {
  const _Root();

  @override
  Widget build(BuildContext context) {
    final auth = context.watch<AuthController>();
    switch (auth.status) {
      case AuthStatus.starting:
        return const SplashScreen();
      case AuthStatus.signedIn:
        // The key gives a different member a fresh inbox.
        return HomeScreen(key: ValueKey(auth.user?.userId));
      case AuthStatus.signedOut:
        return const LoginScreen();
    }
  }
}
