package com.example.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.AppRepository
import com.example.data.entity.Link
import com.example.data.entity.Task
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class PackageSummary(
    val task: Task,
    val totalLinks: Int = 0,
    val workingCount: Int = 0,
    val failedCount: Int = 0,
    val pendingCount: Int = 0,
    val progressPercent: Int = 0
) {
    val completedCount: Int get() = workingCount + failedCount
    val isCompleted: Boolean get() = totalLinks > 0 && completedCount == totalLinks
    val isInProgress: Boolean get() = totalLinks > 0 && completedCount > 0 && completedCount < totalLinks
}

data class GlobalStats(
    val working: Int = 0,
    val notWorking: Int = 0,
    val pending: Int = 0,
    val totalLinks: Int = 0,
    val totalPackages: Int = 0
)

class HomeViewModel(private val repository: AppRepository) : ViewModel() {

    // Combine all tasks and all links to produce live PackageSummary objects
    val packageSummaries: StateFlow<List<PackageSummary>> = combine(
        repository.allTasks,
        repository.getAllLinks()
    ) { tasks, allLinks ->
        val linksByTask = allLinks.groupBy { it.taskId }
        tasks.map { task ->
            val taskLinks = linksByTask[task.id] ?: emptyList()
            val total = taskLinks.size
            val working = taskLinks.count { it.status == "WORKING" }
            val failed = taskLinks.count { it.status == "NOT_WORKING" }
            val pending = taskLinks.count { it.status == "PENDING" || it.status == "OPENED" }
            val percent = if (total > 0) ((working + failed) * 100) / total else 0

            PackageSummary(
                task = task,
                totalLinks = total,
                workingCount = working,
                failedCount = failed,
                pendingCount = pending,
                progressPercent = percent
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val globalStats: StateFlow<GlobalStats> = packageSummaries.map { summaries ->
        var totalWorking = 0
        var totalFailed = 0
        var totalPending = 0
        var totalLinks = 0
        summaries.forEach { summary ->
            totalWorking += summary.workingCount
            totalFailed += summary.failedCount
            totalPending += summary.pendingCount
            totalLinks += summary.totalLinks
        }
        GlobalStats(
            working = totalWorking,
            notWorking = totalFailed,
            pending = totalPending,
            totalLinks = totalLinks,
            totalPackages = summaries.size
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = GlobalStats()
    )

    fun deleteTask(task: Task) {
        viewModelScope.launch {
            repository.deleteTask(task)
        }
    }
}

class HomeViewModelFactory(private val repository: AppRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(HomeViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return HomeViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
