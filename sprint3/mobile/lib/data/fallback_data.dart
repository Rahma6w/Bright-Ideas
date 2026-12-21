import '../models/workshop_models.dart';

UserProfile fallbackProfile() {
  return UserProfile(
    id: '1',
    name: 'Alex Morgan',
    username: 'alexmakes',
    bio:
        'Product designer, neighbourhood optimist, and chronic "what if?" asker. Building things that bring us a little closer.',
    location: 'London, UK',
    avatarUrl: fallbackAvatarUrl,
    joinedDate: '2025-03-01',
    ideasShared: 28,
    credits: 1240,
    posts: 28,
    comments: 142,
    supporting: 63,
    badges: const ['Community Builder', 'Golden Supporter'],
  );
}

List<ProjectItem> fallbackProjects() {
  return [
    ProjectItem(
      id: '1',
      title: 'The listening bench',
      description: 'Prototype study · 8 images',
      imageUrl: fallbackBenchUrl,
      type: 'prototype',
    ),
    ProjectItem(
      id: '2',
      title: 'Small places. Shared stories.',
      description: 'Community design toolkit',
      type: 'field_notes',
      fieldNotesLabel: 'FIELD NOTES / 001',
      fieldNotesSubtitle: 'Community design toolkit',
      fileInfo: 'PDF · 12 pages · 2.4 MB',
    ),
  ];
}

List<PostItem> fallbackPosts() {
  final now = DateTime.now();
  return [
    PostItem(
      id: '1',
      title: 'A park bench that brings people together.',
      category: 'Tech',
      createdAt: now.subtract(const Duration(hours: 2)).toIso8601String(),
      authorId: '1',
    ),
    PostItem(
      id: '2',
      title: 'Designing for the third place: lessons from local spaces.',
      category: 'Design',
      createdAt: now.subtract(const Duration(days: 1)).toIso8601String(),
      authorId: '1',
    ),
    PostItem(
      id: '3',
      title: 'How community soundscapes can shape urban wellbeing.',
      category: 'Research',
      createdAt: now.subtract(const Duration(days: 3)).toIso8601String(),
      authorId: '1',
    ),
  ];
}
