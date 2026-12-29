// Bright Ideas — Écran Flutter (home_shell) de l'application mobile Android.
import 'package:flutter/material.dart';
import 'package:provider/provider.dart';

import '../config/app_theme.dart';
import '../services/bright_ideas_api.dart';
import '../config/strings.dart';
import '../state/session_controller.dart';
import 'feed_screen.dart';
import 'admin_screen.dart';
import 'credits_screen.dart';
import 'gift_shop_screen.dart';
import 'idea_form_screen.dart';
import 'inbox_screen.dart';
import 'login_screen.dart';
import 'reputation_screen.dart';
import 'settings_screen.dart';
import 'team_space_screen.dart';
import 'profile_tab.dart';
import 'saved_screen.dart';

/// The frame of the app: five tabs like the Figma bottom bar (Home, Saved, +, Chat, You) and a menu drawer.
class HomeShell extends StatefulWidget {
  const HomeShell({super.key});

  @override
  State<HomeShell> createState() => _HomeShellState();
}

// Classe _HomeShellState : gère l'affichage ou la logique associée.
class _HomeShellState extends State<HomeShell> {
  int _index = 0;

  // Méthode _select : traite cette action ou construit l'interface.
  Future<void> _select(int value) async {
    if (value != 2) {
      setState(() => _index = value);
      return;
    }
    // The + button: creating an idea needs a member.
    final session = context.read<SessionController>();
    final navigator = Navigator.of(context);
    if (!await session.ensureSignedIn()) {
      navigator.push(MaterialPageRoute<void>(builder: (_) => const LoginScreen()));
      return;
    }
    navigator.push(MaterialPageRoute<void>(builder: (_) => const IdeaFormScreen()));
  }

  @override
  // Méthode build : traite cette action ou construit l'interface.
  Widget build(BuildContext context) {
    return Scaffold(
      drawer: const _MenuDrawer(),
      body: IndexedStack(
        index: _index,
        children: const [
          FeedScreen(),
          SavedScreen(),
          SizedBox.shrink(), // the + button opens the idea form instead of a tab
          InboxScreen(),
          ProfileTab(),
        ],
      ),
      bottomNavigationBar: _BottomBar(index: _index, onSelect: _select),
    );
  }
}

// Classe _BottomBar : gère l'affichage ou la logique associée.
class _BottomBar extends StatelessWidget {
  const _BottomBar({required this.index, required this.onSelect});

  final int index;
  final ValueChanged<int> onSelect;

  @override
  // Méthode build : traite cette action ou construit l'interface.
  Widget build(BuildContext context) {
    return Container(
      decoration: const BoxDecoration(color: AppColors.surface, border: Border(top: BorderSide(color: AppColors.border))),
      child: SafeArea(
        top: false,
        child: SizedBox(
          height: 64,
          child: Row(
            children: [
              _Tab(label: tr('Home'), icon: Icons.home_outlined, selected: index == 0, onTap: () => onSelect(0)),
              _Tab(label: tr('Saved'), icon: Icons.bookmark_border, selected: index == 1, onTap: () => onSelect(1)),
              Expanded(
                child: Center(
                  child: Semantics(
                    button: true,
                    label: tr('Share an idea'),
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
              _Tab(label: tr('Chat'), icon: Icons.chat_bubble_outline, selected: index == 3, onTap: () => onSelect(3)),
              _Tab(label: tr('You'), icon: Icons.person_outline, selected: index == 4, onTap: () => onSelect(4)),
            ],
          ),
        ),
      ),
    );
  }
}

// Classe _Tab : gère l'affichage ou la logique associée.
class _Tab extends StatelessWidget {
  const _Tab({required this.label, required this.icon, required this.selected, required this.onTap});

  final String label;
  final IconData icon;
  final bool selected;
  final VoidCallback onTap;

  @override
  // Méthode build : traite cette action ou construit l'interface.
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

// Classe _MenuDrawer : gère l'affichage ou la logique associée.
class _MenuDrawer extends StatelessWidget {
  const _MenuDrawer();

  @override
  // Méthode build : traite cette action ou construit l'interface.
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
              session.user == null ? tr('Browsing as a guest') : '@${session.user!.username}',
              style: const TextStyle(color: AppColors.muted),
            ),
            const SizedBox(height: 24),
            if (session.user == null)
              ListTile(
                leading: const Icon(Icons.login),
                title: Text(tr('Sign in')),
                onTap: () {
                  Navigator.of(context).pop();
                  Navigator.of(context).push(MaterialPageRoute<void>(builder: (_) => const LoginScreen()));
                },
              )
            else ...[
              _item(context, Icons.groups_outlined, tr('Team space'), const TeamSpaceScreen()),
              FutureBuilder<int>(
                // Asked again each time the menu opens: new badges since you last looked.
                future: context.read<BrightIdeasApi>().unreadBadgeCount().catchError((_) => 0),
                builder: (context, snapshot) {
                  final fresh = snapshot.data ?? 0;
                  return ListTile(
                    leading: const Icon(Icons.military_tech_outlined),
                    title: Text(tr('Reputation and badges')),
                    trailing: fresh > 0
                        ? CircleAvatar(radius: 11, backgroundColor: AppColors.primary, child: Text('$fresh', style: const TextStyle(color: Colors.white, fontSize: 12)))
                        : null,
                    onTap: () {
                      Navigator.of(context).pop();
                      Navigator.of(context).push(MaterialPageRoute<void>(builder: (_) => const ReputationScreen()));
                    },
                  );
                },
              ),
              _item(context, Icons.bolt_outlined, tr('Sparks'), const CreditsScreen()),
              _item(context, Icons.card_giftcard, tr('Gift shop'), const GiftShopScreen()),
              if (session.user!.role == 'ADMIN') _item(context, Icons.shield_outlined, tr('Staff tools'), const AdminScreen()),
            ],
            _item(context, Icons.settings_outlined, tr('Settings'), const SettingsScreen()),
            if (session.user != null)
              ListTile(
                leading: const Icon(Icons.logout),
                title: Text(tr('Sign out')),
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

// Méthode _item : traite cette action ou construit l'interface.
Widget _item(BuildContext context, IconData icon, String title, Widget screen) {
  return ListTile(
    leading: Icon(icon),
    title: Text(title),
    onTap: () {
      Navigator.of(context).pop();
      Navigator.of(context).push(MaterialPageRoute<void>(builder: (_) => screen));
    },
  );
}
