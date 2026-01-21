/*
 * LoginScreen.kt
 * 
 * Mục đích: Login screen UI được xây dựng bằng Jetpack Compose
 * Layer: Presentation (UI)
 * 
 * Composable function này render giao diện login:
 * - Username và password text fields
 * - Login button
 * - State-based UI (loading indicator, error message)
 * - Navigation khi success
 * 
 * Thiết Kế theo SOLID + MVVM:
 * - SRP (Single Responsibility Principle):
 *   * Chỉ render UI, không có business logic
 *   * State đến từ ViewModel
 *   * Events gửi đến ViewModel
 *   * Navigation xử lý bởi NavController
 * 
 * - DIP (Dependency Inversion Principle):
 *   * Phụ thuộc vào ViewModel abstraction
 *   * ViewModel được cung cấp bởi DI (qua AppContainer)
 * 
 * MVVM Pattern:
 * - Screen observe ViewModel.uiState (reactive)
 * - Screen gửi events đến ViewModel (gọi login())
 * - Screen có zero business logic
 * - Automatic recomposition khi state thay đổi
 * 
 * Rendering UI States:
 * - Idle: Hiển thị form với inputs enabled
 * - Loading: Disable inputs, hiển thị CircularProgressIndicator
 * - Error: Hiển thị error message, enable retry
 * - Success: Navigate đến home screen
 */

package com.demo.clean.presentation.login

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.demo.clean.presentation.navigation.Screen

/**
 * Login screen composition.
 * 
 * @param navController Navigation controller cho screen transitions
 * @param viewModel LoginViewModel cung cấp state và actions
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    navController: NavController,
    viewModel: LoginViewModel
) {
    // Collect UI state từ ViewModel
    // collectAsState() convert Flow sang Compose State
    // Screen recompose khi state thay đổi
    val uiState by viewModel.uiState.collectAsState()
    
    // Local state cho text fields (UI-only state)
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    
    // Xử lý Success state: navigate đến home
    // LaunchedEffect đảm bảo navigation chỉ xảy ra một lần cho mỗi Success state
    LaunchedEffect(uiState) {
        if (uiState is LoginUiState.Success) {
            navController.navigate(Screen.Home.route) {
                // Clear back stack để back button không quay về login
                popUpTo(Screen.Login.route) { inclusive = true }
            }
        }
    }
    
    // Main UI layout
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Đăng nhập") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Xác định inputs có nên enabled không
            val isLoading = uiState is LoginUiState.Loading
            
            // Username field
            OutlinedTextField(
                value = username,
                onValueChange = { username = it },
                label = { Text("Tên đăng nhập") },
                enabled = !isLoading,
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Password field
            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Mật khẩu") },
                enabled = !isLoading,
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth()
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Login button hoặc loading indicator
            if (isLoading) {
                CircularProgressIndicator()
            } else {
                Button(
                    onClick = {
                        // Gửi login event đến ViewModel
                        viewModel.login(username, password)
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Đăng nhập")
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Hiển thị error message
            if (uiState is LoginUiState.Error) {
                val errorMessage = (uiState as LoginUiState.Error).message
                Text(
                    text = errorMessage,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            
            // Hint cho demo credentials
            Spacer(modifier = Modifier.height(32.dp))
            Text(
                text = "Thông tin đăng nhập demo: abc / 123",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
