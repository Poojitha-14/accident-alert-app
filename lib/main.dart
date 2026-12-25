import 'package:flutter/material.dart';
import 'package:flutter/services.dart';

// Talks to the Android (Kotlin) code
const android = MethodChannel('accident');

void main() => runApp(const MaterialApp(home: Home()));

class Home extends StatefulWidget {
  const Home({super.key});
  @override
  State<Home> createState() => _HomeState();
}

class _HomeState extends State<Home> {
  final numbers = TextEditingController();
  String status = 'Monitoring is off';

  @override
  void initState() {
    super.initState();
    // Start automatically if numbers were saved before
    android.invokeMethod<String>('load').then((saved) {
      numbers.text = saved ?? '';
      if (numbers.text.isNotEmpty) run('start', 'Monitoring is on');
    });
  }

  Future<void> run(String action, String message) async {
    try {
      await android.invokeMethod(action, numbers.text);
      setState(() => status = message);
    } on PlatformException catch (e) {
      setState(() => status = e.message ?? 'Error');
    }
  }

  Widget button(String label, String action, String message) =>
      FilledButton(onPressed: () => run(action, message), child: Text(label));

  @override
  Widget build(BuildContext context) => Scaffold(
        appBar: AppBar(title: const Text('Accident Alert')),
        body: ListView(padding: const EdgeInsets.all(20), children: [
          TextField(
              controller: numbers,
              decoration: const InputDecoration(
                  labelText: 'Emergency numbers (use commas)')),
          button('Save and start', 'start', 'Monitoring is on'),
          button('I am safe', 'cancel', 'Alert cancelled'),
          button('Stop', 'stop', 'Monitoring is off'),
          Text(status),
        ]),
      );
}
