import 'package:flutter/material.dart';
import 'package:provider/provider.dart';

import '../../models/notification_model.dart';
import '../../state/app_controller.dart';
import '../../state/app_state.dart';
import '../../state/session_store.dart';
import '../../widgets/empty_state.dart';
import '../../widgets/section_header.dart';
import '../../widgets/status_pill.dart';

class NotificationsScreen extends StatefulWidget {
  const NotificationsScreen({super.key});

  @override
  State<NotificationsScreen> createState() => _NotificationsScreenState();
}

class _NotificationsScreenState extends State<NotificationsScreen> {
  @override
  void initState() {
    super.initState();
    _refresh();
  }

  Future<void> _refresh() async {
    final session = Provider.of<SessionStore>(context, listen: false);
    final driverId = session.auth?.vehicleId ?? 1;
    await AppController.of(context).loadNotifications(driverId);
  }

  @override
  Widget build(BuildContext context) {
    final state = Provider.of<AppState>(context);
    return RefreshIndicator(
      onRefresh: _refresh,
      child: ListView(
        padding: const EdgeInsets.all(20),
        children: [
          const SectionHeader(title: 'Driver Notifications'),
          const SizedBox(height: 16),
          if (state.notifications.isEmpty)
            const EmptyState(
              title: 'No alerts right now',
              subtitle: 'Notification updates will appear here when requests are matched.',
              icon: Icons.notifications_off_outlined,
            ),
          ...state.notifications.map((notification) => _NotificationCard(notification: notification)),
        ],
      ),
    );
  }
}

class _NotificationCard extends StatelessWidget {
  const _NotificationCard({required this.notification});

  final NotificationModel notification;

  @override
  Widget build(BuildContext context) {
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
              Text('Request #${notification.requestId}', style: Theme.of(context).textTheme.titleMedium?.copyWith(fontWeight: FontWeight.bold)),
              StatusPill(status: notification.status ?? 'PENDING'),
            ],
          ),
          const SizedBox(height: 8),
          Text(notification.message),
          const SizedBox(height: 12),
          Row(
            children: [
              Expanded(
                child: OutlinedButton.icon(
                  onPressed: () => AppController.of(context).respondNotification(notification.id, false, notification.driverId),
                  icon: const Icon(Icons.close),
                  label: const Text('Decline'),
                ),
              ),
              const SizedBox(width: 12),
              Expanded(
                child: ElevatedButton.icon(
                  onPressed: () => AppController.of(context).respondNotification(notification.id, true, notification.driverId),
                  icon: const Icon(Icons.check),
                  label: const Text('Accept'),
                ),
              ),
            ],
          ),
        ],
      ),
    );
  }
}
