package org.delcom.pam_p5_ifs23047.network.todos.data

import kotlinx.serialization.Serializable

@Serializable
data class ResponseTodos (
    val todos: List<ResponseTodoData>,
    val total: Long = 0,
    val page: Int = 1,
    val perPage: Int = 10,
    val totalPages: Int = 1,
    val isLastPage: Boolean = true
)

@Serializable
data class ResponseTodo (
    val todo: ResponseTodoData
)

@Serializable
data class ResponseTodoData(
    val id: String = "",
    val userId: String = "",
    val title: String,
    val description: String,
    val isDone: Boolean = false,
    val cover: String? = null,
    val urgency: String = "Low",
    val createdAt: String = "",
    var updatedAt: String = ""
)

@Serializable
data class ResponseTodoAdd (
    val todoId: String
)

@Serializable
data class ResponseTodoStats(
    val stats: TodoStatsData
)

@Serializable
data class TodoStatsData(
    val total: Long,
    val finished: Long,
    val unfinished: Long
)
