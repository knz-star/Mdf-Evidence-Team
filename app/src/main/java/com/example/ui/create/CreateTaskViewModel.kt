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
import kotlinx.coroutines.launch
import java.io.BufferedReader
import java.io.InputStreamReader

class CreateTaskViewModel(private val repository: AppRepository) : ViewModel() {

    private val _uiState = MutableStateFlow<CreateTaskUiState>(CreateTaskUiState.Idle)
    val uiState = _uiState.asStateFlow()

    fun createTask(taskName: String, links: List<String>) {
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
                            platform = platform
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

    fun importFromUri(context: Context, uri: Uri): List<String> {
        val urls = mutableListOf<String>()
        try {
            context.contentResolver.openInputStream(uri)?.use { inputStream ->
                BufferedReader(InputStreamReader(inputStream)).use { reader ->
                    var line: String?
                    while (reader.readLine().also { line = it } != null) {
                        val trimmed = line?.trim()
                        if (!trimmed.isNullOrBlank()) {
                            urls.add(trimmed!!)
                        }
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return urls
    }

    private fun generateMdfId(index: Int): String {
        return "MDF-${String.format("%06d", index)}"
    }
}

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
