import 'package:flutter/material.dart';

import 'package:provider/provider.dart';

import '../../constants.dart';
import '../../models/request_model.dart';
import '../../state/app_controller.dart';
import '../../state/session_store.dart';
import '../../widgets/vibego_button.dart';
import 'request_detail_screen.dart';

class CreateRequestScreen extends StatefulWidget {
  const CreateRequestScreen({super.key});

  @override
  State<CreateRequestScreen> createState() => _CreateRequestScreenState();
}

class _CreateRequestScreenState extends State<CreateRequestScreen> {
  final _formKey = GlobalKey<FormState>();
  final _weightController = TextEditingController(text: '2.5');
  final _descriptionController = TextEditingController();
  final _pickupController = TextEditingController(text: 'Warehouse A');
  final _pickupLatController = TextEditingController(text: '37.7749');
  final _pickupLngController = TextEditingController(text: '-122.4194');
  final _deliveryController = TextEditingController(text: 'Customer Dock');
  final _deliveryLatController = TextEditingController(text: '37.7849');
  final _deliveryLngController = TextEditingController(text: '-122.4094');
  final _callbackController = TextEditingController(text: 'http://localhost:3000/callback');

  String _packageType = VibegoConstants.packageTypes.first;
  String _urgency = VibegoConstants.urgencyLevels.first;
  String _category = VibegoConstants.packageCategories.first;
  bool _fragility = false;
  bool _loading = false;

  @override
  void dispose() {
    _weightController.dispose();
    _descriptionController.dispose();
    _pickupController.dispose();
    _pickupLatController.dispose();
    _pickupLngController.dispose();
    _deliveryController.dispose();
    _deliveryLatController.dispose();
    _deliveryLngController.dispose();
    _callbackController.dispose();
    super.dispose();
  }

  Future<void> _submit() async {
    if (!_formKey.currentState!.validate()) return;

    final confirmed = await showDialog<bool>(
      context: context,
      builder: (context) => AlertDialog(
        title: const Text('Submit Request'),
        content: const Text('Do you want to create this delivery request?'),
        actions: [
          TextButton(onPressed: () => Navigator.of(context).pop(false), child: const Text('Cancel')),
          ElevatedButton(onPressed: () => Navigator.of(context).pop(true), child: const Text('Create')),
        ],
      ),
    );

    if (confirmed != true) return;

    setState(() => _loading = true);

    final session = Provider.of<SessionStore>(context, listen: false);
    final userId = session.user?.id.toString() ?? session.auth?.username ?? '';

    final request = RequestModel(
      userId: userId,
      packageType: _packageType,
      weight: double.tryParse(_weightController.text.trim()) ?? 0,
      fragility: _fragility,
      description: _descriptionController.text.trim(),
      urgency: _urgency,
      category: _category,
      pickupLocation: _pickupController.text.trim(),
      pickupLatitude: double.tryParse(_pickupLatController.text.trim()) ?? 0,
      pickupLongitude: double.tryParse(_pickupLngController.text.trim()) ?? 0,
      deliveryLocation: _deliveryController.text.trim(),
      deliveryLatitude: double.tryParse(_deliveryLatController.text.trim()) ?? 0,
      deliveryLongitude: double.tryParse(_deliveryLngController.text.trim()) ?? 0,
      callbackUrl: _callbackController.text.trim().isEmpty ? null : _callbackController.text.trim(),
    );

    final created = await AppController.of(context).createRequest(request);
    if (mounted) {
      ScaffoldMessenger.of(context).showSnackBar(const SnackBar(content: Text('Request submitted')));
      _formKey.currentState?.reset();
    }
    if (mounted) {
      setState(() => _loading = false);
    }
    if (mounted && created != null) {
      Navigator.of(context).push(
        MaterialPageRoute(builder: (_) => RequestDetailScreen(request: created)),
      );
    }
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      body: SafeArea(
        child: SingleChildScrollView(
          padding: const EdgeInsets.all(20),
          child: Form(
            key: _formKey,
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                Text('New Delivery Request', style: Theme.of(context).textTheme.headlineSmall?.copyWith(fontWeight: FontWeight.bold)),
                const SizedBox(height: 8),
                Text('Fill out the details to dispatch a package.', style: Theme.of(context).textTheme.bodyMedium),
                const SizedBox(height: 20),
                DropdownButtonFormField<String>(
                  value: _packageType,
                  items: VibegoConstants.packageTypes
                      .map((type) => DropdownMenuItem(value: type, child: Text(type)))
                      .toList(),
                  onChanged: (value) => setState(() => _packageType = value ?? _packageType),
                  decoration: const InputDecoration(labelText: 'Package type'),
                ),
                const SizedBox(height: 12),
                DropdownButtonFormField<String>(
                  value: _category,
                  items: VibegoConstants.packageCategories
                      .map((type) => DropdownMenuItem(value: type, child: Text(type)))
                      .toList(),
                  onChanged: (value) => setState(() => _category = value ?? _category),
                  decoration: const InputDecoration(labelText: 'Category'),
                ),
                const SizedBox(height: 12),
                DropdownButtonFormField<String>(
                  value: _urgency,
                  items: VibegoConstants.urgencyLevels
                      .map((type) => DropdownMenuItem(value: type, child: Text(type)))
                      .toList(),
                  onChanged: (value) => setState(() => _urgency = value ?? _urgency),
                  decoration: const InputDecoration(labelText: 'Urgency'),
                ),
                const SizedBox(height: 12),
                TextFormField(
                  controller: _weightController,
                  decoration: const InputDecoration(labelText: 'Weight (kg)'),
                  keyboardType: TextInputType.number,
                ),
                const SizedBox(height: 12),
                SwitchListTile(
                  contentPadding: EdgeInsets.zero,
                  value: _fragility,
                  onChanged: (value) => setState(() => _fragility = value),
                  title: const Text('Fragile package'),
                ),
                TextFormField(
                  controller: _descriptionController,
                  decoration: const InputDecoration(labelText: 'Description'),
                  maxLines: 2,
                ),
                const SizedBox(height: 20),
                Text('Pickup Details', style: Theme.of(context).textTheme.titleMedium?.copyWith(fontWeight: FontWeight.bold)),
                const SizedBox(height: 12),
                TextFormField(
                  controller: _pickupController,
                  decoration: const InputDecoration(labelText: 'Pickup address'),
                  validator: (value) => value == null || value.isEmpty ? 'Enter a pickup location' : null,
                ),
                const SizedBox(height: 12),
                Row(
                  children: [
                    Expanded(
                      child: TextFormField(
                        controller: _pickupLatController,
                        decoration: const InputDecoration(labelText: 'Pickup latitude'),
                        keyboardType: TextInputType.number,
                      ),
                    ),
                    const SizedBox(width: 12),
                    Expanded(
                      child: TextFormField(
                        controller: _pickupLngController,
                        decoration: const InputDecoration(labelText: 'Pickup longitude'),
                        keyboardType: TextInputType.number,
                      ),
                    ),
                  ],
                ),
                const SizedBox(height: 20),
                Text('Delivery Details', style: Theme.of(context).textTheme.titleMedium?.copyWith(fontWeight: FontWeight.bold)),
                const SizedBox(height: 12),
                TextFormField(
                  controller: _deliveryController,
                  decoration: const InputDecoration(labelText: 'Delivery address'),
                  validator: (value) => value == null || value.isEmpty ? 'Enter a delivery location' : null,
                ),
                const SizedBox(height: 12),
                Row(
                  children: [
                    Expanded(
                      child: TextFormField(
                        controller: _deliveryLatController,
                        decoration: const InputDecoration(labelText: 'Delivery latitude'),
                        keyboardType: TextInputType.number,
                      ),
                    ),
                    const SizedBox(width: 12),
                    Expanded(
                      child: TextFormField(
                        controller: _deliveryLngController,
                        decoration: const InputDecoration(labelText: 'Delivery longitude'),
                        keyboardType: TextInputType.number,
                      ),
                    ),
                  ],
                ),
                const SizedBox(height: 20),
                TextFormField(
                  controller: _callbackController,
                  decoration: const InputDecoration(labelText: 'Callback URL (optional)'),
                ),
                const SizedBox(height: 24),
                VibegoButton(
                  label: 'Submit Request',
                  onPressed: _loading ? null : _submit,
                  loading: _loading,
                  icon: Icons.send,
                ),
              ],
            ),
          ),
        ),
      ),
    );
  }
}
