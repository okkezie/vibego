import 'package:flutter/material.dart';

import '../../models/request_model.dart';
import '../../state/app_controller.dart';
import '../../widgets/section_header.dart';
import '../../widgets/status_pill.dart';
import '../../widgets/vibego_button.dart';

class RequestDetailScreen extends StatefulWidget {
  const RequestDetailScreen({super.key, required this.request});

  final RequestModel request;

  @override
  State<RequestDetailScreen> createState() => _RequestDetailScreenState();
}

class _RequestDetailScreenState extends State<RequestDetailScreen> {
  bool _loading = false;

  @override
  Widget build(BuildContext context) {
    final request = widget.request;
    final canCancel = request.status == 'PENDING' || request.status == 'CREATED' || request.status == 'PROCESSING';
    final canMarkReceived = request.orderStatus == 'DELIVERED';

    return Scaffold(
      appBar: AppBar(
        title: Text('Request #${request.id ?? ''}'),
        leading: IconButton(
          icon: const Icon(Icons.arrow_back),
          onPressed: () => Navigator.of(context).pop(),
        ),
      ),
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
          if (request.orderId != null)
            _DetailRow(label: 'Order ID', value: request.orderId.toString()),
          if (request.orderStatus != null)
            _DetailRow(label: 'Order Status', value: request.orderStatus!),
          const SizedBox(height: 24),
          if (canMarkReceived)
            VibegoButton(
              label: 'Mark Order Received',
              onPressed: _loading ? null : _markOrderReceived,
              loading: _loading,
              icon: Icons.check_circle_outline,
            ),
          const SizedBox(height: 12),
          if (canCancel)
            VibegoButton(
              label: 'Cancel Request',
              onPressed: _loading ? null : _cancelRequest,
              loading: _loading,
              icon: Icons.cancel_outlined,
            ),
          if (!canCancel)
            const Padding(
              padding: EdgeInsets.symmetric(vertical: 16),
              child: Text(
                'This request has been accepted by a driver and cannot be cancelled by you.',
                textAlign: TextAlign.center,
                style: TextStyle(color: Colors.grey, fontStyle: FontStyle.italic),
              ),
            ),
        ],
      ),
    );
  }

  Future<void> _markOrderReceived() async {
    if (widget.request.orderId == null) return;
    setState(() => _loading = true);
    try {
      await AppController.of(context).updateOrderStatus(widget.request.orderId!, 'RECEIVED');
      if (mounted) {
        ScaffoldMessenger.of(context).showSnackBar(const SnackBar(content: Text('Order marked as received')));
      }
    } catch (e) {
      if (mounted) {
        ScaffoldMessenger.of(context).showSnackBar(SnackBar(content: Text('Error: $e')));
      }
    } finally {
      if (mounted) setState(() => _loading = false);
    }
  }

  Future<void> _cancelRequest() async {
    if (widget.request.id == null) return;

    final confirmed = await showDialog<bool>(
      context: context,
      builder: (context) => AlertDialog(
        title: const Text('Cancel Request'),
        content: const Text('Are you sure you want to cancel this request?'),
        actions: [
          TextButton(onPressed: () => Navigator.of(context).pop(false), child: const Text('No')),
          ElevatedButton(onPressed: () => Navigator.of(context).pop(true), child: const Text('Yes, Cancel')),
        ],
      ),
    );

    if (confirmed != true) return;

    setState(() => _loading = true);
    try {
      await AppController.of(context).updateRequestStatus(widget.request.id!, 'CANCELLED');
      if (mounted) {
        Navigator.of(context).pop();
        ScaffoldMessenger.of(context).showSnackBar(const SnackBar(content: Text('Request cancelled')));
      }
    } catch (e) {
      if (mounted) {
        ScaffoldMessenger.of(context).showSnackBar(SnackBar(content: Text('Error: $e')));
      }
    } finally {
      if (mounted) setState(() => _loading = false);
    }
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
