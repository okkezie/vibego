import 'package:flutter/material.dart';
import 'package:provider/provider.dart';

import '../../models/vehicle_model.dart';
import '../../state/app_controller.dart';
import '../../state/session_store.dart';
import '../../widgets/section_header.dart';

class ProfileScreen extends StatelessWidget {
  const ProfileScreen({super.key});

  @override
  Widget build(BuildContext context) {
    final session = Provider.of<SessionStore>(context);
    final controller = AppController.of(context);
    final selectedVehicle = controller.state.vehicles.firstWhere(
      (vehicle) => vehicle.id == session.auth?.vehicleId,
      orElse: () => VehicleModel(id: 0, name: 'Unknown', status: 'UNKNOWN', capacity: 0),
    );

    return Scaffold(
      body: SafeArea(
        child: ListView(
          padding: const EdgeInsets.all(20),
          children: [
            const SectionHeader(title: 'Profile'),
            const SizedBox(height: 16),
            Container(
              padding: const EdgeInsets.all(20),
              decoration: BoxDecoration(
                color: Colors.white,
                borderRadius: BorderRadius.circular(18),
                boxShadow: [BoxShadow(color: Colors.black.withOpacity(0.05), blurRadius: 16, offset: const Offset(0, 8))],
              ),
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  Text(session.auth?.username ?? 'Guest', style: Theme.of(context).textTheme.titleLarge?.copyWith(fontWeight: FontWeight.bold)),
                  const SizedBox(height: 8),
                  Text('Role: ${session.auth?.role ?? 'N/A'}'),
                  if (session.auth?.vehicleId != null) ...[
                    const Divider(height: 24),
                    Row(
                      children: [
                        const Icon(Icons.local_shipping, size: 20, color: Colors.blue),
                        const SizedBox(width: 8),
                        Text('Active Vehicle: ${selectedVehicle.name}', style: const TextStyle(fontWeight: FontWeight.w600)),
                      ],
                    ),
                    const SizedBox(height: 8),
                    Text('Status: ${selectedVehicle.status}'),
                    Text('Capacity: ${selectedVehicle.capacity} kg'),
                    const SizedBox(height: 12),
                    OutlinedButton(
                      onPressed: () async {
                        await controller.loadVehicles();
                        if (!context.mounted) return;
                        _showVehiclePicker(context, controller, session);
                      },
                      child: const Text('Change Vehicle'),
                    ),
                  ],
                ],
              ),
            ),
            const SizedBox(height: 24),
            ElevatedButton.icon(
              onPressed: () async {
                await session.clear();
                AppController.of(context).disconnectRealtime();
                if (context.mounted) {
                  Navigator.of(context).pushNamedAndRemoveUntil('/', (route) => false);
                }
              },
              icon: const Icon(Icons.logout),
              label: const Text('Sign Out'),
            ),
          ],
        ),
      ),
    );
  }

  void _showVehiclePicker(BuildContext context, AppController controller, SessionStore session) {
    showModalBottomSheet(
      context: context,
      builder: (context) {
        return Container(
          padding: const EdgeInsets.all(24),
          child: Column(
            mainAxisSize: MainAxisSize.min,
            children: [
              Text('Select Vehicle', style: Theme.of(context).textTheme.titleLarge),
              const SizedBox(height: 16),
              Expanded(
                child: ListView.builder(
                  itemCount: controller.state.vehicles.length,
                  itemBuilder: (context, index) {
                    final vehicle = controller.state.vehicles[index];
                    return ListTile(
                      title: Text(vehicle.name),
                      subtitle: Text('Capacity: ${vehicle.capacity} kg • ${vehicle.status}'),
                      leading: const Icon(Icons.local_shipping_outlined),
                      onTap: () {
                        session.setAuth(session.auth!.copyWith(vehicleId: vehicle.id));
                        Navigator.of(context).pop();
                      },
                    );
                  },
                ),
              ),
            ],
          ),
        );
      },
    );
  }
}
