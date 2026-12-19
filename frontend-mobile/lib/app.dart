import 'package:flutter/material.dart';
import 'package:provider/provider.dart';

import 'config/app_theme.dart';
import 'screens/home_shell.dart';
import 'services/bright_ideas_api.dart';
import 'state/feed_controller.dart';
import 'state/post_sync.dart';
import 'state/saved_controller.dart';
import 'state/session_controller.dart';

class BrightIdeasApp extends StatelessWidget {
  const BrightIdeasApp({super.key, required this.api, required this.session, required this.feed, required this.saved});

  final BrightIdeasApi api;
  final SessionController session;
  final FeedController feed;
  final SavedController saved;

  @override
  Widget build(BuildContext context) {
    return MultiProvider(
      providers: [
        Provider<BrightIdeasApi>.value(value: api),
        ChangeNotifierProvider<SessionController>.value(value: session),
        ChangeNotifierProvider<FeedController>.value(value: feed),
        ChangeNotifierProvider<SavedController>.value(value: saved),
        Provider<PostSync>.value(value: PostSync(feed, saved)),
      ],
      child: MaterialApp(
        title: 'Bright Ideas',
        debugShowCheckedModeBanner: false,
        theme: AppTheme.light,
        home: const HomeShell(),
      ),
    );
  }
}
