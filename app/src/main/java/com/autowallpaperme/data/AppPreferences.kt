package com.autowallpaperme.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "app_preferences")

class AppPreferences(private val context: Context) {
    
    companion object {
        private val KEY_ENABLED = booleanPreferencesKey("auto_wallpaper_enabled")
        private val KEY_INTERVAL = intPreferencesKey("change_interval_minutes")
        private val KEY_FOLDER_URI = stringPreferencesKey("folder_uri")
        private val KEY_CURRENT_INDEX = intPreferencesKey("current_image_index")
        
        const val DEFAULT_INTERVAL = 30 // minutes
    }
    
    val isEnabled: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[KEY_ENABLED] ?: false
    }
    
    val intervalMinutes: Flow<Int> = context.dataStore.data.map { preferences ->
        preferences[KEY_INTERVAL] ?: DEFAULT_INTERVAL
    }
    
    val folderUri: Flow<String?> = context.dataStore.data.map { preferences ->
        preferences[KEY_FOLDER_URI]
    }
    
    val currentIndex: Flow<Int> = context.dataStore.data.map { preferences ->
        preferences[KEY_CURRENT_INDEX] ?: 0
    }
    
    suspend fun setEnabled(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[KEY_ENABLED] = enabled
        }
    }
    
    suspend fun setInterval(minutes: Int) {
        context.dataStore.edit { preferences ->
            preferences[KEY_INTERVAL] = minutes
        }
    }
    
    suspend fun setFolderUri(uri: String?) {
        context.dataStore.edit { preferences ->
            if (uri != null) {
                preferences[KEY_FOLDER_URI] = uri
            } else {
                preferences.remove(KEY_FOLDER_URI)
            }
        }
    }
    
    suspend fun setCurrentIndex(index: Int) {
        context.dataStore.edit { preferences ->
            preferences[KEY_CURRENT_INDEX] = index
        }
    }
    
    suspend fun incrementIndex() {
        context.dataStore.edit { preferences ->
            val current = preferences[KEY_CURRENT_INDEX] ?: 0
            preferences[KEY_CURRENT_INDEX] = current + 1
        }
    }
}
