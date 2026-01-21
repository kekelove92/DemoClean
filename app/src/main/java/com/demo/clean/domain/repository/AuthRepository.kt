/*
 * AuthRepository.kt
 * 
 * Mục đích: Interface repository cho các operations xác thực
 * Layer: Domain (Core - Lõi)
 * 
 * Interface này định nghĩa contract cho xác thực:
 * - login(): Xác thực user với credentials
 * 
 * Thiết Kế theo SOLID:
 * - DIP (Dependency Inversion Principle - Nguyên tắc Đảo ngược Phụ thuộc): 
 *   * Domain định nghĩa abstraction này
 *   * Data layer implement nó (AuthRepositoryImpl)
 *   * UseCase phụ thuộc vào interface này, không phải concrete implementation
 *   * Điều này đảo ngược phụ thuộc: domain level cao không phụ thuộc vào data level thấp
 * 
 * - ISP (Interface Segregation Principle - Nguyên tắc Phân tách Interface):
 *   * Interface tối thiểu chỉ với các operations liên quan đến auth
 *   * Clients (UseCases) chỉ thấy các methods họ cần
 *   * Dễ mở rộng với logout, refresh token... mà không phá vỡ code hiện tại
 * 
 * - OCP (Open/Closed Principle - Nguyên tắc Đóng Mở):
 *   * Interface ổn định (closed cho modification)
 *   * Nhiều implementations có thể có (open cho extension)
 *   * Có thể swap FakeAuthApi với RealAuthApi mà không thay đổi domain
 * 
 * Lợi ích:
 * - Testability: dễ tạo test doubles (mocks, fakes)
 * - Flexibility: implementation có thể thay đổi mà không ảnh hưởng domain
 * - Contract rõ ràng: document những auth operations có sẵn
 */

package com.demo.clean.domain.repository

import com.demo.clean.domain.model.Result
import com.demo.clean.domain.model.User

/**
 * Repository interface cho các authentication operations.
 * 
 * Implementations sẽ xử lý communication với data source (API, local storage...)
 * và map data layer models sang domain models.
 */
interface AuthRepository {
    /**
     * Xác thực user với credentials được cung cấp.
     * 
     * @param username Tên đăng nhập của user
     * @param password Mật khẩu của user
     * @return Result<User> chứa authenticated user nếu thành công, hoặc DomainError nếu thất bại
     * 
     * Các lỗi có thể xảy ra:
     * - ValidationError: Input không hợp lệ (credentials rỗng)
     * - AuthenticationError: Sai credentials
     * - NetworkError: Lỗi communication
     * - UnknownError: Lỗi không mong đợi
     */
    suspend fun login(username: String, password: String): Result<User>
}
