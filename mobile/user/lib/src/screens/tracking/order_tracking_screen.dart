import 'package:flutter/material.dart';
import 'package:provider/provider.dart';

import '../../models/order_model.dart';
import '../../state/app_controller.dart';
import '../../state/app_state.dart';
import '../../state/session_store.dart';
import '../../widgets/empty_state.dart';
import '../../widgets/section_header.dart';
import '../../widgets/status_pill.dart';

class OrderTrackingScreen extends StatefulWidget {
  const OrderTrackingScreen({super.key});

  @override
  State<OrderTrackingScreen> createState() => _OrderTrackingScreenState();
}

class _OrderTrackingScreenState extends State<OrderTrackingScreen> {
  final _driverIdController = TextEditingController(text: '1');

  @override
  void initState() {
    super.initState();
    _loadOrders();
  }

  @override
  void dispose() {
    _driverIdController.dispose();
    super.dispose();
  }

  Future<void> _loadOrders() async {
    final session = Provider.of<SessionStore>(context, listen: false);
    final driverId = session.auth?.vehicleId ?? int.tryParse(_driverIdController.text) ?? 1;
    await AppController.of(context).loadOrdersForDriver(driverId);
  }

  @override
  Widget build(BuildContext context) {
    final state = Provider.of<AppState>(context);

    return Scaffold(
      appBar: AppBar(title: const Text('Order Tracking')),
      body: RefreshIndicator(
        onRefresh: _loadOrders,
        child: ListView(
          padding: const EdgeInsets.all(20),
          children: [
            const SectionHeader(title: 'Driver Orders'),
            const SizedBox(height: 12),
            TextField(
              controller: _driverIdController,
              keyboardType: TextInputType.number,
              decoration: const InputDecoration(labelText: 'Driver ID'),
              onSubmitted: (_) => _loadOrders(),
            ),
            const SizedBox(height: 16),
            if (state.orders.isEmpty)
              const EmptyState(
                title: 'No active orders',
                subtitle: 'Orders assigned to drivers will appear here.',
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

  @override
  Widget build(BuildContext context) {
    final canMarkReceived = order.status == 'DELIVERED';
    final canCancel = order.status != 'DELIVERED' && order.status != 'RECEIVED' && order.status != 'COMPLETED';

    return Container(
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
              StatusPill(status: order.status ?? 'IN_PROGRESS'),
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
                                TextButton(onPressed: () => Navigator.of(context).pop(false), child: const Text('No')),
                                ElevatedButton(onPressed: () => Navigator.of(context).pop(true), child: const Text('Yes, Cancel')),
                              ],
                            ),
                          );
                          if (confirmed == true) {
                            AppController.of(context).cancelOrder(order.id!);
                          }
                        },
                  child: const Text('Cancel'),
                ),
              if (canMarkReceived) ...[
                const SizedBox(width: 8),
                ElevatedButton(
                  onPressed: order.id == null ? null : () => AppController.of(context).updateOrderStatus(order.id!, 'RECEIVED'),
                  child: const Text('Mark Received'),
                ),
              ],
            ],
          ),
        ],
      ),
    );
  }
}
