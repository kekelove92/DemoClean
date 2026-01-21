/*
 * AuthRepositoryImpl.kt
 * 
 * Mục đích: Implementation của AuthRepository interface
 * Layer: Data (Outer - Repository Implementation)
 * 
 * Class này nối data sources với domain layer:
 * - Gọi FakeAuthApi để xác thực
 * - Xử lý errors và map chúng sang DomainErrors
 * - Convert DTOs sang domain models dùng AuthMapper
 * - Trả về domain Result<User>
 * 
 * Thiết Kế theo SOLID:
 * - DIP (Dependency Inversion Principle): ★★★ DEMONSTRATION QUAN TRỌNG
 *   * Implement interface được định nghĩa trong domain layer
 *   * Domain phụ thuộc vào abstraction (interface), không phải concrete class này
 *   * Dependency arrow chỉ từ data -> domain (inverted - đảo ngược)
 *   * Đây là bản chất của Clean Architecture
 * 
 * - SRP (Single Responsibility Principle):
 *   * Chỉ xử lý data operations cho auth
 *   * Ủy thác API calls cho FakeAuthApi
 *   * Ủy thác mapping cho AuthMapper
 *   * Ủy thác business logic cho domain (UseCase)
 * 
 * - OCP (Open/Closed Principle):
 *   * Có thể swap data source (FakeAuthApi -> RealAuthApi) mà không thay đổi class này
 *   * Có thể thêm error handling strategies mà không sửa core logic
 * 
 * - LSP (Liskov Substitution Principle):
 *   * Có thể substitute bằng bất kỳ AuthRepository implementation nào
 *   * Đảm bảo cùng contract như định nghĩa trong interface
 * 
 * Chiến Lược Error Mapping:
 * - IllegalArgumentException -> AuthenticationError (sai credentials)
 * - Exceptions khác -> UnknownError (lỗi không mong đợi)
 * - Trong app thật, sẽ xử lý nhiều error types hơn (IOException -> NetworkError...)
 */

package com.demo.clean.data.repository

import com.demo.clean.data.datasource.FakeAuthApi
import com.demo.clean.data.dto.LoginRequestDto
import com.demo.clean.data.mapper.AuthMapper
import com.demo.clean.domain.model.DomainError
import com.demo.clean.domain.model.Result
import com.demo.clean.domain.model.User
import com.demo.clean.domain.repository.AuthRepository

/**
 * Data layer implementation của AuthRepository.
 * 
 * @param authApi API client cho các authentication operations
 */
class AuthRepositoryImpl(
    private val authApi: FakeAuthApi
) : AuthRepository {
    
    /**
     * Implement login operation bằng cách gọi API và map kết quả.
     * 
     * Luồng:
     * 1. Tạo request DTO từ parameters
     * 2. Gọi API (suspend function nên đây là async)
     * 3. Nếu thành công: map DTO sang domain User và trả về Result.Success
     * 4. Nếu thất bại: catch exception, map sang DomainError, trả về Result.Error
     * 
     * Error mapping:
     * - IllegalArgumentException (từ FakeAuthApi) -> AuthenticationError
     * - Bất kỳ exception khác -> UnknownError với cause để debug
     * 
     * @param username Tên đăng nhập của user
     * @param password Mật khẩu của user  
     * @return Result<User> wrapping success hoặc error
     */
    override suspend fun login(username: String, password: String): Result<User> {
        return try {
            // Tạo data layer request DTO
            val request = LoginRequestDto(
                username = username,
                password = password
            )
            
            // Gọi API (đây là suspend function, chạy trên coroutine)
            val response = authApi.login(request)
            
            // Success: map DTO sang domain model
            val user = AuthMapper.toDomainUser(response)
            Result.Success(user)
            
        } catch (e: IllegalArgumentException) {
            // Lỗi đã biết: credentials không hợp lệ
            // FakeAuthApi throw cái này cho sai username/password
            Result.Error(
                DomainError.AuthenticationError(
                    message = e.message ?: "Thông tin đăng nhập không hợp lệ"
                )
            )
        } catch (e: Exception) {
            // Lỗi không biết: lỗi không mong đợi
            // Trong app thật, sẽ có các catches cụ thể hơn:
            // - IOException -> NetworkError
            // - HttpException -> map based trên status code
            // - JsonException -> UnknownError
            Result.Error(
                DomainError.UnknownError(
                    message = "Đăng nhập thất bại: ${e.message}",
                    cause = e
                )
            )
        }
    }
}
