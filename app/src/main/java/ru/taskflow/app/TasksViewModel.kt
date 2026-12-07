package ru.taskflow.app

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class TasksViewModel : ViewModel() {

    sealed interface AddResult {
        data object Added : AddResult
        data object Empty : AddResult
        data object TooLong : AddResult
        data object Duplicate : AddResult
    }

    private val _tasks = MutableLiveData<List<Task>>(emptyList())
    val tasks: LiveData<List<Task>> = _tasks

    private var nextId = 1L

    fun addTask(rawTitle: String): AddResult {
        val title = rawTitle.trim()
        val current = _tasks.value.orEmpty()
        val result = when {
            title.isEmpty() -> AddResult.Empty
            title.length > MAX_TITLE_LENGTH -> AddResult.TooLong
            current.any { it.title.equals(title, ignoreCase = true) } -> AddResult.Duplicate
            else -> AddResult.Added
        }
        if (result == AddResult.Added) {
            _tasks.value = current + Task(id = nextId++, title = title)
        }
        return result
    }

    fun setDone(id: Long, done: Boolean) {
        _tasks.value = _tasks.value.orEmpty().map { if (it.id == id) it.copy(isDone = done) else it }
    }

    fun delete(id: Long) {
        _tasks.value = _tasks.value.orEmpty().filterNot { it.id == id }
    }

    companion object {
        const val MAX_TITLE_LENGTH = 50
    }
}
