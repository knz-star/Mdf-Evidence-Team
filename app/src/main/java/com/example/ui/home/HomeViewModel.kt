package com.example.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.AppRepository
import com.example.data.entity.Task
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class HomeViewModel(private val repository: AppRepository) : ViewModel() {

    val allTasks = repository.allTasks.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    private val _lastTask = MutableStateFlow<Task?>(null)
    val lastTask = _lastTask.asStateFlow()

    private val _lastTaskStats = MutableStateFlow<TaskStats?>(null)
    val lastTaskStats = _lastTaskStats.asStateFlow()

    data class GlobalStats(
        val working: Int = 0,
        val notWorking: Int = 0,
        val pending: Int = 0,
        val screenshots: Int = 0
    )

    private val _globalStats = MutableStateFlow(GlobalStats())
    val globalStats = _globalStats.asStateFlow()

    init {
        viewModelScope.launch {
            // Global Stats
            allTasks.collect { tasks ->
                var working = 0
                var notWorking = 0
                var pending = 0
                var screenshots = 0
                
                tasks.forEach { task ->
                    repository.getLinksForTask(task.id).first().forEach { link ->
                        when (link.status) {
                            "WORKING" -> working++
                            "NOT_WORKING" -> notWorking++
                            else -> pending++
                        }
                        screenshots += link.screenshotCount
                    }
                }
                _globalStats.value = GlobalStats(working, notWorking, pending, screenshots)
            }
        }
        
        viewModelScope.launch {
            val lastTaskId = repository.getLastTaskId()
            if (lastTaskId != null) {
                val task = repository.getTaskById(lastTaskId)
                _lastTask.value = task
                if (task != null) {
                    combine(
                        repository.getLinkCountForTask(task.id),
                        repository.getCompletedLinkCountForTask(task.id)
                    ) { total, completed ->
                        TaskStats(total, completed)
                    }.collect {
                        _lastTaskStats.value = it
                    }
                }
            }
        }
    }

    data class TaskStats(val total: Int, val completed: Int)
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
