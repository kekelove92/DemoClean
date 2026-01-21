/*
 * DemoCleanApp.kt
 * 
 * Mục đích: Custom Application class cho app
 * Layer: Application
 * 
 * Class này extends Android's Application:
 * - Được tạo khi app process khởi động (trước bất kỳ Activity nào)
 * - Tồn tại suốt app lifetime
 * - Giữ AppContainer (dependency injection)
 * 
 * Thiết Kế:
 * - SRP: Chỉ khởi tạo app-level components
 * - Singleton: AppContainer sống lâu bằng app process
 * - DIP: Activities/Fragments truy cập dependencies qua container
 * 
 * Lifecycle:
 * 1. App khởi động -> DemoCleanApp.onCreate() được gọi
 * 2. AppContainer được tạo
 * 3. Tất cả dependencies được khởi tạo lazily khi access lần đầu
 * 4. App terminate -> DemoCleanApp destroyed
 * 
 * Sử dụng:
 * - MainActivity truy cập: (application as DemoCleanApp).appContainer
 * - ViewModel factory lấy dependencies từ container
 * 
 * Lưu ý: Phải được khai báo trong AndroidManifest.xml với android:name=".DemoCleanApp"
 */

package com.demo.clean

import android.app.Application
import com.demo.clean.di.AppContainer

/**
 * Custom Application class.
 * Giữ dependency injection container.
 */
class DemoCleanApp : Application() {
    
    /**
     * Application-level dependency container.
     * Có thể truy cập từ bất kỳ Activity/Fragment nào qua:
     * (application as DemoCleanApp).appContainer
     */
    lateinit var appContainer: AppContainer
    
    /**
     * Được gọi khi app process được tạo.
     * Khởi tạo app-level components ở đây.
     */
    override fun onCreate() {
        super.onCreate()
        
        // Khởi tạo dependency injection container
        appContainer = AppContainer()
    }
}
