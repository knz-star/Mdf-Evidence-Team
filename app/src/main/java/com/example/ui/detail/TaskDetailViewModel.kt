package com.example.ui.detail

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkInfo
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.example.data.AppRepository
import com.example.data.entity.Link
import com.example.data.entity.Task
import com.example.worker.ZipWorker
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.UUID

data class ExportUiState(
    val isExporting: Boolean = false,
    val progressPercent: Int = 0,
    val currentItem: Int = 0,
    val totalItems: Int = 0,
    val statusMessage: String = "",
    val isSuccess: Boolean = false,
    val isFailure: Boolean = false,
    val errorMessage: String? = null,
    val linksExported: Int = 0,
    val screenshotsExported: Int = 0,
    val zipSizeFormatted: String = "",
    val zipPath: String = "",
    val exportedLinkIds: List<Long> = emptyList(),
    val activeWorkId: UUID? = null
)

class TaskDetailViewModel(
    private val repository: AppRepository,
    private val taskId: Long
) : ViewModel() {

    val task = repository.allTasks.map { tasks ->
        tasks.find { it.id == taskId }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    val linksWithStats = repository.getLinksForTask(taskId).map { links ->
        links.map { link -> LinkWithStats(link, link.screenshotCount) }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    data class LinkWithStats(val link: Link, val screenshotCount: Int)

    val stats = combine(
        repository.getLinkCountForTask(taskId),
        repository.getCompletedLinkCountForTask(taskId)
    ) { total, completed ->
        TaskStats(total, completed)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = TaskStats(0, 0)
    )

    data class TaskStats(val total: Int, val completed: Int)

    private val _exportState = MutableStateFlow(ExportUiState())
    val exportState = _exportState.asStateFlow()

    private var workObserverJob: Job? = null

    fun startExport(context: Context, selectedLinkIds: List<Long>? = null) {
        val workManager = WorkManager.getInstance(context)
        
        val dataBuilder = androidx.work.Data.Builder().putLong("taskId", taskId)
        if (!selectedLinkIds.isNullOrEmpty()) {
            dataBuilder.putLongArray("linkIds", selectedLinkIds.toLongArray())
        }

        val workRequest = OneTimeWorkRequestBuilder<ZipWorker>()
            .addTag("zip_export_$taskId")
            .setInputData(dataBuilder.build())
            .build()

        _exportState.value = ExportUiState(
            isExporting = true,
            progressPercent = 5,
            statusMessage = "Preparing export...",
            activeWorkId = workRequest.id
        )

        workManager.enqueue(workRequest)

        workObserverJob?.cancel()
        workObserverJob = viewModelScope.launch {
            workManager.getWorkInfoByIdFlow(workRequest.id).collectLatest { workInfo ->
                if (workInfo == null) return@collectLatest

                when (workInfo.state) {
                    WorkInfo.State.RUNNING -> {
                        val progress = workInfo.progress
                        val progressPercent = progress.getInt("progress", _exportState.value.progressPercent)
                        val current = progress.getInt("current", _exportState.value.currentItem)
                        val total = progress.getInt("total", _exportState.value.totalItems)
                        val statusMsg = progress.getString("statusMessage") ?: "Creating evidence archive..."

                        _exportState.value = _exportState.value.copy(
                            isExporting = true,
                            progressPercent = progressPercent,
                            currentItem = current,
                            totalItems = total,
                            statusMessage = statusMsg
                        )
                    }
                    WorkInfo.State.SUCCEEDED -> {
                        val output = workInfo.outputData
                        val linksCount = output.getInt("linksCount", 0)
                        val screenshotsCount = output.getInt("screenshotsCount", 0)
                        val zipSizeFormatted = output.getString("zipSizeFormatted") ?: ""
                        val zipPath = output.getString("zipPath") ?: ""
                        val exportedIds = output.getLongArray("exportedLinkIds")?.toList() ?: emptyList()

                        _exportState.value = ExportUiState(
                            isExporting = false,
                            isSuccess = true,
                            linksExported = linksCount,
                            screenshotsExported = screenshotsCount,
                            zipSizeFormatted = zipSizeFormatted,
                            zipPath = zipPath,
                            exportedLinkIds = exportedIds
                        )
                    }
                    WorkInfo.State.FAILED -> {
                        val error = workInfo.outputData.getString("errorMessage") ?: "Export failed unexpectedly."
                        _exportState.value = ExportUiState(
                            isExporting = false,
                            isFailure = true,
                            errorMessage = error
                        )
                    }
                    WorkInfo.State.CANCELLED -> {
                        _exportState.value = ExportUiState(isExporting = false)
                    }
                    else -> {}
                }
            }
        }
    }

    fun cancelExport(context: Context) {
        val workId = _exportState.value.activeWorkId
        if (workId != null) {
            WorkManager.getInstance(context).cancelWorkById(workId)
        }
        workObserverJob?.cancel()
        _exportState.value = ExportUiState(isExporting = false)
        viewModelScope.launch {
            task.value?.let {
                repository.updateTask(it.copy(zipStatus = "NONE"))
            }
        }
    }

    fun removeExportedLinks(exportedLinkIds: List<Long>) {
        viewModelScope.launch {
            if (exportedLinkIds.isNotEmpty()) {
                repository.deleteLinksByIds(exportedLinkIds)
            } else {
                repository.deleteCompletedLinks(taskId)
            }
            task.value?.let {
                repository.updateTask(it.copy(zipStatus = "NONE"))
            }
            _exportState.value = ExportUiState()
        }
    }

    fun keepExportedData() {
        viewModelScope.launch {
            task.value?.let {
                repository.updateTask(it.copy(zipStatus = "NONE"))
            }
            _exportState.value = ExportUiState()
        }
    }

    fun dismissExportDialog() {
        _exportState.value = ExportUiState()
    }
}

class TaskDetailViewModelFactory(
    private val repository: AppRepository,
    private val taskId: Long
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(TaskDetailViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return TaskDetailViewModel(repository, taskId) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
