package com.aniketproduction.apiintegrationtodo.data.repository

import com.aniketproduction.apiintegrationtodo.data.model.TodoResponse
import com.aniketproduction.apiintegrationtodo.data.remote.TodoApi
import com.aniketproduction.apiintegrationtodo.domain.model.TodoItem
import com.aniketproduction.apiintegrationtodo.domain.repository.TodoRepository


class TodoRepositoryImpl(private val api: TodoApi) : TodoRepository {

    override suspend fun fetchTodos(): Result<List<TodoItem>> {
        return try {
            val response = api.getTodos()
            if (response.isSuccessful && response.body() != null) {
                val domainList = response.body()!!.map {
                    TodoItem(it.id, it.title, it.completed)
                }
                Result.success(domainList)
            } else {
                Result.failure(Exception("Server returned error code: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun fetchTodoById(id: Int): Result<TodoItem> {
        return try {
            val response = api.getTodoById(id)
            if (response.isSuccessful && response.body() != null) {
                val body = response.body()!!
                Result.success(TodoItem(body.id, body.title, body.completed))
            } else {
                Result.failure(Exception("Failed to fetch individual task data."))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun createTodo(todo: TodoItem): Result<TodoItem> {
        return try {
            val networkPayload = TodoResponse(todo.id, todo.title, todo.isCompleted, 1)
            val response = api.addTodo(networkPayload)
            if (response.isSuccessful && response.body() != null) {
                val body = response.body()!!
                Result.success(TodoItem(body.id, body.title, body.completed))
            } else {
                Result.failure(Exception("Failed to register new task."))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateTodo(id: Int, todo: TodoItem): Result<TodoItem> {
        return try {
            val networkPayload = TodoResponse(todo.id, todo.title, todo.isCompleted, 1)
            val response = api.updateTodo(id, networkPayload)
            if (response.isSuccessful && response.body() != null) {
                val body = response.body()!!
                Result.success(TodoItem(body.id, body.title, body.completed))
            } else {
                Result.failure(Exception("Failed updating configuration values online."))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun deleteTodo(id: Int): Result<Unit> {
        return try {
            val response = api.deleteTodo(id)
            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                Result.failure(Exception("Deletion execution request failed."))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

