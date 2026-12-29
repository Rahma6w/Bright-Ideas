// Bright Ideas — Widget Flutter réutilisable (net_image) de l'interface mobile.
import 'package:flutter/material.dart';
import 'package:flutter_svg/flutter_svg.dart';

import '../config/app_config.dart';
import '../config/app_theme.dart';
import 'dark_filter.dart';

/// A picture from the API server ("/uploads/..." and "/assets/..."). Demo pictures are SVG, uploads are PNG/JPG.
class NetImage extends StatelessWidget {
  const NetImage(this.url, {super.key, this.fit = BoxFit.cover});

  final String url;
  final BoxFit fit;

  @override
  // Méthode build : traite cette action ou construit l'interface.
  Widget build(BuildContext context) {
    final resolved = AppConfig.mediaUrl(url);
    const placeholder = ColoredBox(color: AppColors.tint);
    if (Uri.parse(resolved).path.toLowerCase().endsWith('.svg')) {
      return ReInvert(child: SvgPicture.network(resolved, fit: fit, placeholderBuilder: (_) => placeholder));
    }
    return ReInvert(child: Image.network(
      resolved,
      fit: fit,
      loadingBuilder: (context, child, progress) => progress == null ? child : placeholder,
      errorBuilder: (context, error, stackTrace) => placeholder,
    ));
  }
}
