package no.uio.ifi.in2000.team11.kystklar.data.setting

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.dataStore
import kystklar.datastore.SettingsProto.Settings

// Define the Singleton DataStore for the Settings
val Context.settingsDataStore: DataStore<Settings> by dataStore(
    fileName = "settings.pb",
    serializer = SettingSerializer
)
