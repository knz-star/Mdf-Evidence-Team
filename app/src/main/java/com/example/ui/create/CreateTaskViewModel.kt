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

class CreateTaskViewModel(private val repository: AppRepository) : ViewModel() {

    private val _uiState = MutableStateFlow<CreateTaskUiState>(CreateTaskUiState.Idle)
    val uiState = _uiState.asStateFlow()

    // Improved pattern: handles space, newlines, and strictly http/https
    private val urlPattern = "(https?://[^\\s\\t\\n\\r]+)".toRegex(RegexOption.IGNORE_CASE)

    fun extractUrls(input: String): List<String> {
        return urlPattern.findAll(input)
            .map { it.value.trim().removeSuffix(",").removeSuffix(";").removeSuffix(".") }
            .filter { it.startsWith("http", ignoreCase = true) }
            .toList()
    }

    fun createTask(taskName: String, links: List<String>, category: String) {
        viewModelScope.launch {
            _uiState.value = CreateTaskUiState.Loading
            try {
                val taskId = repository.insertTask(Task(taskName = taskName))
                var currentTotalCount = repository.getTotalLinkCount()
                
                links.forEach { url ->
                    currentTotalCount++
                    val mdfId = "MDF-${String.format("%06d", currentTotalCount)}"
                    val platform = detectPlatform(url)
                    repository.insertLink(
                        Link(
                            taskId = taskId,
                            mdfId = mdfId,
                            url = url,
                            platform = platform,
                            category = category
                        )
                    )
                }
                
                _uiState.value = CreateTaskUiState.Success(taskId)
            } catch (e: Exception) {
                _uiState.value = CreateTaskUiState.Error(e.message ?: "Unknown error")
            }
        }
    }

    private fun detectPlatform(url: String): String {
        return when {
            url.contains("facebook.com", ignoreCase = true) -> "Facebook"
            url.contains("twitter.com", ignoreCase = true) || url.contains("x.com", ignoreCase = true) -> "X"
            url.contains("instagram.com", ignoreCase = true) -> "Instagram"
            url.contains("youtube.com", ignoreCase = true) -> "YouTube"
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
