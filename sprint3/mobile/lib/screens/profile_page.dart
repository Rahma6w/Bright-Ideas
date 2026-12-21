import 'package:flutter/material.dart';

import '../data/fallback_data.dart';
import '../models/workshop_models.dart';
import '../services/api_service.dart';
import '../widgets/activity_feed.dart';
import '../widgets/edit_profile_sheet.dart';
import '../widgets/profile_sections.dart';
import '../widgets/report_dialog.dart';
import '../widgets/workbench.dart';
import 'reputation_page.dart';

class ProfilePage extends StatefulWidget {
  const ProfilePage({
    super.key,
    this.accessToken,
    this.currentUserId,
    this.profileUserId,
  });

  final String? accessToken;
  final String? currentUserId;
  final String? profileUserId;

  @override
  State<ProfilePage> createState() => _ProfilePageState();
}

class _ProfilePageState extends State<ProfilePage> {
  final ApiService _api = ApiService();
  UserProfile _profile = fallbackProfile();
  List<ProjectItem> _projects = fallbackProjects();
  List<PostItem> _posts = fallbackPosts();
  bool _loading = true;
  bool _connected = false;
  String _activeTab = 'posts';

  @override
  void initState() {
    super.initState();
    _load();
  }

  Future<void> _load() async {
    try {
      final results = await Future.wait([
        _api.getProfile(userId: widget.profileUserId),
        _api.getProjects(userId: widget.profileUserId),
        _api.getPosts(userId: widget.profileUserId),
      ]);
      if (!mounted) return;
      setState(() {
        _profile = results[0] as UserProfile;
        _projects = results[1] as List<ProjectItem>;
        _posts = results[2] as List<PostItem>;
        _connected = true;
      });
    } catch (_) {
      if (!mounted) return;
      setState(() => _connected = false);
    } finally {
      if (mounted) setState(() => _loading = false);
    }
  }

  Future<void> _saveProfile(String name, String bio, String location) async {
    if (widget.profileUserId != null) {
      final token = widget.accessToken;
      if (token == null || token.trim().isEmpty) {
        throw StateError('Sign in before editing your profile.');
      }
      await _api.updateMyProfile(
        accessToken: token,
        name: name,
        bio: bio,
        location: location,
      );
      if (!mounted) return;
      setState(() => _profile = _profile.copyWith(
            name: name,
            bio: bio,
            location: location,
          ));
      return;
    }

    final legacyId = int.tryParse(_profile.id) ?? 1;
    final saved = await _api.updateProfile(legacyId, name, bio, location);
    if (!mounted) return;
    setState(() => _profile = saved);
  }

  @override
  Widget build(BuildContext context) {
    if (_loading) {
      return const Scaffold(
        body: Center(
          child: Column(
            mainAxisSize: MainAxisSize.min,
            children: [
              CircularProgressIndicator(),
              SizedBox(height: 16),
              Text('Loading Workshop...'),
            ],
          ),
        ),
      );
    }

    return Scaffold(
      appBar: AppBar(
        backgroundColor: const Color(0xFFF3EFE9),
        elevation: 0,
        scrolledUnderElevation: 0,
        title: Row(
          children: [
            Container(
              width: 8,
              height: 8,
              decoration: BoxDecoration(
                color: _connected
                    ? const Color(0xFF10B981)
                    : const Color(0xFFF59E0B),
                shape: BoxShape.circle,
              ),
            ),
            const SizedBox(width: 8),
            const Text(
              'Workshop',
              style: TextStyle(fontSize: 14, color: Color(0xFF78736D)),
            ),
          ],
        ),
        actions: [
          Padding(
            padding: const EdgeInsets.only(right: 16),
            child: Center(
              child: Text(
                '${_profile.credits} credits',
                style: const TextStyle(
                  fontWeight: FontWeight.w700,
                  color: Color(0xFF181818),
                ),
              ),
            ),
          ),
        ],
      ),
      body: RefreshIndicator(
        onRefresh: _load,
        child: ListView(
          padding: const EdgeInsets.fromLTRB(16, 8, 16, 24),
          children: [
            const HeroBanner(),
            const SizedBox(height: 14),
            ProfileCard(
              profile: _profile,
              onEdit: widget.profileUserId == null ||
                      widget.profileUserId == widget.currentUserId
                  ? _showEditSheet
                  : null,
              canReport: widget.profileUserId != null &&
                  widget.profileUserId != widget.currentUserId,
              onReport: () => showReportDialog(
                context,
                targetType: 'PROFILE',
                targetId: _profile.id,
                targetLabel: '@${_profile.username}',
                accessToken: widget.accessToken,
              ),
            ),
            const SizedBox(height: 12),
            Card(
              color: const Color(0xFFFAF8F5),
              child: ListTile(
                leading: const CircleAvatar(
                  backgroundColor: Color(0xFFE9E2D8),
                  child: Icon(Icons.workspace_premium_outlined),
                ),
                title: const Text('Reputation & badges'),
                subtitle: const Text('See your community achievements'),
                trailing: const Icon(Icons.chevron_right),
                onTap: () => Navigator.of(context).push(
                  MaterialPageRoute<void>(
                    builder: (_) =>
                        ReputationPage(accessToken: widget.accessToken),
                  ),
                ),
              ),
            ),
            const SizedBox(height: 20),
            Workbench(projects: _projects),
            const SizedBox(height: 20),
            ActivityFeed(
              profile: _profile,
              posts: _posts,
              activeTab: _activeTab,
              onTabChanged: (tab) => setState(() => _activeTab = tab),
              accessToken: widget.accessToken,
              currentUserId: widget.currentUserId,
            ),
          ],
        ),
      ),
      bottomNavigationBar: NavigationBar(
        height: 64,
        backgroundColor: const Color(0xFFF8F5F0),
        selectedIndex: 2,
        indicatorColor: const Color(0xFFE3DED6),
        destinations: const [
          NavigationDestination(icon: Icon(Icons.home_outlined), label: 'Home'),
          NavigationDestination(
            icon: Icon(Icons.explore_outlined),
            label: 'Explore',
          ),
          NavigationDestination(
            icon: Icon(Icons.person_outline),
            label: 'Profile',
          ),
        ],
      ),
    );
  }

  void _showEditSheet() {
    showModalBottomSheet<void>(
      context: context,
      isScrollControlled: true,
      backgroundColor: Colors.white,
      shape: const RoundedRectangleBorder(
        borderRadius: BorderRadius.vertical(top: Radius.circular(18)),
      ),
      builder: (context) => EditProfileSheet(
        profile: _profile,
        onSave: _saveProfile,
      ),
    );
  }
}
