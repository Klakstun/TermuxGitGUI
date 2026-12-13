package com.klakstun.termuxgit.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "termux_git_prefs")

/**
 * 只存两样东西：上次用的路径、上次的输出。
 * 路径必须记住复用——用户填一次，以后打开还在。
 */
class Prefs(private val context: Context) {

    private val KEY_PATH = stringPreferencesKey("repo_path")
    private val KEY_LOG = stringPreferencesKey("last_output")

    val repoPath: Flow<String> = context.dataStore.data.map { it[KEY_PATH] ?: "" }

    val lastOutput: Flow<String> = context.dataStore.data.map { it[KEY_LOG] ?: "" }

    suspend fun setRepoPath(path: String) {
        context.dataStore.edit { it[KEY_PATH] = path }
    }

    suspend fun setLastOutput(text: String) {
        context.dataStore.edit { it[KEY_LOG] = text }
    }
}
