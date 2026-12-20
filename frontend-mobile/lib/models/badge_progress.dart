class BadgeProgress {
  const BadgeProgress({
    required this.id,
    required this.name,
    required this.description,
    required this.category,
    required this.progress,
    required this.target,
    required this.earned,
  });

  final String id;
  final String name;
  final String description;
  final String category;
  final int progress;
  final int target;
  final bool earned;

  factory BadgeProgress.fromJson(Map<String, dynamic> json) {
    return BadgeProgress(
      id: json['id'] as String,
      name: json['name'] as String,
      description: json['description'] as String,
      category: json['category'] as String,
      progress: (json['progress'] as num).toInt(),
      target: (json['target'] as num).toInt(),
      earned: json['earned'] as bool,
    );
  }
}
