// Bright Ideas — Modèle Dart (credits) reflétant les objets JSON de l'API.
import 'json.dart';

/// Mirrors the records in backend/.../credits/CreditsDtos.java.
class GiftInfo {
  const GiftInfo({required this.id, required this.name, required this.price, required this.boostPoints});
  final String id;
  final String name;
  final int price;
  final int boostPoints;

  bool get isFree => price == 0;

  factory GiftInfo.fromJson(Map<String, dynamic> json) => GiftInfo(
        id: json['id'] as String? ?? '',
        name: json['name'] as String? ?? '',
        price: (json['price'] as num?)?.toInt() ?? 0,
        boostPoints: (json['boostPoints'] as num?)?.toInt() ?? 0,
      );
}

// Classe PackInfo : gère l'affichage ou la logique associée.
class PackInfo {
  const PackInfo({required this.id, required this.sparks, required this.priceMillimes, required this.tagline});
  final String id;
  final int sparks;
  final int priceMillimes;
  final String tagline;

  factory PackInfo.fromJson(Map<String, dynamic> json) => PackInfo(
        id: json['id'] as String? ?? '',
        sparks: (json['sparks'] as num?)?.toInt() ?? 0,
        priceMillimes: (json['priceMillimes'] as num?)?.toInt() ?? 0,
        tagline: json['tagline'] as String? ?? '',
      );
}

// Classe Catalog : gère l'affichage ou la logique associée.
class Catalog {
  const Catalog({required this.packs, required this.gifts});
  final List<PackInfo> packs;
  final List<GiftInfo> gifts;

  factory Catalog.fromJson(Map<String, dynamic> json) => Catalog(
        packs: ((json['packs'] as List?) ?? const []).map((p) => PackInfo.fromJson(p as Map<String, dynamic>)).toList(),
        gifts: ((json['gifts'] as List?) ?? const []).map((g) => GiftInfo.fromJson(g as Map<String, dynamic>)).toList(),
      );
}

/// One line of "Where your support goes". [amount] is what it did to my balance (+ bought, - spent, 0 received).
class CreditEntry {
  const CreditEntry({required this.id, required this.kind, required this.amount, required this.description, required this.createdAt, this.gift});
  final String id;
  final String kind;

  /// "STAR", "AURORA"... for gifts, null for purchases.
  final String? gift;
  final int amount;
  final String description;
  final DateTime createdAt;

  factory CreditEntry.fromJson(Map<String, dynamic> json) => CreditEntry(
        id: json['id'] as String? ?? '',
        kind: json['kind'] as String? ?? '',
        gift: json['gift'] as String?,
        amount: (json['amount'] as num?)?.toInt() ?? 0,
        description: json['description'] as String? ?? '',
        createdAt: parseDate(json['createdAt']),
      );
}

// Classe CreditSummary : gère l'affichage ou la logique associée.
class CreditSummary {
  const CreditSummary({required this.balance, required this.freeGiftsLeftToday, required this.history});
  final int balance;
  final int freeGiftsLeftToday;
  final List<CreditEntry> history;

  factory CreditSummary.fromJson(Map<String, dynamic> json) => CreditSummary(
        balance: (json['balance'] as num?)?.toInt() ?? 0,
        freeGiftsLeftToday: (json['freeGiftsLeftToday'] as num?)?.toInt() ?? 0,
        history: ((json['history'] as List?) ?? const []).map((e) => CreditEntry.fromJson(e as Map<String, dynamic>)).toList(),
      );
}

// Classe GiftResult : gère l'affichage ou la logique associée.
class GiftResult {
  const GiftResult({required this.balance, required this.message, this.postGifts, this.postBoost});
  final int balance;
  final String message;

  /// The idea's new gift totals (null for a gift sent to a member).
  final Map<String, int>? postGifts;
  final int? postBoost;

  factory GiftResult.fromJson(Map<String, dynamic> json) => GiftResult(
        balance: (json['balance'] as num?)?.toInt() ?? 0,
        message: ((json['transaction'] as Map<String, dynamic>?)?['description'] as String?) ?? 'Gift sent',
        postGifts: json['postGifts'] is Map
            ? {for (final e in (json['postGifts'] as Map).entries) e.key.toString(): (e.value as num?)?.toInt() ?? 0}
            : null,
        postBoost: (json['postBoost'] as num?)?.toInt(),
      );
}

/// What the gift sheet on an idea needs.
class PostGifts {
  const PostGifts({required this.balance, required this.freeGiftUsed, required this.freeGiftsLeftToday, required this.boostTotal});
  final int balance;
  final bool freeGiftUsed;
  final int freeGiftsLeftToday;
  final int boostTotal;

  factory PostGifts.fromJson(Map<String, dynamic> json) => PostGifts(
        balance: (json['balance'] as num?)?.toInt() ?? 0,
        freeGiftUsed: json['freeGiftUsed'] as bool? ?? false,
        freeGiftsLeftToday: (json['freeGiftsLeftToday'] as num?)?.toInt() ?? 0,
        boostTotal: (json['boostTotal'] as num?)?.toInt() ?? 0,
      );
}
