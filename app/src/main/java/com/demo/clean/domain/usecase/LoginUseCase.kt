/*
 * LoginUseCase.kt
 * 
 * Mục đích: Business logic cho operation đăng nhập
 * Layer: Domain (Core - Lõi)
 * 
 * Use case này điều phối luồng đăng nhập:
 * 1. Validate input (username và password không rỗng)
 * 2. Ủy thác cho repository để xác thực thực sự
 * 3. Trả về Result<User> chuẩn hóa
 * 
 * Thiết Kế theo SOLID:
 * - SRP (Single Responsibility Principle - Nguyên tắc Trách nhiệm Đơn lẻ):
 *   * Chỉ xử lý business logic đăng nhập
 *   * Validation và điều phối xác thực ở một chỗ
 *   * Không xử lý UI state, lưu trữ dữ liệu, hay API calls
 * 
 * - DIP (Dependency Inversion Principle - Nguyên tắc Đảo ngược Phụ thuộc):
 *   * Phụ thuộc vào AuthRepository interface (abstraction)
 *   * Không biết về chi tiết implementation của data layer
 *   * Constructor injection cho testability
 * 
 * - OCP (Open/Closed Principle - Nguyên tắc Đóng Mở):
 *   * Có thể thêm rules validation mà không sửa core logic
 *   * Repository implementation có thể thay đổi mà không ảnh hưởng class này
 * 
 * Lợi ích:
 * - Reusable: cùng logic có thể dùng từ nhiều UI layers khác nhau
 * - Testable: dễ test với mock repository
 * - Rõ ràng: business rules được explicit và documented
 * - Framework-agnostic: không có Android dependencies
 * 
 * Lưu ý: Dùng suspend function cho async operation với Kotlin Coroutines.
 * Caller (ViewModel) quyết định dispatcher nào để chạy use case này.
 */

package com.demo.clean.domain.usecase

import com.demo.clean.domain.model.DomainError
import com.demo.clean.domain.model.Result
import com.demo.clean.domain.model.User
import com.demo.clean.domain.repository.AuthRepository

/**
 * Use case cho operation đăng nhập user.
 * 
 * @param authRepository Repository xử lý các data operations của authentication
 */
class LoginUseCase(
    private val authRepository: AuthRepository
) {
    /**
     * Thực thi operation đăng nhập với input validation.
     * 
     * Luồng:
     * 1. Validate inputs không phải blank
     * 2. Nếu validation thất bại, trả về ValidationError ngay lập tức
     * 3. Nếu validation pass, ủy thác cho repository
     * 4. Trả về kết quả từ repository (Success hoặc Error)
     * 
     * @param username Tên đăng nhập của user (sẽ được trim)
     * @param password Mật khẩu của user (sẽ được trim)
     * @return Result<User> với authenticated user hoặc domain error
     */
    suspend operator fun invoke(username: String, password: String): Result<User> {
        // Input validation: đảm bảo credentials không rỗng
        // Đây là business logic thuộc domain layer
        val trimmedUsername = username.trim()
        val trimmedPassword = password.trim()
        
        return when {
            trimmedUsername.isBlank() && trimmedPassword.isBlank() -> {
                // Cả hai trường đều rỗng
                Result.Error(
                    DomainError.ValidationError("Tên đăng nhập và mật khẩu là bắt buộc")
                )
            }
            trimmedUsername.isBlank() -> {
                // Username rỗng
                Result.Error(
                    DomainError.ValidationError("Tên đăng nhập là bắt buộc")
                )
            }
            trimmedPassword.isBlank() -> {
                // Password rỗng
                Result.Error(
                    DomainError.ValidationError("Mật khẩu là bắt buộc")
                )
            }
            else -> {
                // Validation pass, ủy thác cho repository
                // Repository xử lý logic xác thực thực sự
                authRepository.login(trimmedUsername, trimmedPassword)
            }
        }
    }
}
