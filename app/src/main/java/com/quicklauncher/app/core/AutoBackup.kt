package com.quicklauncher.app.core

import android.content.Context
import android.net.Uri
import android.provider.DocumentsContract
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.quicklauncher.app.launcherApp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

/**
 * Weekly settings backup into a folder the user picked (Storage Access Framework). Each run writes
 * "Vega-backup-yyyy-MM-dd.json" (the same file as Export) and keeps the newest [KEEP] of them.
 */
object AutoBackup {
    private const val WORK = "vega_weekly_backup"
    private const val PREFIX = "Vega-backup-"
    private const val KEEP = 5

    /** Starts (or stops) the weekly job to match the chosen folder. */
    fun schedule(context: Context, replace: Boolean = false) {
        val wm = WorkManager.getInstance(context)
        if (context.launcherApp.settings.autoBackupUri.value == null) {
            wm.cancelUniqueWork(WORK)
            return
        }
        val request = PeriodicWorkRequestBuilder<AutoBackupWorker>(7, TimeUnit.DAYS).build()
        wm.enqueueUniquePeriodicWork(
            WORK,
            if (replace) ExistingPeriodicWorkPolicy.CANCEL_AND_REENQUEUE else ExistingPeriodicWorkPolicy.KEEP,
            request
        )
    }

    /** Writes a backup now. Returns null on success, or what went wrong. */
    suspend fun backupNow(context: Context): String? = withContext(Dispatchers.IO) {
        val app = context.launcherApp
        val treeText = app.settings.autoBackupUri.value ?: return@withContext "No backup folder chosen"
        runCatching {
            val tree = Uri.parse(treeText)
            val resolver = context.contentResolver
            val dirId = DocumentsContract.getTreeDocumentId(tree)
            val dirUri = DocumentsContract.buildDocumentUriUsingTree(tree, dirId)
            val name = PREFIX + SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date()) + ".json"

            // Existing backups in the folder: name → document id
            val existing = mutableListOf<Pair<String, String>>()
            resolver.query(
                DocumentsContract.buildChildDocumentsUriUsingTree(tree, dirId),
                arrayOf(DocumentsContract.Document.COLUMN_DOCUMENT_ID, DocumentsContract.Document.COLUMN_DISPLAY_NAME),
                null, null, null
            )?.use { c ->
                while (c.moveToNext()) {
                    val n = c.getString(1) ?: continue
                    if (n.startsWith(PREFIX) && n.endsWith(".json")) existing += n to c.getString(0)
                }
            }
            // Same day again: replace that file rather than making "(1)" copies
            existing.filter { it.first == name }.forEach {
                DocumentsContract.deleteDocument(resolver, DocumentsContract.buildDocumentUriUsingTree(tree, it.second))
            }
            val file = DocumentsContract.createDocument(resolver, dirUri, "application/json", name)
                ?: return@withContext "Couldn't create a file in the backup folder"
            resolver.openOutputStream(file, "wt")?.use { it.write(app.settings.exportToJson().toByteArray()) }
                ?: return@withContext "Couldn't write the backup file"

            // Keep the newest few (names sort by date)
            existing.filter { it.first != name }.sortedByDescending { it.first }.drop(KEEP - 1).forEach {
                runCatching {
                    DocumentsContract.deleteDocument(resolver, DocumentsContract.buildDocumentUriUsingTree(tree, it.second))
                }
            }
            app.settings.setLastAutoBackupMs(System.currentTimeMillis())
            null
        }.getOrElse { e ->
            if (e is SecurityException) "Vega lost access to the backup folder. Choose it again."
            else "Backup failed: ${e.message ?: e.javaClass.simpleName}"
        }
    }
}

class AutoBackupWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result =
        if (AutoBackup.backupNow(applicationContext) == null) Result.success() else Result.failure()
}
