import 'package:flutter/material.dart';

import '../../models/request_model.dart';
import '../../state/app_controller.dart';
import '../../widgets/section_header.dart';
import '../../widgets/status_pill.dart';

class RequestDetailScreen extends StatefulWidget {
  const RequestDetailScreen({super.key, required this.request, this.allowStatusUpdate = true});

  final RequestModel request;
  final bool allowStatusUpdate;

  @override
  State<RequestDetailScreen> createState() => _RequestDetailScreenState();
}

class _RequestDetailScreenState extends State<RequestDetailScreen> {
  final _statusController = TextEditingController(text: 'MATCHED');

  @override
  void dispose() {
    _statusController.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    final request = widget.request;
    return Scaffold(
      appBar: AppBar(title: Text('Request #${request.id ?? ''}')),
      body: ListView(
        padding: const EdgeInsets.all(20),
        children: [
          const SectionHeader(title: 'Request Details'),
          const SizedBox(height: 12),
          StatusPill(status: request.status ?? 'CREATED'),
          const SizedBox(height: 16),
          _DetailRow(label: 'User ID', value: request.userId),
          _DetailRow(label: 'Package', value: '${request.packageType} • ${request.category}'),
          _DetailRow(label: 'Urgency', value: request.urgency),
          _DetailRow(label: 'Weight', value: '${request.weight} kg'),
          _DetailRow(label: 'Fragile', value: request.fragility ? 'Yes' : 'No'),
          _DetailRow(label: 'Pickup', value: request.pickupLocation),
          _DetailRow(label: 'Drop-off', value: request.deliveryLocation),
          if (request.description.isNotEmpty)
            _DetailRow(label: 'Notes', value: request.description),
          if (widget.allowStatusUpdate) ...[
            const SizedBox(height: 24),
            Text('Update Status', style: Theme.of(context).textTheme.titleMedium?.copyWith(fontWeight: FontWeight.bold)),
            const SizedBox(height: 8),
            TextField(
              controller: _statusController,
              decoration: const InputDecoration(labelText: 'New status'),
            ),
            const SizedBox(height: 12),
            ElevatedButton.icon(
              onPressed: request.id == null
                  ? null
                  : () => AppController.of(context).updateRequestStatus(
                        request.id!,
                        _statusController.text.trim(),
                      ),
              icon: const Icon(Icons.sync),
              label: const Text('Update Status'),
            ),
          ],
        ],
      ),
    );
  }
}

class _DetailRow extends StatelessWidget {
  const _DetailRow({required this.label, required this.value});

  final String label;
  final String value;

  @override
  Widget build(BuildContext context) {
    return Padding(
      padding: const EdgeInsets.symmetric(vertical: 6),
      child: Row(
        children: [
          SizedBox(width: 120, child: Text(label, style: const TextStyle(fontWeight: FontWeight.w600))),
          Expanded(child: Text(value)),
        ],
      ),
    );
  }
}
