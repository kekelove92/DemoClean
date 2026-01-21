/*
 * DomainError.kt
 * 
 * Mục đích: Định nghĩa tất cả các loại lỗi có thể xảy ra trong domain layer
 * Layer: Domain (Core - Lõi)
 * 
 * Sealed class này biểu diễn tất cả lỗi business logic:
 * - NetworkError: Lỗi kết nối (không có internet, timeout, lỗi server)
 * - AuthenticationError: Thông tin đăng nhập không hợp lệ hoặc lỗi xác thực
 * - ValidationError: Lỗi validation đầu vào (trường rỗng, format không hợp lệ)
 * - UnknownError: Lỗi không mong đợi với cause tùy chọn
 * 
 * Thiết Kế theo SOLID:
 * - SRP: Mỗi loại lỗi có ý nghĩa rõ ràng, duy nhất
 * - OCP: Dễ dàng thêm loại lỗi mới mà không sửa code hiện tại
 * - ISP: Các loại lỗi cụ thể cho phép xử lý lỗi chính xác
 * - DIP: Domain errors là abstractions, data layer map sang các errors này
 * 
 * Lợi ích:
 * - Ngữ nghĩa lỗi rõ ràng xuyên suốt tất cả layers
 * - UI có thể cung cấp messages phù hợp dựa trên loại lỗi
 * - Dễ test: dễ dàng verify logic xử lý lỗi
 * - Không phụ thuộc vào Android framework hay data layer
 */

package com.demo.clean.domain.model

/**
 * Sealed class biểu diễn tất cả các domain errors có thể xảy ra.
 * Mỗi subclass biểu diễn một category cụ thể của failure.
 */
sealed class DomainError {
    /**
     * Lỗi liên quan đến network (không có kết nối, timeout, lỗi server).
     * 
     * @param message Mô tả lỗi dễ hiểu cho người dùng
     */
    data class NetworkError(val message: String = "Đã xảy ra lỗi mạng") : DomainError()
    
    /**
     * Lỗi xác thực (sai thông tin đăng nhập, session hết hạn).
     * 
     * @param message Mô tả lỗi dễ hiểu cho người dùng
     */
    data class AuthenticationError(val message: String = "Xác thực thất bại") : DomainError()
    
    /**
     * Lỗi validation đầu vào (trường rỗng, format không hợp lệ).
     * 
     * @param message Mô tả lỗi dễ hiểu cho người dùng
     */
    data class ValidationError(val message: String) : DomainError()
    
    /**
     * Lỗi không mong đợi hoặc chưa được map.
     * 
     * @param message Mô tả lỗi dễ hiểu cho người dùng
     * @param cause Exception gốc tùy chọn để debug
     */
    data class UnknownError(
        val message: String = "Đã xảy ra lỗi không mong đợi",
        val cause: Throwable? = null
    ) : DomainError()
}

/**
 * Extension để lấy message thân thiện với người dùng từ DomainError.
 * Có thể sử dụng trực tiếp ở UI layer.
 */
fun DomainError.toUserMessage(): String = when (this) {
    is DomainError.NetworkError -> message
    is DomainError.AuthenticationError -> message
    is DomainError.ValidationError -> message
    is DomainError.UnknownError -> message
}
