import 'package:flutter/material.dart';
import 'package:provider/provider.dart';

import '../../models/request_model.dart';
import '../../state/app_controller.dart';
import '../../state/app_state.dart';
import '../../widgets/empty_state.dart';
import '../../widgets/section_header.dart';
import 'request_detail_screen.dart';
import '../../widgets/status_pill.dart';

class RequestsScreen extends StatefulWidget {
  const RequestsScreen({super.key});

  @override
  State<RequestsScreen> createState() => _RequestsScreenState();
}

class _RequestsScreenState extends State<RequestsScreen> {
  @override
  void initState() {
    super.initState();
    AppController.of(context).loadRequests();
  }

  @override
  Widget build(BuildContext context) {
    final state = Provider.of<AppState>(context);

    return RefreshIndicator(
      onRefresh: () => AppController.of(context).loadRequests(),
      child: ListView(
        padding: const EdgeInsets.all(20),
        children: [
          const SectionHeader(title: 'Delivery Requests'),
          const SizedBox(height: 16),
          if (state.requests.isEmpty)
            const EmptyState(
              title: 'No requests yet',
              subtitle: 'Create a delivery request and track it here.',
              icon: Icons.inbox_outlined,
            ),
          ...state.requests.map((request) => _RequestCard(request: request)),
        ],
      ),
    );
  }
}

class _RequestCard extends StatelessWidget {
  const _RequestCard({required this.request});

  final RequestModel request;

  @override
  Widget build(BuildContext context) {
    return InkWell(
      onTap: () => Navigator.of(context).push(
        MaterialPageRoute(builder: (_) => RequestDetailScreen(request: request)),
      ),
      child: Container(
        margin: const EdgeInsets.only(bottom: 16),
        padding: const EdgeInsets.all(16),
        decoration: BoxDecoration(
          color: Colors.white,
          borderRadius: BorderRadius.circular(18),
          boxShadow: [
            BoxShadow(color: Colors.black.withOpacity(0.04), blurRadius: 12, offset: const Offset(0, 6)),
          ],
        ),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Row(
              mainAxisAlignment: MainAxisAlignment.spaceBetween,
              children: [
                Text('Request #${request.id ?? '-'}', style: Theme.of(context).textTheme.titleMedium?.copyWith(fontWeight: FontWeight.bold)),
                StatusPill(status: request.status ?? 'CREATED'),
              ],
            ),
            const SizedBox(height: 12),
            Text('Pickup: ${request.pickupLocation}'),
            const SizedBox(height: 4),
            Text('Drop-off: ${request.deliveryLocation}'),
            const SizedBox(height: 8),
            Wrap(
              spacing: 8,
              children: [
                _DetailChip(label: request.category),
                _DetailChip(label: request.packageType),
                _DetailChip(label: request.urgency),
                if (request.orderStatus != null)
                  _DetailChip(label: 'Order: ${request.orderStatus}'),
              ],
            ),
          ],
        ),
      ),
    );
  }
}

class _DetailChip extends StatelessWidget {
  const _DetailChip({required this.label});

  final String label;

  @override
  Widget build(BuildContext context) {
    return Container(
      padding: const EdgeInsets.symmetric(horizontal: 10, vertical: 4),
      decoration: BoxDecoration(
        color: Theme.of(context).colorScheme.primary.withOpacity(0.1),
        borderRadius: BorderRadius.circular(16),
      ),
      child: Text(label, style: const TextStyle(fontSize: 12, fontWeight: FontWeight.w600)),
    );
  }
}
