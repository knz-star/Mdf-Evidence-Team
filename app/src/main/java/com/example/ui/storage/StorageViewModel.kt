package com.example.ui.storage

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.AppRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File

class StorageViewModel(private val repository: AppRepository) : ViewModel() {

    private val _stats = MutableStateFlow(StorageStats())
    val stats = _stats.asStateFlow()

    fun loadStats(context: Context) {
        viewModelScope.launch {
            val screenshotDir = context.getExternalFilesDir("screenshots") ?: context.filesDir
            val zipDir = context.getExternalFilesDir("zips") ?: context.filesDir
            val dbFile = context.getDatabasePath("mdf_database")

            val screenshotSize = getFolderSize(screenshotDir)
            val zipSize = getFolderSize(zipDir)
            val dbSize = if (dbFile.exists()) dbFile.length() else 0L

            val prefs = context.getSharedPreferences("mdf_prefs", Context.MODE_PRIVATE)
            val exportFolderUri = prefs.getString("export_folder_uri", null)

            _stats.value = StorageStats(screenshotSize, dbSize, zipSize, exportFolderUri)
        }
    }

    fun saveExportFolder(context: Context, uri: android.net.Uri) {
        try {
            context.contentResolver.takePersistableUriPermission(
                uri,
                android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION or android.content.Intent.FLAG_GRANT_WRITE_URI_PERMISSION
            )
            val prefs = context.getSharedPreferences("mdf_prefs", Context.MODE_PRIVATE)
            prefs.edit().putString("export_folder_uri", uri.toString()).apply()
            loadStats(context)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun clearExportFolder(context: Context) {
        val prefs = context.getSharedPreferences("mdf_prefs", Context.MODE_PRIVATE)
        prefs.edit().remove("export_folder_uri").apply()
        loadStats(context)
    }

    fun clearTempFiles(context: Context) {
        viewModelScope.launch {
            val zipDir = context.getExternalFilesDir("zips") ?: context.filesDir
            deleteRecursive(zipDir)
            loadStats(context)
        }
    }

    private fun getFolderSize(file: File): Long {
        if (!file.exists()) return 0L
        if (file.isFile) return file.length()
        var size = 0L
        file.listFiles()?.forEach { size += getFolderSize(it) }
        return size
    }

    private fun deleteRecursive(file: File) {
        if (file.isDirectory) {
            file.listFiles()?.forEach { deleteRecursive(it) }
        }
        file.delete()
    }

    data class StorageStats(
        val screenshotsSize: Long = 0,
        val databaseSize: Long = 0,
        val zipsSize: Long = 0,
        val exportFolderUri: String? = null
    )
}

class StorageViewModelFactory(private val repository: AppRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(StorageViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return StorageViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
