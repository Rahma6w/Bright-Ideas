// Bright Ideas — Fichier source (frontend-mobile/lib/app.dart) de l'application Bright Ideas.
import 'package:flutter/material.dart';
import 'package:provider/provider.dart';

import 'config/app_theme.dart';
import 'screens/home_shell.dart';
import 'services/bright_ideas_api.dart';
import 'services/message_stream.dart';
import 'state/feed_controller.dart';
import 'state/post_sync.dart';
import 'state/saved_controller.dart';
import 'state/session_controller.dart';
import 'state/settings_controller.dart';
import 'widgets/dark_filter.dart';

// Classe BrightIdeasApp : gère l'affichage ou la logique associée.
class BrightIdeasApp extends StatelessWidget {
  const BrightIdeasApp({super.key, required this.api, required this.session, required this.feed, required this.saved, required this.settings, required this.stream});

  final BrightIdeasApi api;
  final SessionController session;
  final FeedController feed;
  final SavedController saved;
  final SettingsController settings;
  final MessageStream stream;

  @override
  // Méthode build : traite cette action ou construit l'interface.
  Widget build(BuildContext context) {
    return MultiProvider(
      providers: [
        Provider<BrightIdeasApi>.value(value: api),
        ChangeNotifierProvider<SessionController>.value(value: session),
        ChangeNotifierProvider<FeedController>.value(value: feed),
        ChangeNotifierProvider<SavedController>.value(value: saved),
        Provider<PostSync>.value(value: PostSync(feed, saved)),
        ChangeNotifierProvider<SettingsController>.value(value: settings),
        Provider<MessageStream>.value(value: stream),
      ],
      // The language and dark mode are applied to the whole app: changing them starts the screens again with the new texts.
      child: Consumer<SettingsController>(
        builder: (context, settings, _) => MaterialApp(
          key: ValueKey('${settings.language}-${settings.dark}'),
          title: 'Bright Ideas',
          debugShowCheckedModeBanner: false,
          theme: AppTheme.light,
          builder: (context, child) => DarkFilter(enabled: settings.dark, child: child ?? const SizedBox.shrink()),
          home: const HomeShell(),
        ),
      ),
    );
  }
}
