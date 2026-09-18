package com.example.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.example.data.AppDatabase
import com.example.data.entity.Link
import com.example.data.entity.Task
import java.io.File
import java.io.FileOutputStream
import java.io.FileWriter
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

import androidx.documentfile.provider.DocumentFile
import java.io.FileInputStream

class ZipWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val taskId = inputData.getLong("taskId", -1L)
        if (taskId == -1L) return Result.failure()

        val database = AppDatabase.getDatabase(applicationContext)
        val appDao = database.appDao()

        val task = appDao.getTaskById(taskId) ?: return Result.failure()
        val completedLinks = appDao.getCompletedLinksForTask(taskId)
        
        if (completedLinks.isEmpty()) return Result.failure()

        appDao.updateTask(task.copy(zipStatus = "PROCESSING"))

        try {
            val tempZipFile = File(applicationContext.cacheDir, "temp_evidence_${taskId}.zip")
            ZipOutputStream(FileOutputStream(tempZipFile)).use { zos ->
                
                val chunks = completedLinks.chunked(5)
                chunks.forEachIndexed { chunkIndex, chunkLinks ->
                    val partFolderName = "Part_${String.format("%03d", chunkIndex + 1)}"
                    
                    setProgress(workDataOf("progress" to (chunkIndex + 1) * 100 / chunks.size))

                    val linksFile = File(applicationContext.cacheDir, "Links.txt")
                    FileWriter(linksFile).use { writer ->
                        writer.write("MDF EVIDENCE REPORT - ${partFolderName}\n")
                        writer.write("====================================\n\n")
                        chunkLinks.forEach { link ->
                            writer.write("ID: ${link.mdfId}\n")
                            writer.write("URL: ${link.url}\n")
                            writer.write("Status: ${link.status}\n")
                            writer.write("Category: ${link.category ?: "N/A"}\n")
                            writer.write("Notes: ${link.notes ?: "N/A"}\n")
                            writer.write("--------------------\n")
                        }
                    }
                    addToZip(zos, linksFile, "$partFolderName/Links.txt")
                    linksFile.delete()

                    chunkLinks.forEach { link ->
                        val subFolder = if (link.status == "WORKING") "Working" else "Not Working"
                        val screenshots = appDao.getScreenshotsForLinkSync(link.id)
                        screenshots.forEach { screenshot ->
                            val screenshotFile = File(screenshot.filePath)
                            if (screenshotFile.exists()) {
                                addToZip(zos, screenshotFile, "$partFolderName/$subFolder/${screenshot.fileName}")
                            }
                        }
                    }
                }
            }

            // Move from temp to final destination
            val prefs = applicationContext.getSharedPreferences("mdf_prefs", Context.MODE_PRIVATE)
            val exportFolderUriString = prefs.getString("export_folder_uri", null)
            val finalFileName = "MDF_Evidence_${task.taskName.replace(" ", "_")}_${System.currentTimeMillis()}.zip"
            
            var finalPath = ""
            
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
                }
            } else {
                val outputDir = applicationContext.getExternalFilesDir("zips") ?: applicationContext.filesDir
                if (!outputDir.exists()) outputDir.mkdirs()
                val destFile = File(outputDir, finalFileName)
                try {
                    tempZipFile.copyTo(destFile, overwrite = true)
                } catch (copyEx: Exception) {
                    copyEx.printStackTrace()
                    if (!tempZipFile.renameTo(destFile)) {
                        throw copyEx
                    }
                }
                finalPath = destFile.absolutePath
            }
            
            if (tempZipFile.exists()) {
                tempZipFile.delete()
            }
            appDao.updateTask(task.copy(zipStatus = "COMPLETED"))
            return Result.success(workDataOf("zipPath" to finalPath))
        } catch (e: Exception) {
            e.printStackTrace()
            appDao.updateTask(task.copy(zipStatus = "NONE"))
            return Result.failure()
        }
    }

    private fun addToZip(zos: ZipOutputStream, file: File, pathInZip: String) {
        if (!file.exists() || file.length() == 0L) return
        val entry = ZipEntry(pathInZip)
        zos.putNextEntry(entry)
        file.inputStream().use { it.copyTo(zos) }
        zos.closeEntry()
    }
}
