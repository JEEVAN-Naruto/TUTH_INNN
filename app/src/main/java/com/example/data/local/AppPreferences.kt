package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.domain.model.VisionProvider
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.truthInDataStore: DataStore<Preferences> by preferencesDataStore(name = "truthin_prefs")

class AppPreferences(private val context: Context) {
    private object Keys {
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val VISION_PROVIDER = stringPreferencesKey("vision_provider")
        val USER_NAME = stringPreferencesKey("user_name")
        val BASE_STREAK_DAYS = intPreferencesKey("base_streak_days")
    }

    val onboardingCompleted: Flow<Boolean> = context.truthInDataStore.data.map { prefs ->
        prefs[Keys.ONBOARDING_COMPLETED] ?: false
    }

    val visionProvider: Flow<VisionProvider> = context.truthInDataStore.data.map { prefs ->
        VisionProvider.fromId(prefs[Keys.VISION_PROVIDER])
    }

    val userName: Flow<String> = context.truthInDataStore.data.map { prefs ->
        prefs[Keys.USER_NAME] ?: "Jeevan"
    }

    val baseStreakDays: Flow<Int> = context.truthInDataStore.data.map { prefs ->
        prefs[Keys.BASE_STREAK_DAYS] ?: 25
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.truthInDataStore.edit { it[Keys.ONBOARDING_COMPLETED] = completed }
    }

    suspend fun setVisionProvider(provider: VisionProvider) {
        context.truthInDataStore.edit { it[Keys.VISION_PROVIDER] = provider.id }
    }
}
