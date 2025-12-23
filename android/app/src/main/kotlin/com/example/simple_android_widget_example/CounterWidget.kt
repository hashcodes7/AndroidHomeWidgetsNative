package com.example.simple_android_widget_example

import android.appwidget.AppWidgetManager
import android.util.Log
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.widget.RemoteViews
import android.content.Intent
import android.app.PendingIntent
import android.content.ComponentName

class CounterWidget : AppWidgetProvider() {

    companion object {
        private const val TAG = "harshcounter"

        // Custom broadcast action used when the "+" button is pressed.

        // This must be unique (package-prefixed) to avoid conflicts
        // with other apps or system actions.
        const val ACTION_INCREMENT_COUNTER =
            "com.example.simple_android_widget_example.INCREMENT_COUNTER"
        
        const val ACTION_DECREMENT_COUNTER =
            "com.example.simple_android_widget_example.DECREMENT_COUNTER"
    }

    /**
     * onUpdate()
     *
     * Called by the system when:
     * - The widget is first added
     * - The widget needs to be refreshed
     * - The widget is resized
     * - The update interval triggers (if configured)
     *
     * IMPORTANT:
     * There can be multiple instances of this widget on the home screen.
     * Each instance has its own appWidgetId.
     */
    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        Log.d(TAG, "[CounterWidget.kt] onUpdate() - updating ${appWidgetIds.size} widgets")
        // Loop through ALL active widget instances
        // and update each one individually.
        for (appWidgetId in appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId)
        }
    }

    /**
     * onReceive()
     *
     * This method receives ALL broadcasts sent to this AppWidgetProvider:
     * - System widget lifecycle broadcasts
     * - Custom broadcasts (like button clicks)
     *
     * Every widget interaction ultimately arrives here.
     */
    override fun onReceive(context: Context, intent: Intent) {
        Log.d(TAG, "[CounterWidget.kt] onReceive() - action = ${intent.action}")
        StorageHelper.initialize(context)
        super.onReceive(context, intent)


        // Check whether this broadcast corresponds to our "+" button click
        // Check for the "-" button click
if (intent.action == ACTION_DECREMENT_COUNTER) {
    // 1. Get the current count
    val currentCounter = StorageHelper.getString("counter")?.toIntOrNull() ?: 0
    
    // 2. Subtract 1
    val nextCounter = currentCounter - 1
    
    // 3. Save and notify the app (this automatically tells Flutter)
    StorageHelper.updateAndNotify(context, "counter", nextCounter.toString())
    // 4. Update the visual UI of all widgets
    val appWidgetManager = AppWidgetManager.getInstance(context)
    val componentName = ComponentName(context, CounterWidget::class.java)
    val appWidgetIds = appWidgetManager.getAppWidgetIds(componentName)
    for (appWidgetId in appWidgetIds) {
        updateAppWidget(context, appWidgetManager, appWidgetId)
    }
}
        if (intent.action == ACTION_INCREMENT_COUNTER) {
            val currentCounter = StorageHelper.getString("counter")?.toIntOrNull() ?: 0
            val nextCounter = currentCounter + 1
            
            // This new method handles storage AND notifying Flutter (with old/new values)
            StorageHelper.updateAndNotify(context, "counter", nextCounter.toString())

            // Update UI
            val appWidgetManager = AppWidgetManager.getInstance(context)
            val componentName = ComponentName(context, CounterWidget::class.java)
            val appWidgetIds = appWidgetManager.getAppWidgetIds(componentName)
            for (appWidgetId in appWidgetIds) {
                updateAppWidget(context, appWidgetManager, appWidgetId)
            }
        }
        

    }

    /**
     * onEnabled()
     *
     * Called when the FIRST instance of this widget
     * is added to the home screen.
     *
     * Useful for:
     * - Starting timers
     * - Scheduling background work
     */
    override fun onEnabled(context: Context) {
        Log.d(TAG, "[CounterWidget.kt] onEnabled() - first widget instance added")
        // No special behavior needed right now
    }


    /**
     * onDisabled()
     *
     * Called when the LAST instance of this widget
     * is removed from the home screen.
     *
     * Useful for:
     * - Cleaning up resources
     * - Stopping background work
     */
    override fun onDisabled(context: Context) {
        Log.d(TAG, "[CounterWidget.kt] onDisabled() - last widget instance removed")
        // No special behavior needed right now
    }

}

internal fun updateAppWidget(
    context: Context,
    appWidgetManager: AppWidgetManager,
    appWidgetId: Int
) {
    Log.d("harshcounter", "[CounterWidget.kt] updateAppWidget() - id = $appWidgetId")

    // Read the current counter value from persistent storage.

    // If nothing exists yet, default to "0".
    val widgetText = StorageHelper.getString("counter") ?: "0"

    // Create a RemoteViews object based on the widget layout.
    // This does NOT inflate views like normal Android layouts.
    // Instead, it creates a description of UI changes
    // that the launcher process can apply.
    val views =
        RemoteViews(context.packageName, R.layout.counter_widget)

    // Update the TextView inside the widget with the current counter value.
    // This overrides any text defined in the XML layout.
    views.setTextViewText(R.id.appwidget_text, widgetText)

    /**
     * Configure the "+" button click behavior Widgets cannot use normal click listeners.
     * They must use PendingIntents.
     */
    val intent = Intent(context, CounterWidget::class.java).apply {
        action = CounterWidget.ACTION_INCREMENT_COUNTER
    }
    val decrementIntent = Intent(context, CounterWidget::class.java).apply {
    action = CounterWidget.ACTION_DECREMENT_COUNTER
}
val decrementPendingIntent = PendingIntent.getBroadcast(
    context,
    1, // Use a different Request Code (1) than the increment button (0)
    decrementIntent,
    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
)
views.setOnClickPendingIntent(R.id.minus_button, decrementPendingIntent)

    // Create a PendingIntent that sends a broadcast back to this widget provider.
    // FLAG_UPDATE_CURRENT ensures the intent is updated if it already exists.
    // FLAG_IMMUTABLE is required for Android 12+ for security reasons.
    val pendingIntent = PendingIntent.getBroadcast(
        context,
        0,
        intent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )

    // Attach the PendingIntent to the "+" button.
    // When the user taps the button, the broadcast is sent.
    views.setOnClickPendingIntent(
        R.id.appwidget_button,
        pendingIntent
    )

    // Instruct the AppWidgetManager to apply the RemoteViews
    // and redraw this widget instance on the home screen.
    appWidgetManager.updateAppWidget(appWidgetId, views)
}
