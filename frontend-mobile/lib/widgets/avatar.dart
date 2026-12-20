import 'package:flutter/material.dart';

import '../config/app_theme.dart';
import '../utils/format.dart';
import 'net_image.dart';

class Avatar extends StatelessWidget {
  const Avatar({super.key, required this.name, this.url, this.size = 32});

  final String name;
  final String? url;
  final double size;

  @override
  Widget build(BuildContext context) {
    final address = url;
    return ClipOval(
      child: SizedBox(
        width: size,
        height: size,
        child: address != null && address.isNotEmpty
            ? NetImage(address)
            : ColoredBox(
                color: AppColors.iceSoft,
                child: Center(
                  child: Text(
                    initialsOf(name),
                    style: TextStyle(color: AppColors.primary, fontWeight: FontWeight.w700, fontSize: size * 0.38),
                  ),
                ),
              ),
      ),
    );
  }
}
