import 'package:flutter/material.dart';
import 'package:provider/provider.dart';

import '../state/app_controller.dart';
import '../state/app_state.dart';
import '../state/session_store.dart';
import '../widgets/metric_card.dart';
import '../widgets/section_header.dart';
import 'requests/create_request_screen.dart';
import 'requests/requests_screen.dart';
import 'tracking/order_tracking_screen.dart';
import 'notifications/notifications_screen.dart';
import 'profile/profile_screen.dart';
import 'tracking/location_history_screen.dart';

class DashboardScreen extends StatefulWidget {
  const DashboardScreen({super.key});

  @override
  State<DashboardScreen> createState() => _DashboardScreenState();
}

class _DashboardScreenState extends State<DashboardScreen> {
  int _index = 0;

  @override
  void initState() {
    super.initState();
    final controller = AppController.of(context);
    controller.loadRequests();
    controller.loadUsers();
    controller.loadDrivers();
    controller.loadVehicles();
  }

  @override
  Widget build(BuildContext context) {
    final state = Provider.of<AppState>(context);
    final session = Provider.of<SessionStore>(context);

    final pages = [
      _OverviewTab(state: state),
      const NotificationsScreen(),
      const OrderTrackingScreen(),
      const ProfileScreen(),
    ];

    return Scaffold(
      appBar: AppBar(
        title: Text('Driver: ${session.auth?.username ?? 'Guest'}'),
        automaticallyImplyLeading: false,
        actions: [
          IconButton(
            icon: const Icon(Icons.location_on_outlined),
            onPressed: () => Navigator.of(context).push(MaterialPageRoute(builder: (_) => const LocationHistoryScreen())),
          ),
        ],
      ),
      body: pages[_index],
      bottomNavigationBar: NavigationBar(
        selectedIndex: _index,
        onDestinationSelected: (index) => setState(() => _index = index),
        destinations: const [
          NavigationDestination(icon: Icon(Icons.dashboard_outlined), label: 'Overview'),
          NavigationDestination(icon: Icon(Icons.notifications_outlined), label: 'Alerts'),
          NavigationDestination(icon: Icon(Icons.local_shipping_outlined), label: 'Orders'),
          NavigationDestination(icon: Icon(Icons.person_outline), label: 'Profile'),
        ],
      ),
    );
  }
}

class _OverviewTab extends StatelessWidget {
  const _OverviewTab({required this.state});

  final AppState state;

  @override
  Widget build(BuildContext context) {
    return RefreshIndicator(
      onRefresh: () async {
        final controller = AppController.of(context);
        await controller.loadRequests();
        await controller.loadUsers();
        await controller.loadDrivers();
        await controller.loadVehicles();
      },
      child: ListView(
        padding: const EdgeInsets.all(20),
        children: [
          Text('Operational Snapshot', style: Theme.of(context).textTheme.headlineSmall?.copyWith(fontWeight: FontWeight.bold)),
          const SizedBox(height: 16),
          GridView.count(
            crossAxisCount: 2,
            shrinkWrap: true,
            physics: const NeverScrollableScrollPhysics(),
            crossAxisSpacing: 16,
            mainAxisSpacing: 16,
            children: [
              MetricCard(label: 'My Orders', value: state.orders.length.toString(), icon: Icons.local_shipping_outlined),
              MetricCard(label: 'Alerts', value: state.notifications.length.toString(), icon: Icons.notifications_active_outlined),
            ],
          ),
          const SizedBox(height: 24),
          const SectionHeader(title: 'Realtime Feed'),
          const SizedBox(height: 12),
          ...state.realtimeFeed.map(
            (message) => Padding(
              padding: const EdgeInsets.only(bottom: 12),
              child: Container(
                padding: const EdgeInsets.all(16),
                decoration: BoxDecoration(
                  color: Colors.white,
                  borderRadius: BorderRadius.circular(16),
                  boxShadow: [
                    BoxShadow(color: Colors.black.withOpacity(0.04), blurRadius: 12, offset: const Offset(0, 6)),
                  ],
                ),
                child: Text(message),
              ),
            ),
          ),
          if (state.realtimeFeed.isEmpty)
            const Padding(
              padding: EdgeInsets.all(24),
              child: Text('No realtime updates yet. Connect after login to start streaming events.'),
            ),
        ],
      ),
    );
  }
}
