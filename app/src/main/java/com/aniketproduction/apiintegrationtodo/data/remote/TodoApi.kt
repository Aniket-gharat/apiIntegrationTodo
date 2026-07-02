package com.aniketproduction.apiintegrationtodo.data.remote

 import com.aniketproduction.apiintegrationtodo.data.model.TodoResponse
 import retrofit2.Response
import retrofit2.http.*

interface TodoApi {
    @GET("todos")
    suspend fun getTodos(): Response<List<TodoResponse>>

    @GET("todos/{id}")
    suspend fun getTodoById(@Path("id") id: Int): Response<TodoResponse>

    @POST("todos")
    suspend fun addTodo(@Body todo: TodoResponse): Response<TodoResponse>

    @PUT("todos/{id}")
    suspend fun updateTodo(@Path("id") id: Int, @Body todo: TodoResponse): Response<TodoResponse>

    @DELETE("todos/{id}")
    suspend fun deleteTodo(@Path("id") id: Int): Response<Unit>
}
