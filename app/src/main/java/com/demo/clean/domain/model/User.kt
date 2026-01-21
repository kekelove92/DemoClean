/*
 * User.kt
 * 
 * Mục đích: Domain model biểu diễn một user đã được xác thực
 * Layer: Domain (Core - Lõi)
 * 
 * Đây là pure domain model chỉ chứa dữ liệu user liên quan đến business:
 * - id: Định danh duy nhất
 * - username: Tên đăng nhập của user
 * - displayName: Tên hiển thị thân thiện của user
 * 
 * Thiết Kế theo SOLID:
 * - SRP: Chỉ biểu diễn entity user, không trộn lẫn behavior
 * - DIP: Domain model không phụ thuộc vào DTOs của data layer hay Android framework
 * 
 * Lợi ích:
 * - Framework-agnostic: có thể sử dụng trong bất kỳ context Kotlin nào
 * - Tách biệt rõ ràng: DTOs của data layer sẽ map sang domain model này
 * - Immutable: data class với val properties đảm bảo thread-safety
 * - Không có business logic: pure data container theo domain-driven design
 * 
 * Lưu ý: Model này khác với LoginResponseDto của data layer.
 * Mapper sẽ convert giữa chúng, giữ các layers tách biệt.
 */

package com.demo.clean.domain.model

/**
 * Domain model biểu diễn một user đã được xác thực.
 * 
 * @param id Định danh duy nhất của user
 * @param username Username dùng để đăng nhập
 * @param displayName Tên hiển thị của user cho UI
 */
data class User(
    val id: String,
    val username: String,
    val displayName: String
)
