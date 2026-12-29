// Bright Ideas — Widget Flutter réutilisable (avatar) de l'interface mobile.
import 'package:flutter/material.dart';

import '../config/app_theme.dart';
import '../utils/format.dart';
import 'net_image.dart';

// Classe Avatar : gère l'affichage ou la logique associée.
class Avatar extends StatelessWidget {
  const Avatar({super.key, required this.name, this.url, this.size = 32});

  final String name;
  final String? url;
  final double size;

  @override
  // Méthode build : traite cette action ou construit l'interface.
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
