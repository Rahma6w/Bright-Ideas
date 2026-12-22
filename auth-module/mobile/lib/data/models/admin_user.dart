/// Compte vu par un administrateur (jamais de mot de passe).
class AdminUser {
  const AdminUser({
    required this.id,
    required this.fullName,
    required this.email,
    required this.role,
    required this.status,
    this.createdAt,
    this.updatedAt,
    this.suspendedAt,
  });

  factory AdminUser.fromJson(Map<String, dynamic> json) {
    return AdminUser(
      id: json['id'].toString(),
      fullName: json['fullName'] as String? ?? '',
      email: json['email'] as String? ?? '',
      role: json['role'] as String? ?? 'MEMBER',
      status: json['status'] as String? ?? 'ACTIVE',
      createdAt: _date(json['createdAt']),
      updatedAt: _date(json['updatedAt']),
      suspendedAt: _date(json['suspendedAt']),
    );
  }

  final String id;
  final String fullName;
  final String email;
  final String role;
  final String status;
  final DateTime? createdAt;
  final DateTime? updatedAt;
  final DateTime? suspendedAt;

  bool get isSuspended => status == 'SUSPENDED';
  bool get isMember => role == 'MEMBER';
  bool get isAdmin => role == 'ADMIN';

  static DateTime? _date(Object? value) {
    return value is String ? DateTime.tryParse(value) : null;
  }
}

/// Une page de la liste des comptes.
class AdminUserPage {
  const AdminUserPage({
    required this.items,
    required this.page,
    required this.totalPages,
    required this.totalItems,
  });

  factory AdminUserPage.fromJson(Map<String, dynamic> json) {
    final rawItems = json['items'] as List<dynamic>? ?? const [];
    return AdminUserPage(
      items: rawItems.map((item) => AdminUser.fromJson(item as Map<String, dynamic>)).toList(),
      page: json['page'] as int? ?? 0,
      totalPages: json['totalPages'] as int? ?? 0,
      totalItems: json['totalItems'] as int? ?? 0,
    );
  }

  final List<AdminUser> items;
  final int page;
  final int totalPages;
  final int totalItems;

  bool get hasMore => page + 1 < totalPages;
}
