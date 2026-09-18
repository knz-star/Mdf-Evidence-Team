package com.example.ui.create

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.AppRepository
import com.example.data.entity.Link
import com.example.data.entity.Task
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.io.BufferedReader
import java.io.InputStreamReader

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class CreateTaskViewModel(private val repository: AppRepository) : ViewModel() {

    private val _uiState = MutableStateFlow<CreateTaskUiState>(CreateTaskUiState.Idle)
    val uiState = _uiState.asStateFlow()

    // Improved pattern: handles space, newlines, http/https and www links
    private val urlPattern = "((?:https?://|www\\.)[^\\s\\t\\n\\r,;]+)".toRegex(RegexOption.IGNORE_CASE)

    fun extractUrls(input: String): List<String> {
        return urlPattern.findAll(input)
            .map { match ->
                var url = match.value.trim().removeSuffix(",").removeSuffix(";").removeSuffix(".")
                if (url.startsWith("www.", ignoreCase = true)) {
                    url = "https://$url"
                }
                url
            }
            .filter { it.startsWith("http://", ignoreCase = true) || it.startsWith("https://", ignoreCase = true) }
            .toList()
    }

    fun createTask(taskName: String, links: List<String>, category: String) {
        viewModelScope.launch {
            _uiState.value = CreateTaskUiState.Loading
            try {
                val taskId = withContext(Dispatchers.IO) {
                    val createdTaskId = repository.insertTask(Task(taskName = taskName.trim()))
                    var currentTotalCount = repository.getTotalLinkCount()

                    val linkEntities = links.map { rawUrl ->
                        val url = if (!rawUrl.startsWith("http://", ignoreCase = true) && !rawUrl.startsWith("https://", ignoreCase = true)) {
                            "https://$rawUrl"
                        } else {
                            rawUrl
                        }
                        currentTotalCount++
                        val mdfId = "MDF-${String.format("%06d", currentTotalCount)}"
                        val platform = detectPlatform(url)
                        Link(
                            taskId = createdTaskId,
                            mdfId = mdfId,
                            url = url,
                            platform = platform,
                            category = category
                        )
                    }

                    repository.insertLinks(linkEntities)
                    createdTaskId
                }
                
                _uiState.value = CreateTaskUiState.Success(taskId)
            } catch (e: Exception) {
                _uiState.value = CreateTaskUiState.Error(e.message ?: "Unknown error creating task")
            }
        }
    }

    private fun detectPlatform(url: String): String {
        val lower = url.lowercase()
        return when {
            lower.contains("facebook.com") || lower.contains("fb.watch") || lower.contains("fb.com") -> "Facebook"
            lower.contains("twitter.com") || lower.contains("x.com") || lower.contains("t.co") -> "X"
            lower.contains("instagram.com") || lower.contains("instagr.am") -> "Instagram"
            lower.contains("youtube.com") || lower.contains("youtu.be") -> "YouTube"
            lower.contains("tiktok.com") -> "TikTok"
            lower.contains("t.me") || lower.contains("telegram.me") || lower.contains("telegram.org") -> "Telegram"
            lower.contains("linkedin.com") -> "LinkedIn"
            lower.contains("reddit.com") -> "Reddit"
            lower.contains("threads.net") -> "Threads"
            lower.contains("whatsapp.com") || lower.contains("wa.me") -> "WhatsApp"
            else -> "Other"
        }
    }

    fun importFromUri(context: Context, uri: Uri): ImportStats {
        val allContent = StringBuilder()
        var lineCount = 0
        try {
            context.contentResolver.openInputStream(uri)?.use { inputStream ->
                BufferedReader(InputStreamReader(inputStream)).use { reader ->
                    var line: String?
                    while (reader.readLine().also { line = it } != null) {
                        allContent.append(line).append("\n")
                        if (line?.isNotBlank() == true) lineCount++
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        
        val rawMatches = extractUrls(allContent.toString())
        val distinctLinks = rawMatches.distinct()
        
        // Rough estimate for invalid: if a line was non-blank but contained no URL
        // It's more accurate to count words or items, but lineCount is a start.
        // Let's just say detected vs removed.
        
        return ImportStats(
            links = distinctLinks,
            detectedCount = rawMatches.size,
            duplicatesRemoved = rawMatches.size - distinctLinks.size,
            invalidRemoved = 0 // We'll just focus on valid/duplicate for now as requested
        )
    }
}

data class ImportStats(
    val links: List<String>,
    val detectedCount: Int,
    val duplicatesRemoved: Int,
    val invalidRemoved: Int
)

sealed interface CreateTaskUiState {
    data object Idle : CreateTaskUiState
    data object Loading : CreateTaskUiState
    data class Success(val taskId: Long) : CreateTaskUiState
    data class Error(val message: String) : CreateTaskUiState
}

class CreateTaskViewModelFactory(private val repository: AppRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(CreateTaskViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return CreateTaskViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
