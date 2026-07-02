package com.aniketproduction.apiintegrationtodo.data.model

import com.google.gson.annotations.SerializedName

data class TodoResponse(
    @SerializedName("id") val id: Int,
    @SerializedName("title") val title: String,
    @SerializedName("completed") val completed: Boolean,
    @SerializedName("userId") val userId: Int
)