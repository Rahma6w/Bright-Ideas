/// Publication vue par un administrateur. authorName est null si le compte de l'auteur n'existe plus.
/// Dans une liste, description est un résumé ; dans le détail, c'est le texte complet.
class AdminPublication {
  const AdminPublication({
    required this.id,
    required this.title,
    required this.hidden,
    this.description,
    this.category,
    this.visibility,
    this.authorId,
    this.authorName,
    this.createdAt,
    this.updatedAt,
    this.hiddenAt,
  });

  factory AdminPublication.fromJson(Map<String, dynamic> json) {
    return AdminPublication(
      id: json['id'].toString(),
      title: json['title'] as String? ?? '',
      description: json['description'] as String?,
      category: json['category'] as String?,
      visibility: json['visibility'] as String?,
      authorId: json['authorId']?.toString(),
      authorName: json['authorName'] as String?,
      createdAt: _date(json['createdAt']),
      updatedAt: _date(json['updatedAt']),
      hidden: json['hidden'] == true,
      hiddenAt: _date(json['hiddenAt']),
    );
  }

  final String id;
  final String title;
  final String? description;
  final String? category;
  final String? visibility;
  final String? authorId;
  final String? authorName;
  final DateTime? createdAt;
  final DateTime? updatedAt;
  final bool hidden;
  final DateTime? hiddenAt;

  static DateTime? _date(Object? value) {
    return value is String ? DateTime.tryParse(value) : null;
  }
}

/// Une page de la liste des publications.
class AdminPublicationPage {
  const AdminPublicationPage({
    required this.items,
    required this.page,
    required this.totalPages,
    required this.totalItems,
  });

  factory AdminPublicationPage.fromJson(Map<String, dynamic> json) {
    final rawItems = json['items'] as List<dynamic>? ?? const [];
    return AdminPublicationPage(
      items: rawItems.map((item) => AdminPublication.fromJson(item as Map<String, dynamic>)).toList(),
      page: json['page'] as int? ?? 0,
      totalPages: json['totalPages'] as int? ?? 0,
      totalItems: json['totalItems'] as int? ?? 0,
    );
  }

  final List<AdminPublication> items;
  final int page;
  final int totalPages;
  final int totalItems;

  bool get hasMore => page + 1 < totalPages;
}
