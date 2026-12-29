// Bright Ideas — Fichier source (frontend-mobile/lib/main.dart) de l'application Bright Ideas.
import 'package:flutter/material.dart';

import 'app.dart';
import 'config/app_config.dart';
import 'services/api_client.dart';
import 'services/bright_ideas_api.dart';
import 'services/message_stream.dart';
import 'services/token_store.dart';
import 'state/feed_controller.dart';
import 'state/saved_controller.dart';
import 'state/session_controller.dart';
import 'state/settings_controller.dart';

// Méthode main : traite cette action ou construit l'interface.
void main() {
  WidgetsFlutterBinding.ensureInitialized();

  // Wiring, from the bottom up: storage -> HTTP client -> API methods -> state used by the screens.
  final tokens = PreferencesTokenStore();
  final client = ApiClient(baseUrl: AppConfig.apiUrl, tokens: tokens);
  final api = BrightIdeasApi(client);
  final session = SessionController(api, tokens);
  final feed = FeedController(api);
  final saved = SavedController(api);
  final settings = SettingsController();
  final stream = MessageStream(api);

  // The server dropped our token: become a guest.
  client.onUnauthorized = session.handleExpiredToken;

  // Signing in or out changes what the feed shows (your reaction, your saved ideas): load it again.
  String? lastUserId;
  session.addListener(() {
    final userId = session.user?.userId;
    if (userId != lastUserId) {
      lastUserId = userId;
      feed.load();
      if (userId == null) {
        saved.reset();
        stream.stop();
      } else {
        saved.load();
        stream.start();
      }
    }
  });

  runApp(BrightIdeasApp(api: api, session: session, feed: feed, saved: saved, settings: settings, stream: stream));
  settings.load();
  feed.load();
  session.restore();
}
