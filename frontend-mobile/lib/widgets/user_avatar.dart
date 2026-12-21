import 'package:flutter/material.dart';

import '../config/api_config.dart';
import '../models/member.dart';
import '../theme/app_theme.dart';

class UserAvatar extends StatelessWidget {
  final Member user;
  final double size;
  const UserAvatar({super.key, required this.user, this.size = 40});

  @override
  Widget build(BuildContext context) {
    final url = ApiConfig.mediaUrl(user.avatarUrl);
    final initial = user.name.isEmpty ? '?' : user.name.characters.first.toUpperCase();
    return CircleAvatar(
      radius: size / 2,
      backgroundColor: AppColors.tint,
      foregroundImage: url == null ? null : NetworkImage(url),
      // A picture that cannot load (for example an SVG) falls back to the initial.
      onForegroundImageError: url == null ? null : (_, __) {},
      child: Text(initial, style: TextStyle(color: AppColors.primary, fontWeight: FontWeight.bold, fontSize: size * 0.4)),
    );
  }
}
