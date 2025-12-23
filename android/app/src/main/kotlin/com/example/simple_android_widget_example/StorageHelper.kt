package com.example.simple_android_widget_example

// Context:
// Needed to access application-level services like SharedPreferences.
import android.content.Context

// SharedPreferences:
// Android’s lightweight key–value storage system.
// Used here because widgets cannot rely on Flutter or app memory.
import android.content.SharedPreferences
import android.util.Log
import android.content.Intent


/**
 * StorageHelper
 *
 * A singleton (object) that provides a simple abstraction over SharedPreferences.
 *
 * WHY THIS EXISTS:
 * - Widgets run independently of Flutter
 * - Widgets can be triggered when the app process is dead
 * - In-memory variables are unreliable
 *
 * SharedPreferences is:
 * - Persistent (survives app restarts)
 * - Lightweight
 * - Safe for widget usage
 *
 * IMPORTANT:
 * This helper MUST be initialized before use,
 * otherwise sharedPreferences will crash due to lateinit.
 */
object StorageHelper {
    private const val TAG = "harshcounter"


    /**
     * Name of the SharedPreferences file.
     *
     * This becomes an XML file stored internally by Android.
     * The name should be unique to avoid collisions with other apps.
     */
    private const val PREFERENCES_NAME =
        "com.example.simpleAndroidWidgetExample"

    /**
     * The SharedPreferences instance.
     *
     * Declared as lateinit because:
     * - We need a Context to create it
     * - Widgets do not have a global Application context available at startup
     *
     * WARNING:
     * Accessing this before initialize() is called will crash the app.
     */
    private lateinit var sharedPreferences: SharedPreferences

    /**
     * initialize()
     *
     * Must be called before ANY read or write operation.
     *
     * This typically happens:
     * - In widget onReceive()
     * - In app startup
     * - In Flutter plugin initialization
     *
     * Context.MODE_PRIVATE ensures:
     * - Only this app can access the preferences file
     */
    fun initialize(context: Context) {
        Log.d(TAG, "[StorageHelper.kt] initialize() - initializing SharedPreferences")
        sharedPreferences =
            context.getSharedPreferences(
                PREFERENCES_NAME,
                Context.MODE_PRIVATE
            )
    }


    /**
     * setValue()
     *
     * Generic write method that supports multiple primitive types.
     *
     * WHY THIS APPROACH:
     * - Keeps widget code clean
     * - Centralizes storage logic
     * - Avoids repeating editor boilerplate
     *
     * Uses editor.apply():
     * - Writes asynchronously
     * - Non-blocking (important for broadcast receivers)
     */
    fun setValue(key: String, value: Any) {

        // Create an editor to modify SharedPreferences
        val editor = sharedPreferences.edit()

        // Determine the value type at runtime
        // and call the appropriate putX() method
        when (value) {
            is String -> editor.putString(key, value)
            is Int -> editor.putInt(key, value)
            is Boolean -> editor.putBoolean(key, value)
            is Float -> editor.putFloat(key, value)
            is Long -> editor.putLong(key, value)

            // Prevent silent failures if an unsupported type is used
            else -> throw IllegalArgumentException(
                "Unsupported value type"
            )
        }

        // Apply changes asynchronously
        Log.d(TAG, "[StorageHelper.kt] setValue() - key: $key, value: $value")
        editor.apply()
    }


    /**
     * getString()
     *
     * Reads a String value from SharedPreferences.
     *
     * Returns:
     * - The stored value if present
     * - null if the key does not exist
     *
     * Commonly used by widgets to render UI state.
     */
    fun getString(key: String): String? {
        val value = sharedPreferences.getString(key, null)
        Log.d(TAG, "[StorageHelper.kt] getString() - key: $key, value: $value")
        return value
    }


    /**
     * getInt()
     *
     * Reads an Int value from SharedPreferences.
     *
     * defaultValue:
     * - Used when the key does not exist
     * - Prevents crashes and simplifies calling code
     */
    fun getInt(key: String, defaultValue: Int = 0): Int {
        val value = sharedPreferences.getInt(key, defaultValue)
        Log.d(TAG, "[StorageHelper.kt] getInt() - key: $key, value: $value")
        return value
    }

    /**
     * updateAndNotify()
     *
     * Updates a value in storage and sends a generic broadcast
     * that includes the key, the old value, and the new value.
     */
    fun updateAndNotify(context: Context, key: String, newValue: String) {
        val oldValue = getString(key) ?: ""
        
        // Save the new value
        setValue(key, newValue)

        Log.d(TAG, "[StorageHelper.kt] updateAndNotify() - key: $key, $oldValue -> $newValue")

        // Send a generic data change broadcast
        val intent = Intent("${context.packageName}.DATA_CHANGED").apply {
            putExtra("key", key)
            putExtra("oldValue", oldValue)
            putExtra("newValue", newValue)
            setPackage(context.packageName) // Security: only this app receives it
        }
        context.sendBroadcast(intent)
    }

}
