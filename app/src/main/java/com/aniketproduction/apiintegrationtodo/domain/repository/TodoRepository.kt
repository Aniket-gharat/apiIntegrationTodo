package com.aniketproduction.apiintegrationtodo.domain.repository

import com.aniketproduction.apiintegrationtodo.domain.model.TodoItem


interface TodoRepository {
    suspend fun fetchTodos(): Result<List<TodoItem>>
    suspend fun fetchTodoById(id: Int): Result<TodoItem>
    suspend fun createTodo(todo: TodoItem): Result<TodoItem>
    suspend fun updateTodo(id: Int, todo: TodoItem): Result<TodoItem>
    suspend fun deleteTodo(id: Int): Result<Unit>
}