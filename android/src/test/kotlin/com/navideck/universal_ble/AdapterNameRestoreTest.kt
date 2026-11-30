package com.navideck.universal_ble

import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothManager
import kotlin.test.*
import org.mockito.Mockito

/**
 * Android advertises a local name by renaming the whole Bluetooth adapter, so
 * the phone's own name has to come back even when the app dies while it is
 * renamed: otherwise the next run saves the advertised name as the "original"
 * and the rider's real phone name is gone for good.
 */
internal class AdapterNameRestoreTest {
    private class MemoryStore(var saved: String? = null) : AdapterNameStore {
        override fun load(): String? = saved
        override fun save(name: String) { saved = name }
        override fun clear() { saved = null }
    }

    private val adapter: BluetoothAdapter = Mockito.mock(BluetoothAdapter::class.java)

    private fun plugin(store: AdapterNameStore): UniversalBlePeripheralPlugin {
        val plugin = Mockito.mock(UniversalBlePeripheralPlugin::class.java, Mockito.CALLS_REAL_METHODS)
        val manager = Mockito.mock(BluetoothManager::class.java)
        Mockito.`when`(manager.adapter).thenReturn(adapter)
        plugin.setField("bluetoothManager", manager)
        plugin.setField("adapterNameStore", store)
        return plugin
    }

    @Test fun renamingSavesThePhoneNameFirst() {
        val store = MemoryStore()
        Mockito.`when`(adapter.name).thenReturn("Boni")
        Mockito.`when`(adapter.setName(Mockito.anyString())).thenReturn(true)

        plugin(store).overrideAdapterName("Wahoo KICKR 1EB7 - Bik")

        assertEquals("Boni", store.saved)
        Mockito.verify(adapter).setName("Wahoo KICKR 1EB7 - Bik")
    }

    @Test fun aSecondRenameKeepsThePhoneName() {
        val store = MemoryStore()
        Mockito.`when`(adapter.setName(Mockito.anyString())).thenReturn(true)
        val plugin = plugin(store)
        Mockito.`when`(adapter.name).thenReturn("Boni")
        plugin.overrideAdapterName("Wahoo KICKR 1EB7 - Bik")
        Mockito.`when`(adapter.name).thenReturn("Wahoo KICKR 1EB7 - Bik")

        plugin.overrideAdapterName("BikeControl")

        assertEquals("Boni", store.saved)
        assertEquals("Boni", plugin.field("originalAdapterName"))
    }

    @Test fun aNameSavedBeforeTheAppDiedStaysTheOriginal() {
        // The previous run renamed the phone and was killed before restoring.
        val store = MemoryStore(saved = "Boni")
        Mockito.`when`(adapter.name).thenReturn("Zwift Hub - BikeControl")
        Mockito.`when`(adapter.setName(Mockito.anyString())).thenReturn(true)
        val plugin = plugin(store)

        plugin.overrideAdapterName("BikeControl")
        Mockito.`when`(adapter.name).thenReturn("BikeControl")
        // Advertising stops (or Bluetooth comes back): the name is written back.
        plugin.onAdapterStateChanged(BluetoothAdapter.STATE_ON)

        Mockito.verify(adapter).setName("Boni")
        assertNull(store.saved)
    }

    @Test fun startupRestoresANameAKilledRunLeftBehind() {
        val store = MemoryStore(saved = "Boni")
        Mockito.`when`(adapter.name).thenReturn("Zwift Hub - BikeControl")
        Mockito.`when`(adapter.setName("Boni")).thenReturn(true)

        plugin(store).restoreAdapterNameLeftByAPreviousRun()

        Mockito.verify(adapter).setName("Boni")
        assertNull(store.saved)
    }

    @Test fun aFailedStartupRestoreIsRetriedOnTheNextStateOn() {
        val store = MemoryStore(saved = "Boni")
        Mockito.`when`(adapter.setName("Boni")).thenReturn(false)
        val plugin = plugin(store)

        plugin.restoreAdapterNameLeftByAPreviousRun()
        assertEquals("Boni", store.saved)

        Mockito.`when`(adapter.setName("Boni")).thenReturn(true)
        plugin.onAdapterStateChanged(BluetoothAdapter.STATE_ON)

        assertNull(store.saved)
        assertFalse(plugin.field("adapterNameOverridden"))
    }

    @Test fun nothingSavedMeansNothingToRestore() {
        val store = MemoryStore()

        plugin(store).restoreAdapterNameLeftByAPreviousRun()

        Mockito.verify(adapter, Mockito.never()).setName(Mockito.anyString())
    }

    private fun UniversalBlePeripheralPlugin.setField(name: String, value: Any?) {
        val field = UniversalBlePeripheralPlugin::class.java.getDeclaredField(name)
        field.isAccessible = true
        field.set(this, value)
    }

    @Suppress("UNCHECKED_CAST")
    private fun <T> UniversalBlePeripheralPlugin.field(name: String): T {
        val field = UniversalBlePeripheralPlugin::class.java.getDeclaredField(name)
        field.isAccessible = true
        return field.get(this) as T
    }
}
