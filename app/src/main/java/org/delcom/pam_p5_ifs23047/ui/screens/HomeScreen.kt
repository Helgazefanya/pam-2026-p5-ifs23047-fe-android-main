package org.delcom.pam_p5_ifs23047.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import org.delcom.pam_p5_ifs23047.helper.ConstHelper
import org.delcom.pam_p5_ifs23047.helper.RouteHelper
import org.delcom.pam_p5_ifs23047.network.todos.data.ResponseTodoData
import org.delcom.pam_p5_ifs23047.ui.components.BottomNavComponent
import org.delcom.pam_p5_ifs23047.ui.components.LoadingUI
import org.delcom.pam_p5_ifs23047.ui.components.StatusCard
import org.delcom.pam_p5_ifs23047.ui.components.TopAppBarComponent
import org.delcom.pam_p5_ifs23047.ui.components.TopAppBarMenuItem
import org.delcom.pam_p5_ifs23047.ui.theme.DelcomTheme
import org.delcom.pam_p5_ifs23047.ui.viewmodels.AuthActionUIState
import org.delcom.pam_p5_ifs23047.ui.viewmodels.AuthLogoutUIState
import org.delcom.pam_p5_ifs23047.ui.viewmodels.AuthUIState
import org.delcom.pam_p5_ifs23047.ui.viewmodels.AuthViewModel
import org.delcom.pam_p5_ifs23047.ui.viewmodels.ProfileUIState
import org.delcom.pam_p5_ifs23047.ui.viewmodels.TodoViewModel
import org.delcom.pam_p5_ifs23047.ui.viewmodels.TodosUIState

@Composable
fun HomeScreen(
    navController: NavHostController,
    authViewModel: AuthViewModel,
    todoViewModel: TodoViewModel
) {
    // Ambil data dari viewmodel
    val uiStateAuth by authViewModel.uiState.collectAsState()
    val uiStateTodo by todoViewModel.uiState.collectAsState()

    var isLoading by remember { mutableStateOf(false) }
    var isFreshToken by remember { mutableStateOf(false) }
    var authToken by remember { mutableStateOf<String?>(null) }
    var todos by remember { mutableStateOf<List<ResponseTodoData>>(emptyList()) }
    
    // PERBAIKAN: Gunakan mutableLongStateOf agar sesuai dengan tipe Long dari ViewModel
    var totalFromDb by remember { mutableLongStateOf(0L) }

    LaunchedEffect(Unit) {
        // Jika data sudah ada di ViewModel (Success), tidak perlu set isLoading = true
        if (uiStateTodo.todos !is TodosUIState.Success) {
            isLoading = true
        }

        isFreshToken = true
        authViewModel.loadTokenFromPreferences()
    }

    fun onLogout(token: String){
        isLoading = true
        authViewModel.logout(token)
    }

    LaunchedEffect(uiStateAuth.auth, uiStateAuth.authRefreshToken) {
        if (uiStateAuth.auth is AuthUIState.Success) {
            val dataToken = (uiStateAuth.auth as AuthUIState.Success).data

            if (isFreshToken) {
                authViewModel.refreshToken(dataToken.authToken, dataToken.refreshToken)
                isFreshToken = false
            } else if (uiStateAuth.authRefreshToken is AuthActionUIState.Success) {
                // Token sudah diperbarui
                val newToken = dataToken.authToken
                authToken = newToken

                // Panggil data jika belum ada atau sedang loading
                if (uiStateTodo.todos !is TodosUIState.Success) {
                    todoViewModel.getProfile(newToken)
                    todoViewModel.getAllTodos(newToken)
                }
            }
        } else if (uiStateAuth.auth is AuthUIState.Error) {
            onLogout("")
        }
    }

    // Pantau perubahan data Todo dan Profile
    LaunchedEffect(uiStateTodo.todos, uiStateTodo.profile) {
        if (uiStateTodo.todos is TodosUIState.Success) {
            val successState = uiStateTodo.todos as TodosUIState.Success
            todos = successState.data
            // Ambil totalCount (Long) dari ViewModel
            totalFromDb = successState.totalCount

            // Hanya matikan loading jika profil juga sudah selesai (sukses atau error)
            if (uiStateTodo.profile !is ProfileUIState.Loading) {
                isLoading = false
            }
        } else if (uiStateTodo.todos is TodosUIState.Error) {
            isLoading = false
        }
    }

    LaunchedEffect(uiStateAuth.authLogout) {
        if (uiStateAuth.authLogout is AuthLogoutUIState.Success || uiStateAuth.authLogout is AuthLogoutUIState.Error) {
            RouteHelper.to(
                navController,
                ConstHelper.RouteNames.AuthLogin.path,
                true
            )
        }
    }

    // Pintu masuk UI agar tidak stuck
    if (isLoading && uiStateTodo.todos !is TodosUIState.Success) {
        LoadingUI()
        return
    }

    // Menu Top App Bar
    val menuItems = listOf(
        TopAppBarMenuItem(
            text = "Profile",
            icon = Icons.Filled.Person,
            route = ConstHelper.RouteNames.Profile.path
        ),
        TopAppBarMenuItem(
            text = "Logout",
            icon = Icons.AutoMirrored.Filled.Logout,
            route = null,
            onClick = {
                onLogout(authToken ?: "")
            }
        )
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Top App Bar
        TopAppBarComponent(
            navController = navController,
            title = "Home",
            showBackButton = false,
            customMenuItems = menuItems
        )
        // Content
        Box(
            modifier = Modifier
                .weight(1f)
        ) {
            HomeUI(todos = todos, totalCount = totalFromDb)
        }
        // Bottom Nav
        BottomNavComponent(navController = navController)
    }
}

@Composable
fun HomeUI(todos: List<ResponseTodoData>, totalCount: Long) { // Perbaikan: totalCount bertipe Long
    val totalTodos = totalCount
    val doneTodos = todos.count { it.isDone }
    val pendingTodos = totalTodos - doneTodos.toLong()

    Column(
        modifier = Modifier.padding(top = 16.dp)
    )
    {
        // Header App
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            )
        ) {
            Text(
                text = "📋 My Todos",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Quick Status Cards
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {

            // Total Todos
            StatusCard(
                title = "Total",
                value = totalTodos.toString(),
                icon = Icons.AutoMirrored.Filled.List
            )

            // Selesai
            StatusCard(
                title = "Selesai",
                value = doneTodos.toString(),
                icon = Icons.Default.CheckCircle
            )

            // Belum
            StatusCard(
                title = "Belum",
                value = pendingTodos.toString(),
                icon = Icons.Default.Schedule
            )
        }
    }
}

@Preview(showBackground = true, name = "Light Mode")
@Composable
fun PreviewHomeUI() {
    DelcomTheme {
        HomeUI(todos = emptyList(), totalCount = 0L)
    }
}
