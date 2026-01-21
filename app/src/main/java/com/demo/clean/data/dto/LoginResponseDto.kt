/*
 * LoginResponseDto.kt
 * 
 * Mục đích: Data Transfer Object cho login API response
 * Layer: Data (Outer - Ngoài)
 * 
 * DTO này biểu diễn payload nhận được từ authentication API:
 * - userId: Định danh duy nhất của user
 * - username: Tên đăng nhập của user
 * - displayName: Tên thân thiện của user
 * - token: Token xác thực (JWT, session token...)
 * 
 * Thiết Kế theo SOLID:
 * - SRP: Chỉ biểu diễn cấu trúc API response
 * - OCP: Thay đổi API được cô lập ở data layer
 * - DIP: Domain không phụ thuộc vào cấu trúc này
 * 
 * Lợi ích:
 * - API-specific fields: bao gồm token mà không có trong domain User model
 * - Linh hoạt: có thể có tên fields khác với domain (camelCase vs snake_case)
 * - Mapper convert sang domain User model, giữ các layers tách biệt
 * 
 * Lưu ý: Trong app thật, token sẽ được lưu riêng (SharedPreferences, DataStore).
 * Demo này tập trung vào architecture nên giữ đơn giản.
 */

package com.demo.clean.data.dto

/**
 * Response DTO từ login endpoint.
 * 
 * @param userId Định danh duy nhất cho user
 * @param username Tên đăng nhập của user
 * @param displayName Tên hiển thị của user cho UI
 * @param token Token xác thực (cho các API calls sau này)
 */
data class LoginResponseDto(
    val userId: String,
    val username: String,
    val displayName: String,
    val token: String
)
