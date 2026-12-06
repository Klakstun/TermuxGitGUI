package com.example.termuxgit.data

import android.content.Context
import android.net.Uri
import android.provider.DocumentsContract
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "settings")

/** DataStore：项目路径、「提交后自动推送」开关。 */
class Prefs(private val context: Context) {
    private val PATH = stringPreferencesKey("project_path")
    private val AUTO_PUSH = booleanPreferencesKey("auto_push")

    val projectPath: Flow<String?> = context.dataStore.data.map { it[PATH] }
    val autoPush: Flow<Boolean> = context.dataStore.data.map { it[AUTO_PUSH] ?: true }

    suspend fun setProjectPath(path: String?) {
        context.dataStore.edit { if (path == null) it.remove(PATH) else it[PATH] = path }
    }

    suspend fun setAutoPush(value: Boolean) {
        context.dataStore.edit { it[AUTO_PUSH] = value }
    }
}

/**
 * 把 ACTION_OPEN_DOCUMENT_TREE 返回的 URI 转成真实路径。
 * 外置存储提供者的 docId 形如 "primary:Download/proj" 或 "1A2B-3C4D:proj"，直接映射：
 *   primary → /storage/emulated/0；其它卷 → /storage/<卷ID>
 * 非外置存储提供者（如云盘）返回 null，由界面提示手动输入。
 * 调用方还会用 `test -d` 验证路径真实存在。
 */
fun treeUriToPath(uri: Uri): String? {
    if (uri.authority != "com.android.externalstorage.documents") return null
    return try {
        val docId = DocumentsContract.getTreeDocumentId(uri)
        val parts = docId.split(":", limit = 2)
        val base = if (parts[0] == "primary") "/storage/emulated/0" else "/storage/${parts[0]}"
        val rel = parts.getOrElse(1) { "" }
        if (rel.isEmpty()) base else "$base/$rel"
    } catch (e: Exception) {
        null
    }
}
