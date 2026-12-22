import 'package:flutter/material.dart';

import 'app.dart';
import 'data/account_repository.dart';
import 'data/api_client.dart';
import 'data/auth_repository.dart';

Future<void> main() async {
  // Nécessaire avant d'utiliser des plugins (ici : le dossier où sont stockés les cookies).
  WidgetsFlutterBinding.ensureInitialized();
  final apiClient = await ApiClient.create();
  runApp(
    BrightIdeasApp(
      repository: AuthRepository(apiClient),
      accountRepository: AccountRepository(apiClient),
    ),
  );
}
