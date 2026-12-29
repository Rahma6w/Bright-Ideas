// Bright Ideas — Widget Flutter réutilisable (gift_tiers) de l'interface mobile.
import 'package:flutter/material.dart';
import 'dark_filter.dart';
import '../config/app_theme.dart';
import '../models/credits.dart';

/// One picture per gift (flat artwork in assets/gifts). To change a picture, replace the file.
const giftImages = {
  'FLICKER': 'assets/gifts/flicker.png',
  'CAMPFIRE': 'assets/gifts/campfire.png',
  'SUNRISE': 'assets/gifts/sunrise.png',
  'AURORA': 'assets/gifts/aurora.png',
  'STAR': 'assets/gifts/star.png',
  'METEOR_SHOWER': 'assets/gifts/meteor-shower.png',
  'GALAXY': 'assets/gifts/galaxy.png',
};

/// Cheapest first: the order gifts are shown in under an idea.
const giftOrder = ['FLICKER', 'CAMPFIRE', 'SUNRISE', 'AURORA', 'STAR', 'METEOR_SHOWER', 'GALAXY'];

const giftLabels = {
  'FLICKER': 'Flicker',
  'CAMPFIRE': 'Campfire',
  'SUNRISE': 'Sunrise',
  'AURORA': 'Aurora',
  'STAR': 'Star',
  'METEOR_SHOWER': 'Meteor shower',
  'GALAXY': 'Galaxy',
};

/// The picture of one gift.
class GiftImage extends StatelessWidget {
  const GiftImage(this.giftId, {super.key, this.size = 40});
  final String giftId;
  final double size;

  @override
  // Méthode build : traite cette action ou construit l'interface.
  Widget build(BuildContext context) {
    final path = giftImages[giftId];
    if (path == null) return SizedBox(width: size, height: size);
    return ReInvert(child: Image.asset(path, width: size, height: size, fit: BoxFit.contain, excludeFromSemantics: true));
  }
}

/// "12,000" (same as formatNumber on the web).
String formatSparks(int value) {
  final digits = value.abs().toString();
  final buffer = StringBuffer();
  for (var i = 0; i < digits.length; i++) {
    if (i > 0 && (digits.length - i) % 3 == 0) buffer.write(',');
    buffer.write(digits[i]);
  }
  return value < 0 ? '-$buffer' : buffer.toString();
}

/// 4990 millimes -> "4.990 DT".
String formatDinars(int millimes) => '${(millimes / 1000).toStringAsFixed(3)} DT';

/// The seven gifts as selectable cards. [hintFor] can replace the small text under a gift (for example "Already sent").
class GiftTiers extends StatelessWidget {
  const GiftTiers({
    super.key,
    required this.gifts,
    required this.selected,
    required this.onSelect,
    this.isDisabled,
    this.hintFor,
  });

  final List<GiftInfo> gifts;
  final String? selected;
  final ValueChanged<String> onSelect;
  final bool Function(GiftInfo gift)? isDisabled;
  final String? Function(GiftInfo gift)? hintFor;

  @override
  // Méthode build : traite cette action ou construit l'interface.
  Widget build(BuildContext context) {
    return Wrap(
      spacing: 8,
      runSpacing: 8,
      children: [
        for (final gift in gifts)
          _Tier(
            gift: gift,
            selected: selected == gift.id,
            disabled: isDisabled?.call(gift) ?? false,
            hint: hintFor?.call(gift) ?? '+${gift.boostPoints} boost',
            onTap: () => onSelect(gift.id),
          ),
      ],
    );
  }
}

// Classe _Tier : gère l'affichage ou la logique associée.
class _Tier extends StatelessWidget {
  const _Tier({required this.gift, required this.selected, required this.disabled, required this.hint, required this.onTap});

  final GiftInfo gift;
  final bool selected;
  final bool disabled;
  final String hint;
  final VoidCallback onTap;

  @override
  // Méthode build : traite cette action ou construit l'interface.
  Widget build(BuildContext context) {
    return Opacity(
      opacity: disabled ? 0.45 : 1,
      child: Material(
        color: selected ? AppColors.fireSoft : AppColors.surface,
        shape: RoundedRectangleBorder(
          borderRadius: BorderRadius.circular(12),
          side: BorderSide(color: selected ? AppColors.fire : AppColors.borderStrong),
        ),
        child: InkWell(
          borderRadius: BorderRadius.circular(12),
          onTap: disabled ? null : onTap,
          child: SizedBox(
            width: 96,
            child: Padding(
              padding: const EdgeInsets.symmetric(vertical: 10, horizontal: 6),
              child: Column(
                mainAxisSize: MainAxisSize.min,
                children: [
                  GiftImage(gift.id, size: 48),
                  const SizedBox(height: 6),
                  Text(gift.name,
                      textAlign: TextAlign.center,
                      style: const TextStyle(color: AppColors.heading, fontWeight: FontWeight.w700, fontSize: 13)),
                  Text(gift.isFree ? 'Free' : '${formatSparks(gift.price)} Sparks',
                      style: const TextStyle(color: AppColors.text, fontWeight: FontWeight.w700, fontSize: 11)),
                  Text(hint, textAlign: TextAlign.center, style: const TextStyle(color: AppColors.muted, fontSize: 10)),
                ],
              ),
            ),
          ),
        ),
      ),
    );
  }
}
