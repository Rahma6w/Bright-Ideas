const fallbackAvatarUrl =
    'https://images.unsplash.com/photo-1573496359142-b8d87734a5a2?auto=format&fit=crop&w=240&h=240&q=80';
const fallbackBenchUrl =
    'https://images.unsplash.com/photo-1519331379826-f10be5486c6f?auto=format&fit=crop&w=700&h=420&q=80';

class UserProfile {
  UserProfile({
    required this.id,
    required this.name,
    required this.username,
    required this.bio,
    required this.location,
    required this.avatarUrl,
    required this.joinedDate,
    required this.ideasShared,
    required this.credits,
    required this.posts,
    required this.comments,
    required this.supporting,
    required this.badges,
  });

  final String id;
  final String name;
  final String username;
  final String bio;
  final String location;
  final String avatarUrl;
  final String joinedDate;
  final int ideasShared;
  final int credits;
  final int posts;
  final int comments;
  final int supporting;
  final List<String> badges;

  factory UserProfile.fromJson(Map<String, dynamic> json) {
    return UserProfile(
      id: (json['userId'] ?? json['id'])?.toString() ?? '1',
      name: json['name'] as String? ?? 'Alex Morgan',
      username: json['username'] as String? ?? 'alexmakes',
      bio: json['bio'] as String? ?? '',
      location: json['location'] as String? ?? '',
      avatarUrl: json['avatarUrl'] as String? ?? fallbackAvatarUrl,
      joinedDate: (json['createdAt'] ?? json['joinedDate'])?.toString() ?? '2025-03-01',
      ideasShared: ((json['postCount'] ?? json['ideasShared']) as num?)?.toInt() ?? 28,
      credits: (json['credits'] as num?)?.toInt() ?? 0,
      posts: ((json['postCount'] ?? json['posts']) as num?)?.toInt() ?? 28,
      comments: ((json['commentCount'] ?? json['comments']) as num?)?.toInt() ?? 142,
      supporting: ((json['supportingCount'] ?? json['supporting']) as num?)?.toInt() ?? 63,
      badges: (json['badges'] as List<dynamic>? ?? const [])
          .map((badge) => badge.toString())
          .toList(),
    );
  }

  UserProfile copyWith({String? name, String? bio, String? location}) {
    return UserProfile(
      id: id,
      name: name ?? this.name,
      username: username,
      bio: bio ?? this.bio,
      location: location ?? this.location,
      avatarUrl: avatarUrl,
      joinedDate: joinedDate,
      ideasShared: ideasShared,
      credits: credits,
      posts: posts,
      comments: comments,
      supporting: supporting,
      badges: badges,
    );
  }
}

class ProjectItem {
  ProjectItem({
    required this.id,
    required this.title,
    required this.description,
    required this.type,
    this.imageUrl,
    this.fieldNotesLabel,
    this.fieldNotesSubtitle,
    this.fileInfo,
  });

  final String id;
  final String title;
  final String description;
  final String type;
  final String? imageUrl;
  final String? fieldNotesLabel;
  final String? fieldNotesSubtitle;
  final String? fileInfo;

  factory ProjectItem.fromJson(Map<String, dynamic> json) {
    return ProjectItem(
      id: (json['projectId'] ?? json['id'])?.toString() ?? '0',
      title: json['title'] as String? ?? '',
      description: json['description'] as String? ?? '',
      type: (json['type'] as String? ?? 'prototype').toLowerCase(),
      imageUrl: json['imageUrl'] as String?,
      fieldNotesLabel: json['fieldNotesLabel'] as String?,
      fieldNotesSubtitle: json['fieldNotesSubtitle'] as String?,
      fileInfo: json['fileInfo'] as String?,
    );
  }
}

class PostItem {
  PostItem({
    required this.id,
    required this.title,
    required this.category,
    required this.createdAt,
    this.authorId,
  });

  final String id;
  final String title;
  final String category;
  final String createdAt;
  final String? authorId;

  factory PostItem.fromJson(Map<String, dynamic> json) {
    return PostItem(
      id: (json['postId'] ?? json['id'])?.toString() ?? '0',
      title: json['title'] as String? ?? '',
      category: json['category'] as String? ?? 'Community',
      createdAt: json['createdAt'] as String? ?? '',
      authorId: (json['userId'] ?? json['authorId'])?.toString(),
    );
  }
}
