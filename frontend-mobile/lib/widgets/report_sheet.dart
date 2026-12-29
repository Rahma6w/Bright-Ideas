import 'package:flutter/material.dart';
import 'package:provider/provider.dart';

import '../config/app_theme.dart';
import '../config/strings.dart';
import '../services/api_client.dart';
import '../services/bright_ideas_api.dart';

// Sprint 2 - Feuille modale Flutter pour signaler une idée ou un profil membre.
const List<List<String>> _reasons = [
  ['SPAM', 'Spam or misleading promotion'],
  ['HARASSMENT', 'Harassment or hate'],
  ['INAPPROPRIATE', 'Inappropriate content'],
  ['MISLEADING', 'False or misleading information'],
  ['OTHER', 'Something else'],
];

/// "Report idea" (or profile): pick a reason, add details if you want, and send it to the staff.
Future<void> showReportSheet(BuildContext context, {required bool isProfile, required String targetId}) {
  return showModalBottomSheet<void>(
    context: context,
    isScrollControlled: true,
    backgroundColor: AppColors.bg,
    builder: (_) => Padding(
      padding: EdgeInsets.only(bottom: MediaQuery.of(context).viewInsets.bottom),
      child: _ReportForm(isProfile: isProfile, targetId: targetId),
    ),
  );
}

// Classe _ReportForm : gère l'affichage ou la logique associée.
class _ReportForm extends StatefulWidget {
  const _ReportForm({required this.isProfile, required this.targetId});
  final bool isProfile;
  final String targetId;

  @override
  State<_ReportForm> createState() => _ReportFormState();
}

// Classe _ReportFormState : gère l'affichage ou la logique associée.
class _ReportFormState extends State<_ReportForm> {
  String _reason = 'SPAM';
  final _details = TextEditingController();
  String? _error;
  bool _busy = false;

  @override
  // Méthode dispose : traite cette action ou construit l'interface.
  void dispose() {
    _details.dispose();
    super.dispose();
  }

  // Méthode _send : traite cette action ou construit l'interface.
  Future<void> _send() async {
    final api = context.read<BrightIdeasApi>();
    final navigator = Navigator.of(context);
    final messenger = ScaffoldMessenger.of(context);
    setState(() {
      _busy = true;
      _error = null;
    });
    try {
      if (widget.isProfile) {
        await api.reportProfile(widget.targetId, _reason, _details.text);
      } else {
        await api.reportPost(widget.targetId, _reason, _details.text);
      }
      navigator.pop();
      messenger.showSnackBar(SnackBar(content: Text(tr('Thanks. Your report has been sent to the team.'))));
    } on ApiException catch (problem) {
      setState(() {
        _error = problem.errors['details'] ?? problem.errors['reason'] ?? problem.message;
        _busy = false;
      });
    }
  }

  @override
  // Méthode build : traite cette action ou construit l'interface.
  Widget build(BuildContext context) {
    return SafeArea(
      child: SingleChildScrollView(
        padding: const EdgeInsets.all(20),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Text(tr('Report idea'), style: const TextStyle(color: AppColors.heading, fontWeight: FontWeight.w700, fontSize: 20)),
            const SizedBox(height: 8),
            for (final reason in _reasons)
              RadioListTile<String>(
                contentPadding: EdgeInsets.zero,
                value: reason[0],
                groupValue: _reason,
                onChanged: (value) => setState(() => _reason = value ?? _reason),
                title: Text(tr(reason[1])),
              ),
            TextField(controller: _details, maxLines: 3, maxLength: 1000, decoration: AppTheme.inputDecoration(hint: tr('Details (optional)'))),
            if (_error != null) Text(_error!, style: const TextStyle(color: AppColors.danger)),
            const SizedBox(height: 12),
            FilledButton(onPressed: _busy ? null : _send, child: Text(tr('Send report'))),
          ],
        ),
      ),
    );
  }
}
