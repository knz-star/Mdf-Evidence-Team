package com.example.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.AppRepository
import com.example.data.entity.Link
import com.example.data.entity.Task
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class TaskDetailViewModel(
    private val repository: AppRepository,
    private val taskId: Long
) : ViewModel() {

    private val _task = MutableStateFlow<Task?>(null)
    val task = _task.asStateFlow()

    val linksWithStats = repository.getLinksForTask(taskId).flatMapLatest { links ->
        val flows = links.map { link ->
            repository.getScreenshotsForLink(link.id).map { screenshots ->
                LinkWithStats(link, screenshots.size)
            }
        }
        if (flows.isEmpty()) flowOf(emptyList())
        else combine(flows) { it.toList() }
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

    init {
        viewModelScope.launch {
            _task.value = repository.getTaskById(taskId)
        }
    }

    data class TaskStats(val total: Int, val completed: Int)

    fun removeCompletedLinks() {
        viewModelScope.launch {
            repository.deleteCompletedLinks(taskId)
            _task.value?.let {
                repository.updateTask(it.copy(zipStatus = "NONE"))
                _task.value = repository.getTaskById(taskId)
            }
        }
    }

    fun keepCompletedLinks() {
        viewModelScope.launch {
            _task.value?.let {
                repository.updateTask(it.copy(zipStatus = "NONE")) // Reset so prompt disappears
                _task.value = repository.getTaskById(taskId)
            }
        }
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
