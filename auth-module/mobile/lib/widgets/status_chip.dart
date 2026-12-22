import 'package:flutter/material.dart';

import '../core/theme.dart';

/// Pastille verte (« Active » par défaut) ou rouge (« Suspended » par défaut) : compte ou publication.
class StatusChip extends StatelessWidget {
  const StatusChip({
    super.key,
    required this.suspended,
    this.activeLabel = 'Active',
    this.suspendedLabel = 'Suspended',
  });

  final bool suspended;
  final String activeLabel;
  final String suspendedLabel;

  @override
  Widget build(BuildContext context) {
    return Container(
      padding: const EdgeInsets.symmetric(horizontal: 10, vertical: 3),
      decoration: BoxDecoration(
        color: suspended ? AppColors.errorBackground : AppColors.successBackground,
        borderRadius: BorderRadius.circular(20),
      ),
      child: Text(
        suspended ? suspendedLabel : activeLabel,
        style: TextStyle(
          fontSize: 12,
          fontWeight: FontWeight.w700,
          color: suspended ? AppColors.error : AppColors.success,
        ),
      ),
    );
  }
}
