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
            val outputDir = applicationContext.getExternalFilesDir("zips") ?: applicationContext.filesDir
            if (!outputDir.exists()) outputDir.mkdirs()
            
            val zipFile = File(outputDir, "MDF_Evidence_${task.taskName.replace(" ", "_")}.zip")
            ZipOutputStream(FileOutputStream(zipFile)).use { zos ->
                
                val chunks = completedLinks.chunked(5)
                chunks.forEachIndexed { chunkIndex, chunkLinks ->
                    val folderName = "Folder_${String.format("%03d", chunkIndex + 1)}"
                    
                    // Progress
                    setProgress(workDataOf("progress" to (chunkIndex + 1) * 100 / chunks.size))

                    // Links.txt for this folder
                    val linksFile = File(applicationContext.cacheDir, "Links.txt")
                    FileWriter(linksFile).use { writer ->
                        chunkLinks.forEach { link ->
                            writer.write("ID: ${link.mdfId}\n")
                            writer.write("URL: ${link.url}\n")
                            writer.write("Status: ${link.status}\n")
                            writer.write("Category: ${link.category ?: "N/A"}\n")
                            writer.write("Notes: ${link.notes ?: "N/A"}\n")
                            writer.write("--------------------\n")
                        }
                    }
                    addToZip(zos, linksFile, "$folderName/Links.txt")
                    linksFile.delete()

                    // Add links screenshots
                    chunkLinks.forEach { link ->
                        val subFolder = if (link.status == "WORKING") "Working" else "Not_Working"
                        val linkFolder = "$folderName/$subFolder/${link.mdfId}"
                        
                        val screenshots = appDao.getScreenshotsForLinkSync(link.id)
                        screenshots.forEach { screenshot ->
                            val screenshotFile = File(screenshot.filePath)
                            if (screenshotFile.exists()) {
                                addToZip(zos, screenshotFile, "$linkFolder/${screenshot.fileName}")
                            }
                        }
                    }
                }
            }

            appDao.updateTask(task.copy(zipStatus = "COMPLETED"))
            return Result.success(workDataOf("zipPath" to zipFile.absolutePath))
        } catch (e: Exception) {
            e.printStackTrace()
            appDao.updateTask(task.copy(zipStatus = "NONE"))
            return Result.failure()
        }
    }

    private fun addToZip(zos: ZipOutputStream, file: File, pathInZip: String) {
        val entry = ZipEntry(pathInZip)
        zos.putNextEntry(entry)
        file.inputStream().use { it.copyTo(zos) }
        zos.closeEntry()
    }
}
