/*
 * Result.kt
 * 
 * Mục đích: Wrapper generic cho kết quả các operation với xử lý lỗi type-safe
 * Layer: Domain (Core - Lõi)
 * 
 * Sealed class này biểu diễn kết quả của bất kỳ operation nào:
 * - Success<T>: Operation thành công với dữ liệu kiểu T
 * - Error: Operation thất bại với DomainError
 * 
 * Thiết Kế theo SOLID:
 * - SRP: Trách nhiệm duy nhất là biểu diễn kết quả của operation
 * - OCP: Sealed class đóng (closed) cho modification nhưng mở (open) cho pattern matching
 * - LSP: Cả Success và Error đều có thể thay thế Result<T> một cách an toàn
 * 
 * Lợi ích:
 * - Buộc phải xử lý lỗi tường minh (không có uncaught exceptions)
 * - Type-safe: compiler đảm bảo tất cả các case đều được xử lý
 * - API contract rõ ràng giữa các layers
 * - Không cần try-catch blocks trong code gọi hàm
 */

package com.demo.clean.domain.model

/**
 * Wrapper Result generic cho kết quả của operations.
 * 
 * @param T Kiểu dữ liệu trong trường hợp thành công
 */
sealed class Result<out T> {
    /**
     * Biểu diễn một operation thành công.
     * 
     * @param data Dữ liệu kết quả
     */
    data class Success<T>(val data: T) : Result<T>()
    
    /**
     * Biểu diễn một operation thất bại.
     * 
     * @param error Domain error mô tả điều gì đã sai
     */
    data class Error(val error: DomainError) : Result<Nothing>()
}

/**
 * Extension function để lấy data an toàn từ Result.
 * Trả về null nếu Result là Error.
 */
fun <T> Result<T>.getOrNull(): T? = when (this) {
    is Result.Success -> data
    is Result.Error -> null
}

/**
 * Extension function để kiểm tra Result có thành công không.
 */
fun <T> Result<T>.isSuccess(): Boolean = this is Result.Success

/**
 * Extension function để kiểm tra Result có phải là error không.
 */
fun <T> Result<T>.isError(): Boolean = this is Result.Error
