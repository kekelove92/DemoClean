/*
 * LoginViewModel.kt
 * 
 * Mục đích: Quản lý login screen state và xử lý user events
 * Layer: Presentation
 * 
 * ViewModel này follow MVVM pattern:
 * - Giữ UI state trong StateFlow (reactive, tồn tại qua config changes)
 * - Expose login() method cho user actions
 * - Điều phối với LoginUseCase để thực thi business logic
 * - Map domain results sang UI states
 * 
 * Thiết Kế theo SOLID + MVVM:
 * - SRP (Single Responsibility Principle):
 *   * Chỉ quản lý UI state cho login screen
 *   * Ủy thác business logic cho LoginUseCase
 *   * Ủy thác navigation cho NavController (trong Screen composable)
 * 
 * - DIP (Dependency Inversion Principle):
 *   * Phụ thuộc vào LoginUseCase (domain abstraction)
 *   * Không biết về repository hay data layer
 *   * Constructor injection cho testability
 * 
 * - OCP (Open/Closed Principle):
 *   * Có thể thêm use cases mới mà không sửa class này
 *   * UI state changes không yêu cầu thay đổi business logic
 * 
 * Quản Lý State:
 * - Dùng StateFlow cho reactive state updates
 * - UI observe state và recompose tự động
 * - State changes xảy ra trên viewModelScope (lifecycle-aware)
 * 
 * Sử Dụng Coroutine:
 * - login() launch coroutine trên viewModelScope
 * - UseCase chạy trên IO dispatcher (cấu hình trong caller)
 * - State updates trên Main dispatcher (StateFlow xử lý điều này)
 */

package com.demo.clean.presentation.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.demo.clean.domain.model.Result
import com.demo.clean.domain.model.toUserMessage
import com.demo.clean.domain.usecase.LoginUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * ViewModel cho login screen.
 * Quản lý UI state và điều phối với domain layer.
 * 
 * @param loginUseCase Use case cho login business logic
 */
class LoginViewModel(
    private val loginUseCase: LoginUseCase
) : ViewModel() {
    
    // Private mutable state, chỉ ViewModel có thể modify
    private val _uiState = MutableStateFlow<LoginUiState>(LoginUiState.Idle)
    
    // Public immutable state, UI observe cái này
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()
    
    /**
     * Xử lý login action được trigger bởi user.
     * 
     * Luồng:
     * 1. Set state thành Loading (hiển thị progress indicator)
     * 2. Thực thi LoginUseCase trên IO dispatcher
     * 3. Map Result sang UI state:
     *    - Success -> LoginUiState.Success (trigger navigation)
     *    - Error -> LoginUiState.Error (hiển thị error message)
     * 
     * Lưu ý: State updates xảy ra trên Main dispatcher tự động
     * vì StateFlow emission là main-safe.
     * 
     * @param username Tên đăng nhập của user
     * @param password Mật khẩu của user
     */
    fun login(username: String, password: String) {
        viewModelScope.launch {
            // Update UI state thành loading
            _uiState.value = LoginUiState.Loading
            
            // Thực thi use case trên IO dispatcher (background thread)
            // Đây là nơi domain business logic chạy
            val result = withContext(Dispatchers.IO) {
                loginUseCase(username, password)
            }
            
            // Map domain result sang UI state
            // Pattern matching đảm bảo tất cả Result cases được xử lý
            _uiState.value = when (result) {
                is Result.Success -> {
                    // Success: cung cấp user data cho UI
                    // Screen sẽ observe cái này và navigate đến home
                    LoginUiState.Success(result.data)
                }
                is Result.Error -> {
                    // Error: convert domain error sang user message
                    // toUserMessage() extension convert DomainError sang String
                    LoginUiState.Error(result.error.toUserMessage())
                }
            }
        }
    }
    
    /**
     * Reset UI state về Idle.
     * Có thể gọi sau error để cho phép retry.
     */
    fun resetState() {
        _uiState.value = LoginUiState.Idle
    }
}
