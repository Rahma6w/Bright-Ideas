// Bright Ideas — Widget Flutter réutilisable (card_payment_dialog) de l'interface mobile.
import 'package:flutter/material.dart';
import 'package:flutter/services.dart';

import '../config/app_theme.dart';
import '../config/strings.dart';
import '../models/credits.dart';
import '../utils/card.dart';
import 'gift_tiers.dart';

/// A pretend payment form. The card is only checked on the phone: nothing is sent or stored.
/// Returns true when "Pay" is pressed with a valid card.
Future<bool> showCardPaymentDialog(BuildContext context, PackInfo pack) async {
  final paid = await showDialog<bool>(context: context, builder: (_) => _CardDialog(pack: pack));
  return paid ?? false;
}

// Classe _CardDialog : gère l'affichage ou la logique associée.
class _CardDialog extends StatefulWidget {
  const _CardDialog({required this.pack});
  final PackInfo pack;

  @override
  State<_CardDialog> createState() => _CardDialogState();
}

// Classe _CardDialogState : gère l'affichage ou la logique associée.
class _CardDialogState extends State<_CardDialog> {
  final _number = TextEditingController();
  final _expiry = TextEditingController();
  final _cvv = TextEditingController();
  final _name = TextEditingController();
  Map<String, String> _errors = const {};

  @override
  // Méthode dispose : traite cette action ou construit l'interface.
  void dispose() {
    _number.dispose();
    _expiry.dispose();
    _cvv.dispose();
    _name.dispose();
    super.dispose();
  }

  // Méthode _pay : traite cette action ou construit l'interface.
  void _pay() {
    final errors = validateCard(number: _number.text, expiry: _expiry.text, cvv: _cvv.text, name: _name.text);
    if (errors.isEmpty) {
      Navigator.of(context).pop(true);
      return;
    }
    setState(() => _errors = errors);
  }

  Widget _field(String label, TextEditingController controller, String key,
      {String? hint, List<TextInputFormatter>? formatters, TextInputType? keyboard, ValueChanged<String>? onChanged}) {
    final error = _errors[key];
    return Padding(
      padding: const EdgeInsets.only(bottom: 12),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Text(label, style: const TextStyle(color: AppColors.heading, fontWeight: FontWeight.w700, fontSize: 14)),
          const SizedBox(height: 6),
          TextField(
            controller: controller,
            keyboardType: keyboard,
            inputFormatters: formatters,
            autocorrect: false,
            onChanged: onChanged,
            decoration: AppTheme.inputDecoration(hint: hint, error: error == null ? null : tr(error)),
          ),
        ],
      ),
    );
  }

  @override
  // Méthode build : traite cette action ou construit l'interface.
  Widget build(BuildContext context) {
    final brand = cardBrand(_number.text);
    return AlertDialog(
      title: Text(tr('Pay by card')),
      content: SingleChildScrollView(
        child: Column(
          mainAxisSize: MainAxisSize.min,
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Text('${formatSparks(widget.pack.sparks)} Sparks · ${formatDinars(widget.pack.priceMillimes)}',
                style: TextStyle(color: AppColors.muted)),
            const SizedBox(height: 12),
            _field(tr('Card number'), _number, 'number',
                hint: '1234 5678 9012 3456',
                keyboard: TextInputType.number,
                formatters: [GroupingFormatter(formatCardNumber)],
                onChanged: (_) => setState(() {})),
            if (brand != null)
              Padding(
                padding: const EdgeInsets.only(bottom: 12),
                child: Text(brand, style: TextStyle(color: AppColors.primary, fontWeight: FontWeight.w700)),
              ),
            Row(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                Expanded(
                  child: _field(tr('Expiry (MM/YY)'), _expiry, 'expiry',
                      hint: 'MM/YY', keyboard: TextInputType.number, formatters: [GroupingFormatter(formatExpiry)]),
                ),
                const SizedBox(width: 12),
                Expanded(
                  child: _field(tr('Security code'), _cvv, 'cvv',
                      hint: '123',
                      keyboard: TextInputType.number,
                      formatters: [FilteringTextInputFormatter.digitsOnly, LengthLimitingTextInputFormatter(4)]),
                ),
              ],
            ),
            _field(tr('Name on the card'), _name, 'name'),
            Text(tr('The card is only checked here. Nothing is sent or stored.'),
                style: TextStyle(color: AppColors.muted, fontSize: 12)),
          ],
        ),
      ),
      actions: [
        TextButton(onPressed: () => Navigator.of(context).pop(false), child: Text(tr('Cancel'))),
        FilledButton(onPressed: _pay, child: Text(tr('Pay'))),
      ],
    );
  }
}
