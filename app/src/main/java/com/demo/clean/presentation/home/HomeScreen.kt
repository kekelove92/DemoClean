/*
 * HomeScreen.kt
 * 
 * Mục đích: Placeholder home screen hiển thị sau khi đăng nhập thành công
 * Layer: Presentation (UI)
 * 
 * Đây là screen placeholder đơn giản demonstrate:
 * - Navigation thành công sau login
 * - Cấu trúc Compose UI cơ bản
 * - Material3 theming
 * 
 * Thiết Kế:
 * - SRP: Chỉ hiển thị welcome message
 * - OCP: Có thể mở rộng với real home features mà không ảnh hưởng login flow
 * 
 * Trong app thật, màn hình này sẽ hiển thị:
 * - User profile
 * - Main content/dashboard
 * - Chức năng logout
 * - Các features khác của app
 */

package com.demo.clean.presentation.home

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * Home screen composition (placeholder).
 * Hiển thị sau khi đăng nhập thành công.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen() {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Trang chủ") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Chào mừng!",
                style = MaterialTheme.typography.headlineLarge
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(
                text = "Đăng nhập thành công. Bạn đang ở màn hình trang chủ.",
                style = MaterialTheme.typography.bodyLarge
            )
            
            Spacer(modifier = Modifier.height(32.dp))
            
            Text(
                text = "Đây là màn hình placeholder. Trong app thật, đây sẽ hiển thị nội dung chính của bạn.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
