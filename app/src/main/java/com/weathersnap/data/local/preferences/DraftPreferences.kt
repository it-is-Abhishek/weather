package com.weathersnap.data.local.preferences

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.google.gson.Gson
import com.weathersnap.domain.model.ReportDraft
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

private val Context.draftDataStore by preferencesDataStore("draft_preferences")

@Singleton
class DraftPreferences @Inject constructor(
    @ApplicationContext private val context: Context,
    private val gson: Gson
) {
    private val draftJsonKey = stringPreferencesKey("draft_json")

    suspend fun saveDraft(draft: ReportDraft) {
        context.draftDataStore.edit { preferences ->
            preferences[draftJsonKey] = gson.toJson(draft)
        }
    }

    suspend fun loadDraft(): ReportDraft? {
        val json = context.draftDataStore.data.first()[draftJsonKey] ?: return null
        return runCatching { gson.fromJson(json, ReportDraft::class.java) }.getOrNull()
    }

    suspend fun clearDraft() {
        context.draftDataStore.edit { preferences ->
            preferences.remove(draftJsonKey)
        }
    }
}
