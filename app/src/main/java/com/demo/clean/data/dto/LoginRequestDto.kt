/*
 * LoginRequestDto.kt
 * 
 * Mục đích: Data Transfer Object cho login API request
 * Layer: Data (Outer - Ngoài)
 * 
 * DTO này biểu diễn payload được gửi đến authentication API:
 * - username: Định danh đăng nhập của user
 * - password: Thông tin xác thực của user
 * 
 * Thiết Kế theo SOLID:
 * - SRP: Chỉ biểu diễn cấu trúc API request, không có business logic
 * - OCP: Nếu API contract thay đổi, chỉ cần update DTO này
 * - DIP: Domain layer không biết về DTO này (mapper convert nó)
 * 
 * Lợi ích:
 * - API-specific: có thể match chính xác backend contract (naming, fields)
 * - Isolation: thay đổi API không ảnh hưởng domain models  
 * - Serialization-ready: có thể thêm JSON annotations khi dùng real API
 * 
 * Lưu ý: Đây là data layer model, tách biệt với domain User model.
 * Trong app thật, sẽ có JSON serialization annotations (@Serializable, @SerializedName).
 */

package com.demo.clean.data.dto

/**
 * Request DTO cho login endpoint.
 * 
 * @param username Tên đăng nhập của user
 * @param password Mật khẩu của user
 */
data class LoginRequestDto(
    val username: String,
    val password: String
)
