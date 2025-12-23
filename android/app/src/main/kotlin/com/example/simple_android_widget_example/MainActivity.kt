package com.example.simple_android_widget_example

import android.content.Context
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Intent
import io.flutter.embedding.android.FlutterActivity
import io.flutter.embedding.engine.FlutterEngine
import io.flutter.plugin.common.MethodCall
import io.flutter.plugin.common.MethodChannel

import android.content.BroadcastReceiver
import android.view.View
import android.util.Log


class MainActivity : FlutterActivity() {
    private val TAG = "harshcounter"
    private val storageChannel = "com.example.simpleAndroidWidgetExample/storage"

    private var channel: MethodChannel? = null

    private val receiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            if (intent.action == "${context.packageName}.DATA_CHANGED") {
                val key = intent.getStringExtra("key") ?: ""
                val oldValue = intent.getStringExtra("oldValue") ?: ""
                val newValue = intent.getStringExtra("newValue") ?: ""
                
                Log.d(TAG, "[MainActivity.kt] onReceive() - key: $key, $oldValue -> $newValue")
                
                // Notify Flutter with generic structure
                channel?.invokeMethod("onDataChanged", mapOf(
                    "key" to key,
                    "oldValue" to oldValue,
                    "newValue" to newValue
                ))
            }
        }
    }

    override fun configureFlutterEngine(flutterEngine: FlutterEngine) {
        super.configureFlutterEngine(flutterEngine)

        StorageHelper.initialize(context)

        channel = MethodChannel(
            flutterEngine.dartExecutor.binaryMessenger,
            storageChannel
        )
        
        channel?.setMethodCallHandler { call: MethodCall, result: MethodChannel.Result ->
            when (call.method) {
                "setValue" -> {
                    val key = call.argument<String>("key")
                    val value = call.argument<Any>("value")

                    if (key != null && value != null) {
                        try {
                            Log.d(TAG, "[MainActivity.kt] setValue() - key: $key, value: $value")
                            StorageHelper.setValue(key, value)
                            updateWidget(context)
                            result.success(null)

                        } catch (e: IllegalArgumentException) {
                            result.error("INVALID_VALUE", "Unsupported value type", null)
                        }
                    } else {
                        result.error("INVALID_ARGUMENTS", "Key or value is missing", null)
                    }
                }
                "getValue" -> {
                    val key = call.argument<String>("key")
                    if (key != null) {
                        val value = StorageHelper.getString(key)
                        Log.d(TAG, "[MainActivity.kt] getValue() - key: $key, value: $value")
                        result.success(value)
                    } else {

                        result.error("INVALID_ARGUMENTS", "Key is missing", null)
                    }
                }
                "requestPinWidget" -> {
                    requestPinWidget(context, result)
                }
                else -> {

                    result.notImplemented()
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        val filter = android.content.IntentFilter("${packageName}.DATA_CHANGED")
        // Use RECEIVER_NOT_EXPORTED for security and reliability on Android 13+
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(receiver, filter, Context.RECEIVER_NOT_EXPORTED)
        } else {
            registerReceiver(receiver, filter)
        }
    }

    override fun onStop() {
        super.onStop()
        try {
            unregisterReceiver(receiver)
        } catch (e: Exception) {
            // Receiver might not be registered
        }
    }

    private fun updateWidget(context: Context) {
        val appWidgetManager = AppWidgetManager.getInstance(context)
        val componentName = ComponentName(context, CounterWidget::class.java)

        val appWidgetIds = appWidgetManager.getAppWidgetIds(componentName)

        if (appWidgetIds.isNotEmpty()) {
            val intent = Intent(context, CounterWidget::class.java).apply {
                action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, appWidgetIds)
            }

            Log.d(TAG, "[MainActivity.kt] updateWidget() - triggering widget update")
            context.sendBroadcast(intent)
        } else {
            Log.d(TAG, "[MainActivity.kt] updateWidget() - no active widgets to update")
        }
    }

    private fun requestPinWidget(context: Context, result: MethodChannel.Result) {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            val appWidgetManager = AppWidgetManager.getInstance(context)
            val componentName = ComponentName(context, CounterWidget::class.java)

            if (appWidgetManager.isRequestPinAppWidgetSupported) {
                appWidgetManager.requestPinAppWidget(componentName, null, null)
                Log.d(TAG, "[MainActivity.kt] requestPinWidget() - Pin request sent")
                result.success(true)
            } else {
                Log.d(TAG, "[MainActivity.kt] requestPinWidget() - Pinning not supported by launcher")
                result.error("NOT_SUPPORTED", "Widget pinning not supported by this launcher", null)
            }
        } else {
            Log.d(TAG, "[MainActivity.kt] requestPinWidget() - Android version too low")
            result.error("VERSION_NOT_SUPPORTED", "Widget pinning requires Android 8.0+", null)
        }
    }

}