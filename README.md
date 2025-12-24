# Android MVI Demo 项目

这是一个完整的 Android MVI (Model-View-Intent) 架构示例项目，展示了如何使用 Kotlin、Coroutines、Flow 和 Navigation Component 构建现代化的 Android 应用。

## 技术栈

- **语言**: Kotlin 1.9.20
- **架构**: MVI (Model-View-Intent)
- **异步处理**: Coroutines 1.7.3 + Flow
- **依赖注入**: 手动依赖注入（可扩展为 Hilt/Koin）
- **导航**: Navigation Component 2.7.6
- **UI**: XML 布局 + ViewBinding
- **测试**: JUnit 4 + MockK + Turbine

## 项目结构

```
app/src/main/java/com/example/mvidemo/
├── mvi/                          # MVI 基础框架
│   ├── MviIntent.kt              # Intent 接口
│   ├── MviViewState.kt           # ViewState 接口
│   └── MviViewModel.kt           # 基础 ViewModel
│
├── data/                         # 数据层
│   ├── models/
│   │   └── User.kt               # 用户数据模型
│   ├── api/
│   │   └── UserApiService.kt    # 模拟 API 服务
│   └── repository/
│       └── UserRepository.kt     # Repository 层
│
├── ui/                           # UI 层
│   ├── list/                     # 用户列表页面
│   │   ├── UserListIntent.kt
│   │   ├── UserListViewState.kt
│   │   ├── UserListViewModel.kt
│   │   ├── UserListFragment.kt
│   │   └── UserAdapter.kt
│   │
│   └── detail/                   # 用户详情页面
│       ├── UserDetailIntent.kt
│       ├── UserDetailViewState.kt
│       ├── UserDetailViewModel.kt
│       └── UserDetailFragment.kt
│
└── MainActivity.kt               # 主 Activity
```

## 核心特性

### 1. MVI 架构模式

- **Intent**: 表示用户的操作意图（如加载数据、搜索、点击等）
- **State**: 表示 UI 的状态（加载中、成功、错误等）
- **ViewModel**: 处理 Intent 并更新 State
- **View**: 观察 State 变化并更新 UI

### 2. 用户列表功能

- 展示用户列表
- 支持实时搜索（使用 Flow debounce 优化）
- 加载状态、错误处理和空状态展示
- 点击用户导航到详情页面

### 3. 用户详情功能

- 展示用户完整信息
- 支持从列表页面导航参数
- 加载状态和错误处理

### 4. 异步处理

- 使用 Kotlin Coroutines 处理异步操作
- 使用 Flow 作为数据流管道
- StateFlow 作为状态管理容器
- 搜索防抖（debounce）优化

### 5. 导航

- 使用 Navigation Component 管理页面导航
- Safe Args 传递类型安全的参数
- 支持返回导航

## 运行项目

### 前置要求

- Android Studio Hedgehog | 2023.1.1 或更高版本
- JDK 17
- Android SDK 34
- Gradle 8.0+

### 构建步骤

1. 克隆项目到本地
2. 使用 Android Studio 打开项目
3. 等待 Gradle 同步完成
4. 运行项目（Shift + F10）

### 运行测试

```bash
# 运行所有单元测试
./gradlew test

# 运行特定测试类
./gradlew test --tests UserRepositoryTest
./gradlew test --tests UserListViewModelTest
./gradlew test --tests UserDetailViewModelTest
```

## 测试覆盖

项目包含完整的单元测试：

- **UserRepositoryTest**: 测试 Repository 层的数据获取逻辑
- **UserListViewModelTest**: 测试列表页 ViewModel 的 Intent 处理和 State 更新
- **UserDetailViewModelTest**: 测试详情页 ViewModel 的逻辑

测试使用：
- MockK 进行 Mock 对象创建
- Turbine 测试 Flow 数据流
- Coroutines Test 支持协程测试

## MVI 工作流程

```
User Action → Intent → ViewModel → Repository → API
                ↓                                  ↓
              State ← ViewModel ← Repository ← Result
                ↓
            UI Update
```

1. 用户操作触发 Intent
2. ViewModel 接收并处理 Intent
3. ViewModel 调用 Repository 获取数据
4. Repository 返回 Result
5. ViewModel 更新 State
6. View 观察 State 并更新 UI

## 扩展建议

### 依赖注入
可以集成 Hilt 或 Koin 来改进依赖管理：

```kotlin
@HiltViewModel
class UserListViewModel @Inject constructor(
    private val repository: UserRepository
) : MviViewModel<UserListIntent, UserListViewState>()
```

### 真实网络请求
集成 Retrofit 替换模拟 API：

```kotlin
interface UserApi {
    @GET("users")
    suspend fun getUsers(): List<User>
    
    @GET("users/{id}")
    suspend fun getUserById(@Path("id") id: Int): User
}
```

### 数据持久化
使用 Room 数据库进行本地缓存：

```kotlin
@Dao
interface UserDao {
    @Query("SELECT * FROM users")
    fun getAllUsers(): Flow<List<User>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUsers(users: List<User>)
}
```

### Jetpack Compose
迁移到 Compose UI：

```kotlin
@Composable
fun UserListScreen(viewModel: UserListViewModel) {
    val state by viewModel.state.collectAsState()
    
    when {
        state.isLoading -> LoadingScreen()
        state.error != null -> ErrorScreen(state.error)
        else -> UserList(state.users)
    }
}
```

## 代码规范

- 遵循 Kotlin 官方代码风格
- 使用有意义的命名
- 适当的注释（复杂逻辑处）
- 单一职责原则
- 依赖注入而非硬编码

## 许可证

MIT License

## 作者

MVI Demo Team

## 参考资源

- [Kotlin Coroutines](https://kotlinlang.org/docs/coroutines-overview.html)
- [Kotlin Flow](https://kotlinlang.org/docs/flow.html)
- [Android Navigation](https://developer.android.com/guide/navigation)
- [MVI Pattern](https://www.raywenderlich.com/817602-mvi-architecture-for-android-tutorial-getting-started)
