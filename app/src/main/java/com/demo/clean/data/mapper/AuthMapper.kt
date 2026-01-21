/*
 * AuthMapper.kt
 * 
 * Mục đích: Map giữa data layer DTOs và domain models
 * Layer: Data (Outer - Mapper)
 * 
 * Mapper này thực hiện conversions:
 * - LoginResponseDto (data) -> User (domain)
 * 
 * Thiết Kế theo SOLID:
 * - SRP: Trách nhiệm duy nhất là data transformation
 * - DIP: Cho phép domain độc lập với data structures
 *   * Domain models không biết về DTOs
 *   * DTOs không biết về domain models
 *   * Mapper là cầu nối giữa các layers
 * 
 * Lợi ích:
 * - Layer isolation: domain và data có thể evolve độc lập
 * - Linh hoạt: có thể thêm logic mapping phức tạp (date parsing, null handling)
 * - Testability: dễ verify tính đúng đắn của mapping
 * - Single place cho conversion: không có code mapping rải rác
 * 
 * Ví dụ scenarios mà mapper rất quan trọng:
 * - API trả về snake_case, domain dùng camelCase
 * - API có optional fields, domain yêu cầu non-null
 * - API có nested objects, domain dùng flat structure
 * - Cần filter sensitive data (không expose token ra domain)
 */

package com.demo.clean.data.mapper

import com.demo.clean.data.dto.LoginResponseDto
import com.demo.clean.domain.model.User

/**
 * Mapper cho các data transformations liên quan đến authentication.
 */
object AuthMapper {
    
    /**
     * Convert LoginResponseDto (data layer) sang User (domain layer).
     * 
     * Logic transformation:
     * - Extract chỉ các fields liên quan đến domain (id, username, displayName)
     * - Loại trừ các fields specific cho data-layer (token)
     * - Token sẽ được lưu trong local storage, không pass ra domain
     * 
     * @param dto Login response từ API
     * @return Domain User model
     */
    fun toDomainUser(dto: LoginResponseDto): User {
        return User(
            id = dto.userId,
            username = dto.username,
            displayName = dto.displayName
            // Lưu ý: token cố ý không được map
            // Trong app thật, token sẽ được save vào DataStore/SharedPreferences
        )
    }
}
