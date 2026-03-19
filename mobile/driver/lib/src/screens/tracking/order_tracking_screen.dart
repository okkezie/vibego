import 'package:flutter/material.dart';
import 'package:provider/provider.dart';

import '../../models/order_model.dart';
import '../../state/app_controller.dart';
import '../../state/app_state.dart';
import '../../state/session_store.dart';
import '../../widgets/empty_state.dart';
import '../../widgets/section_header.dart';
import '../../widgets/status_pill.dart';
import '../requests/request_detail_screen.dart';

class OrderTrackingScreen extends StatefulWidget {
  const OrderTrackingScreen({super.key});

  @override
  State<OrderTrackingScreen> createState() => _OrderTrackingScreenState();
}

class _OrderTrackingScreenState extends State<OrderTrackingScreen> {
  @override
  void initState() {
    super.initState();
    _loadOrders();
  }

  Future<void> _loadOrders() async {
    final session = Provider.of<SessionStore>(context, listen: false);
    final driverId = session.auth?.vehicleId ?? 1;
    await AppController.of(context).loadOrdersForDriver(driverId);
  }

  @override
  Widget build(BuildContext context) {
    final state = Provider.of<AppState>(context);

    return Scaffold(
      body: RefreshIndicator(
        onRefresh: _loadOrders,
        child: ListView(
          padding: const EdgeInsets.all(20),
          children: [
            const SectionHeader(title: 'Driver Orders'),
            const SizedBox(height: 12),
            if (state.orders.isEmpty)
              const EmptyState(
                title: 'No active orders',
                subtitle: 'Orders assigned to you will appear here.',
                icon: Icons.local_shipping_outlined,
              ),
            ...state.orders.map((order) => _OrderCard(order: order)),
          ],
        ),
      ),
    );
  }
}

class _OrderCard extends StatelessWidget {
  const _OrderCard({required this.order});

  final OrderModel order;

  String? _getNextStatus(String currentStatus) {
    switch (currentStatus) {
      case 'PENDING':
        return 'ACCEPTED';
      case 'ACCEPTED':
        return 'IN_TRANSIT';
      case 'IN_TRANSIT':
        return 'DELIVERED';
      default:
        return null;
    }
  }

  String _getStatusButtonLabel(String nextStatus) {
    switch (nextStatus) {
      case 'ACCEPTED':
        return 'Accept';
      case 'IN_TRANSIT':
        return 'In Transit';
      case 'DELIVERED':
        return 'Delivered';
      default:
        return 'Update';
    }
  }

  @override
  Widget build(BuildContext context) {
    final nextStatus = _getNextStatus(order.status ?? 'PENDING');
    final canCancel = order.status != 'DELIVERED' && order.status != 'RECEIVED' && order.status != 'COMPLETED';

    return InkWell(
      onTap: () async {
        final controller = AppController.of(context);
        await controller.loadRequests(); // Ensure we have data
        if (!context.mounted) return;
        final request = controller.state.requests.firstWhere((r) => r.id == order.requestId);
        Navigator.of(context).push(MaterialPageRoute(builder: (_) => RequestDetailScreen(request: request, allowStatusUpdate: false)));
      },
      child: Container(
        margin: const EdgeInsets.only(bottom: 16),
        padding: const EdgeInsets.all(16),
        decoration: BoxDecoration(
          color: Colors.white,
          borderRadius: BorderRadius.circular(16),
          boxShadow: [BoxShadow(color: Colors.black.withOpacity(0.04), blurRadius: 12, offset: const Offset(0, 6))],
        ),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Row(
              mainAxisAlignment: MainAxisAlignment.spaceBetween,
              children: [
                Text('Order #${order.id ?? '-'}', style: Theme.of(context).textTheme.titleMedium?.copyWith(fontWeight: FontWeight.bold)),
                StatusPill(status: order.status ?? 'PENDING'),
              ],
            ),
            const SizedBox(height: 12),
            Text('Request ID: ${order.requestId}'),
            Text('Vehicle ID: ${order.vehicleId}'),
            Text('Driver ID: ${order.driverId}'),
            const SizedBox(height: 12),
            Row(
              mainAxisAlignment: MainAxisAlignment.end,
              children: [
                if (canCancel)
                  OutlinedButton(
                    onPressed: order.id == null
                        ? null
                        : () async {
                            final confirmed = await showDialog<bool>(
                              context: context,
                              builder: (context) => AlertDialog(
                                title: const Text('Cancel Order'),
                                content: const Text('Are you sure you want to cancel this order?'),
                                actions: [
                                  TextButton(
                                    onPressed: () => Navigator.of(context).pop(false),
                                    child: const Text('No'),
                                  ),
                                  ElevatedButton(
                                    onPressed: () => Navigator.of(context).pop(true),
                                    child: const Text('Yes, Cancel'),
                                  ),
                                ],
                              ),
                            );
                            if (confirmed == true) {
                              AppController.of(context).cancelOrder(order.id!);
                            }
                          },
                    child: const Text('Cancel'),
                  ),
                if (nextStatus != null) ...[
                  const SizedBox(width: 8),
                  ElevatedButton(
                    onPressed: order.id == null ? null : () => AppController.of(context).updateOrderStatus(order.id!, nextStatus),
                    child: Text(_getStatusButtonLabel(nextStatus)),
                  ),
                ],
              ],
            ),
          ],
        ),
      ),
    );
  }
}
