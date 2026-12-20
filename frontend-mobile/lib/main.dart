import 'package:flutter/material.dart';

import 'screens/profile_page.dart';

void main() {
  runApp(const WorkshopApp());
}

class WorkshopApp extends StatelessWidget {
  const WorkshopApp({super.key});

  @override
  Widget build(BuildContext context) {
    return MaterialApp(
      debugShowCheckedModeBanner: false,
      title: 'Workshop',
      theme: ThemeData(
        useMaterial3: true,
        scaffoldBackgroundColor: const Color(0xFFF3EFE9),
        colorScheme: ColorScheme.fromSeed(
          seedColor: const Color(0xFF122E47),
          surface: const Color(0xFFF3EFE9),
        ),
        fontFamily: 'sans-serif',
      ),
      home: const ProfilePage(),
    );
  }
}
