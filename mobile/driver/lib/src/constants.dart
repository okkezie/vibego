class VibegoConstants {
  static const String baseUrl = 'http://localhost:8080';
  static const String apiBase = '$baseUrl/api';
  static const String wsBase = 'ws://localhost:8080/ws';
  static const String appName = 'Vibego Logistics';
  static const String appTagline = 'Deliveries matched in real-time';

  static const List<String> urgencyLevels = ['LOW', 'MEDIUM', 'HIGH', 'URGENT'];
  static const List<String> packageCategories = ['General', 'Perishable', 'Electronics', 'Medical', 'Fragile'];
  static const List<String> packageTypes = ['Box', 'Envelope', 'Pallet', 'Crate'];
}
