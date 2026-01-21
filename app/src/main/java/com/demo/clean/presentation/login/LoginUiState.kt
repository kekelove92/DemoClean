/*
 * LoginUiState.kt
 * 
 * Mục đích: Biểu diễn tất cả các UI states có thể có của login screen
 * Layer: Presentation
 * 
 * Sealed class này model hoàn chỉnh state space của login screen:
 * - Idle: State ban đầu, đợi user input
 * - Loading: Operation đăng nhập đang tiến hành
 * - Success: Đăng nhập thành công với user data
 * - Error: Đăng nhập thất bại với error message
 * 
 * Thiết Kế theo SOLID + MVVM:
 * - SRP: Chỉ biểu diễn UI state, không có business logic
 * - OCP: Sealed class cho phép exhaustive when statements
 * - MVVM: ViewModel emit state này, Screen render dựa trên state
 * 
 * Lợi ích:
 * - Type-safe: compiler đảm bảo tất cả states được xử lý
 * - Rõ ràng: single source of truth cho UI state
 * - Dự đoán được: mỗi state map sang cấu hình UI cụ thể
 * - Testable: dễ verify state transitions trong ViewModel
 * 
 * State Machine:
 * Idle -> Loading (khi click login)
 * Loading -> Success (khi authentication thành công)
 * Loading -> Error (khi authentication thất bại)
 * Error -> Loading (khi retry)
 * Success -> navigate away (screen không còn visible)
 */

package com.demo.clean.presentation.login

import com.demo.clean.domain.model.User

/**
 * Sealed class biểu diễn các UI states của login screen.
 * Mỗi state tương ứng với một cấu hình UI cụ thể.
 */
sealed class LoginUiState {
    /**
     * State ban đầu: form sẵn sàng cho input.
     * Hiển thị input fields enabled và login button.
     */
    data object Idle : LoginUiState()
    
    /**
     * Loading state: operation đăng nhập đang tiến hành.
     * Hiển thị progress indicator, disable inputs.
     */
    data object Loading : LoginUiState()
    
    /**
     * Success state: đăng nhập thành công.
     * Trigger navigation đến home screen.
     * 
     * @param user User đã được xác thực
     */
    data class Success(val user: User) : LoginUiState()
    
    /**
     * Error state: đăng nhập thất bại.
     * Hiển thị error message, enable retry.
     * 
     * @param message Error message thân thiện với user
     */
    data class Error(val message: String) : LoginUiState()
}
