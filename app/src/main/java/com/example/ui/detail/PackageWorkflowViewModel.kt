package com.example.ui.detail

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkInfo
import androidx.work.WorkManager
import com.example.data.AppRepository
import com.example.data.entity.Link
import com.example.data.entity.Screenshot
import com.example.data.entity.Task
import com.example.worker.ZipWorker
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

data class PackageWorkflowStats(
    val total: Int = 0,
    val completed: Int = 0,
    val working: Int = 0,
    val failed: Int = 0,
    val pending: Int = 0,
    val progressPercent: Int = 0
)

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
    val zipFileName: String = "",
    val hasReportPdf: Boolean = true,
    val exportedLinkIds: List<Long> = emptyList(),
    val activeWorkId: UUID? = null
)

class PackageWorkflowViewModel(
    private val repository: AppRepository,
    val taskId: Long,
    initialIndex: Int = 0
) : ViewModel() {

    val task: StateFlow<Task?> = repository.allTasks.map { list ->
        list.find { it.id == taskId }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    val links: StateFlow<List<Link>> = repository.getLinksForTask(taskId).stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    private val _currentIndex = MutableStateFlow(initialIndex)
    val currentIndex = _currentIndex.asStateFlow()

    private val _isSavedNotificationVisible = MutableStateFlow(false)
    val isSavedNotificationVisible = _isSavedNotificationVisible.asStateFlow()

    private val _isProcessingScreenshots = MutableStateFlow(false)
    val isProcessingScreenshots = _isProcessingScreenshots.asStateFlow()

    // Current Link
    val currentLink: StateFlow<Link?> = combine(links, currentIndex) { linkList, idx ->
        if (linkList.isNotEmpty() && idx in linkList.indices) {
            linkList[idx]
        } else if (linkList.isNotEmpty()) {
            linkList.firstOrNull()
        } else {
            null
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    // Screenshots for current link
    val currentScreenshots: StateFlow<List<Screenshot>> = currentLink.flatMapLatest { link ->
        if (link != null) {
            repository.getScreenshotsForLink(link.id)
        } else {
            flowOf(emptyList())
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val stats: StateFlow<PackageWorkflowStats> = links.map { linkList ->
        val total = linkList.size
        val working = linkList.count { it.status == "WORKING" }
        val failed = linkList.count { it.status == "NOT_WORKING" }
        val pending = linkList.count { it.status == "PENDING" || it.status == "OPENED" }
        val completed = working + failed
        val percent = if (total > 0) (completed * 100) / total else 0
        PackageWorkflowStats(
            total = total,
            completed = completed,
            working = working,
            failed = failed,
            pending = pending,
            progressPercent = percent
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = PackageWorkflowStats()
    )

    // Export State
    private val _exportState = MutableStateFlow(ExportUiState())
    val exportState = _exportState.asStateFlow()
    private var workObserverJob: Job? = null

    init {
        // Automatically jump to the first pending link when screen loads
        viewModelScope.launch {
            val linkList = repository.getLinksForTask(taskId).first()
            if (linkList.isNotEmpty()) {
                val firstPendingIndex = linkList.indexOfFirst { it.status == "PENDING" || it.status == "OPENED" }
                if (firstPendingIndex != -1) {
                    _currentIndex.value = firstPendingIndex
                }
            }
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
            val link = currentLink.value ?: return@launch
            if (link.status == "PENDING") {
                val updated = link.copy(status = "OPENED")
                repository.updateLink(updated)
                triggerSavedNotification()
            }
        }
    }

    fun addScreenshots(context: Context, uris: List<Uri>) {
        if (uris.isEmpty()) return
        val link = currentLink.value ?: return

        viewModelScope.launch {
            _isProcessingScreenshots.value = true
            withContext(Dispatchers.IO) {
                val storageDir = context.getExternalFilesDir("screenshots") ?: context.filesDir
                if (!storageDir.exists()) storageDir.mkdirs()

                val distinctUris = uris.distinct()
                distinctUris.forEachIndexed { index, uri ->
                    try {
                        val uniqueId = UUID.randomUUID().toString().take(6)
                        val timestamp = System.currentTimeMillis()
                        val fileName = "${link.mdfId}_${timestamp}_${index + 1}_$uniqueId.jpg"
                        val destFile = File(storageDir, fileName)

                        context.contentResolver.openInputStream(uri)?.use { input ->
                            FileOutputStream(destFile).use { output ->
                                input.copyTo(output)
                            }
                        }

                        if (destFile.exists() && destFile.length() > 0L) {
                            repository.insertScreenshot(
                                Screenshot(
                                    linkId = link.id,
                                    fileName = fileName,
                                    filePath = destFile.absolutePath
                                )
                            )
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }

                val count = repository.getScreenshotsForLinkSync(link.id).size
                repository.updateLink(link.copy(screenshotCount = count))
            }
            _isProcessingScreenshots.value = false
            triggerSavedNotification()
        }
    }

    fun deleteScreenshot(screenshot: Screenshot) {
        val link = currentLink.value ?: return
        viewModelScope.launch(Dispatchers.IO) {
            try {
                repository.deleteScreenshotById(screenshot.id)
                val file = File(screenshot.filePath)
                if (file.exists()) file.delete()

                val count = repository.getScreenshotsForLinkSync(link.id).size
                repository.updateLink(link.copy(screenshotCount = count))
            } catch (e: Exception) {
                e.printStackTrace()
            }
            triggerSavedNotification()
        }
    }

    // Unified Wizard Draft Persistence for Unsaved Work
    data class LinkWizardDraft(
        val result: String? = null, // "WORKING" or "FAILED"
        val selectedReason: String = "",
        val customExplanation: String = "",
        val evidenceUrls: List<String> = emptyList(),
        val region: String? = null,
        val step: Int = 1, // 1 to 4
        val lastUpdated: Long = System.currentTimeMillis()
    )

    private val linkWizardDrafts = mutableMapOf<Long, LinkWizardDraft>()

    fun getWizardDraft(linkId: Long): LinkWizardDraft? = linkWizardDrafts[linkId]

    fun saveWizardDraft(linkId: Long, draft: LinkWizardDraft) {
        linkWizardDrafts[linkId] = draft.copy(lastUpdated = System.currentTimeMillis())
    }

    fun clearWizardDraft(linkId: Long) {
        linkWizardDrafts.remove(linkId)
    }

    fun completeAndNext(
        result: String,
        selectedReason: String,
        customExplanation: String,
        evidenceUrls: List<String>,
        region: String?
    ) {
        val link = currentLink.value ?: return
        if (result == "WORKING") {
            val workingReasonText = if (customExplanation.isNotBlank()) customExplanation else selectedReason
            markWorkingAndNext(
                workingReason = workingReasonText,
                evidenceUrls = evidenceUrls,
                category = link.category
            )
            clearWizardDraft(link.id)
        } else {
            markFailedAndNext(
                reason = selectedReason,
                region = region,
                customExplanation = customExplanation
            )
            clearWizardDraft(link.id)
        }
    }

    // Backward compatible draft methods
    data class WorkingDraft(val reason: String = "", val links: List<String> = emptyList())
    data class FailedDraft(val mainChip: String = "Link is not opening", val customText: String = "", val region: String? = null)

    private val workingDrafts = mutableMapOf<Long, WorkingDraft>()
    private val failedDrafts = mutableMapOf<Long, FailedDraft>()

    fun getWorkingDraft(linkId: Long): WorkingDraft? = workingDrafts[linkId]
    fun saveWorkingDraft(linkId: Long, reason: String, links: List<String>) {
        workingDrafts[linkId] = WorkingDraft(reason, links)
    }
    fun clearWorkingDraft(linkId: Long) {
        workingDrafts.remove(linkId)
    }

    fun getFailedDraft(linkId: Long): FailedDraft? = failedDrafts[linkId]
    fun saveFailedDraft(linkId: Long, mainChip: String, customText: String, region: String?) {
        failedDrafts[linkId] = FailedDraft(mainChip, customText, region)
    }
    fun clearFailedDraft(linkId: Long) {
        failedDrafts.remove(linkId)
    }

    fun markWorkingAndNext(workingReason: String, evidenceUrls: List<String>, category: String? = null) {
        val link = currentLink.value ?: return
        val trimmedReason = workingReason.trim()
        if (trimmedReason.isEmpty()) return

        viewModelScope.launch {
            val serializedPostUrls = if (evidenceUrls.isNotEmpty()) {
                evidenceUrls.joinToString("\n")
            } else null

            val screenshotCount = repository.getScreenshotsForLinkSync(link.id).size

            val updated = link.copy(
                status = "WORKING",
                category = category ?: link.category,
                workingReason = trimmedReason,
                notes = trimmedReason,
                postUrl = serializedPostUrls,
                completionDate = System.currentTimeMillis(),
                screenshotCount = screenshotCount
            )
            clearWorkingDraft(link.id)
            repository.updateLink(updated)
            triggerSavedNotification()

            // Automatically move to next link
            advanceToNextLink()
        }
    }

    fun markFailedAndNext(reason: String, region: String?, customExplanation: String? = null) {
        val link = currentLink.value ?: return
        val mainReason = reason.trim()
        val customText = customExplanation?.trim().orEmpty()

        val fullReason = when {
            customText.isNotBlank() && mainReason.isNotBlank() && !customText.equals(mainReason, ignoreCase = true) -> {
                "$mainReason: $customText"
            }
            customText.isNotBlank() -> customText
            mainReason.isNotBlank() -> mainReason
            else -> return // Validation requires reason
        }

        val reasonWithRegion = if (!region.isNullOrBlank()) {
            "$fullReason [Region: ${region.trim()}]"
        } else fullReason

        viewModelScope.launch {
            val screenshotCount = repository.getScreenshotsForLinkSync(link.id).size

            val updated = link.copy(
                status = "NOT_WORKING",
                notWorkingReason = reasonWithRegion,
                notes = reasonWithRegion,
                completionDate = System.currentTimeMillis(),
                screenshotCount = screenshotCount
            )
            clearFailedDraft(link.id)
            repository.updateLink(updated)
            triggerSavedNotification()

            // Automatically move to next link
            advanceToNextLink()
        }
    }

    private fun advanceToNextLink() {
        val allLinks = links.value
        val cur = _currentIndex.value
        if (cur + 1 < allLinks.size) {
            _currentIndex.value = cur + 1
        }
    }

    fun goToPreviousLink() {
        val cur = _currentIndex.value
        if (cur > 0) {
            _currentIndex.value = cur - 1
        }
    }

    fun jumpToLinkIndex(index: Int) {
        val allLinks = links.value
        if (index in allLinks.indices) {
            _currentIndex.value = index
        }
    }

    private fun triggerSavedNotification() {
        viewModelScope.launch {
            _isSavedNotificationVisible.value = true
            delay(1800)
            _isSavedNotificationVisible.value = false
        }
    }

    // Export Management
    fun startExport(context: Context, userName: String? = null) {
        val workManager = WorkManager.getInstance(context)
        val dataBuilder = androidx.work.Data.Builder().putLong("taskId", taskId)
        if (!userName.isNullOrBlank()) {
            dataBuilder.putString("userName", userName.trim())
        }

        val workRequest = OneTimeWorkRequestBuilder<ZipWorker>()
            .addTag("zip_export_$taskId")
            .setInputData(dataBuilder.build())
            .build()

        _exportState.value = ExportUiState(
            isExporting = true,
            progressPercent = 5,
            statusMessage = "Generating report.pdf and packaging archive...",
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
                        val statusMsg = progress.getString("statusMessage") ?: "Creating evidence archive with report.pdf..."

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
                        val zipFileName = output.getString("zipFileName") ?: ""
                        val hasReport = output.getBoolean("hasReportPdf", true)
                        val exportedIds = output.getLongArray("exportedLinkIds")?.toList() ?: emptyList()

                        _exportState.value = ExportUiState(
                            isExporting = false,
                            isSuccess = true,
                            linksExported = linksCount,
                            screenshotsExported = screenshotsCount,
                            zipSizeFormatted = zipSizeFormatted,
                            zipPath = zipPath,
                            zipFileName = zipFileName,
                            hasReportPdf = hasReport,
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
            _currentIndex.value = 0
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

class PackageWorkflowViewModelFactory(
    private val repository: AppRepository,
    private val taskId: Long,
    private val initialIndex: Int = 0
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(PackageWorkflowViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return PackageWorkflowViewModel(repository, taskId, initialIndex) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
