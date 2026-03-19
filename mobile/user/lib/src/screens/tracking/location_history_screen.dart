import 'package:flutter/material.dart';
import 'package:provider/provider.dart';

import '../../models/location_model.dart';
import '../../state/app_controller.dart';
import '../../state/app_state.dart';
import '../../widgets/empty_state.dart';
import '../../widgets/section_header.dart';

class LocationHistoryScreen extends StatefulWidget {
  const LocationHistoryScreen({super.key});

  @override
  State<LocationHistoryScreen> createState() => _LocationHistoryScreenState();
}

class _LocationHistoryScreenState extends State<LocationHistoryScreen> {
  final _userIdController = TextEditingController(text: '1');
  final _driverIdController = TextEditingController(text: '1');
  bool _useDriver = true;

  @override
  void dispose() {
    _userIdController.dispose();
    _driverIdController.dispose();
    super.dispose();
  }

  Future<void> _loadHistory() async {
    final controller = AppController.of(context);
    if (_useDriver) {
      final driverId = int.tryParse(_driverIdController.text) ?? 1;
      await controller.loadDriverLocationHistory(driverId);
    } else {
      final userId = int.tryParse(_userIdController.text) ?? 1;
      await controller.loadUserLocationHistory(userId);
    }
  }

  @override
  Widget build(BuildContext context) {
    final state = Provider.of<AppState>(context);
    final history = state.locationHistory;

    return Scaffold(
      appBar: AppBar(title: const Text('Location History')),
      body: RefreshIndicator(
        onRefresh: _loadHistory,
        child: ListView(
          padding: const EdgeInsets.all(20),
          children: [
            const SectionHeader(title: 'Tracking Feed'),
            const SizedBox(height: 12),
            ToggleButtons(
              isSelected: [_useDriver, !_useDriver],
              onPressed: (index) => setState(() => _useDriver = index == 0),
              borderRadius: BorderRadius.circular(12),
              children: const [
                Padding(padding: EdgeInsets.symmetric(horizontal: 16), child: Text('Driver')),
                Padding(padding: EdgeInsets.symmetric(horizontal: 16), child: Text('User')),
              ],
            ),
            const SizedBox(height: 12),
            if (_useDriver)
              TextField(
                controller: _driverIdController,
                keyboardType: TextInputType.number,
                decoration: const InputDecoration(labelText: 'Driver ID'),
                onSubmitted: (_) => _loadHistory(),
              )
            else
              TextField(
                controller: _userIdController,
                keyboardType: TextInputType.number,
                decoration: const InputDecoration(labelText: 'User ID'),
                onSubmitted: (_) => _loadHistory(),
              ),
            const SizedBox(height: 16),
            if (history.isEmpty)
              const EmptyState(
                title: 'No location records',
                subtitle: 'Location updates will appear once tracking is active.',
                icon: Icons.location_off_outlined,
              ),
            ...history.map((location) => _LocationCard(location: location)),
          ],
        ),
      ),
      floatingActionButton: FloatingActionButton(
        onPressed: _loadHistory,
        child: const Icon(Icons.refresh),
      ),
    );
  }
}

class _LocationCard extends StatelessWidget {
  const _LocationCard({required this.location});

  final LocationModel location;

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
          Text('Lat: ${location.latitude.toStringAsFixed(4)} | Lng: ${location.longitude.toStringAsFixed(4)}'),
          const SizedBox(height: 6),
          Text('User: ${location.userId ?? '-'}  Driver: ${location.driverId ?? '-'}  Vehicle: ${location.vehicleId ?? '-'}'),
          if (location.recordedAt != null) ...[
            const SizedBox(height: 6),
            Text('Recorded: ${location.recordedAt}'),
          ],
        ],
      ),
    );
  }
}
