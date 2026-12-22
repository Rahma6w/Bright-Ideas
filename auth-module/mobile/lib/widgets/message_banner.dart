import 'package:flutter/material.dart';

import '../core/theme.dart';

/// Message d'erreur (rouge) ou de succès (vert) affiché en haut d'un formulaire.
class MessageBanner extends StatelessWidget {
  const MessageBanner.error(this.message, {super.key}) : isError = true;

  const MessageBanner.success(this.message, {super.key}) : isError = false;

  final String message;
  final bool isError;

  @override
  Widget build(BuildContext context) {
    return Semantics(
      liveRegion: true,
      child: Container(
        padding: const EdgeInsets.symmetric(horizontal: 12, vertical: 10),
        decoration: BoxDecoration(
          color: isError ? AppColors.errorBackground : AppColors.successBackground,
          borderRadius: BorderRadius.circular(8),
        ),
        child: Text(
          message,
          style: TextStyle(
            fontSize: 13,
            height: 18 / 13,
            color: isError ? AppColors.error : AppColors.success,
          ),
        ),
      ),
    );
  }
}
