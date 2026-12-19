import 'package:file_picker/file_picker.dart';
import 'package:flutter/material.dart';

import '../api_client.dart';
import '../models.dart';
import '../theme.dart';
import '../utils.dart';
import '../widgets/app_widgets.dart';

/// A file chosen on the phone and not uploaded yet.
class _PickedFile {
  _PickedFile(this.path, this.name, this.size);
  final String path;
  final String name;
  final int size;
}

/// Figma frame "04 · Create idea / Mobile".
/// Used as the "+" tab (editing == null) and also opened on top to edit an idea.
class IdeaFormScreen extends StatefulWidget {
  const IdeaFormScreen({super.key, this.editing, this.onDone});

  /// The idea to edit, or null to write a new one.
  final Post? editing;

  /// Used by the "+" tab: called after the idea was saved.
  final void Function(Post post)? onDone;

  @override
  State<IdeaFormScreen> createState() => _IdeaFormScreenState();
}

class _IdeaFormScreenState extends State<IdeaFormScreen> {
  final TextEditingController title = TextEditingController();
  final TextEditingController description = TextEditingController();
  String? category;
  String visibility = 'PUBLIC';
  bool reactions = true;

  final List<String> uploadedUrls = []; // already on the server
  final List<_PickedFile> pickedFiles = []; // waiting to be uploaded

  Post? saved; // the idea once it exists on the server
  bool busy = false;
  String? formError;
  Map<String, String> fieldErrors = {};

  @override
  void initState() {
    super.initState();
    final Post? post = widget.editing;
    if (post != null) _fill(post);
  }

  void _fill(Post post) {
    saved = post;
    title.text = post.title;
    description.text = post.description;
    category = post.category;
    visibility = post.visibility;
    reactions = post.communityReactionEnabled;
    uploadedUrls
      ..clear()
      ..addAll(post.mediaUrls);
  }

  void _reset() {
    saved = null;
    title.clear();
    description.clear();
    category = null;
    visibility = 'PUBLIC';
    reactions = true;
    uploadedUrls.clear();
    pickedFiles.clear();
    formError = null;
    fieldErrors = {};
  }

  @override
  void dispose() {
    title.dispose();
    description.dispose();
    super.dispose();
  }

  Future<void> _pickFiles() async {
    try {
      final FilePickerResult? result = await FilePicker.platform.pickFiles(
        allowMultiple: true,
        type: FileType.custom,
        allowedExtensions: const ['png', 'jpg', 'jpeg', 'gif', 'webp', 'pdf', 'doc', 'docx', 'ppt', 'pptx'],
      );
      if (result == null) return;
      final List<String> skipped = [];
      for (final PlatformFile file in result.files) {
        final String? path = file.path;
        if (path == null || !filePattern.hasMatch(file.name)) {
          skipped.add(file.name);
        } else if (file.size > maxFileSize) {
          skipped.add('${file.name} (over 20 MB)');
        } else if (uploadedUrls.length + pickedFiles.length >= 10) {
          skipped.add('${file.name} (10 files maximum)');
        } else {
          pickedFiles.add(_PickedFile(path, file.name, file.size));
        }
      }
      setState(() {});
      if (skipped.isNotEmpty && mounted) showMessage(context, 'Not added: ${skipped.join(', ')}');
    } catch (_) {
      if (mounted) showMessage(context, 'We could not open the file picker.');
    }
  }

  /// Same checks as PostRequest in the back end.
  Map<String, String> _validate() {
    final Map<String, String> problems = {};
    if (title.text.trim().isEmpty) problems['title'] = 'Give your idea a name.';
    if (title.text.trim().length > 120) problems['title'] = 'Keep the title under 120 characters.';
    if (description.text.trim().isEmpty) problems['description'] = 'Tell us a little about it.';
    if (category == null) problems['category'] = 'Select a category.';
    return problems;
  }

  Future<void> _save(String status) async {
    final Map<String, String> problems = _validate();
    if (problems.isNotEmpty) {
      setState(() {
        fieldErrors = problems;
        formError = null;
      });
      return;
    }
    setState(() {
      busy = true;
      fieldErrors = {};
      formError = null;
    });
    try {
      // 1) upload the new files one by one, and remember them so a retry does not upload twice
      while (pickedFiles.isNotEmpty) {
        final _PickedFile file = pickedFiles.first;
        final String url = await ApiClient.instance.upload(file.path, file.name);
        uploadedUrls.add(url);
        pickedFiles.removeAt(0);
      }
      // 2) create or update the idea
      final Map<String, dynamic> body = {
        'title': title.text.trim(),
        'description': description.text.trim(),
        'category': category,
        'visibility': visibility,
        'status': status,
        'mediaUrls': uploadedUrls,
        'communityReactionEnabled': reactions,
      };
      final Post result = saved == null
          ? await ApiClient.instance.createPost(body)
          : await ApiClient.instance.updatePost(saved!.postId, body);
      saved = result;
      if (!mounted) return;
      showMessage(context, status == 'ACTIVE' ? 'Your idea is now published' : 'Your draft has been saved');
      if (widget.editing != null) {
        Navigator.of(context).pop(result);
        return;
      }
      setState(_reset);
      widget.onDone?.call(result);
    } on ApiException catch (e) {
      if (mounted) {
        setState(() {
          formError = e.message;
          fieldErrors = e.errors;
        });
      }
    }
    if (mounted) setState(() => busy = false);
  }

  @override
  Widget build(BuildContext context) {
    final bool editing = widget.editing != null;
    final bool isActive = saved?.status == 'ACTIVE';
    final Widget form = ListView(
      padding: const EdgeInsets.fromLTRB(16, 8, 16, 32),
      children: [
        const Eyebrow('Make room for a possibility'),
        const SizedBox(height: 8),
        PageTitle(editing ? 'Edit your idea.' : 'Every idea starts somewhere.'),
        const SizedBox(height: 8),
        const Text(
          'It doesn’t need to be perfect. It just needs to be shared.',
          style: TextStyle(fontSize: 15.5, color: AppColors.muted, height: 1.4),
        ),
        const SizedBox(height: 18),
        AppCard(
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              if (formError != null) ...[ErrorBanner(formError!), const SizedBox(height: 14)],
              AppTextField(
                label: 'Title · ${title.text.length} / 120',
                controller: title,
                hint: 'Give your idea a clear, memorable name',
                maxLength: 120,
                error: fieldErrors['title'],
                onChanged: (String _) => setState(() {}),
              ),
              const SizedBox(height: 16),
              AppTextField(
                label: 'Description',
                controller: description,
                hint: 'What should exist, and why does it matter?\n\nWho could it help? What would you like feedback on?\n\nStart with the problem. Dream a little.',
                minLines: 7,
                maxLines: 14,
                maxLength: 10000,
                error: fieldErrors['description'],
              ),
              const SizedBox(height: 16),
              AppDropdown(
                label: 'Category',
                value: category,
                hint: 'Select a category',
                error: fieldErrors['category'],
                items: [
                  for (final Option option in categories) DropdownMenuItem<String>(value: option.id, child: Text(option.label)),
                ],
                onChanged: (String? value) => setState(() => category = value),
              ),
              const SizedBox(height: 16),
              AppDropdown(
                label: 'Visibility',
                value: visibility,
                error: fieldErrors['visibility'],
                items: const [
                  DropdownMenuItem<String>(value: 'PUBLIC', child: Text('Public · Anyone can discover this')),
                  DropdownMenuItem<String>(value: 'PRIVATE', child: Text('Private · Only you can see this')),
                ],
                onChanged: (String? value) => setState(() => visibility = value ?? 'PUBLIC'),
              ),
              const SizedBox(height: 16),
              _dropzone(),
              if (fieldErrors['mediaUrls'] != null)
                Padding(
                  padding: const EdgeInsets.only(top: 6),
                  child: Text(fieldErrors['mediaUrls']!, style: const TextStyle(fontSize: 12.5, color: AppColors.error)),
                ),
              const SizedBox(height: 12),
              ..._fileList(),
              const SizedBox(height: 8),
              Row(
                children: [
                  const Expanded(
                    child: Column(
                      crossAxisAlignment: CrossAxisAlignment.start,
                      children: [
                        Text('Let the community react', style: TextStyle(fontWeight: FontWeight.w700, color: AppColors.heading, fontSize: 15)),
                        SizedBox(height: 2),
                        Text('Fire builds momentum. Ice opens a rethink.', style: TextStyle(fontSize: 13, color: AppColors.muted)),
                      ],
                    ),
                  ),
                  Switch(
                    value: reactions,
                    activeTrackColor: AppColors.primary,
                    onChanged: (bool value) => setState(() => reactions = value),
                  ),
                ],
              ),
              const SizedBox(height: 18),
              Row(
                children: [
                  Expanded(
                    child: SecondaryButton(
                      label: isActive ? 'Move back to draft' : 'Save draft',
                      onPressed: busy ? null : () => _save('DRAFT'),
                    ),
                  ),
                  const SizedBox(width: 12),
                  Expanded(
                    child: PrimaryButton(
                      label: isActive ? 'Save changes' : 'Publish idea',
                      busy: busy,
                      onPressed: () => _save('ACTIVE'),
                    ),
                  ),
                ],
              ),
              const SizedBox(height: 14),
              const Text(
                'Your idea stays yours. Community support never transfers ownership or equity.',
                style: TextStyle(fontSize: 12.5, color: AppColors.muted, height: 1.4),
              ),
            ],
          ),
        ),
      ],
    );
    if (editing) {
      return Scaffold(appBar: subScreenBar('Edit idea'), body: form);
    }
    return form;
  }

  Widget _dropzone() {
    return InkWell(
      onTap: busy ? null : _pickFiles,
      borderRadius: BorderRadius.circular(14),
      child: Container(
        width: double.infinity,
        padding: const EdgeInsets.symmetric(vertical: 22, horizontal: 16),
        decoration: BoxDecoration(
          color: const Color(0xFFF1F0EC),
          borderRadius: BorderRadius.circular(14),
          border: Border.all(color: AppColors.borderStrong),
        ),
        child: const Column(
          children: [
            Text('+ Drop something that brings it to life',
                textAlign: TextAlign.center,
                style: TextStyle(fontWeight: FontWeight.w700, color: AppColors.heading, fontSize: 15)),
            SizedBox(height: 4),
            Text('Images, PDF, DOCX or PPTX · up to 20 MB', textAlign: TextAlign.center, style: TextStyle(fontSize: 13, color: AppColors.muted)),
            SizedBox(height: 2),
            Text('Choose a file', textAlign: TextAlign.center, style: TextStyle(fontSize: 13, color: AppColors.muted)),
          ],
        ),
      ),
    );
  }

  List<Widget> _fileList() {
    final List<Widget> rows = [];
    for (final String url in uploadedUrls) {
      rows.add(_fileRow(url.split('/').last, () => setState(() => uploadedUrls.remove(url))));
    }
    for (final _PickedFile file in pickedFiles) {
      rows.add(_fileRow(file.name, () => setState(() => pickedFiles.remove(file))));
    }
    return rows;
  }

  Widget _fileRow(String label, VoidCallback onRemove) {
    return Container(
      margin: const EdgeInsets.only(bottom: 6),
      padding: const EdgeInsets.only(left: 12),
      decoration: BoxDecoration(color: AppColors.bg, borderRadius: BorderRadius.circular(10), border: Border.all(color: AppColors.border)),
      child: Row(
        children: [
          const Icon(Icons.attach_file, size: 18, color: AppColors.muted),
          const SizedBox(width: 6),
          Expanded(child: Text(label, maxLines: 1, overflow: TextOverflow.ellipsis, style: const TextStyle(fontSize: 13.5))),
          IconButton(
            tooltip: 'Remove',
            onPressed: busy ? null : onRemove,
            icon: const Icon(Icons.close, size: 18, color: AppColors.muted),
          ),
        ],
      ),
    );
  }
}
