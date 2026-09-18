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

class LinkVerificationViewModel(
    private val repository: AppRepository,
    private val linkId: Long
) : ViewModel() {

    private val _link = MutableStateFlow<Link?>(null)
    val link = _link.asStateFlow()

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

    fun addScreenshot(context: Context, uri: Uri) {
        viewModelScope.launch {
            val currentLink = _link.value ?: return@launch
            val nextScreenshotIndex = screenshots.value.size + 1
            val fileName = "${currentLink.mdfId}_${String.format("%02d", nextScreenshotIndex)}.jpg"
            
            val storageDir = context.getExternalFilesDir("screenshots") ?: context.filesDir
            if (!storageDir.exists()) storageDir.mkdirs()
            
            val destFile = File(storageDir, fileName)
            
            try {
                context.contentResolver.openInputStream(uri)?.use { input ->
                    FileOutputStream(destFile).use { output ->
                        input.copyTo(output)
                    }
                }
                
                repository.insertScreenshot(
                    Screenshot(
                        linkId = linkId,
                        fileName = fileName,
                        filePath = destFile.absolutePath
                    )
                )

                // Update link with new count
                val updatedLink = currentLink.copy(screenshotCount = nextScreenshotIndex)
                repository.updateLink(updatedLink)
                _link.value = updatedLink
                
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
