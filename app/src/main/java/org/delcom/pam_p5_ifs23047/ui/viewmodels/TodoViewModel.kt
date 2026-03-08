package org.delcom.pam_p5_ifs23047.ui.viewmodels

import android.util.Log
import androidx.annotation.Keep
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import okhttp3.MultipartBody
import org.delcom.pam_p5_ifs23047.network.todos.data.RequestTodo
import org.delcom.pam_p5_ifs23047.network.todos.data.ResponseTodoData
import org.delcom.pam_p5_ifs23047.network.todos.data.ResponseUserData
import org.delcom.pam_p5_ifs23047.network.todos.service.ITodoRepository
import javax.inject.Inject

sealed interface ProfileUIState {
    data class Success(val data: ResponseUserData) : ProfileUIState
    data class Error(val message: String) : ProfileUIState
    object Loading : ProfileUIState
}

sealed interface TodosUIState {
    // PERBAIKAN: Mengubah totalCount menjadi Long agar sinkron dengan hasil count() dari backend
    data class Success(
        val data: List<ResponseTodoData>,
        val endOfPage: Boolean,
        val totalCount: Long = 0L
    ) : TodosUIState
    data class Error(val message: String) : TodosUIState
    object Loading : TodosUIState
}

sealed interface TodoUIState {
    data class Success(val data: ResponseTodoData) : TodoUIState
    data class Error(val message: String) : TodoUIState
    object Loading : TodoUIState
    object Idle : TodoUIState // Tambahan agar state awal tidak langsung Loading
}

sealed interface TodoActionUIState {
    data class Success(val message: String) : TodoActionUIState
    data class Error(val message: String) : TodoActionUIState
    object Loading : TodoActionUIState
    object Idle : TodoActionUIState // Tambahan agar tidak stuck di Loading sejak awal
}

data class UIStateTodo(
    val profile: ProfileUIState = ProfileUIState.Loading,
    val todos: TodosUIState = TodosUIState.Loading,
    // Flag isFetchingMore agar UI tahu kapan harus mematikan spinner pagination
    val isFetchingMore: Boolean = false,
    val todo: TodoUIState = TodoUIState.Idle,
    val todoAdd: TodoActionUIState = TodoActionUIState.Idle,
    val todoChange: TodoActionUIState = TodoActionUIState.Idle,
    val todoDelete: TodoActionUIState = TodoActionUIState.Idle,
    val todoChangeCover: TodoActionUIState = TodoActionUIState.Idle
)

@HiltViewModel
@Keep
class TodoViewModel @Inject constructor(
    private val repository: ITodoRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(UIStateTodo())
    val uiState = _uiState.asStateFlow()

    // Variabel bantu untuk manajemen Pagination
    private var currentPage = 1
    private val perPageSize = 10
    private var allTodosList = mutableListOf<ResponseTodoData>()

    // Guard untuk mencegah pemanggilan ganda saat scroll/navigasi
    private var isFetching = false

    fun getProfile(authToken: String) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    profile = ProfileUIState.Loading
                )
            }
            _uiState.update { current ->
                val tmpState = runCatching {
                    repository.getUserMe(authToken)
                }.fold(
                    onSuccess = {
                        if (it.status == "success") {
                            ProfileUIState.Success(it.data!!.user)
                        } else {
                            ProfileUIState.Error(it.message)
                        }
                    },
                    onFailure = {
                        ProfileUIState.Error(it.message ?: "Unknown error")
                    }
                )

                current.copy(
                    profile = tmpState
                )
            }
        }
    }

    // PERBAIKAN: Fungsi getAllTodos yang mendukung Pagination dan Filter isDone
    fun getAllTodos(
        authToken: String,
        search: String? = null,
        isFirstLoad: Boolean = true, // Menentukan apakah ini muatan awal atau scroll (load more)
        isDone: Boolean? = null // Filter status selesai (null = semua)
    ) {
        // Jangan jalankan jika sedang mengambil data (mencegah duplikasi data)
        if (isFetching) return

        // Jika muatan awal, reset semua variabel bantu
        if (isFirstLoad) {
            currentPage = 1
            allTodosList.clear()
            _uiState.update { it.copy(todos = TodosUIState.Loading, isFetchingMore = false) }
        } else {
            // Aktifkan isFetchingMore agar UI memunculkan spinner di bawah list
            _uiState.update { it.copy(isFetchingMore = true) }
        }

        isFetching = true
        viewModelScope.launch {
            val tmpState = runCatching {
                // Mengirimkan parameter ke repository sesuai kebutuhan TA
                repository.getTodos(
                    authToken = authToken,
                    search = search,
                    page = currentPage,
                    perPage = perPageSize,
                    isDone = isDone
                )
            }.fold(
                onSuccess = { response ->
                    if (response.status == "success") {
                        val newTodos = response.data!!.todos
                        // PERBAIKAN: Mengambil angka total asli (Long) dari database
                        val totalFromDb = response.data?.total?.toLong() ?: 0L

                        // Pastikan hanya menambah data yang belum ada di list
                        val uniqueNewTodos = newTodos.filter { newTodo ->
                            allTodosList.none { it.id == newTodo.id }
                        }

                        allTodosList.addAll(uniqueNewTodos)
                        currentPage++

                        // Sukses dengan pengecekan apakah masih ada data di halaman berikutnya
                        TodosUIState.Success(
                            data = allTodosList.toList(),
                            endOfPage = newTodos.size < perPageSize,
                            totalCount = totalFromDb // Simpan angka total (Long) ke state
                        )
                    } else {
                        TodosUIState.Error(response.message)
                    }
                },
                onFailure = {
                    Log.e("TodoViewModel", "Error: ${it.message}")
                    TodosUIState.Error(it.message ?: "Unknown error")
                }
            )

            // Matikan isFetchingMore setelah data diterima (Berhasil/Gagal)
            _uiState.update {
                it.copy(todos = tmpState, isFetchingMore = false)
            }
            isFetching = false
        }
    }

    // Fungsi postTodo tetap utuh
    fun postTodo(
        authToken: String,
        title: String,
        description: String,
        isDone: Boolean,
        file: MultipartBody.Part? = null
    ) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    todoAdd = TodoActionUIState.Loading
                )
            }

            try {
                val response = repository.postTodo(
                    authToken = authToken,
                    RequestTodo(
                        title = title,
                        description = description,
                        isDone = isDone
                    )
                )

                if (response.status == "success") {
                    val todoId = response.data?.todoId

                    if (file != null && todoId != null) {
                        val coverResponse = repository.putTodoCover(
                            authToken = authToken,
                            todoId = todoId,
                            file = file
                        )

                        if (coverResponse.status != "success") {
                            _uiState.update {
                                it.copy(todoAdd = TodoActionUIState.Error("Todo berhasil dibuat, tapi gagal mengunggah gambar: ${coverResponse.message}"))
                            }
                            return@launch
                        }
                    }

                    _uiState.update {
                        it.copy(todoAdd = TodoActionUIState.Success(response.message))
                    }
                } else {
                    _uiState.update {
                        it.copy(todoAdd = TodoActionUIState.Error(response.message))
                    }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(todoAdd = TodoActionUIState.Error(e.message ?: "Unknown error"))
                }
            }
        }
    }

    fun getTodoById(authToken: String, todoId: String) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    todo = TodoUIState.Loading
                )
            }
            _uiState.update { current ->
                val tmpState = runCatching {
                    repository.getTodoById(authToken, todoId)
                }.fold(
                    onSuccess = {
                        if (it.status == "success") {
                            TodoUIState.Success(it.data!!.todo)
                        } else {
                            TodoUIState.Error(it.message)
                        }
                    },
                    onFailure = {
                        TodoUIState.Error(it.message ?: "Unknown error")
                    }
                )

                current.copy(
                    todo = tmpState
                )
            }
        }
    }

    fun putTodo(
        authToken: String,
        todoId: String,
        title: String,
        description: String,
        isDone: Boolean
    ) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    todoChange = TodoActionUIState.Loading
                )
            }
            _uiState.update { current ->
                val tmpState = runCatching {
                    repository.putTodo(
                        authToken = authToken,
                        todoId = todoId,
                        RequestTodo(
                            title = title,
                            description = description,
                            isDone = isDone
                        )
                    )
                }.fold(
                    onSuccess = {
                        if (it.status == "success") {
                            TodoActionUIState.Success(it.message)
                        } else {
                            TodoActionUIState.Error(it.message)
                        }
                    },
                    onFailure = {
                        TodoActionUIState.Error(it.message ?: "Unknown error")
                    }
                )

                current.copy(
                    todoChange = tmpState
                )
            }
        }
    }

    fun putTodoCover(
        authToken: String,
        todoId: String,
        file: MultipartBody.Part
    ) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    todoChangeCover = TodoActionUIState.Loading
                )
            }
            _uiState.update { current ->
                val tmpState = runCatching {
                    repository.putTodoCover(
                        authToken = authToken,
                        todoId = todoId,
                        file = file
                    )
                }.fold(
                    onSuccess = {
                        if (it.status == "success") {
                            TodoActionUIState.Success(it.message)
                        } else {
                            TodoActionUIState.Error(it.message)
                        }
                    },
                    onFailure = {
                        TodoActionUIState.Error(it.message ?: "Unknown error")
                    }
                )

                current.copy(
                    todoChangeCover = tmpState
                )
            }
        }
    }


    fun deleteTodo(authToken: String, todoId: String) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    todoDelete = TodoActionUIState.Loading
                )
            }
            _uiState.update { current ->
                val tmpState = runCatching {
                    repository.deleteTodo(
                        authToken = authToken,
                        todoId = todoId
                    )
                }.fold(
                    onSuccess = {
                        if (it.status == "success") {
                            TodoActionUIState.Success(it.message)
                        } else {
                            TodoActionUIState.Error(it.message)
                        }
                    },
                    onFailure = {
                        TodoActionUIState.Error(it.message ?: "Unknown error")
                    }
                )

                current.copy(
                    todoDelete = tmpState
                )
            }
        }
    }

    fun resetTodoAddState() {
        _uiState.update {
            it.copy(todoAdd = TodoActionUIState.Idle)
        }
    }
}
