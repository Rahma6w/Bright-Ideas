import 'package:flutter/material.dart';

import 'dev_session.dart';
import 'screens/idea_form_screen.dart';
import 'theme.dart';
import 'widgets/app_widgets.dart';

void main() {
  WidgetsFlutterBinding.ensureInitialized();
  runApp(const BrightIdeasApp());
}

class BrightIdeasApp extends StatelessWidget {
  const BrightIdeasApp({super.key});

  @override
  Widget build(BuildContext context) {
    return MaterialApp(
      title: 'Bright Ideas',
      debugShowCheckedModeBanner: false,
      theme: buildTheme(),
      home: const CreateIdeaPage(),
    );
  }
}

/// Only the Create idea page (Figma frame 04). The merged app will put IdeaFormScreen in the "+" tab.
class CreateIdeaPage extends StatefulWidget {
  const CreateIdeaPage({super.key});

  @override
  State<CreateIdeaPage> createState() => _CreateIdeaPageState();
}

class _CreateIdeaPageState extends State<CreateIdeaPage> {
  late final Future<String?> login = DevSession.start(); // TEST ONLY

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        backgroundColor: AppColors.bg,
        surfaceTintColor: AppColors.bg,
        elevation: 0,
        leading: const Icon(Icons.menu, color: AppColors.heading),
        actions: [
          Padding(
            padding: const EdgeInsets.only(right: 14),
            child: Center(
              child: Container(
                padding: const EdgeInsets.symmetric(horizontal: 16, vertical: 8),
                decoration: BoxDecoration(
                  color: Colors.white,
                  borderRadius: BorderRadius.circular(999),
                  border: Border.all(color: AppColors.borderStrong),
                ),
                child: const Text('Inbox', style: TextStyle(fontWeight: FontWeight.w700, color: AppColors.heading, fontSize: 13.5)),
              ),
            ),
          ),
        ],
      ),
      body: SafeArea(
        child: FutureBuilder<String?>(
          future: login,
          builder: (BuildContext context, AsyncSnapshot<String?> snapshot) {
            if (snapshot.connectionState != ConnectionState.done) return const Spinner();
            final String? problem = snapshot.data;
            if (problem != null) return EmptyState(title: 'Test login needed', message: problem);
            return IdeaFormScreen(onDone: (_) {});
          },
        ),
      ),
    );
  }
}
