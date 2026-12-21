import 'package:flutter/material.dart';

import '../models/workshop_models.dart';

class Workbench extends StatelessWidget {
  const Workbench({super.key, required this.projects});

  final List<ProjectItem> projects;

  @override
  Widget build(BuildContext context) {
    final prototype = _findProject('prototype');
    final fieldNotes = _findProject('field_notes');

    return Column(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        Row(
          mainAxisAlignment: MainAxisAlignment.spaceBetween,
          children: [
            const Text(
              'On the workbench',
              style: TextStyle(fontSize: 17, fontWeight: FontWeight.w700),
            ),
            OutlinedButton(
              onPressed: () {},
              style: OutlinedButton.styleFrom(
                foregroundColor: const Color(0xFF4A4742),
                side: const BorderSide(color: Color(0xFFDCD7CE)),
                padding: const EdgeInsets.symmetric(horizontal: 10),
              ),
              child: const Text(
                '+ Add feature',
                style: TextStyle(fontSize: 12),
              ),
            ),
          ],
        ),
        const SizedBox(height: 12),
        if (prototype != null) _PrototypeCard(project: prototype),
        if (prototype != null && fieldNotes != null) const SizedBox(height: 12),
        if (fieldNotes != null) _FieldNotesCard(project: fieldNotes),
      ],
    );
  }

  ProjectItem? _findProject(String type) {
    ProjectItem? matchingProject;
    for (final project in projects) {
      if (project.type == type) matchingProject = project;
    }
    return matchingProject;
  }
}

class _PrototypeCard extends StatelessWidget {
  const _PrototypeCard({required this.project});

  final ProjectItem project;

  @override
  Widget build(BuildContext context) {
    return Container(
      clipBehavior: Clip.antiAlias,
      decoration: BoxDecoration(
        color: Colors.white,
        borderRadius: BorderRadius.circular(14),
        border: Border.all(color: const Color(0xFFE4DFD6)),
      ),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          SizedBox(
            height: 175,
            width: double.infinity,
            child: Image.network(
              project.imageUrl ?? fallbackBenchUrl,
              fit: BoxFit.cover,
              errorBuilder: (_, __, ___) =>
                  const ColoredBox(color: Color(0xFFE5E0D7)),
            ),
          ),
          Padding(
            padding: const EdgeInsets.all(16),
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                Text(
                  project.title,
                  style: const TextStyle(
                    fontSize: 15,
                    fontWeight: FontWeight.w700,
                  ),
                ),
                const SizedBox(height: 3),
                Text(
                  project.description,
                  style: const TextStyle(
                    color: Color(0xFF78736D),
                    fontSize: 12,
                  ),
                ),
              ],
            ),
          ),
        ],
      ),
    );
  }
}

class _FieldNotesCard extends StatelessWidget {
  const _FieldNotesCard({required this.project});

  final ProjectItem project;

  @override
  Widget build(BuildContext context) {
    return Container(
      width: double.infinity,
      constraints: const BoxConstraints(minHeight: 190),
      padding: const EdgeInsets.all(24),
      decoration: BoxDecoration(
        color: const Color(0xFFEDF2F7),
        borderRadius: BorderRadius.circular(14),
        border: Border.all(color: const Color(0xFFDBE4EE)),
      ),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        mainAxisAlignment: MainAxisAlignment.spaceBetween,
        children: [
          Text(
            project.fieldNotesLabel ?? 'FIELD NOTES / 001',
            style: const TextStyle(
              color: Color(0xFF5E84A8),
              fontSize: 10,
              fontWeight: FontWeight.w700,
              letterSpacing: 1,
            ),
          ),
          const SizedBox(height: 16),
          const Text(
            'Small places.\nShared stories.',
            style: TextStyle(
              color: Color(0xFF173859),
              fontSize: 24,
              height: 1.22,
              fontWeight: FontWeight.w700,
            ),
          ),
          const SizedBox(height: 16),
          Text(
            project.fieldNotesSubtitle ?? project.description,
            style: const TextStyle(
              color: Color(0xFF4B5868),
              fontSize: 13,
              fontWeight: FontWeight.w500,
            ),
          ),
          const SizedBox(height: 4),
          Text(
            project.fileInfo ?? 'PDF · 12 pages · 2.4 MB',
            style: const TextStyle(color: Color(0xFF7B8898), fontSize: 11.5),
          ),
        ],
      ),
    );
  }
}
