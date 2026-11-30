package com.navideck.universal_ble

import android.content.Context

/**
 * Where the phone's own Bluetooth name is kept while a peripheral advertisement
 * has the adapter renamed. Android only advertises a local name by renaming the
 * adapter, so this has to outlive the process: an app killed while advertising
 * never gets to write the name back, and the next run would otherwise take the
 * advertised name for the phone's own.
 */
internal interface AdapterNameStore {
    fun load(): String?
    fun save(name: String)
    fun clear()
}

internal class SharedPreferencesAdapterNameStore(context: Context) : AdapterNameStore {
    private val preferences =
        context.getSharedPreferences("universal_ble_peripheral", Context.MODE_PRIVATE)

    override fun load(): String? = preferences.getString(KEY, null)

    override fun save(name: String) {
        preferences.edit().putString(KEY, name).apply()
    }

    override fun clear() {
        preferences.edit().remove(KEY).apply()
    }

    private companion object {
        const val KEY = "original_adapter_name"
    }
}
