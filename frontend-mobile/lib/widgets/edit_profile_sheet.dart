// Bright Ideas — Widget Flutter réutilisable (edit_profile_sheet) de l'interface mobile.
import 'package:flutter/material.dart';
import 'package:image_picker/image_picker.dart';
import 'package:provider/provider.dart';

import '../config/app_theme.dart';
import '../config/strings.dart';
import '../models/user.dart';
import '../services/api_client.dart';
import '../services/bright_ideas_api.dart';
import '../state/session_controller.dart';
import 'auth_form_bits.dart';

/// Edit name, bio, location and profile photo (taken with the camera or chosen from the gallery).
Future<void> showEditProfileSheet(BuildContext context, AppUser user) {
  return showModalBottomSheet<void>(
    context: context,
    isScrollControlled: true,
    backgroundColor: AppColors.bg,
    builder: (_) => Padding(
      padding: EdgeInsets.only(bottom: MediaQuery.of(context).viewInsets.bottom),
      child: _EditProfile(user: user),
    ),
  );
}

// Classe _EditProfile : gère l'affichage ou la logique associée.
class _EditProfile extends StatefulWidget {
  const _EditProfile({required this.user});
  final AppUser user;

  @override
  State<_EditProfile> createState() => _EditProfileState();
}

// Classe _EditProfileState : gère l'affichage ou la logique associée.
class _EditProfileState extends State<_EditProfile> {
  late final _name = TextEditingController(text: widget.user.name);
  late final _bio = TextEditingController(text: widget.user.bio);
  late final _location = TextEditingController(text: widget.user.location);
  final _picker = ImagePicker();
  XFile? _photoFile;
  String? _error;
  Map<String, String> _fieldErrors = const {};
  bool _busy = false;

  @override
  // Méthode dispose : traite cette action ou construit l'interface.
  void dispose() {
    _name.dispose();
    _bio.dispose();
    _location.dispose();
    super.dispose();
  }

  // Méthode _photo : traite cette action ou construit l'interface.
  Future<void> _photo(ImageSource source) async {
    try {
      final file = await _picker.pickImage(source: source, maxWidth: 800, imageQuality: 85);
      if (file != null) setState(() => _photoFile = file);
    } catch (_) {
      setState(() => _error = 'The camera or gallery could not be opened.');
    }
  }

  // Méthode _save : traite cette action ou construit l'interface.
  Future<void> _save() async {
    final api = context.read<BrightIdeasApi>();
    final session = context.read<SessionController>();
    final navigator = Navigator.of(context);
    setState(() {
      _busy = true;
      _error = null;
      _fieldErrors = const {};
    });
    try {
      final avatar = _photoFile == null ? widget.user.avatarUrl : await api.uploadFile(_photoFile!);
      await api.updateProfile(name: _name.text.trim(), bio: _bio.text.trim(), location: _location.text.trim(), avatarUrl: avatar);
      await session.reload();
      navigator.pop();
    } on ApiException catch (problem) {
      setState(() {
        _error = problem.errors.isEmpty ? problem.message : null;
        _fieldErrors = problem.errors;
        _busy = false;
      });
    }
  }

  @override
  // Méthode build : traite cette action ou construit l'interface.
  Widget build(BuildContext context) {
    return SafeArea(
      child: SingleChildScrollView(
        padding: const EdgeInsets.all(20),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Text(tr('Edit profile'), style: const TextStyle(color: AppColors.heading, fontWeight: FontWeight.w700, fontSize: 20)),
            const SizedBox(height: 12),
            if (_error != null) FormAlert(_error!),
            LabeledField(label: tr('Name'), controller: _name, error: _fieldErrors['name']),
            LabeledField(label: tr('Bio'), controller: _bio, error: _fieldErrors['bio']),
            LabeledField(label: tr('Location'), controller: _location, error: _fieldErrors['location']),
            Text(tr('Profile photo') + (_photoFile == null ? '' : ' ✓'), style: const TextStyle(color: AppColors.heading, fontWeight: FontWeight.w700)),
            const SizedBox(height: 8),
            Row(
              children: [
                Expanded(child: OutlinedButton.icon(onPressed: () => _photo(ImageSource.camera), icon: const Icon(Icons.photo_camera_outlined), label: Text(tr('Take a photo')))),
                const SizedBox(width: 8),
                Expanded(child: OutlinedButton.icon(onPressed: () => _photo(ImageSource.gallery), icon: const Icon(Icons.photo_library_outlined), label: Text(tr('Choose from gallery')))),
              ],
            ),
            const SizedBox(height: 16),
            FilledButton(onPressed: _busy ? null : _save, child: Text(_busy ? '…' : tr('Save'))),
          ],
        ),
      ),
    );
  }
}
