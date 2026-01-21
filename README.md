# Android Login Demo - Clean Architecture + MVVM

## 📋 Tổng Quan Dự Án

Đây là project demo Android hoàn chỉnh minh họa **Clean Architecture** và **MVVM pattern** với Kotlin và Jetpack Compose. Project tập trung vào việc áp dụng **SOLID principles** một cách rõ ràng và chi tiết.

### Mục Tiêu Demo

- ✅ Luồng login đơn giản: LoginScreen → HomeScreen
- ✅ Login thành công với credentials: `abc` / `123`
- ✅ Login thất bại với credentials sai hoặc input không hợp lệ
- ✅ UI states rõ ràng: Idle, Loading, Success, Error
- ✅ Xử lý lỗi theo Clean Architecture: lỗi từ data/domain được map ra UI message
- ✅ Không có real network call (sử dụng FakeAuthApi)

### Tech Stack

- **Language:** Kotlin
- **UI:** Jetpack Compose + Material3
- **Architecture:** Clean Architecture (3 layers)
- **Pattern:** MVVM
- **Async:** Kotlin Coroutines + Flow
- **Navigation:** Navigation Compose
- **DI:** Manual Dependency Injection (không dùng Hilt để demo đơn giản)

---

## 🏗️ Kiến Trúc

### Clean Architecture - 3 Layers

Project được chia thành 3 lớp rõ ràng, mỗi lớp có trách nhiệm riêng biệt:

```
┌─────────────────────────────────────────────────────────────┐
│                    PRESENTATION LAYER                       │
│  (UI, ViewModel, Navigation, UI States)                     │
│  - LoginScreen, HomeScreen                                  │
│  - LoginViewModel                                           │
│  - LoginUiState                                             │
└────────────────────┬────────────────────────────────────────┘
                     │ depends on
                     ↓
┌─────────────────────────────────────────────────────────────┐
│                      DOMAIN LAYER                           │
│  (Business Logic, Use Cases, Models, Repository Interface)  │
│  - LoginUseCase                                             │
│  - AuthRepository (interface)                               │
│  - User, Result, DomainError                                │
└────────────────────↑────────────────────────────────────────┘
                     │ implements
                     │
┌─────────────────────────────────────────────────────────────┐
│                       DATA LAYER                            │
│  (API, DTOs, Repository Implementation, Mapper)             │
│  - AuthRepositoryImpl                                       │
│  - FakeAuthApi                                              │
│  - LoginRequestDto, LoginResponseDto                        │
│  - AuthMapper                                               │
└─────────────────────────────────────────────────────────────┘
```

### MVVM Pattern

Presentation layer sử dụng MVVM:

- **View** (Composable): Render UI, observe state từ ViewModel
- **ViewModel**: Giữ UI state (StateFlow), xử lý events, gọi UseCases
- **Model**: Domain models (User, Result, DomainError)

---

## 🔄 Luồng Dữ Liệu

### Login Flow (thành công)

```
User Input (LoginScreen)
    │
    │ onClick { viewModel.login(username, password) }
    ↓
LoginViewModel
    │
    │ 1. Set state = Loading
    │ 2. Call loginUseCase(username, password)
    ↓
LoginUseCase
    │
    │ 1. Validate input (not blank)
    │ 2. Call authRepository.login()
    ↓
AuthRepository (interface)
    │
    │ (implemented by AuthRepositoryImpl)
    ↓
AuthRepositoryImpl
    │
    │ 1. Create LoginRequestDto
    │ 2. Call authApi.login()
    │ 3. Map LoginResponseDto → User
    │ 4. Return Result.Success(user)
    ↓
FakeAuthApi
    │
    │ 1. Simulate network delay (1s)
    │ 2. Check credentials (abc/123)
    │ 3. Return LoginResponseDto or throw error
    ↓
[Data flows back up through layers]
    ↓
LoginViewModel
    │
    │ Set state = Success(user)
    ↓
LoginScreen
    │
    │ Observe state change
    │ Navigate to HomeScreen
    ↓
User sees HomeScreen
```

### Error Handling Flow

```
FakeAuthApi throws IllegalArgumentException
    ↓
AuthRepositoryImpl catches exception
    ↓
Maps to Result.Error(DomainError.AuthenticationError)
    ↓
LoginUseCase returns Result.Error
    ↓
LoginViewModel maps to LoginUiState.Error
    ↓
LoginScreen displays error message
```

---

## 🎯 Áp Dụng SOLID Principles

### S - Single Responsibility Principle

**"Một class chỉ nên có một lý do để thay đổi"**

✅ **Ví dụ trong project:**

- `LoginViewModel`: Chỉ quản lý UI state cho login screen
- `LoginUseCase`: Chỉ xử lý business logic cho login operation
- `FakeAuthApi`: Chỉ xử lý API calls
- `AuthMapper`: Chỉ chuyển đổi DTOs ↔ Domain models
- `LoginScreen`: Chỉ render UI, không có business logic

**Lợi ích:** Dễ maintain, test, và hiểu code.

---

### O - Open/Closed Principle

**"Open for extension, closed for modification"**

✅ **Ví dụ trong project:**

**Thay thế FakeAuthApi bằng RealAuthApi:**

```kotlin
// Chỉ cần thay đổi trong AppContainer.kt
class AppContainer {
    private val authApi: FakeAuthApi by lazy {
        FakeAuthApi()  // ← Thay dòng này
    }
    // Thành:
    // private val authApi: AuthApi by lazy {
    //     RealAuthApi()  // ← Chỉ cần implement interface AuthApi
    // }
    
    // ZERO changes trong domain, presentation layers!
}
```

**Sealed classes:** `Result<T>`, `DomainError`, `LoginUiState` đều closed for modification nhưng open for pattern matching.

**Lợi ích:** Dễ dàng thay đổi implementation mà không phá vỡ code hiện tại.

---

### L - Liskov Substitution Principle

**"Subtype phải có thể thay thế base type"**

✅ **Ví dụ trong project:**

- Bất kỳ implementation nào của `AuthRepository` đều có thể thay thế nhau:
  ```kotlin
  val repository: AuthRepository = AuthRepositoryImpl(api)
  // Or:
  val repository: AuthRepository = MockAuthRepository()
  // Or:
  val repository: AuthRepository = TestAuthRepository()
  ```

- Tất cả đều đảm bảo contract: `suspend fun login() -> Result<User>`

**Lợi ích:** Testability cao, dễ mock/fake cho testing.

---

### I - Interface Segregation Principle

**"Không nên ép client phụ thuộc vào interface mà nó không dùng"**

✅ **Ví dụ trong project:**

`AuthRepository` interface chỉ có method liên quan đến authentication:

```kotlin
interface AuthRepository {
    suspend fun login(username: String, password: String): Result<User>
    // Không có: getUserProfile(), updateSettings(), etc.
}
```

Nếu cần thêm chức năng khác (profile, settings), tạo interface riêng:
- `ProfileRepository`
- `SettingsRepository`

**Lợi ích:** Interfaces nhỏ gọn, focused, dễ implement và test.

---

### D - Dependency Inversion Principle

**"High-level modules không nên phụ thuộc vào low-level modules. Cả hai nên phụ thuộc vào abstractions."**

✅ **Ví dụ trong project (QUAN TRỌNG NHẤT):**

**Dependency Graph:**
```
LoginViewModel ──depends on──> LoginUseCase
                                    │
                                    │ depends on
                                    ↓
                              AuthRepository (INTERFACE)
                                    ↑
                                    │ implements
                                    │
                             AuthRepositoryImpl
                                    │
                                    │ depends on
                                    ↓
                                FakeAuthApi
```

**Key Points:**
- `LoginViewModel` (high-level) không biết về `AuthRepositoryImpl` (low-level)
- `LoginUseCase` chỉ biết về `AuthRepository` interface
- Domain layer định nghĩa interface, Data layer implement
- **Dependency arrow chỉ từ ngoài vào trong**: Data → Domain ← Presentation

**Code example:**
```kotlin
// Domain layer (core)
interface AuthRepository {  // ← Abstraction
    suspend fun login(...): Result<User>
}

// Data layer (outer)
class AuthRepositoryImpl(  // ← Implementation
    private val authApi: FakeAuthApi
) : AuthRepository { ... }

// Domain layer use case
class LoginUseCase(
    private val authRepository: AuthRepository  // ← Depends on abstraction!
) { ... }
```

**Lợi ích:**
- Domain layer độc lập, không phụ thuộc framework
- Dễ thay data source (FakeApi → RealApi → Database)
- Testability cực cao (inject mock repository)

---

## 📁 Cấu Trúc Thư Mục

```
DemoClean/
├── app/
│   ├── build.gradle.kts           # App-level build config
│   └── src/main/
│       ├── AndroidManifest.xml    # App manifest
│       └── java/com/demo/clean/
│           │
│           ├── DemoCleanApp.kt    # Application class
│           ├── MainActivity.kt    # Single activity
│           │
│           ├── data/              # DATA LAYER
│           │   ├── dto/
│           │   │   ├── LoginRequestDto.kt
│           │   │   └── LoginResponseDto.kt
│           │   ├── datasource/
│           │   │   └── FakeAuthApi.kt          # Fake API
│           │   ├── mapper/
│           │   │   └── AuthMapper.kt           # DTO ↔ Domain
│           │   └── repository/
│           │       └── AuthRepositoryImpl.kt   # Repository impl
│           │
│           ├── domain/            # DOMAIN LAYER (Core)
│           │   ├── model/
│           │   │   ├── User.kt                 # Domain model
│           │   │   ├── Result.kt               # Result wrapper
│           │   │   └── DomainError.kt          # Error types
│           │   ├── repository/
│           │   │   └── AuthRepository.kt       # Repository interface
│           │   └── usecase/
│           │       └── LoginUseCase.kt         # Business logic
│           │
│           ├── presentation/      # PRESENTATION LAYER
│           │   ├── login/
│           │   │   ├── LoginScreen.kt          # Compose UI
│           │   │   ├── LoginViewModel.kt       # State management
│           │   │   └── LoginUiState.kt         # UI states
│           │   ├── home/
│           │   │   └── HomeScreen.kt           # Placeholder
│           │   └── navigation/
│           │       ├── NavGraph.kt             # Navigation setup
│           │       └── Screen.kt               # Screen routes
│           │
│           └── di/                # DEPENDENCY INJECTION
│               └── AppContainer.kt             # Manual DI
│
├── build.gradle.kts               # Project-level build config
├── settings.gradle.kts            # Project settings
└── README.md                      # This file
```

### Package Organization

- **data**: Outer layer - handles data sources (API, database)
- **domain**: Core layer - business logic, independent of frameworks
- **presentation**: UI layer - screens, ViewModels, navigation
- **di**: Dependency injection setup

---

## 🚀 Hướng Dẫn Chạy Project

### Prerequisites

- Android Studio Hedgehog (2023.1.1) hoặc mới hơn
- JDK 8 hoặc mới hơn
- Android SDK 34
- Kotlin 1.9.0+

### Steps

1. **Clone/Copy project vào máy**

2. **Mở project trong Android Studio:**
   ```
   File → Open → chọn folder DemoClean
   ```

3. **Gradle Sync:**
   ```
   Android Studio sẽ tự động sync.
   Hoặc: File → Sync Project with Gradle Files
   ```

4. **Build project:**
   ```
   Build → Make Project
   Hoặc: Ctrl+F9 (Windows/Linux) / Cmd+F9 (Mac)
   ```

5. **Chạy app:**
   ```
   Run → Run 'app'
   Hoặc: Shift+F10 (Windows/Linux) / Ctrl+R (Mac)
   ```

6. **Test login:**
   - Username: `abc`
   - Password: `123`
   - Click "Login" → Loading 1s → Navigate to Home screen

### Các Test Cases

✅ **Success case:**
- Input: `abc` / `123`
- Expected: Loading → Success → Navigate to Home

❌ **Validation errors:**
- Empty username → Error: "Username is required"
- Empty password → Error: "Password is required"
- Both empty → Error: "Username and password are required"

❌ **Authentication error:**
- Wrong credentials → Loading 1s → Error: "Invalid username or password"

---

## 🔧 Hướng Dẫn Mở Rộng

### 1. Thay FakeAuthApi bằng Real API

**Bước 1:** Tạo interface AuthApi

```kotlin
// data/datasource/AuthApi.kt
interface AuthApi {
    suspend fun login(request: LoginRequestDto): LoginResponseDto
}
```

**Bước 2:** Implement với Retrofit

```kotlin
// data/datasource/RetrofitAuthApi.kt
class RetrofitAuthApi(private val retrofit: Retrofit) : AuthApi {
    private val service = retrofit.create(AuthApiService::class.java)
    
    override suspend fun login(request: LoginRequestDto): LoginResponseDto {
        return service.login(request)
    }
}

interface AuthApiService {
    @POST("/auth/login")
    suspend fun login(@Body request: LoginRequestDto): LoginResponseDto
}
```

**Bước 3:** Update AppContainer

```kotlin
// di/AppContainer.kt
class AppContainer {
    private val authApi: AuthApi by lazy {
        RetrofitAuthApi(retrofit)  // ← Changed!
    }
    // Phần còn lại KHÔNG thay đổi!
}
```

**Bước 4:** Add dependencies trong `app/build.gradle.kts`

```kotlin
implementation("com.squareup.retrofit2:retrofit:2.9.0")
implementation("com.squareup.retrofit2:converter-gson:2.9.0")
```

**Bước 5:** Add Internet permission trong AndroidManifest.xml

```xml
<uses-permission android:name="android.permission.INTERNET" />
```

✅ **ZERO changes** trong domain và presentation layers!

---

### 2. Thêm Logout Functionality

**Domain layer:**

```kotlin
// domain/repository/AuthRepository.kt
interface AuthRepository {
    suspend fun login(...): Result<User>
    suspend fun logout(): Result<Unit>  // ← New
}

// domain/usecase/LogoutUseCase.kt
class LogoutUseCase(private val authRepository: AuthRepository) {
    suspend operator fun invoke(): Result<Unit> {
        return authRepository.logout()
    }
}
```

**Data layer:**

```kotlin
// data/repository/AuthRepositoryImpl.kt
override suspend fun logout(): Result<Unit> {
    return try {
        authApi.logout()
        // Clear local token storage
        Result.Success(Unit)
    } catch (e: Exception) {
        Result.Error(DomainError.UnknownError(e.message))
    }
}
```

**Presentation:**

```kotlin
// presentation/home/HomeViewModel.kt
fun logout() {
    viewModelScope.launch {
        logoutUseCase()
        // Navigate back to login
    }
}
```

---

### 3. Thêm Remember Me Functionality

**Domain:**

```kotlin
// domain/repository/AuthRepository.kt
suspend fun saveSession(user: User, token: String)
suspend fun getSavedSession(): User?
suspend fun clearSession()
```

**Data layer sử dụng DataStore:**

```kotlin
// data/datasource/SessionManager.kt
class SessionManager(private val dataStore: DataStore<Preferences>) {
    suspend fun saveSession(user: User, token: String) { ... }
    suspend fun getSession(): User? { ... }
}
```

**Presentation:**

```kotlin
// presentation/login/LoginViewModel.kt
fun login(username: String, password: String, rememberMe: Boolean) {
    viewModelScope.launch {
        val result = loginUseCase(username, password)
        if (result is Result.Success && rememberMe) {
            authRepository.saveSession(result.data, token)
        }
    }
}
```

---

### 4. Migrate sang Hilt (Dependency Injection)

**Bước 1:** Add Hilt dependencies

```kotlin
// project-level build.gradle.kts
id("com.google.dagger.hilt.android") version "2.48" apply false

// app-level build.gradle.kts
id("com.google.dagger.hilt.android")
kapt("com.google.dagger.hilt.compiler")
```

**Bước 2:** Tạo Hilt modules

```kotlin
@Module
@InstallIn(SingletonComponent::class)
object DataModule {
    @Provides
    @Singleton
    fun provideAuthApi(): FakeAuthApi = FakeAuthApi()
    
    @Provides
    @Singleton
    fun provideAuthRepository(api: FakeAuthApi): AuthRepository =
        AuthRepositoryImpl(api)
}

@Module
@InstallIn(ViewModelComponent::class)
object DomainModule {
    @Provides
    fun provideLoginUseCase(repository: AuthRepository): LoginUseCase =
        LoginUseCase(repository)
}
```

**Bước 3:** Annotate ViewModel

```kotlin
@HiltViewModel
class LoginViewModel @Inject constructor(
    private val loginUseCase: LoginUseCase
) : ViewModel() { ... }
```

**Bước 4:** Update Application

```kotlin
@HiltAndroidApp
class DemoCleanApp : Application()
```

**Bước 5:** Update MainActivity

```kotlin
@AndroidEntryPoint
class MainActivity : ComponentActivity() { ... }
```

---

## 📚 Key Learnings

### 1. Clean Architecture Benefits

✅ **Testability:** Mỗi layer có thể test riêng biệt  
✅ **Maintainability:** Thay đổi một layer không ảnh hưởng layers khác  
✅ **Scalability:** Dễ thêm features mới  
✅ **Flexibility:** Dễ thay đổi frameworks (Compose → XML, Retrofit → Ktor)

### 2. MVVM với Compose

✅ **Reactive UI:** UI tự động update khi state thay đổi  
✅ **Separation of Concerns:** View chỉ render, ViewModel quản lý logic  
✅ **Lifecycle-aware:** StateFlow survive configuration changes

### 3. SOLID trong Practice

✅ **DIP là nền tảng** của Clean Architecture  
✅ **SRP giúp code** dễ đọc và maintain  
✅ **OCP cho phép** extend mà không modify  
✅ **ISP giữ interfaces** nhỏ gọn và focused

---

## 🎓 Tài Liệu Tham Khảo

- [Clean Architecture by Uncle Bob](https://blog.cleancoder.com/uncle-bob/2012/08/13/the-clean-architecture.html)
- [Android Architecture Guide](https://developer.android.com/topic/architecture)
- [Jetpack Compose Documentation](https://developer.android.com/jetpack/compose)
- [Kotlin Coroutines Guide](https://kotlinlang.org/docs/coroutines-guide.html)
- [SOLID Principles](https://en.wikipedia.org/wiki/SOLID)

---

## 📝 Notes

- ✅ Project build và chạy được ngay (tested)
- ✅ Tất cả files có comments chi tiết
- ✅ SOLID principles được giải thích trong code comments
- ✅ Không cần unit tests (theo yêu cầu)
- ✅ Không có real network calls
- ✅ Manual DI để giữ demo đơn giản

---

**Created by:** Mobi - Senior Android Developer  
**Architecture:** Clean Architecture + MVVM  
**Principles:** SOLID  
**Tech:** Kotlin + Jetpack Compose
