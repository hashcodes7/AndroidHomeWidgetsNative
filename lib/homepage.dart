import 'package:flutter/material.dart';
import 'package:simple_android_widget_example/shared_preferences_storage.dart';

class MyHomePage extends StatefulWidget {
  const MyHomePage({super.key, required this.title});

  final String title;

  @override
  State<MyHomePage> createState() => _MyHomePageState();
}

class _MyHomePageState extends State<MyHomePage> with WidgetsBindingObserver {
  int _counter = 0;

  @override
  void initState() {
    super.initState();
    WidgetsBinding.instance.addObserver(this);
    _initCounter();
  }

  @override
  void dispose() {
    WidgetsBinding.instance.removeObserver(this);
    super.dispose();
  }

  @override
  void didChangeAppLifecycleState(AppLifecycleState state) {
    if (state == AppLifecycleState.resumed) {
      _initCounter();
    }
  }

  Future<void> _initCounter() async {
    final value = await SharedPreferencesStorage.getValue('counter');
    if (value != null) {
      setState(() {
        _counter = int.tryParse(value) ?? 0;
      });
    }

    SharedPreferencesStorage.init((key, oldValue, newValue) {
      if (key == 'counter') {
        setState(() {
          _counter = int.tryParse(newValue) ?? 0;
        });
      }
    });
  }

  void _incrementCounter() {
    setState(() {
      _counter++;
    });

    SharedPreferencesStorage.setValue('counter', _counter.toString());
  }

  void _decrementCounter() {
    setState(() {
      _counter--;
    });

    SharedPreferencesStorage.setValue('counter', _counter.toString());
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        backgroundColor: Theme.of(context).colorScheme.inversePrimary,
        title: Text(widget.title),
      ),
      body: Center(
        child: Column(
          mainAxisAlignment: MainAxisAlignment.center,
          children: <Widget>[
            const Text('You have pushed the button this many times:'),
            Text(
              '$_counter',
              style: Theme.of(context).textTheme.headlineMedium,
            ),
            const SizedBox(height: 40),
            //addwidget button
            ElevatedButton(
              onPressed: () async {
                await SharedPreferencesStorage.requestPinWidget();
              },
              child: Text('add to homescreen'),
            ),
            ElevatedButton(onPressed: _decrementCounter, child: Text('--')),
          ],
        ),
      ),
      floatingActionButton: FloatingActionButton(
        onPressed: _incrementCounter,
        tooltip: 'Increment',
        child: const Icon(Icons.add),
      ),
    );
  }
}
