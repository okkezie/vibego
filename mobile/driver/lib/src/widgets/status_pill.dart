import 'package:flutter/material.dart';

class StatusPill extends StatelessWidget {
  const StatusPill({super.key, required this.status});

  final String status;

  @override
  Widget build(BuildContext context) {
    final normalized = status.toUpperCase();
    Color color;
    switch (normalized) {
      case 'CREATED':
      case 'PENDING':
        color = Colors.orange;
        break;
      case 'MATCHED':
      case 'IN_PROGRESS':
        color = Colors.blue;
        break;
      case 'COMPLETED':
      case 'DELIVERED':
        color = Colors.green;
        break;
      case 'CANCELLED':
      case 'REJECTED':
        color = Colors.red;
        break;
      default:
        color = Colors.grey;
    }

    return Container(
      padding: const EdgeInsets.symmetric(horizontal: 12, vertical: 6),
      decoration: BoxDecoration(
        color: color.withOpacity(0.12),
        borderRadius: BorderRadius.circular(20),
      ),
      child: Text(
        normalized,
        style: TextStyle(color: color, fontWeight: FontWeight.w600),
      ),
    );
  }
}
