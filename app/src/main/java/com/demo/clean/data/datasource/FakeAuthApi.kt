/*
 * FakeAuthApi.kt
 * 
 * Mục đích: Mô phỏng backend authentication API cho mục đích demo
 * Layer: Data (Outer - Data Source)
 * 
 * Class này mô phỏng một REST API thật mà không có network calls thực sự:
 * - Mô phỏng network delay (1 giây)
 * - Validate credentials với giá trị hardcoded (abc/123)
 * - Trả về LoginResponseDto khi thành công
 * - Throw exceptions khi thất bại (giống real API errors)
 * 
 * Thiết Kế theo SOLID:
 * - SRP: Chỉ xử lý logic authentication API
 * - OCP: Dễ thay thế bằng RealAuthApi class dùng Retrofit/Ktor
 *   * Chỉ cần implement cùng interface và swap trong DI container
 *   * KHÔNG cần thay đổi ở repository, domain, hay presentation layers
 * - LSP: Bất kỳ AuthApi implementation nào cũng có thể thay thế class này
 * 
 * Lợi ích:
 * - Không cần network: demo hoạt động offline
 * - Dự đoán được: luôn cùng hành vi để testing
 * - Đường thay thế rõ ràng: chỉ ra chỗ real API sẽ được cắm vào
 * 
 * Thay thế Real API:
 * 1. Tạo interface: interface AuthApi { suspend fun login(...): LoginResponseDto }
 * 2. Implement với Retrofit: class RetrofitAuthApi : AuthApi
 * 3. Swap trong AppContainer: provide RetrofitAuthApi thay vì FakeAuthApi
 * 4. ZERO thay đổi ở repository, domain, hay presentation!
 */

package com.demo.clean.data.datasource

import com.demo.clean.data.dto.LoginRequestDto
import com.demo.clean.data.dto.LoginResponseDto
import kotlinx.coroutines.delay

/**
 * Fake implementation của authentication API.
 * Mô phỏng hành vi backend mà không có network calls thực sự.
 */
class FakeAuthApi {
    
    companion object {
        // Credentials hợp lệ hardcoded cho demo
        private const val VALID_USERNAME = "abc"
        private const val VALID_PASSWORD = "123"
        
        // Mô phỏng network delay tính bằng milliseconds
        private const val NETWORK_DELAY_MS = 1000L
    }
    
    /**
     * Mô phỏng login API call.
     * 
     * Luồng:
     * 1. Mô phỏng network delay (1 giây)
     * 2. Kiểm tra credentials có match giá trị hardcoded không
     * 3. Nếu hợp lệ: trả về success response với user data và token
     * 4. Nếu không hợp lệ: throw exception (mô phỏng HTTP 401)
     * 
     * @param request Login request với username và password
     * @return LoginResponseDto với user data và auth token
     * @throws IllegalArgumentException nếu credentials không hợp lệ
     */
    suspend fun login(request: LoginRequestDto): LoginResponseDto {
        // Mô phỏng network latency
        delay(NETWORK_DELAY_MS)
        
        // Validate credentials với giá trị hardcoded
        if (request.username == VALID_USERNAME && request.password == VALID_PASSWORD) {
            // Success case: trả về user data với token
            return LoginResponseDto(
                userId = "user_001",
                username = request.username,
                displayName = "Demo User",
                token = "fake_jwt_token_${System.currentTimeMillis()}"
            )
        } else {
            // Failure case: throw exception (mô phỏng HTTP error response)
            // Trong real API, đây sẽ là HttpException hoặc tương tự
            throw IllegalArgumentException("Tên đăng nhập hoặc mật khẩu không hợp lệ")
        }
    }
}
