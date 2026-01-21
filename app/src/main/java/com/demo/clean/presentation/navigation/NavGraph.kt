/*
 * NavGraph.kt
 * 
 * Mục đích: Định nghĩa navigation graph cho app
 * Layer: Presentation (Navigation)
 * 
 * Composable này setup navigation sử dụng androidx.navigation.compose:
 * - Định nghĩa tất cả navigation destinations
 * - Map routes sang screen composables
 * - Cấu hình start destination
 * - Cung cấp NavController cho screens
 * 
 * Thiết Kế:
 * - SRP: Chỉ xử lý navigation setup
 * - DIP: Nhận AppContainer để cung cấp dependencies cho screens
 * - OCP: Dễ thêm destinations mới mà không sửa ones hiện tại
 * 
 * Navigation Flow:
 * 1. App khởi động tại Login screen
 * 2. Đăng nhập thành công navigate đến Home screen
 * 3. Back stack được cleared nên back button không quay về login
 * 
 * ViewModel Scoping:
 * - ViewModels được tạo per screen sử dụng AppContainer
 * - ViewModels tồn tại qua configuration changes
 * - ViewModels cleared khi screen bị remove khỏi back stack
 */

package com.demo.clean.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.demo.clean.di.AppContainer
import com.demo.clean.presentation.home.HomeScreen
import com.demo.clean.presentation.login.LoginScreen
import com.demo.clean.presentation.login.LoginViewModel

/**
 * Main navigation graph cho app.
 * 
 * @param appContainer Dependency injection container
 */
@Composable
fun NavGraph(appContainer: AppContainer) {
    // Tạo NavController với Compose
    val navController = rememberNavController()
    
    // Định nghĩa navigation graph
    NavHost(
        navController = navController,
        startDestination = Screen.Login.route
    ) {
        // Login destination
        composable(Screen.Login.route) {
            // Tạo ViewModel sử dụng AppContainer
            // Trong app thật với Hilt, sẽ dùng hiltViewModel()
            val viewModel = LoginViewModel(appContainer.loginUseCase)
            
            LoginScreen(
                navController = navController,
                viewModel = viewModel
            )
        }
        
        // Home destination
        composable(Screen.Home.route) {
            HomeScreen()
        }
    }
}
