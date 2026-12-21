import 'package:flutter/material.dart';

import '../services/api_service.dart';

const _reportReasons = <String, String>{
  'SPAM': 'Spam or misleading promotion',
  'HARASSMENT': 'Harassment or hate',
  'INAPPROPRIATE': 'Inappropriate content',
  'MISLEADING': 'False or misleading information',
  'OTHER': 'Something else',
};

Future<void> showReportDialog(
  BuildContext context, {
  required String targetType,
  required String targetId,
  required String targetLabel,
  required String? accessToken,
}) async {
  final token = accessToken?.trim();
  if (token == null || token.isEmpty) {
    await showDialog<void>(
      context: context,
      builder: (context) => AlertDialog(
        title: const Text('Sign in required'),
        content: const Text('Sign in before sending a report.'),
        actions: [
          TextButton(
            onPressed: () => Navigator.pop(context),
            child: const Text('Close'),
          ),
        ],
      ),
    );
    return;
  }

  final sent = await showDialog<bool>(
    context: context,
    builder: (_) => _ReportDialog(
      targetType: targetType,
      targetId: targetId,
      targetLabel: targetLabel,
      accessToken: token,
    ),
  );
  if (sent == true && context.mounted) {
    ScaffoldMessenger.of(context).showSnackBar(
      const SnackBar(content: Text('Your report has been sent to the team.')),
    );
  }
}

class _ReportDialog extends StatefulWidget {
  const _ReportDialog({
    required this.targetType,
    required this.targetId,
    required this.targetLabel,
    required this.accessToken,
  });

  final String targetType;
  final String targetId;
  final String targetLabel;
  final String accessToken;

  @override
  State<_ReportDialog> createState() => _ReportDialogState();
}

class _ReportDialogState extends State<_ReportDialog> {
  final ApiService _api = ApiService();
  final TextEditingController _details = TextEditingController();
  String _reason = 'SPAM';
  String? _error;
  bool _sending = false;

  @override
  void dispose() {
    _details.dispose();
    super.dispose();
  }

  Future<void> _send() async {
    setState(() {
      _sending = true;
      _error = null;
    });
    try {
      if (widget.targetType == 'POST') {
        await _api.reportPost(
          postId: widget.targetId,
          accessToken: widget.accessToken,
          reason: _reason,
          details: _details.text,
        );
      } else {
        await _api.reportProfile(
          userId: widget.targetId,
          accessToken: widget.accessToken,
          reason: _reason,
          details: _details.text,
        );
      }
      if (mounted) Navigator.of(context).pop(true);
    } catch (error) {
      if (mounted) setState(() => _error = error.toString());
    } finally {
      if (mounted) setState(() => _sending = false);
    }
  }

  @override
  Widget build(BuildContext context) {
    final targetLabel =
        widget.targetType == 'POST' ? 'idea' : 'profile';
    return AlertDialog(
      title: Text('Report $targetLabel'),
      content: SingleChildScrollView(
        child: Column(
          mainAxisSize: MainAxisSize.min,
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Text(
              widget.targetLabel,
              maxLines: 2,
              overflow: TextOverflow.ellipsis,
              style: const TextStyle(color: Color(0xFF78736D)),
            ),
            const SizedBox(height: 16),
            DropdownButtonFormField<String>(
              value: _reason,
              decoration: const InputDecoration(labelText: 'Reason'),
              items: _reportReasons.entries
                  .map(
                    (entry) => DropdownMenuItem(
                      value: entry.key,
                      child: Text(entry.value),
                    ),
                  )
                  .toList(),
              onChanged: _sending
                  ? null
                  : (value) {
                      if (value != null) setState(() => _reason = value);
                    },
            ),
            const SizedBox(height: 12),
            TextField(
              controller: _details,
              maxLength: 1000,
              maxLines: 4,
              enabled: !_sending,
              decoration: const InputDecoration(
                labelText: 'Details (optional)',
                alignLabelWithHint: true,
                border: OutlineInputBorder(),
              ),
            ),
            if (_error != null) ...[
              const SizedBox(height: 8),
              Text(
                _error!,
                style: const TextStyle(color: Color(0xFFB42318)),
              ),
            ],
          ],
        ),
      ),
      actions: [
        TextButton(
          onPressed: _sending ? null : () => Navigator.of(context).pop(false),
          child: const Text('Cancel'),
        ),
        FilledButton(
          onPressed: _sending ? null : _send,
          style: FilledButton.styleFrom(
            backgroundColor: const Color(0xFF122E47),
          ),
          child: Text(_sending ? 'Sending…' : 'Send report'),
        ),
      ],
    );
  }
}
