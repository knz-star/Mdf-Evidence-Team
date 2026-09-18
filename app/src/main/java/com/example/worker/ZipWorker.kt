package com.example.worker

import android.content.Context
import android.text.format.Formatter
import androidx.documentfile.provider.DocumentFile
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.example.data.AppDatabase
import com.example.data.entity.Link
import com.example.data.entity.Task
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.io.FileWriter
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

class ZipWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        val taskId = inputData.getLong("taskId", -1L)
        if (taskId == -1L) {
            return@withContext Result.failure(workDataOf("errorMessage" to "Invalid Task ID specified."))
        }

        val database = AppDatabase.getDatabase(applicationContext)
        val appDao = database.appDao()

        val task = appDao.getTaskById(taskId)
        if (task == null) {
            return@withContext Result.failure(workDataOf("errorMessage" to "Task not found in database."))
        }

        // Check if specific link IDs were requested for partial export, otherwise all completed links
        val requestedLinkIds = inputData.getLongArray("linkIds")?.toList()
        val completedLinks: List<Link> = if (!requestedLinkIds.isNullOrEmpty()) {
            val allCompleted = appDao.getCompletedLinksForTask(taskId)
            allCompleted.filter { it.id in requestedLinkIds }
        } else {
            appDao.getCompletedLinksForTask(taskId)
        }

        if (completedLinks.isEmpty()) {
            return@withContext Result.failure(workDataOf("errorMessage" to "No completed or verified links found to export."))
        }

        // Update task status
        appDao.updateTask(task.copy(zipStatus = "PROCESSING"))

        val totalLinks = completedLinks.size
        var exportedScreenshotsCount = 0
        val tempZipFile = File(applicationContext.cacheDir, "temp_evidence_${taskId}_${System.currentTimeMillis()}.zip")

        try {
            // Immediate progress update: Preparing
            setProgress(workDataOf(
                "progress" to 5,
                "current" to 0,
                "total" to totalLinks,
                "statusMessage" to "Preparing export snapshot ($totalLinks items)..."
            ))

            ZipOutputStream(FileOutputStream(tempZipFile).buffered()).use { zos ->
                val chunks = completedLinks.chunked(5)
                var processedCount = 0

                for ((chunkIndex, chunkLinks) in chunks.withIndex()) {
                    if (isStopped) {
                        tempZipFile.delete()
                        appDao.updateTask(task.copy(zipStatus = "NONE"))
                        return@withContext Result.failure(workDataOf("errorMessage" to "Export was cancelled by user."))
                    }

                    val partFolderName = "Part_${String.format("%03d", chunkIndex + 1)}"
                    
                    val progressPercent = 5 + (processedCount * 85 / totalLinks)
                    setProgress(workDataOf(
                        "progress" to progressPercent,
                        "current" to processedCount,
                        "total" to totalLinks,
                        "statusMessage" to "Creating $partFolderName ($processedCount / $totalLinks items)..."
                    ))

                    // Write Links.txt for this part
                    val linksFile = File(applicationContext.cacheDir, "Links_${taskId}_${chunkIndex}.txt")
                    FileWriter(linksFile).use { writer ->
                        writer.write("MDF EVIDENCE REPORT - $partFolderName\n")
                        writer.write("====================================\n\n")
                        chunkLinks.forEach { link ->
                            writer.write("ID: ${link.mdfId}\n")
                            writer.write("URL: ${link.url}\n")
                            writer.write("Status: ${link.status}\n")
                            writer.write("Category: ${link.category ?: "N/A"}\n")
                            writer.write("Notes: ${link.notes ?: "N/A"}\n")
                            if (!link.postUrl.isNullOrBlank()) writer.write("Post URL: ${link.postUrl}\n")
                            if (!link.notWorkingReason.isNullOrBlank()) writer.write("Reason: ${link.notWorkingReason}\n")
                            writer.write("--------------------\n")
                        }
                    }
                    addToZip(zos, linksFile, "$partFolderName/Links.txt")
                    linksFile.delete()

                    // Add screenshots for each link in this chunk
                    for (link in chunkLinks) {
                        if (isStopped) {
                            tempZipFile.delete()
                            appDao.updateTask(task.copy(zipStatus = "NONE"))
                            return@withContext Result.failure(workDataOf("errorMessage" to "Export was cancelled by user."))
                        }

                        val subFolder = if (link.status == "WORKING") "Working" else "Not Working"
                        val screenshots = appDao.getScreenshotsForLinkSync(link.id)
                        for (screenshot in screenshots) {
                            val screenshotFile = File(screenshot.filePath)
                            if (screenshotFile.exists() && screenshotFile.length() > 0L) {
                                addToZip(zos, screenshotFile, "$partFolderName/$subFolder/${screenshot.fileName}")
                                exportedScreenshotsCount++
                            }
                        }
                        processedCount++
                    }
                }
            }

            // Verify ZIP creation
            if (!tempZipFile.exists() || tempZipFile.length() == 0L) {
                throw IllegalStateException("Generated ZIP file is empty or missing.")
            }

            setProgress(workDataOf(
                "progress" to 95,
                "current" to totalLinks,
                "total" to totalLinks,
                "statusMessage" to "Finalizing and verifying archive..."
            ))

            // Move to destination
            val prefs = applicationContext.getSharedPreferences("mdf_prefs", Context.MODE_PRIVATE)
            val exportFolderUriString = prefs.getString("export_folder_uri", null)
            val cleanTaskName = task.taskName.replace(Regex("[^a-zA-Z0-9_.-]"), "_")
            val finalFileName = "MDF_Evidence_${cleanTaskName}_${System.currentTimeMillis()}.zip"
            
            var finalPath = ""
            var finalFileSize = tempZipFile.length()

            if (exportFolderUriString != null) {
                val folderUri = android.net.Uri.parse(exportFolderUriString)
                val folder = DocumentFile.fromTreeUri(applicationContext, folderUri)
                val file = folder?.createFile("application/zip", finalFileName)
                file?.uri?.let { destUri ->
                    applicationContext.contentResolver.openOutputStream(destUri)?.use { output ->
                        tempZipFile.inputStream().use { input ->
                            input.copyTo(output)
                        }
                    }
                    finalPath = destUri.toString()
                } ?: run {
                    // Fallback to internal storage if document file creation fails
                    val outputDir = applicationContext.getExternalFilesDir("zips") ?: applicationContext.filesDir
                    if (!outputDir.exists()) outputDir.mkdirs()
                    val destFile = File(outputDir, finalFileName)
                    tempZipFile.copyTo(destFile, overwrite = true)
                    finalPath = destFile.absolutePath
                    finalFileSize = destFile.length()
                }
            } else {
                val outputDir = applicationContext.getExternalFilesDir("zips") ?: applicationContext.filesDir
                if (!outputDir.exists()) outputDir.mkdirs()
                val destFile = File(outputDir, finalFileName)
                tempZipFile.copyTo(destFile, overwrite = true)
                finalPath = destFile.absolutePath
                finalFileSize = destFile.length()
            }

            if (tempZipFile.exists()) {
                tempZipFile.delete()
            }

            val formattedSize = Formatter.formatFileSize(applicationContext, finalFileSize)
            val exportedLinkIds = completedLinks.map { it.id }.toLongArray()

            appDao.updateTask(task.copy(zipStatus = "COMPLETED"))

            setProgress(workDataOf(
                "progress" to 100,
                "current" to totalLinks,
                "total" to totalLinks,
                "statusMessage" to "Export completed successfully!"
            ))

            Result.success(workDataOf(
                "zipPath" to finalPath,
                "linksCount" to totalLinks,
                "screenshotsCount" to exportedScreenshotsCount,
                "zipSize" to finalFileSize,
                "zipSizeFormatted" to formattedSize,
                "exportedLinkIds" to exportedLinkIds,
                "taskId" to taskId
            ))
        } catch (e: Exception) {
            e.printStackTrace()
            if (tempZipFile.exists()) {
                tempZipFile.delete()
            }
            appDao.updateTask(task.copy(zipStatus = "NONE"))
            Result.failure(workDataOf("errorMessage" to (e.localizedMessage ?: "Unexpected error during ZIP creation.")))
        }
    }

    private fun addToZip(zos: ZipOutputStream, file: File, pathInZip: String) {
        if (!file.exists() || file.length() == 0L) return
        val entry = ZipEntry(pathInZip)
        zos.putNextEntry(entry)
        file.inputStream().buffered().use { it.copyTo(zos) }
        zos.closeEntry()
    }
}
