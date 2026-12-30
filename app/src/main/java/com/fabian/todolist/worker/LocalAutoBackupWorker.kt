package com.fabian.todolist.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.fabian.todolist.di.AppSingletonEntryPoint
import com.fabian.todolist.util.AutoBackupResult
import com.fabian.todolist.util.LocalBackupHelper
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.CancellationException

class LocalAutoBackupWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        val prefs = applicationContext.getSharedPreferences("fabitodo_preferences", Context.MODE_PRIVATE)
        if (!prefs.getBoolean(LocalBackupHelper.PREF_AUTO_BACKUP_ENABLED, false)) {
            return Result.success()
        }

        val folderUri = prefs.getString(LocalBackupHelper.PREF_AUTO_BACKUP_FOLDER_URI, null)
        if (folderUri.isNullOrBlank()) {
            prefs.edit()
                .putString(LocalBackupHelper.PREF_AUTO_BACKUP_LAST_STATUS, "no_folder")
                .apply()
            return Result.success()
        }

        val entryPoint = EntryPointAccessors.fromApplication(
            applicationContext,
            AppSingletonEntryPoint::class.java
        )
        val repository = entryPoint.taskRepository()

        return try {
            val tasks = repository.getAllTasksIncludeDeletedSync()
            val categories = LocalBackupHelper.loadCategoriesFromPrefs(applicationContext)
            val outcome = LocalBackupHelper.performAutoBackupToFolder(
                context = applicationContext,
                folderUriString = folderUri,
                tasks = tasks,
                customCategories = categories
            )

            val editor = prefs.edit()
            when (outcome) {
                AutoBackupResult.SUCCESS -> {
                    editor
                        .putLong(LocalBackupHelper.PREF_AUTO_BACKUP_LAST_TIME, System.currentTimeMillis())
                        .putString(LocalBackupHelper.PREF_AUTO_BACKUP_LAST_STATUS, "success")
                        .apply()
                    Result.success()
                }
                AutoBackupResult.PERMISSION_LOST -> {
                    editor
                        .putString(LocalBackupHelper.PREF_AUTO_BACKUP_LAST_STATUS, "permission_lost")
                        .apply()
                    Result.success()
                }
                AutoBackupResult.NO_FOLDER -> {
                    editor
                        .putString(LocalBackupHelper.PREF_AUTO_BACKUP_LAST_STATUS, "no_folder")
                        .apply()
                    Result.success()
                }
                AutoBackupResult.ERROR -> {
                    editor
                        .putString(LocalBackupHelper.PREF_AUTO_BACKUP_LAST_STATUS, "error")
                        .apply()
                    Result.retry()
                }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            prefs.edit()
                .putString(LocalBackupHelper.PREF_AUTO_BACKUP_LAST_STATUS, "error")
                .apply()
            Result.retry()
        }
    }

    companion object {
        const val UNIQUE_WORK_NAME = "FabiToDoLocalAutoBackupWork"
    }
}
