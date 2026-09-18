package com.example.ui.verify

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.AppRepository
import com.example.data.entity.Link
import com.example.data.entity.Screenshot
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream

import android.provider.OpenableColumns
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.UUID

class LinkVerificationViewModel(
    private val repository: AppRepository,
    private val linkId: Long
) : ViewModel() {

    private val _link = MutableStateFlow<Link?>(null)
    val link = _link.asStateFlow()

    private val _isProcessingScreenshots = MutableStateFlow(false)
    val isProcessingScreenshots = _isProcessingScreenshots.asStateFlow()

    val screenshots = repository.getScreenshotsForLink(linkId).stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    init {
        viewModelScope.launch {
            _link.value = repository.getLinkById(linkId)
        }
    }

    fun openLink(context: Context, url: String) {
        try {
            val formattedUrl = when {
                url.startsWith("http://", ignoreCase = true) || url.startsWith("https://", ignoreCase = true) -> url
                else -> "https://$url"
            }
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(formattedUrl)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (e: Exception) {
            e.printStackTrace()
        }
        
        viewModelScope.launch {
            _link.value?.let { currentLink ->
                if (currentLink.status == "PENDING") {
                    val updatedLink = currentLink.copy(status = "OPENED")
                    repository.updateLink(updatedLink)
                    _link.value = updatedLink
                }
            }
        }
    }

    fun addScreenshots(context: Context, uris: List<Uri>) {
        if (uris.isEmpty()) return
        viewModelScope.launch {
            _isProcessingScreenshots.value = true
            withContext(Dispatchers.IO) {
                val currentLink = _link.value ?: return@withContext
                val storageDir = context.getExternalFilesDir("screenshots") ?: context.filesDir
                if (!storageDir.exists()) storageDir.mkdirs()

                val existingScreenshots = repository.getScreenshotsForLinkSync(linkId)
                val existingNames = existingScreenshots.map { it.fileName }.toSet()

                // Deduplicate selected URIs
                val distinctUris = uris.distinct()

                distinctUris.forEachIndexed { index, uri ->
                    try {
                        var originalName = "screenshot"
                        var fileSize = 0L

                        context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                            val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                            val sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE)
                            if (cursor.moveToFirst()) {
                                if (nameIndex != -1) originalName = cursor.getString(nameIndex) ?: "screenshot"
                                if (sizeIndex != -1) fileSize = cursor.getLong(sizeIndex)
                            }
                        }

                        val uniqueId = UUID.randomUUID().toString().take(6)
                        val timestamp = System.currentTimeMillis()
                        val fileName = "${currentLink.mdfId}_${timestamp}_${index + 1}_$uniqueId.jpg"

                        val destFile = File(storageDir, fileName)
                        context.contentResolver.openInputStream(uri)?.use { input ->
                            FileOutputStream(destFile).use { output ->
                                input.copyTo(output)
                            }
                        }

                        if (destFile.exists() && destFile.length() > 0L) {
                            repository.insertScreenshot(
                                Screenshot(
                                    linkId = linkId,
                                    fileName = fileName,
                                    filePath = destFile.absolutePath
                                )
                            )
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }

                // Update link screenshot count accurately
                val updatedCount = repository.getScreenshotsForLinkSync(linkId).size
                val updatedLink = currentLink.copy(screenshotCount = updatedCount)
                repository.updateLink(updatedLink)
                _link.value = updatedLink
            }
            _isProcessingScreenshots.value = false
        }
    }

    fun deleteScreenshot(screenshot: Screenshot) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                repository.deleteScreenshotById(screenshot.id)
                val file = File(screenshot.filePath)
                if (file.exists()) file.delete()

                val updatedCount = repository.getScreenshotsForLinkSync(linkId).size
                _link.value?.let {
                    val updated = it.copy(screenshotCount = updatedCount)
                    repository.updateLink(updated)
                    _link.value = updated
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun markWorking(category: String, postUrl: String?, notes: String?) {
        viewModelScope.launch {
            _link.value?.let { currentLink ->
                val updatedLink = currentLink.copy(
                    status = "WORKING",
                    category = category,
                    postUrl = postUrl,
                    notes = notes,
                    completionDate = System.currentTimeMillis(),
                    screenshotCount = screenshots.value.size
                )
                repository.updateLink(updatedLink)
                _link.value = updatedLink
            }
        }
    }

    fun markNotWorking(reason: String, notes: String?) {
        viewModelScope.launch {
            _link.value?.let { currentLink ->
                val updatedLink = currentLink.copy(
                    status = "NOT_WORKING",
                    notWorkingReason = reason,
                    notes = notes,
                    completionDate = System.currentTimeMillis(),
                    screenshotCount = screenshots.value.size
                )
                repository.updateLink(updatedLink)
                _link.value = updatedLink
            }
        }
    }
}

class LinkVerificationViewModelFactory(
    private val repository: AppRepository,
    private val linkId: Long
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(LinkVerificationViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return LinkVerificationViewModel(repository, linkId) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
