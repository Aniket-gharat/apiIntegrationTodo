package com.aniketproduction.apiintegrationtodo.presentation.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aniketproduction.apiintegrationtodo  .domain.model.TodoItem
import com.aniketproduction.apiintegrationtodo. domain.repository.TodoRepository
import kotlinx.coroutines.launch

class TodoViewModel(private val repository: TodoRepository) : ViewModel() {

    private val _todoList = MutableLiveData<List<TodoItem>>()
    val todoList: LiveData<List<TodoItem>> get() = _todoList

    private val _singleTodo = MutableLiveData<TodoItem?>()
    val singleTodo: LiveData<TodoItem?> get() = _singleTodo

    private val _errorMessage = MutableLiveData<String?>()
    val errorMessage: LiveData<String?> get() = _errorMessage

    private val _loading = MutableLiveData<Boolean>()
    val loading: LiveData<Boolean> get() = _loading

    fun getTodos() {
        _loading.value = true
        viewModelScope.launch {
            repository.fetchTodos()
                .onSuccess { list ->
                    _todoList.value = list
                    _loading.value = false
                }
                .onFailure { exception ->
                    _errorMessage.value = exception.message ?: exception.toString()
                    _loading.value = false
                }
        }
    }

    fun getTodoById(id: Int) {
        _loading.value = true
        viewModelScope.launch {
            repository.fetchTodoById(id)
                .onSuccess { item ->
                    _singleTodo.value = item
                    _loading.value = false
                }
                .onFailure { exception ->
                    _errorMessage.value = exception.message ?: exception.toString()
                    _loading.value = false
                }
        }
    }

    fun addTodo(title: String) {
        _loading.value = true
        viewModelScope.launch {
            val placeholderTodo = TodoItem(id = 0, title = title, isCompleted = false)
            repository.createTodo(placeholderTodo)
                .onSuccess {
                    getTodos() // This fetches the original 200 items again from the mock API
                }
                .onFailure { exception ->
                    _errorMessage.value = exception.message ?: exception.toString()
                    _loading.value = false
                }
        }
    }

    fun updateTodo(id: Int, title: String, isCompleted: Boolean) {
        _loading.value = true
        viewModelScope.launch {
            val trackingObject = TodoItem(id = id, title = title, isCompleted = isCompleted)
            repository.updateTodo(id, trackingObject)
                .onSuccess {
                    getTodos()
                }
                .onFailure { exception ->
                    _errorMessage.value = exception.message ?: exception.toString()
                    _loading.value = false
                }
        }
    }

    fun deleteTodo(id: Int) {
        _loading.value = true
        viewModelScope.launch {
            repository.deleteTodo(id)
                .onSuccess {
                    getTodos()
                }
                .onFailure { exception ->
                    _errorMessage.value = exception.message ?: exception.toString()
                    _loading.value = false
                }
        }
    }

    fun clearSingleTodoState() {
        _singleTodo.value = null
    }

    fun clearErrorState() {
        _errorMessage.value = null
    }
}

