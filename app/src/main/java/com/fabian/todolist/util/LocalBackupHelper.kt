package com.fabian.todolist.util

import android.content.Context
import android.net.Uri
import android.provider.DocumentsContract
import android.util.JsonWriter
import com.fabian.todolist.BuildConfig
import com.fabian.todolist.data.SystemCategory
import com.fabian.todolist.data.Task
import org.json.JSONArray
import java.io.ByteArrayOutputStream
import java.io.OutputStream
import java.io.OutputStreamWriter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class AutoBackupResult {
    SUCCESS,
    PERMISSION_LOST,
    NO_FOLDER,
    ERROR
}

object LocalBackupHelper {
    const val PREF_AUTO_BACKUP_ENABLED = "auto_backup_enabled"
    const val PREF_AUTO_BACKUP_FOLDER_URI = "auto_backup_folder_uri"
    const val PREF_AUTO_BACKUP_INTERVAL_DAYS = "auto_backup_interval_days"
    const val PREF_AUTO_BACKUP_LAST_TIME = "auto_backup_last_time"
    const val PREF_AUTO_BACKUP_LAST_STATUS = "auto_backup_last_status"

    const val AUTO_BACKUP_PREFIX = "fabitodo_auto_"
    const val AUTO_BACKUP_EXTENSION = ".json"
    private const val MAX_AUTO_BACKUPS = 5

    fun writeBackupToStream(
        context: Context,
        outputStream: OutputStream,
        tasks: List<Task>,
        customCategories: List<String>,
        passphrase: String? = null
    ): Boolean {
        return try {
            val prefs = context.getSharedPreferences("fabitodo_preferences", Context.MODE_PRIVATE)
            val byteBuffer = ByteArrayOutputStream()
            val includeEncryptedSecrets = !passphrase.isNullOrBlank()

            JsonWriter(OutputStreamWriter(byteBuffer, Charsets.UTF_8)).use { writer ->
                writer.setIndent("  ")
                writer.beginObject()

                writer.name("categories")
                writer.beginArray()
                for (cat in customCategories) {
                    writer.value(cat)
                }
                writer.endArray()

                writer.name("categoryColors").value(prefs.getString("category_colors", "{}") ?: "{}")
                writer.name("categoryIcons").value(prefs.getString("category_icons", "{}") ?: "{}")

                writer.name("settings")
                writer.beginObject()
                writer.name("themeAccent").value(prefs.getString("accent_color", "system") ?: "system")
                writer.name("themeDark").value(prefs.getString("theme_mode", "system") ?: "system")
                writer.name("languageCode").value(prefs.getString("app_locale", "system") ?: "system")
                writer.name("dateFormat").value(prefs.getString("date_format", "DD/MM/AA") ?: "DD/MM/AA")
                writer.name("timeFormat").value(prefs.getString("time_format", "24h") ?: "24h")
                writer.name("longPressAction").value(prefs.getString("long_press_action", "select") ?: "select")
                writer.name("confirmOnDelete").value(prefs.getBoolean("confirm_on_delete", true))
                writer.name("hapticFeedbackOnComplete").value(prefs.getBoolean("haptic_feedback_on_complete", true))
                writer.name("requireBiometrics").value(prefs.getBoolean("require_biometrics", false))
                writer.name("secureScreenMode").value(prefs.getBoolean("secure_screen_mode", false))
                writer.name("encryptBackups").value(prefs.getBoolean("encrypt_backups", false))
                writer.name("globalNotificationsEnabled").value(prefs.getBoolean("global_notifications_enabled", true))
                writer.name("quickAddNotificationEnabled").value(prefs.getBoolean("quick_add_notification_enabled", false))
                writer.name("quickAddNotificationInterval").value(prefs.getString("quick_add_notification_interval", "off") ?: "off")
                writer.name("quickAddQuietHoursEnabled").value(prefs.getBoolean("quick_add_quiet_hours_enabled", true))
                writer.name("notificationsSound").value(prefs.getBoolean("notifications_sound", true))
                writer.name("notificationsVibrate").value(prefs.getBoolean("notifications_vibrate", true))
                writer.name("reminderOffsetMinutes").value(prefs.getInt("reminder_offset_minutes", 0))
                writer.name("snoozeDurationMinutes").value(prefs.getInt("snooze_duration_minutes", 10))
                writer.name("aiModel").value(prefs.getString("ai_model", "gemini-3.8-flash") ?: "gemini-3.8-flash")
                writer.name("aiLowLatencyMode").value(prefs.getBoolean("ai_low_latency_mode", true))
                writer.name("aiSubtaskCount").value(prefs.getInt("ai_subtask_count", 5))
                writer.name("aiKeyType").value(prefs.getString("ai_key_type", "public") ?: "public")
                if (includeEncryptedSecrets) {
                    val decryptedKey = SecurityCryptoHelper.readAndMigrateApiKey(prefs)
                    writer.name("aiApiKey").value(decryptedKey)
                }
                writer.name("showAiBanner").value(prefs.getBoolean("show_ai_banner", true))
                writer.name("showBackupCard").value(prefs.getBoolean("show_backup_card", true))
                writer.name("userDisplayName").value(prefs.getString("user_display_name", "") ?: "")
                writer.name("trashRetentionDays").value(prefs.getInt("trash_retention_days", 30))
                writer.endObject()

                writer.name("tasks")
                writer.beginArray()
                for (task in tasks) {
                    writer.beginObject()
                    writer.name("title").value(task.title)
                    writer.name("description").value(task.description)
                    if (task.dueDate != null) writer.name("dueDate").value(task.dueDate)
                    if (task.dueTime != null) writer.name("dueTime").value(task.dueTime)
                    writer.name("isCompleted").value(task.isCompleted)
                    writer.name("category").value(task.category)
                    writer.name("priority").value(task.priority)
                    if (task.reminderTime != null) writer.name("reminderTime").value(task.reminderTime)
                    writer.name("isRepeat").value(task.isRepeat)
                    writer.name("repeatType").value(task.repeatType)
                    writer.name("isDeleted").value(task.isDeleted)
                    writer.name("displayOrder").value(task.displayOrder)

                    writer.name("subtasks")
                    writer.beginArray()
                    for (sub in task.subtasks) {
                        writer.beginObject()
                        writer.name("id").value(sub.id)
                        writer.name("title").value(sub.title)
                        writer.name("isCompleted").value(sub.isCompleted)
                        writer.endObject()
                    }
                    writer.endArray()

                    writer.endObject()
                }
                writer.endArray()
                writer.endObject()
                writer.flush()
            }

            val rawBytes = byteBuffer.toByteArray()
            val finalBytes = if (!passphrase.isNullOrBlank()) {
                SecurityCryptoHelper.encryptBackupBytes(rawBytes, passphrase)
            } else {
                rawBytes
            }
            outputStream.write(finalBytes)
            outputStream.flush()
            true
        } catch (e: Exception) {
            if (BuildConfig.DEBUG) {
                android.util.Log.e("LocalBackupHelper", "Error writing backup stream", e)
            }
            false
        }
    }

    fun loadCategoriesFromPrefs(context: Context): List<String> {
        val prefs = context.getSharedPreferences("fabitodo_preferences", Context.MODE_PRIVATE)
        val raw = prefs.getString("custom_categories", null)
        val userCats = mutableListOf<String>()
        if (!raw.isNullOrBlank()) {
            try {
                val arr = JSONArray(raw)
                for (i in 0 until arr.length()) {
                    val item = arr.optString(i).trim()
                    if (item.isNotBlank() && !SystemCategory.isSystemCategory(item)) {
                        userCats.add(item)
                    }
                }
            } catch (_: Exception) {
                // Fall back to defaults below
            }
        }
        val resolved = if (userCats.isNotEmpty()) {
            userCats.distinct()
        } else {
            listOf("Personal", "Trabajo", "Compras", "Hogar", "Salud")
        }
        return buildList {
            add(SystemCategory.ALL_TASKS)
            addAll(resolved)
            add(SystemCategory.COMPLETED)
        }
    }

    fun performAutoBackupToFolder(
        context: Context,
        folderUriString: String?,
        tasks: List<Task>,
        customCategories: List<String>
    ): AutoBackupResult {
        if (folderUriString.isNullOrBlank()) return AutoBackupResult.NO_FOLDER
        val treeUri = try {
            Uri.parse(folderUriString)
        } catch (_: Exception) {
            return AutoBackupResult.ERROR
        }

        val hasPersistedWrite = context.contentResolver.persistedUriPermissions.any {
            it.uri == treeUri && it.isWritePermission
        }
        if (!hasPersistedWrite) return AutoBackupResult.PERMISSION_LOST

        return try {
            val resolver = context.contentResolver
            val parentDocUri = DocumentsContract.buildDocumentUriUsingTree(
                treeUri,
                DocumentsContract.getTreeDocumentId(treeUri)
            )
            val stamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
            val fileName = "$AUTO_BACKUP_PREFIX$stamp$AUTO_BACKUP_EXTENSION"

            val createdUri = DocumentsContract.createDocument(
                resolver,
                parentDocUri,
                "application/json",
                fileName
            ) ?: return AutoBackupResult.ERROR

            val wrote = resolver.openOutputStream(createdUri)?.use { out ->
                writeBackupToStream(context, out, tasks, customCategories, passphrase = null)
            } ?: false

            if (!wrote) {
                runCatching { DocumentsContract.deleteDocument(resolver, createdUri) }
                return AutoBackupResult.ERROR
            }

            pruneOldAutoBackups(context, treeUri)
            AutoBackupResult.SUCCESS
        } catch (_: SecurityException) {
            AutoBackupResult.PERMISSION_LOST
        } catch (_: Exception) {
            AutoBackupResult.ERROR
        }
    }

    private fun pruneOldAutoBackups(context: Context, treeUri: Uri) {
        try {
            val resolver = context.contentResolver
            val childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree(
                treeUri,
                DocumentsContract.getTreeDocumentId(treeUri)
            )
            val autoFiles = mutableListOf<Triple<String, String, Long>>()
            resolver.query(
                childrenUri,
                arrayOf(
                    DocumentsContract.Document.COLUMN_DOCUMENT_ID,
                    DocumentsContract.Document.COLUMN_DISPLAY_NAME,
                    DocumentsContract.Document.COLUMN_LAST_MODIFIED
                ),
                null,
                null,
                null
            )?.use { cursor ->
                val idIdx = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_DOCUMENT_ID)
                val nameIdx = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_DISPLAY_NAME)
                val modIdx = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_LAST_MODIFIED)
                while (cursor.moveToNext()) {
                    val id = if (idIdx >= 0) cursor.getString(idIdx) ?: continue else continue
                    val name = if (nameIdx >= 0) cursor.getString(nameIdx) ?: "" else ""
                    val mod = if (modIdx >= 0) cursor.getLong(modIdx) else 0L
                    if (name.startsWith(AUTO_BACKUP_PREFIX) && name.endsWith(AUTO_BACKUP_EXTENSION)) {
                        autoFiles.add(Triple(id, name, mod))
                    }
                }
            }

            if (autoFiles.size > MAX_AUTO_BACKUPS) {
                autoFiles
                    .sortedWith(compareByDescending<Triple<String, String, Long>> { it.third }.thenByDescending { it.second })
                    .drop(MAX_AUTO_BACKUPS)
                    .forEach { (docId, _, _) ->
                        val docUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, docId)
                        runCatching { DocumentsContract.deleteDocument(resolver, docUri) }
                    }
            }
        } catch (_: Exception) {
            // Pruning failure should not mark a completed backup as failed.
        }
    }

    fun extractFolderDisplayName(folderUriString: String?): String {
        if (folderUriString.isNullOrBlank()) return ""
        return try {
            val uri = Uri.parse(folderUriString)
            val docId = DocumentsContract.getTreeDocumentId(uri)
            val cleaned = docId.substringAfter(':').trim('/')
            cleaned.ifBlank { docId }
        } catch (_: Exception) {
            folderUriString.substringAfterLast('/').ifBlank { folderUriString }
        }
    }
}
