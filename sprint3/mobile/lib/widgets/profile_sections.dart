import 'package:flutter/material.dart';

import '../models/workshop_models.dart';

class HeroBanner extends StatelessWidget {
  const HeroBanner({super.key});

  @override
  Widget build(BuildContext context) {
    return Container(
      constraints: const BoxConstraints(minHeight: 150),
      padding: const EdgeInsets.all(24),
      decoration: BoxDecoration(
        borderRadius: BorderRadius.circular(14),
        gradient: const LinearGradient(
          colors: [Color(0xFF133959), Color(0xFF2A618E), Color(0xFF3A76A5)],
        ),
        boxShadow: const [
          BoxShadow(
            color: Color(0x25133959),
            blurRadius: 12,
            offset: Offset(0, 4),
          ),
        ],
      ),
      child: const Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        mainAxisAlignment: MainAxisAlignment.center,
        children: [
          Text(
            'COMMUNITY WORKSHOP',
            style: TextStyle(
              color: Color(0xBAFFFFFF),
              fontSize: 10,
              fontWeight: FontWeight.w700,
              letterSpacing: 1.2,
            ),
          ),
          SizedBox(height: 12),
          Text(
            'Shape what comes next.',
            style: TextStyle(
              color: Colors.white,
              fontSize: 27,
              fontWeight: FontWeight.w700,
            ),
          ),
        ],
      ),
    );
  }
}

class ProfileCard extends StatelessWidget {
  const ProfileCard({
    super.key,
    required this.profile,
    required this.onEdit,
    required this.onReport,
    required this.canReport,
  });

  final UserProfile profile;
  final VoidCallback? onEdit;
  final VoidCallback onReport;
  final bool canReport;

  @override
  Widget build(BuildContext context) {
    final joined = DateTime.tryParse(profile.joinedDate);
    final joinedText = joined == null
        ? 'March 2025'
        : '${_monthNames[joined.month - 1]} ${joined.year}';

    return Container(
      padding: const EdgeInsets.fromLTRB(20, 18, 20, 20),
      decoration: BoxDecoration(
        color: Colors.white,
        borderRadius: BorderRadius.circular(14),
        border: Border.all(color: const Color(0xFFE4DFD6)),
      ),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Row(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              CircleAvatar(
                radius: 31,
                backgroundImage: NetworkImage(profile.avatarUrl),
              ),
              const SizedBox(width: 14),
              Expanded(
                child: Padding(
                  padding: const EdgeInsets.only(top: 5),
                  child: Column(
                    crossAxisAlignment: CrossAxisAlignment.start,
                    children: [
                      Text(
                        profile.name,
                        style: const TextStyle(
                          fontSize: 20,
                          fontWeight: FontWeight.w700,
                        ),
                      ),
                      Text(
                        '@${profile.username}',
                        style: const TextStyle(
                          color: Color(0xFF78736D),
                          fontSize: 13,
                        ),
                      ),
                    ],
                  ),
                ),
              ),
              Column(
                crossAxisAlignment: CrossAxisAlignment.end,
                children: [
                  if (onEdit != null)
                    OutlinedButton(
                      onPressed: onEdit,
                      style: OutlinedButton.styleFrom(
                        foregroundColor: const Color(0xFF181818),
                        side: const BorderSide(color: Color(0xFFDCD7CE)),
                        padding: const EdgeInsets.symmetric(horizontal: 10),
                        minimumSize: const Size(0, 36),
                      ),
                      child: const Text('Edit'),
                    ),
                  if (canReport)
                    OutlinedButton.icon(
                      onPressed: onReport,
                      icon: const Icon(Icons.flag_outlined, size: 15),
                      label: const Text('Report'),
                      style: OutlinedButton.styleFrom(
                        foregroundColor: const Color(0xFF4A4742),
                        side: const BorderSide(color: Color(0xFFDCD7CE)),
                        padding: const EdgeInsets.symmetric(horizontal: 8),
                        minimumSize: const Size(0, 36),
                      ),
                    ),
                ],
              ),
            ],
          ),
          const SizedBox(height: 14),
          Text(
            profile.bio,
            style: const TextStyle(
              fontSize: 13.5,
              height: 1.55,
              color: Color(0xFF3B3834),
            ),
          ),
          const SizedBox(height: 14),
          Wrap(
            spacing: 8,
            runSpacing: 8,
            children: profile.badges
                .map(
                  (badge) => Container(
                    padding: const EdgeInsets.symmetric(
                      horizontal: 11,
                      vertical: 6,
                    ),
                    decoration: BoxDecoration(
                      color: const Color(0xFFFAF8F5),
                      borderRadius: BorderRadius.circular(20),
                      border: Border.all(color: const Color(0xFFE2DDD4)),
                    ),
                    child: Text(
                      '✦  $badge',
                      style: const TextStyle(
                        fontSize: 12,
                        fontWeight: FontWeight.w500,
                      ),
                    ),
                  ),
                )
                .toList(),
          ),
          const SizedBox(height: 14),
          Text(
            '${profile.location}  ·  Joined $joinedText  ·  '
            '${profile.ideasShared} ideas shared',
            style: const TextStyle(
              color: Color(0xFF9E9991),
              fontSize: 12,
              height: 1.4,
            ),
          ),
        ],
      ),
    );
  }
}

const _monthNames = [
  'January',
  'February',
  'March',
  'April',
  'May',
  'June',
  'July',
  'August',
  'September',
  'October',
  'November',
  'December',
];
