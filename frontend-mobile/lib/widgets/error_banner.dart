import 'package:flutter/material.dart';

import '../theme/app_theme.dart';

class ErrorBanner extends StatelessWidget {
  final String message;
  const ErrorBanner(this.message, {super.key});

  @override
  Widget build(BuildContext context) {
    return Container(
      width: double.infinity,
      padding: const EdgeInsets.all(12),
      decoration: BoxDecoration(
        color: const Color(0xFFFCEDEC),
        borderRadius: BorderRadius.circular(8),
        border: Border.all(color: const Color(0xFFF0C4C1)),
      ),
      child: Text(message, style: const TextStyle(color: AppColors.error), semanticsLabel: 'Error: $message'),
    );
  }
}
