/*
 * MainActivity.kt
 * 
 * Mục đích: Main (và duy nhất) activity cho app
 * Layer: Application
 * 
 * Activity này host toàn bộ Compose UI:
 * - Setup Compose content
 * - Cung cấp AppContainer cho navigation
 * - Apply Material3 theme
 * 
 * Thiết Kế:
 * - SRP: Chỉ setup UI container
 * - Single Activity Architecture: tất cả screens là Composable functions
 * - Modern Android: Compose + Navigation Compose
 * 
 * Luồng:
 * 1. Activity được tạo
 * 2. Lấy AppContainer từ Application
 * 3. Set Compose content với theme
 * 4. NavGraph xử lý tất cả screen navigation
 * 
 * Lợi ích của Single Activity:
 * - Navigation đơn giản hơn (không có Activity transitions)
 * - Dễ share state giữa screens
 * - Animations tốt hơn với Compose
 * - Giảm memory overhead
 */

package com.demo.clean

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.demo.clean.presentation.navigation.NavGraph

/**
 * Main activity host Compose UI.
 * Sử dụng single-activity architecture với Jetpack Compose.
 */
class MainActivity : ComponentActivity() {
    
    /**
     * Được gọi khi activity được tạo.
     * Setup Compose UI với navigation.
     */
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Lấy dependency container từ Application
        val appContainer = (application as DemoCleanApp).appContainer
        
        // Set Compose content
        setContent {
            // MaterialTheme cung cấp Material3 design tokens
            MaterialTheme {
                // Surface cung cấp background color
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    // NavGraph xử lý tất cả navigation
                    // Nhận appContainer để cung cấp dependencies cho screens
                    NavGraph(appContainer = appContainer)
                }
            }
        }
    }
}
