// Bright Ideas — Écran Flutter (idea_form_screen) de l'application mobile Android.
import 'package:flutter/material.dart';
import 'package:image_picker/image_picker.dart';
import 'package:provider/provider.dart';

import '../config/app_theme.dart';
import '../config/categories.dart';
import '../config/strings.dart';
import '../models/post.dart';
import '../services/api_client.dart';
import '../services/bright_ideas_api.dart';
import '../state/session_controller.dart';
import '../widgets/auth_form_bits.dart';
import 'login_screen.dart';

/// Create a new idea, or edit one of your own (pass [post]). The camera and the video recorder only exist on the phone.
class IdeaFormScreen extends StatefulWidget {
  const IdeaFormScreen({super.key, this.post});
  final Post? post;

  @override
  State<IdeaFormScreen> createState() => _IdeaFormScreenState();
}

// Classe _IdeaFormScreenState : gère l'affichage ou la logique associée.
class _IdeaFormScreenState extends State<IdeaFormScreen> {
  final _title = TextEditingController();
  final _description = TextEditingController();
  final _picker = ImagePicker();
  String _category = 'TECH';
  bool _isPublic = true;
  bool _reactions = true;
  List<String> _keptMedia = [];
  final List<XFile> _newFiles = []; // paths of pictures and videos picked on the phone
  bool _sending = false;
  String? _error;
  Map<String, String> _fieldErrors = const {};

  bool get _editing => widget.post != null;

  @override
  // Méthode initState : traite cette action ou construit l'interface.
  void initState() {
    super.initState();
    final post = widget.post;
    if (post != null) {
      _title.text = post.title;
      _description.text = post.description;
      _category = post.category;
      _isPublic = post.visibility == 'PUBLIC';
      _reactions = post.communityReactionEnabled;
      _keptMedia = List<String>.of(post.mediaUrls);
    }
  }

  @override
  // Méthode dispose : traite cette action ou construit l'interface.
  void dispose() {
    _title.dispose();
    _description.dispose();
    super.dispose();
  }

  // Méthode _pick : traite cette action ou construit l'interface.
  Future<void> _pick(Future<XFile?> Function() chooser) async {
    try {
      final file = await chooser();
      if (file != null) setState(() => _newFiles.add(file));
    } catch (_) {
      setState(() => _error = 'The camera or gallery could not be opened.');
    }
  }

  // Méthode _save : traite cette action ou construit l'interface.
  Future<void> _save(String status) async {
    final session = context.read<SessionController>();
    final api = context.read<BrightIdeasApi>();
    final messenger = ScaffoldMessenger.of(context);
    final navigator = Navigator.of(context);
    if (_title.text.trim().isEmpty) {
      setState(() => _fieldErrors = {'title': tr('Give your idea a title first.')});
      return;
    }
    if (_description.text.trim().isEmpty) {
      setState(() => _fieldErrors = {'description': tr('Add a description so people understand your idea.')});
      return;
    }
    if (!await session.ensureSignedIn()) {
      if (mounted) navigator.push(MaterialPageRoute<void>(builder: (_) => const LoginScreen()));
      return;
    }
    setState(() {
      _sending = true;
      _error = null;
      _fieldErrors = const {};
    });
    try {
      final uploaded = <String>[];
            for (final file in _newFiles) {
              uploaded.add(await api.uploadFile(file));
      }
      final body = {
        'title': _title.text.trim(),
        'description': _description.text.trim(),
        'category': _category,
        'visibility': _isPublic ? 'PUBLIC' : 'PRIVATE',
        'status': status,
        'mediaUrls': [..._keptMedia, ...uploaded],
        'communityReactionEnabled': _reactions,
      };
      if (_editing) {
        await api.updatePost(widget.post!.postId, body);
      } else {
        await api.createPost(body);
      }
      messenger.showSnackBar(SnackBar(content: Text(status == 'DRAFT' ? tr('Your draft has been saved') : tr('Your idea is now published'))));
      navigator.pop(true);
    } on ApiException catch (problem) {
      setState(() {
        _error = problem.errors.isEmpty ? problem.message : null;
        _fieldErrors = problem.errors;
      });
    } finally {
      if (mounted) setState(() => _sending = false);
    }
  }

  @override
  // Méthode build : traite cette action ou construit l'interface.
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppTheme.appBar(title: _editing ? tr('Edit idea') : tr('New idea')),
      body: SafeArea(
        child: ListView(
          padding: const EdgeInsets.all(20),
          children: [
            if (_error != null) FormAlert(_error!),
            LabeledField(label: tr('Title'), controller: _title, error: _fieldErrors['title']),
            _label(tr('Description')),
            TextField(
              controller: _description,
              minLines: 5,
              maxLines: 10,
              maxLength: 10000,
              decoration: AppTheme.inputDecoration(error: _fieldErrors['description']),
            ),
            const SizedBox(height: 8),
            _label(tr('Category')),
            DropdownButtonFormField<String>(
              value: _category,
              decoration: AppTheme.inputDecoration(),
              items: [for (final c in categories) DropdownMenuItem<String>(value: c.id, child: Text(tr(c.label)))],
              onChanged: (value) => setState(() => _category = value ?? _category),
            ),
            SwitchListTile(
              contentPadding: EdgeInsets.zero,
              title: Text(_isPublic ? tr('Public') : tr('Private')),
              value: _isPublic,
              onChanged: (value) => setState(() => _isPublic = value),
            ),
            SwitchListTile(
              contentPadding: EdgeInsets.zero,
              title: Text(tr('Let the community react')),
              value: _reactions,
              onChanged: (value) => setState(() => _reactions = value),
            ),
            _label(tr('Attachments')),
            Wrap(
              spacing: 8,
              runSpacing: 4,
              children: [
                for (final url in _keptMedia)
                  InputChip(label: Text(url.split('/').last, overflow: TextOverflow.ellipsis), onDeleted: () => setState(() => _keptMedia.remove(url))),
                for (final file in _newFiles)
                  InputChip(label: Text(file.name, overflow: TextOverflow.ellipsis), onDeleted: () => setState(() => _newFiles.remove(file))),
              ],
            ),
            const SizedBox(height: 8),
            OutlinedButton.icon(
              onPressed: _sending ? null : () => _pick(() => _picker.pickImage(source: ImageSource.camera, maxWidth: 1600, imageQuality: 85)),
              icon: const Icon(Icons.photo_camera_outlined),
              label: Text(tr('Take a photo')),
            ),
            const SizedBox(height: 8),
            OutlinedButton.icon(
              onPressed: _sending ? null : () => _pick(() => _picker.pickImage(source: ImageSource.gallery, maxWidth: 1600, imageQuality: 85)),
              icon: const Icon(Icons.photo_library_outlined),
              label: Text(tr('Choose from gallery')),
            ),
            const SizedBox(height: 8),
            OutlinedButton.icon(
              onPressed: _sending ? null : () => _pick(() => _picker.pickVideo(source: ImageSource.gallery, maxDuration: const Duration(minutes: 2))),
              icon: const Icon(Icons.videocam_outlined),
              label: Text(tr('Record or choose a video')),
            ),
            const SizedBox(height: 24),
            FilledButton(onPressed: _sending ? null : () => _save('ACTIVE'), child: Text(_sending ? '…' : tr('Publish idea'))),
            const SizedBox(height: 10),
            OutlinedButton(onPressed: _sending ? null : () => _save('DRAFT'), child: Text(tr('Save draft'))),
          ],
        ),
      ),
    );
  }

  Widget _label(String text) => Padding(
        padding: const EdgeInsets.only(bottom: 6, top: 4),
        child: Text(text, style: const TextStyle(color: AppColors.heading, fontWeight: FontWeight.w700, fontSize: 14)),
      );
}
