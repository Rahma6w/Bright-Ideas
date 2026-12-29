// Bright Ideas — Widget Flutter réutilisable (workbench_section) de l'interface mobile.
import 'package:flutter/material.dart';
import 'package:provider/provider.dart';

import '../config/app_theme.dart';
import '../config/strings.dart';
import '../services/api_client.dart';
import '../services/bright_ideas_api.dart';
import 'state_messages.dart';

/// The workbench: prototypes and field notes a member is working on. On your own profile you can add and remove them.
class WorkbenchSection extends StatefulWidget {
  const WorkbenchSection({super.key, required this.userId, this.editable = false});
  final String userId;
  final bool editable;

  @override
  State<WorkbenchSection> createState() => _WorkbenchSectionState();
}

// Classe _WorkbenchSectionState : gère l'affichage ou la logique associée.
class _WorkbenchSectionState extends State<WorkbenchSection> {
  List<Map<String, dynamic>>? _projects;
  String? _error;

  @override
  // Méthode initState : traite cette action ou construit l'interface.
  void initState() {
    super.initState();
    _load();
  }

  // Méthode _load : traite cette action ou construit l'interface.
  Future<void> _load() async {
    try {
      final list = await context.read<BrightIdeasApi>().userProjects(widget.userId);
      if (mounted) setState(() {
        _projects = list;
        _error = null;
      });
    } on ApiException catch (problem) {
      if (mounted) setState(() => _error = problem.message);
    }
  }

  // Méthode _add : traite cette action ou construit l'interface.
  Future<void> _add() async {
    final api = context.read<BrightIdeasApi>();
    final title = TextEditingController();
    final description = TextEditingController();
    var type = 'PROTOTYPE';
    String? problem;
    final saved = await showDialog<bool>(
      context: context,
      builder: (dialog) => StatefulBuilder(
        builder: (dialog, setInner) => AlertDialog(
          title: Text(tr('Add to the workbench')),
          content: SingleChildScrollView(
            child: Column(
              mainAxisSize: MainAxisSize.min,
              children: [
                TextField(controller: title, maxLength: 120, decoration: AppTheme.inputDecoration(hint: tr('Title'))),
                const SizedBox(height: 8),
                TextField(controller: description, maxLength: 300, maxLines: 3, decoration: AppTheme.inputDecoration(hint: tr('Description'))),
                const SizedBox(height: 8),
                DropdownButtonFormField<String>(
                  value: type,
                  decoration: AppTheme.inputDecoration(),
                  items: [
                    DropdownMenuItem<String>(value: 'PROTOTYPE', child: Text(tr('Prototype'))),
                    DropdownMenuItem<String>(value: 'FIELD_NOTES', child: Text(tr('Field notes'))),
                  ],
                  onChanged: (value) => setInner(() => type = value ?? type),
                ),
                if (problem != null) Padding(padding: const EdgeInsets.only(top: 8), child: Text(problem!, style: const TextStyle(color: AppColors.danger))),
              ],
            ),
          ),
          actions: [
            TextButton(onPressed: () => Navigator.of(dialog).pop(false), child: Text(tr('Cancel'))),
            TextButton(
              onPressed: () async {
                try {
                  await api.createProject(title: title.text.trim(), description: description.text.trim(), type: type);
                  if (dialog.mounted) Navigator.of(dialog).pop(true);
                } on ApiException catch (failure) {
                  setInner(() => problem = failure.errors.values.isNotEmpty ? failure.errors.values.first : failure.message);
                }
              },
              child: Text(tr('Save')),
            ),
          ],
        ),
      ),
    );
    title.dispose();
    description.dispose();
    if (saved == true) _load();
  }

  // Méthode _remove : traite cette action ou construit l'interface.
  Future<void> _remove(String projectId) async {
    try {
      await context.read<BrightIdeasApi>().deleteProject(projectId);
      _load();
    } on ApiException catch (problem) {
      if (mounted) ScaffoldMessenger.of(context).showSnackBar(SnackBar(content: Text(problem.message)));
    }
  }

  @override
  // Méthode build : traite cette action ou construit l'interface.
  Widget build(BuildContext context) {
    final projects = _projects;
    return Column(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        Row(
          children: [
            Expanded(child: Text(tr('On the workbench'), style: const TextStyle(color: AppColors.heading, fontWeight: FontWeight.w700, fontSize: 18))),
            if (widget.editable) IconButton(tooltip: tr('Add to the workbench'), icon: const Icon(Icons.add_circle_outline), onPressed: _add),
          ],
        ),
        if (_error != null && projects == null)
          ErrorMessage(message: _error!, onRetry: _load)
        else if (projects == null)
          const Loading()
        else if (projects.isEmpty)
          Text(tr('Nothing on the workbench yet.'), style: const TextStyle(color: AppColors.muted))
        else
          for (final project in projects)
            Card(
              margin: const EdgeInsets.only(bottom: 8),
              elevation: 0,
              color: AppColors.surface,
              shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(12), side: const BorderSide(color: AppColors.border)),
              child: ListTile(
                title: Text('${project['title']}', style: const TextStyle(fontWeight: FontWeight.w700)),
                subtitle: Text('${project['type'] == 'FIELD_NOTES' ? tr('Field notes') : tr('Prototype')} · ${project['description']}'),
                trailing: widget.editable ? IconButton(icon: const Icon(Icons.delete_outline), onPressed: () => _remove('${project['projectId']}')) : null,
              ),
            ),
      ],
    );
  }
}
