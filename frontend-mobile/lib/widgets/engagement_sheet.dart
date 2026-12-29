// Bright Ideas — Widget Flutter réutilisable (engagement_sheet) de l'interface mobile.
import 'package:flutter/material.dart';
import 'package:provider/provider.dart';

import '../config/app_theme.dart';
import '../config/strings.dart';
import '../services/api_client.dart';
import '../services/bright_ideas_api.dart';
import 'avatar.dart';
import 'state_messages.dart';

/// Who reacted to an idea, and who sent it gifts.
Future<void> showEngagementSheet(BuildContext context, String postId) {
  return showModalBottomSheet<void>(
    context: context,
    isScrollControlled: true,
    backgroundColor: AppColors.bg,
    builder: (_) => DraggableScrollableSheet(
      expand: false,
      initialChildSize: 0.6,
      maxChildSize: 0.9,
      builder: (_, controller) => _EngagementBody(postId: postId, scroll: controller),
    ),
  );
}

// Classe _EngagementBody : gère l'affichage ou la logique associée.
class _EngagementBody extends StatefulWidget {
  const _EngagementBody({required this.postId, required this.scroll});
  final String postId;
  final ScrollController scroll;

  @override
  State<_EngagementBody> createState() => _EngagementBodyState();
}

// Classe _EngagementBodyState : gère l'affichage ou la logique associée.
class _EngagementBodyState extends State<_EngagementBody> {
  List<Map<String, dynamic>>? _reactors;
  List<Map<String, dynamic>>? _givers;
  String? _error;
  bool _showGifts = false;

  @override
  // Méthode initState : traite cette action ou construit l'interface.
  void initState() {
    super.initState();
    _load();
  }

  // Méthode _load : traite cette action ou construit l'interface.
  Future<void> _load() async {
    final api = context.read<BrightIdeasApi>();
    try {
      final reactors = await api.reactors(widget.postId);
      final givers = await api.giftGivers(widget.postId);
      if (mounted) setState(() {
        _reactors = reactors;
        _givers = givers;
      });
    } on ApiException catch (problem) {
      if (mounted) setState(() => _error = problem.message);
    }
  }

  // Méthode _label : traite cette action ou construit l'interface.
  String _label(Map<String, dynamic> row) {
    final label = '${row['label']}';
    if (_showGifts) return label[0] + label.substring(1).toLowerCase();
    return label == 'FIRE' ? '🔥 ${tr('Fire')}' : '🧊 ${tr('Ice')}';
  }

  @override
  // Méthode build : traite cette action ou construit l'interface.
  Widget build(BuildContext context) {
    final rows = _showGifts ? _givers : _reactors;
    return Column(
      children: [
        Padding(
          padding: const EdgeInsets.fromLTRB(16, 16, 16, 8),
          child: SegmentedButton<bool>(
            segments: [
              ButtonSegment<bool>(value: false, label: Text('${tr('Reactions')}${_reactors == null ? '' : ' (${_reactors!.length})'}')),
              ButtonSegment<bool>(value: true, label: Text('${tr('Gift givers')}${_givers == null ? '' : ' (${_givers!.length})'}')),
            ],
            selected: {_showGifts},
            onSelectionChanged: (value) => setState(() => _showGifts = value.first),
          ),
        ),
        Expanded(
          child: _error != null
              ? Padding(padding: const EdgeInsets.all(16), child: ErrorMessage(message: _error!, onRetry: _load))
              : rows == null
                  ? const Loading()
                  : rows.isEmpty
                      ? Center(child: Text(_showGifts ? tr('No gifts yet.') : tr('No reactions yet.'), style: const TextStyle(color: AppColors.muted)))
                      : ListView(
                          controller: widget.scroll,
                          children: [
                            for (final row in rows)
                              ListTile(
                                leading: Avatar(name: '${(row['user'] as Map)['name']}', url: (row['user'] as Map)['avatarUrl'] as String?),
                                title: Text('${(row['user'] as Map)['name']}', style: const TextStyle(fontWeight: FontWeight.w700)),
                                subtitle: Text('@${(row['user'] as Map)['username']}${row['note'] != null ? ' · “${row['note']}”' : ''}'),
                                trailing: Text(_label(row)),
                              ),
                          ],
                        ),
        ),
      ],
    );
  }
}
