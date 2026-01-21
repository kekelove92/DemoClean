/*
 * AppContainer.kt
 * 
 * Mục đích: Manual dependency injection container
 * Layer: Application (DI)
 * 
 * Container này cung cấp tất cả app dependencies:
 * - Tạo instances theo đúng thứ tự (bottom-up từ data đến domain đến presentation)
 * - Đảm bảo single instances nơi cần thiết
 * - Make dependencies available cho UI layer
 * 
 * Thiết Kế theo SOLID:
 * - DIP (Dependency Inversion Principle): ★★★ DEMONSTRATION QUAN TRỌNG
 *   * Container cung cấp interfaces (AuthRepository) không phải implementations
 *   * Domain layer nhận AuthRepository (abstraction)
 *   * Actual implementation (AuthRepositoryImpl) được chọn ở đây
 *   * Đây là nơi dependency inversion xảy ra trong practice
 * 
 * - SRP (Single Responsibility Principle):
 *   * Chỉ xử lý dependency creation và wiring
 *   * Không có business logic, UI logic, hay data logic
 * 
 * - OCP (Open/Closed Principle):
 *   * Để swap FakeAuthApi với RealAuthApi:
 *     1. Tạo RealAuthApi class
 *     2. Đổi một dòng: authApi = RealAuthApi()
 *     3. ZERO thay đổi ở nơi khác trong codebase!
 *   * Điều này demonstrate sức mạnh của Clean Architecture
 * 
 * Dependency Graph:
 * ```
 * FakeAuthApi
 *     ↓
 * AuthRepositoryImpl (implements AuthRepository)
 *     ↓
 * LoginUseCase
 *     ↓
 * LoginViewModel
 * ```
 * 
 * Tại Sao Manual DI Thay Vì Hilt?
 * - Đơn giản hơn cho demo: không có annotation processing, không có build complexity
 * - Có giá trị giáo dục: cho thấy explicit dependency flow
 * - Dễ hiểu: tất cả wiring visible ở một chỗ
 * 
 * Trong production app, dùng Hilt hoặc Koin:
 * - @HiltViewModel cho ViewModels
 * - @Provides cho repositories
 * - @Binds cho interface -> implementation
 */

package com.demo.clean.di

import com.demo.clean.data.datasource.FakeAuthApi
import com.demo.clean.data.repository.AuthRepositoryImpl
import com.demo.clean.domain.repository.AuthRepository
import com.demo.clean.domain.usecase.LoginUseCase

/**
 * Application-level dependency container.
 * Cung cấp dependencies cho tất cả layers.
 */
class AppContainer {
    
    // Data Layer: API client
    // Đây là dependency level thấp nhất
    private val authApi: FakeAuthApi by lazy {
        FakeAuthApi()
    }
    
    // Data Layer: Repository implementation
    // Phụ thuộc vào: authApi
    // Trả về: AuthRepository (interface, không phải implementation)
    // Đây là key cho DIP: chúng ta expose interface, hide implementation
    private val authRepository: AuthRepository by lazy {
        AuthRepositoryImpl(authApi)
    }
    
    // Domain Layer: Use case
    // Phụ thuộc vào: AuthRepository (interface)
    // Không biết về AuthRepositoryImpl hay FakeAuthApi
    val loginUseCase: LoginUseCase by lazy {
        LoginUseCase(authRepository)
    }
    
    // Lưu ý: ViewModels được tạo trong NavGraph
    // Chúng nhận loginUseCase từ container này
    // Trong Hilt, ViewModels sẽ là @HiltViewModel với @Inject constructor
}
