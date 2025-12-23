import 'package:flutter/material.dart';
import 'package:flutter/services.dart';

class SharedPreferencesStorage {
  static const _platformChannel = MethodChannel(
    'com.example.simpleAndroidWidgetExample/storage',
  );

  static Function(String key, String oldValue, String newValue)? _onDataChanged;

  static void init(Function(String, String, String) onDataChanged) {
    _onDataChanged = onDataChanged;
    _platformChannel.setMethodCallHandler((call) async {
      if (call.method == 'onDataChanged') {
        final Map<dynamic, dynamic> args =
            call.arguments as Map<dynamic, dynamic>;
        final String key = args['key'] ?? '';
        final String oldValue = args['oldValue'] ?? '';
        final String newValue = args['newValue'] ?? '';
        print('s');
        if (_onDataChanged != null) {
          _onDataChanged!(key, oldValue, newValue);
        }
      }
    });
  }

  static Future<String?> setValue(String key, String value) async {
    try {
      final result = await _platformChannel.invokeMethod('setValue', {
        'key': key,
        'value': value,
      });

      return result;
    } catch (err) {
      debugPrint('Error $err');
      return null;
    }
  }

  static Future<String?> getValue(String key) async {
    try {
      final String? value = await _platformChannel.invokeMethod('getValue', {
        'key': key,
      });
      return value;
    } catch (err) {
      debugPrint('Error $err');
      return null;
    }
  }

  static Future<bool> requestPinWidget() async {
    try {
      final bool? result = await _platformChannel.invokeMethod(
        'requestPinWidget',
      );
      return result ?? false;
    } catch (err) {
      debugPrint('Error $err');
      return false;
    }
  }
}
