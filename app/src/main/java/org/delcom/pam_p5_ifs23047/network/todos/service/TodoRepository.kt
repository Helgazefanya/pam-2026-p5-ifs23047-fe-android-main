package org.delcom.pam_p5_ifs23047.network.todos.service

import okhttp3.MultipartBody
import org.delcom.pam_p5_ifs23047.helper.SuspendHelper
import org.delcom.pam_p5_ifs23047.network.data.ResponseMessage
import org.delcom.pam_p5_ifs23047.network.todos.data.*

class TodoRepository(
    private val apiService: TodoApiService
) : ITodoRepository {

    // Helper untuk menyisipkan prefix Bearer secara otomatis
    private fun bearer(token: String): String {
        return if (token.startsWith("Bearer ")) token else "Bearer $token"
    }

    // ----------------------------------
    // Auth
    // ----------------------------------

    override suspend fun postRegister(request: RequestAuthRegister): ResponseMessage<ResponseAuthRegister?> {
        return SuspendHelper.safeApiCall { apiService.postRegister(request) }
    }

    override suspend fun postLogin(request: RequestAuthLogin): ResponseMessage<ResponseAuthLogin?> {
        return SuspendHelper.safeApiCall { apiService.postLogin(request) }
    }

    override suspend fun postLogout(request: RequestAuthLogout): ResponseMessage<String?> {
        return SuspendHelper.safeApiCall { apiService.postLogout(request) }
    }

    override suspend fun postRefreshToken(request: RequestAuthRefreshToken): ResponseMessage<ResponseAuthLogin?> {
        return SuspendHelper.safeApiCall { apiService.postRefreshToken(request) }
    }

    // ----------------------------------
    // Users (Profile & Account)
    // ----------------------------------

    override suspend fun getUserMe(authToken: String): ResponseMessage<ResponseUser?> {
        return SuspendHelper.safeApiCall { apiService.getUserMe(bearer(authToken)) }
    }

    override suspend fun putUserMe(authToken: String, request: RequestUserChange): ResponseMessage<String?> {
        return SuspendHelper.safeApiCall { apiService.putUserMe(bearer(authToken), request) }
    }

    override suspend fun putUserMePassword(authToken: String, request: RequestUserChangePassword): ResponseMessage<String?> {
        return SuspendHelper.safeApiCall { apiService.putUserMePassword(bearer(authToken), request) }
    }

    override suspend fun putUserMePhoto(authToken: String, file: okhttp3.MultipartBody.Part): ResponseMessage<String?> {
        // PERBAIKAN: Gunakan SuspendHelper dan bearer(authToken)
        return SuspendHelper.safeApiCall {
            apiService.putUserMePhoto(bearer(authToken), file)
        }
    }

    // ----------------------------------
    // TODOS (Features & Stats)
    // ----------------------------------

    // 1. Fungsi Statistik untuk Dashboard Home (Requirement: Improvement)
    override suspend fun getTodoStats(authToken: String): ResponseMessage<TodoStatsData?> {
        val response = SuspendHelper.safeApiCall { apiService.getTodoStats(bearer(authToken)) }
        return ResponseMessage(
            status = response.status,
            message = response.message,
            data = response.data?.stats
        )
    }

    // 2. Mengambil daftar Todos dengan Pagination & Filter (Requirement: New Features)
    override suspend fun getTodos(
        authToken: String,
        search: String?,
        page: Int?,
        perPage: Int?,
        isDone: Boolean?,
        urgency: String?
    ): ResponseMessage<ResponseTodos?> {
        return SuspendHelper.safeApiCall {
            apiService.getTodos(bearer(authToken), search, page, perPage, isDone, urgency)
        }
    }

    override suspend fun postTodo(authToken: String, request: RequestTodo): ResponseMessage<ResponseTodoAdd?> {
        return SuspendHelper.safeApiCall { apiService.postTodo(bearer(authToken), request) }
    }

    override suspend fun getTodoById(authToken: String, todoId: String): ResponseMessage<ResponseTodo?> {
        return SuspendHelper.safeApiCall { apiService.getTodoById(bearer(authToken), todoId) }
    }

    override suspend fun putTodo(authToken: String, todoId: String, request: RequestTodo): ResponseMessage<String?> {
        return SuspendHelper.safeApiCall { apiService.putTodo(bearer(authToken), todoId, request) }
    }

    override suspend fun putTodoCover(authToken: String, todoId: String, file: MultipartBody.Part): ResponseMessage<String?> {
        return SuspendHelper.safeApiCall { apiService.putTodoCover(bearer(authToken), todoId, file) }
    }

    override suspend fun deleteTodo(authToken: String, todoId: String): ResponseMessage<String?> {
        return SuspendHelper.safeApiCall { apiService.deleteTodo(bearer(authToken), todoId) }
    }
}
