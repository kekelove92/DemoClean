/*
 * Screen.kt
 * 
 * Mục đích: Định nghĩa navigation routes cho app
 * Layer: Presentation (Navigation)
 * 
 * Sealed class này biểu diễn tất cả navigation destinations:
 * - Login: Route cho login screen
 * - Home: Route cho home screen
 * 
 * Thiết Kế:
 * - SRP: Chỉ định nghĩa screen routes, không có navigation logic
 * - OCP: Dễ thêm screens mới mà không sửa routes hiện tại
 * - Type-safe: sealed class đảm bảo exhaustive when statements
 * 
 * Lợi ích:
 * - Routes tập trung: single source of truth cho navigation
 * - Compile-time safety: typos trong routes được bắt bởi compiler
 * - Dễ refactor: thay đổi route ảnh hưởng tất cả nơi sử dụng
 */

package com.demo.clean.presentation.navigation

/**
 * Sealed class biểu diễn app navigation destinations.
 * Mỗi screen có một route string duy nhất.
 */
sealed class Screen(val route: String) {
    /**
     * Login screen route.
     */
    data object Login : Screen("login")
    
    /**
     * Home screen route.
     */
    data object Home : Screen("home")
}
