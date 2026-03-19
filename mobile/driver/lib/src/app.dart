import 'package:flutter/material.dart';
import 'package:provider/provider.dart';

import 'constants.dart';
import 'screens/auth/login_screen.dart';
import 'screens/dashboard_screen.dart';
import 'state/app_controller.dart';
import 'state/session_store.dart';
import 'theme.dart';

class VibegoApp extends StatelessWidget {
  const VibegoApp({super.key});

  @override
  Widget build(BuildContext context) {
    final sessionStore = Provider.of<SessionStore>(context, listen: false);

    return FutureBuilder(
      future: sessionStore.hydrate(),
      builder: (context, snapshot) {
        if (snapshot.connectionState != ConnectionState.done) {
          return const MaterialApp(home: Scaffold(body: Center(child: CircularProgressIndicator())));
        }
        final controller = AppController(sessionStore);
        if (sessionStore.isAuthenticated) {
          controller.connectRealtime();
        }
        return MultiProvider(
          providers: [
            Provider<AppController>(create: (_) => controller),
            ChangeNotifierProvider(create: (_) => controller.state),
          ],
          child: MaterialApp(
            debugShowCheckedModeBanner: false,
            title: VibegoConstants.appName,
            theme: VibegoTheme.light,
            initialRoute: sessionStore.isAuthenticated ? '/dashboard' : '/',
            routes: {
              '/': (_) => const LoginScreen(),
              '/dashboard': (_) => const DashboardScreen(),
            },
          ),
        );
      },
    );
  }
}
