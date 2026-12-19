import 'package:flutter/material.dart';
import 'package:provider/provider.dart';

import '../config/app_theme.dart';
import '../state/session_controller.dart';
import 'feed_screen.dart';
import 'login_screen.dart';
import 'placeholder_screen.dart';
import 'profile_tab.dart';
import 'saved_screen.dart';

/// The frame of the app: five tabs like the Figma bottom bar (Home, Saved, +, Chat, You) and a menu drawer.
class HomeShell extends StatefulWidget {
  const HomeShell({super.key});

  @override
  State<HomeShell> createState() => _HomeShellState();
}

class _HomeShellState extends State<HomeShell> {
  int _index = 0;

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      drawer: const _MenuDrawer(),
      body: IndexedStack(
        index: _index,
        children: const [
          FeedScreen(),
          SavedScreen(),
          PlaceholderScreen(title: 'Share an idea', text: 'Creating ideas from the phone comes in a later sprint.', icon: Icons.add_circle_outline),
          PlaceholderScreen(title: 'Chat', text: 'Messages arrive in a later sprint.', icon: Icons.chat_bubble_outline),
          ProfileTab(),
        ],
      ),
      bottomNavigationBar: _BottomBar(index: _index, onSelect: (value) => setState(() => _index = value)),
    );
  }
}

class _BottomBar extends StatelessWidget {
  const _BottomBar({required this.index, required this.onSelect});

  final int index;
  final ValueChanged<int> onSelect;

  @override
  Widget build(BuildContext context) {
    return Container(
      decoration: const BoxDecoration(color: AppColors.surface, border: Border(top: BorderSide(color: AppColors.border))),
      child: SafeArea(
        top: false,
        child: SizedBox(
          height: 64,
          child: Row(
            children: [
              _Tab(label: 'Home', icon: Icons.home_outlined, selected: index == 0, onTap: () => onSelect(0)),
              _Tab(label: 'Saved', icon: Icons.bookmark_border, selected: index == 1, onTap: () => onSelect(1)),
              Expanded(
                child: Center(
                  child: Semantics(
                    button: true,
                    label: 'Share an idea',
                    child: Material(
                      color: AppColors.primary,
                      shape: const CircleBorder(),
                      child: InkWell(
                        customBorder: const CircleBorder(),
                        onTap: () => onSelect(2),
                        child: const SizedBox(width: 52, height: 52, child: Icon(Icons.add, color: Colors.white, size: 28)),
                      ),
                    ),
                  ),
                ),
              ),
              _Tab(label: 'Chat', icon: Icons.chat_bubble_outline, selected: index == 3, onTap: () => onSelect(3)),
              _Tab(label: 'You', icon: Icons.person_outline, selected: index == 4, onTap: () => onSelect(4)),
            ],
          ),
        ),
      ),
    );
  }
}

class _Tab extends StatelessWidget {
  const _Tab({required this.label, required this.icon, required this.selected, required this.onTap});

  final String label;
  final IconData icon;
  final bool selected;
  final VoidCallback onTap;

  @override
  Widget build(BuildContext context) {
    final color = selected ? AppColors.primary : AppColors.muted;
    return Expanded(
      child: InkWell(
        onTap: onTap,
        child: Column(
          mainAxisAlignment: MainAxisAlignment.center,
          children: [
            Icon(icon, size: 22, color: color),
            const SizedBox(height: 3),
            Text(label, style: TextStyle(color: color, fontWeight: selected ? FontWeight.w700 : FontWeight.w400, fontSize: 12)),
          ],
        ),
      ),
    );
  }
}

class _MenuDrawer extends StatelessWidget {
  const _MenuDrawer();

  @override
  Widget build(BuildContext context) {
    final session = context.watch<SessionController>();
    return Drawer(
      backgroundColor: AppColors.bg,
      child: SafeArea(
        child: ListView(
          padding: const EdgeInsets.all(20),
          children: [
            const Text('Bright Ideas', style: TextStyle(color: AppColors.heading, fontWeight: FontWeight.w700, fontSize: 24)),
            const SizedBox(height: 4),
            Text(
              session.user == null ? 'Browsing as a guest' : 'Signed in as @${session.user!.username}',
              style: const TextStyle(color: AppColors.muted),
            ),
            const SizedBox(height: 24),
            if (session.user == null)
              ListTile(
                leading: const Icon(Icons.login),
                title: const Text('Sign in'),
                onTap: () {
                  Navigator.of(context).pop();
                  Navigator.of(context).push(MaterialPageRoute<void>(builder: (_) => const LoginScreen()));
                },
              )
            else
              ListTile(
                leading: const Icon(Icons.logout),
                title: const Text('Sign out'),
                onTap: () {
                  Navigator.of(context).pop();
                  session.signOut();
                },
              ),
          ],
        ),
      ),
    );
  }
}
