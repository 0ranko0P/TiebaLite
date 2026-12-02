# 根导航迁移到 miuix-nav NavDisplay

> 目的：用官方 `NavTransitions.expansion()` + `navTransitionSource` 替换当前「应用自己记录卡片矩形」的展开实现，
> 让帖子页的转场由 miuix-nav 运行时真实录制来源组件并展开。
>
> 本文档是实施计划，不是已完成记录。阶段状态见 §4。

---

## 1. 背景

当前帖子页转场有两条历史实现：

1. **逐元素一镜到底**（已停用）：`SharedTransitionLayout` + `Modifier.sharedBounds`，头像/标题/图片各自飞行。
2. **容器展开**（当前）：`ThreadExpansionFrame` 读 `ThreadCardBounds` 记录的卡片矩形，
   自行做 `scale/translate/clip` 动画。

第 2 条能在不改导航的前提下接近官方效果，但**来源矩形是应用自己记的**，不是官方
`navTransitionSource` 录制的层级，因此：

- 无法获得官方的轮廓变形（`NavOutlineMorph`）与真实容器色采样；
- 无法获得官方的连续深度驱动、预测式返回、`scrimFraction` 曲线；
- 分栏/多入口场景需要自维护 key，容易和宿主状态不同步。

迁移到 `NavDisplay` 是消除这些差异的唯一途径。

---

## 2. 现状盘点

### 2.1 量化

| 项目 | 数量 | 说明 |
| :-- | --: | :-- |
| 引用 `NavController` 类型的文件 | **43** | 页面签名普遍为 `navigator: NavController` |
| 路由声明（`composable` / `animatedComposable`） | **39** | 集中在 `RootNavGraph.kt` |
| 导航写入调用 | **94** | `navigate` 30 + `navigateDebounced` 64 |
| 其它 NavController API 调用 | **40** | `navigateUp` / `popBackStack` / `currentBackStackEntry` 等 |
| `hiltViewModel()` | **31** | 依赖 per-entry `ViewModelStoreOwner` |
| `toRoute<Destination...>()` | **23** | 其中 **11 处在 ViewModel 内** |
| 深链接 `navDeepLink` | **5** | history / notifications / forum / threadstore / search |
| 导航宿主 | **4** | 见 §2.2 |

### 2.2 导航宿主（4 个）

| 宿主 | 位置 | 说明 |
| :-- | :-- | :-- |
| 主宿主 | `RootNavGraph.kt` `NavHost(navController, graph)` | 全屏主链路 |
| 分栏右栏 | `RootNavGraph.kt` `NavHost(paneController, ...)` | `paneController = rememberNavController()`，起始页 `DetailRoot` |
| 帖子独立窗口 | `thread/ThreadActivity.kt` | 空根起图 + 立即压入帖子；`addOnDestinationChangedListener` 监听空根来 `finish()` |
| 底栏内嵌 | `main/MainPage.kt` `NavHost(nestedNavController, ...)` | `saveState = true` 的标签页返回栈 |

### 2.3 已存在的适配层

- `ui/common/NavTransitions.kt`：已把 `NavTransitions.MiuixDefault` 移植为 `DefaultTransitions`，
  并新增 `ExpansionTransitions`（`initialScale = 0.85f`、`dimAmount = 0.5f`、`NavSettleEasing` 500ms）。
- `ui/common/SharedTransition.kt`：`sharedThreadCard` 目前记录卡片窗口矩形到 `ThreadCardBounds`，
  不再挂共享元素、也不再挂 ITGSA SharedView Kit。
- `ui/page/RootNavGraph.kt`：`ThreadExpansionFrame(threadId)` 用记录的矩形做展开动画（**临时实现**）。
- `ui/common/AppNavigator.kt`：导航抽象接口 + `NavControllerAppNavigator` 适配器。

---

## 3. 关键差异与难点

### 3.1 ViewModel 拿不到路由参数（最大隐藏成本）

当前 11 个 ViewModel 通过 androidx 注入的 `SavedStateHandle` 读取参数：

```kotlin
private val params = savedStateHandle.toRoute<Destination.Thread>()
```

`toRoute` 是 `androidx.navigation` 的扩展，依赖 `NavBackStackEntry` 预先填充的序列化参数。
miuix-nav 只提供 per-entry `ViewModelStoreOwner`（`NavEntryViewModel.kt`，Hilt 因此可用），
**不提供 `toRoute` 参数注入**。

因此迁移必须先把参数注入改为显式传递，二选一：

- **A（推荐）**：ViewModel 构造参数显式接收路由字段，用 `CreationExtras` + 自定义工厂注入；
- **B**：在 entry 内把路由写进一个自建 `SavedStateHandle` 并 `provide` 给 `hiltViewModel()`。

> 影响文件（ViewModel 侧 11 个）：
> `ThreadViewModel`、`ForumViewModel`、`ForumDetailViewModel`、`ForumRuleDetailViewModel`、
> `ForumSearchPostViewModel`、`SubPostsViewModel`、`TopicDetailViewModel`、`UserProfileViewModel`、
> `FollowListViewModel`、`FansListViewModel`、`ReplyViewModel`。

### 3.2 页面签名

39 条路由的承载页面大多以 `navigator: NavController` 为参数。切换宿主前必须统一为
`AppNavigator`（已在 `ui/common/AppNavigator.kt` 定义）。

**实测补充（批次 1-1 发现）**：

- 导航抽象层必须接受 `Any` 路由——设置子图用另一套 `SettingsDestination` 层级，
  且调用点写的是命名参数 `navigate(route = ...)`，接口参数名必须是 `route`。
- `LocalNavController` 被 **26+ 个文件**消费（含 `PbContentRender` / `PbContentText` 等内容渲染器），
  迁移时需同步引入 `LocalAppNavigator`，否则内容层无法脱离 `NavController`。
- 工具函数也会传染宿主类型：`launchUrl(context, navigator, url)` 已拆成 `AppNavigator` 主实现 +
  `NavController` 薄重载；`TiebaUtil.reportPost` 直接改为 `AppNavigator`。
- `createThreadClickListeners` 原本要求 `(Destination, NavOptions?, Navigator.Extras?) -> Unit`
  （androidx `navigate` 的完整签名），已收窄为 `(Destination) -> Unit`，否则 `navigator::navigate` 无法匹配。
- 结果通道改为非泛型：`AppNavigator.consumeResult(key): Any?`，调用点用 `as? ThreadResult` 还原——
  泛型版本需要 `reified`，接口无法声明。

### 3.3 分栏与 Kit

- 分栏右栏是**第二个独立宿主**，共用 `buildRootNavGraph`，需各自迁移。
- `LocalSharedElementsEnabled` 在分栏子树里被置 `false`，迁移后语义要保留（分栏内不做展开）。
- ITGSA SharedView Kit（`tryLaunchWithKit` / `LocalThreadKitWindow`）与 Expansion 会抢同一段导航，
  帖子卡片侧已停用；迁移时确认 `ThreadActivity` 的 `LocalThreadKitWindow provides true` 是否需要同步调整。

### 3.4 其它

| 项 | 处理 |
| :-- | :-- |
| `plainTransition` 路由参数 | 迁移后无意义（Expansion 不需要卡片来源），删除字段与相关分支 |
| `Destination.DetailRoot` | 仅作分栏空根，保留为 `NavKey` 即可 |
| `ThreadExpansionFrame` | 阶段 4 完成后整体删除 |
| `ThreadCardBounds` | 同上，改由 `navTransitionSource` 录制 |
| `SharedTransitionLayout` | 帖子页**内部**共享元素仍需要，保留；仅移除卡片→页面那一层 |
| 预测式返回 | 当前应用禁用了，迁移后如启用需回归 `scrimFraction` 与手势 |

---

## 4. 已完成

- [x] 引入 `top.yukonga.miuix.kmp:miuix-nav:0.9.5-e2336c65-SNAPSHOT`
      （`gradle/libs.versions.toml`、`app/build.gradle.kts`）。
- [x] `Destination` 实现 `NavKey`（`Destination.kt`）。
- [x] 定义 `AppNavigator` 接口与 `NavControllerAppNavigator` 适配器。

---

## 5. 迁移步骤

### 阶段 1：页面签名迁移到 `AppNavigator`

**做法**（按页面分批，每批 ≤ 8 个文件）：

1. 参数由 `navigator: NavController` 改为 `navigator: AppNavigator`；
2. `navController.navigate(x)` → `navigator.navigate(x)`；
3. `navigateDebounced(x)` 保留原语义，改为 `AppNavigator` 的扩展；
4. `navigateUp()` → `navigator.navigateUp()`；
5. 仍需要 `NavController` 专有能力的页面（读 `currentBackStackEntry`、注册监听）先跳过，
   放到阶段 3 一起处理。

**分批建议**（自底向上，先叶子页后容器页）：

| 批次 | 页面 |
| :-- | :-- |
| 1-1 | 设置类：`WorkInfo / LogViewer / StickyHeader / Privacy / More / Habit / BlockSettings / BlockList / UI / AccountManage / About` |
| 1-1 ✅ | 已迁移：`BlockSettingsPage / MoreSettingsPage / AccountManagePage / UISettingsPage`（边界适配：`SettingsNavGraph`、`TabletSettingsScreen`） |
| 1-2 ✅ | 已迁移：`UserProfilePage / FollowListPage / FansListPage / LoginPage`（新增 `LocalAppNavigator` 与 `ProvideNavigator(AppNavigator)` 桥接） |
| 1-3 ✅ | 已迁移：`HotTopicList / TopicDetail / SubPosts / History / ThreadStore / Search / ForumSearchPost / WebView` |
| 1-4 ✅ | 已迁移：`ForumPage / ThreadPage` 及全部内容渲染器（`ThreadContent / PbContentText / PbContentRender`） |
| 1-2 | 用户类：`UserProfile / FollowList / FansList / EditProfile / Login` |
| 1-3 | 内容类：`HotTopicList / HotTopicDetail / SubPosts / History / ThreadStore / Search / ForumSearchPost / WebView / CopyText / Reply` |
| 1-4 | 容器类：`Forum / Thread / Main` |

**验收**：`:app:compileDebugKotlin` 通过 + `:app:testDebugUnitTest` 通过。

**回滚**：每批独立提交范围，回退该批文件即可（此时宿主仍是 `NavHost`，行为不变）。

---

### 阶段 2：`NavDisplayAppNavigator`

新增基于 `NavBackStack` 的实现：

```kotlin
class NavDisplayAppNavigator(
    private val backStack: NavBackStack,
    private val onExit: () -> Unit,
) : AppNavigator {
    override val canGoBack: Boolean get() = backStack.size > 1

    override fun navigate(destination: Destination) {
        // 防重入：与 navigateDebounced 的语义对齐
        if (backStack.lastOrNull() == destination) return
        backStack.add(destination)
    }

    override fun navigateUp(): Boolean {
        if (backStack.size <= 1) { onExit(); return false }
        backStack.removeAt(backStack.lastIndex)
        return true
    }

    override fun popToRoot() {
        while (backStack.size > 1) backStack.removeAt(backStack.lastIndex)
    }
}
```

**验收**：单独编译通过；不接线。

---

### 阶段 3：宿主切换（4 个）

#### 3.1 主宿主

```kotlin
val backStack = rememberNavBackStack<Destination>(Destination.Main)
val navigator = remember(backStack) { NavDisplayAppNavigator(backStack) { activity.finish() } }

NavDisplay(
    backStack = backStack,
    onBack = { navigator.navigateUp() },
    transition = NavTransitions.MiuixDefault,
    effects = NavDisplayEffects(dimAmount = 0.5f),
) {
    entry<Destination.Main> { MainPage(navigator) }
    entry<Destination.Thread>(transition = NavTransitions.expansion(
        containerColor = MiuixTheme.colorScheme.surface,
    )) { route -> ThreadPage(route.threadId, route.postId, route.from, navigator, vm) }
    // …其余 37 条
}
```

注意：

- `rememberNavBackStack<Destination>(...)` 必须显式传**超类型**，否则序列化恢复失败；
- 深链接 5 处需改为启动参数解析后 `backStack.add(...)`（`NavDisplay` 无 `navDeepLink`）；
- `LocalThreadOpener`、`PaneController` 语义按原逻辑重建在 `NavDisplay` 外层。

#### 3.2 分栏宿主

用第二个 `rememberNavBackStack<Destination>(Destination.DetailRoot)` + `NavDisplay`，
转场改为 `fadeIn/fadeOut(180ms)` 等价实现（`NavTransitions.None` + `alpha` 自绘，或直接 `None`）。

#### 3.3 `ThreadActivity`

监听空根的逻辑改为观察 `backStack.size`：空栈时 `finish()`。

#### 3.4 `MainPage` 内嵌宿主

迁移为 `NavDisplay` + 独立 `backStack`，`saveState` 语义用「切标签时保留各自栈」手动实现。

**验收**：

- 冷启动 → 各标签切换 → 进吧 → 进帖 → 返回，全链路无崩溃；
- 深链接 5 条可直达；
- 分栏进帖/返回正常；
- 帖子独立窗口能自开自关。

---

### 阶段 4：Expansion 接线（本阶段的真正目标）

在来源卡片上挂 `navTransitionSource`：

```kotlin
Modifier
    .padding(...)                    // 必须最先：来源轮廓要包含 padding
    .navTransitionSource(
        route = Destination.Thread(...),
        containerColor = MiuixTheme.colorScheme.surfaceContainer,
        cornerRadius = 16.dp,        // 卡片自身圆角
        sourceKey = "thread-${threadId}",  // 列表可能重建入口时需要稳定键
    )
    .background(...)                 // 背景/裁剪必须在 navTransitionSource 之后
```

同时：

1. 删除 `ThreadExpansionFrame`、`ThreadCardBounds`、`SharedTransition.kt` 中为展开服务的代码；
2. 删除 `plainTransition` 字段与分支；
3. 目标页绘制**与容器色一致的不透明背景**（否则 Expansion 退回 `MiuixDefault`）；
4. 宿主 `NavDisplayEffects.cornerClipRadius` 传平台屏幕圆角（`NavSystemCornerRadius`），
   满足官方「最终运动帧圆角」要求。

**验收**：

- 从列表卡片进入帖子页，运动帧从**该卡片轮廓**长到全屏；
- 返回时缩回同一卡片；卡片已滚出屏幕时退化为居中缩小淡出（官方行为）；
- 分栏内不做展开（`LocalSharedElementsEnabled == false` 的子树不挂 source）。

---

### 阶段 5：清理

- 删除 `AndroidManifest` 之外的 `androidx.navigation` 依赖；
- 删除 `RootNavGraph.kt` 的 `animatedComposable` 适配层、`createGraph`、`navDeepLink`；
- 删除 `AppNavigator` 的 `NavControllerAppNavigator`；
- 移除 `ui/common/NavTransitions.kt` 中移植版本的 `DefaultTransitions / ExpansionTransitions`
  （官方运行时已内置），保留 `ExpansionTransitions` 之外仍在用的曲线代码；
- 全量回归 + 出包。

---

## 5.5 规范对齐（miuix-nav 文档强制要求）

以下几条直接来自 `docs/zh_CN/guide/miuix-nav.md`，迁移时必须照做，不得自造语义：

1. **用库自带的 `NavController`**
   `rememberNavBackStack` 返回 `NavBackStack`（即 `SnapshotStateList<NavKey>`），可直接 `add` /
   `removeLastOrNull`，也可包装为 `top.yukonga.miuix.kmp.nav.core.NavController(backStack)` 以使用
   `push` / `pop` / `replace` / `popUntil`。
   → 应用侧 `AppNavigator` 在 NavDisplay 下**委托给该 NavController**，不自行实现栈规则。

2. **push 必须幂等 + 路由值全栈唯一**
   同一路由值重复入栈会被拒绝；连点防抖是应用层职责。
   → `navigate(route)` 在 key 已存在时跳过。注意本项目存在「同一个吧/同一搜索页再次进入」的场景，
   需要的实例要给唯一值或派生 `contentKey`。

3. **可保存状态按 `contentKey` 作用域**
   默认 `contentKey` 是路由值；重复路由要用 `entry<T>(contentKey = { … })` 派生。

4. **没有内置结果通道**
   `navController.navigateForResult` / `setResult` 不存在。当前 `NavigatorProvider` 里基于
   `previousBackStackEntry.savedStateHandle` 的 `setResult` / `consumeResult` 必须替换为
   文档推荐的「栈旁按 `requestKey` 寻址的总线」（`MutableSharedFlow(replay = 1)` 或带缓冲 Channel）。

5. **条目生命周期**
   每个 entry 独立 `LifecycleOwner` + `ViewModelStoreOwner`；`hiltViewModel()` 可用。
   但 `SavedStateHandle.toRoute<T>()` 是 androidx 专有注入，miuix-nav 不提供，参数需显式化（见 §3.1）。

6. **嵌套 display 与分栏**
   - 详情窗格需要占位根路由（本项目已有 `Destination.DetailRoot`）；
   - 形态切换（单栏 ↔ 分栏）要保状态，应使用 app 级 `movableContentOf` 移动**整个 `NavDisplay`**，
     而不是迁移 key（saveable/ViewModel 作用域按 display 隔离）。

7. **不做 KSP/注解路由**，统一 `entry<T> { }` DSL 注册。

---

## 5.6 阶段 1 回归与修复记录

阶段 1 首次出包后线上崩溃：`IllegalStateException: No AppNavigator is available`。

- **原因**：内容渲染器已改读 `LocalAppNavigator`，但 `MainNavGraph` 走的是裸
  `CompositionLocalProvider(LocalNavController provides …)`，只发布了旧 local。
- **修复**：
  1. `MainNavGraph` 同时发布 `LocalAppNavigator`；
  2. `LocalAppNavigator` 默认值改为 `null`，新增 `currentAppNavigator` 访问器，缺失时自动
     桥接 `LocalNavController`——任何只发布旧 local 的子树都不会再硬崩；
  3. 所有读取点改为 `currentAppNavigator`。
- **教训**：迁移期间局部 Provider 必须成对发布；新增 CompositionLocal 时要全局检查
  `CompositionLocalProvider` 的裸调用点，而不只是自己写的包装函数。

---

## 5.7 阶段 3 硬阻塞：ViewModel 路由参数

阶段 3 交换宿主后，下列 11 个 ViewModel 会立刻失效，必须先改造：

```
TopicDetailViewModel   ForumViewModel        ReplyViewModel
ForumDetailViewModel   ForumRuleDetailViewModel
SubPostsViewModel      ForumSearchPostViewModel
ThreadViewModel        UserProfileViewModel
FansListViewModel      FollowListViewModel
```

它们都写成：

```kotlin
private val params = savedStateHandle.toRoute<Destination.Thread>()
```

`toRoute` 是 androidx 专有的 SavedStateHandle 参数注入。miuix-nav 只提供 per-entry
`ViewModelStoreOwner`（Hilt 可用），**不会把路由参数写进 SavedStateHandle**，因此这条路必须换掉。

**推荐方案（已在本仓库验证可行）**：`@AssistedInject` + `@Assisted` 路由参数 +
`@AssistedFactory`，调用点用 **Hilt 的双泛型重载**传入路由：

```kotlin
viewModel: ThreadViewModel = hiltViewModel<ThreadViewModel, ThreadViewModel.Factory>(
    key = threadId.toString()
) { it.create(route) }
```

这与仓库里既有的 `ForumThreadListViewModel` / `UserThreadViewModel` / `UserPostViewModel` /
`GeneralTabListViewModel` / `NotificationsListViewModel` 是同一套写法，可照抄。

> **已验证的失败路径**：把 `@AssistedFactory` 暴露到 `@EntryPoint` 再从
> `EntryPointAccessors` 取出来会触发 Hilt 报错
> 「Injection of an assisted factory for Hilt ViewModel is prohibited」。
> 必须走 `hiltViewModel<VM, Factory> { it.create(...) }`，让 Hilt 自己组装 ViewModel。

这样：

- 参数在构造期就确定，不依赖宿主注入；
- 与 androidx 宿主和 NavDisplay 宿主都能共存（迁移期可先是 androidx，后切 NavDisplay）；
- 不引入全局 "current route" 之类有竞态的 holder。

**为什么不选其它办法**：`toRoute` 依赖 `NavBackStackEntry` 预先填好的序列化参数；在 NavDisplay
下没有等价物；用进程级 mutable 的 "最新路由" 在返回栈有多层时会取错条目。

---

## 5.8 规范要求 vs 工程手段（边界说明）

避免把应用层工程决策误当成 miuix 规范，明确区分：

| 项 | 性质 | 依据 |
| :-- | :-- | :-- |
| 用 `NavBackStack` + `NavController`（`push/pop/replace/popUntil`） | **规范** | miuix-nav 指南「基本用法」「连续出入栈」 |
| 路由值全栈唯一、push 幂等（连点防抖属应用层） | **规范** | 指南「条目唯一性」 |
| 无内置结果通道，用栈旁 app 级总线 | **规范（方向）** | 指南「结果通道」「不支持的能力」 |
| `rememberSaveable` 按 `contentKey` 作用域 | **规范** | 指南「状态作用域」 |
| 形态切换用 `movableContentOf` 移动整个 `NavDisplay` | **规范** | 指南「嵌套 display」 |
| 统一 `entry<T> { }` DSL，不做 KSP 路由 | **规范** | 指南「不支持的能力」 |
| `AppNavigator` 抽象层、`currentAppNavigator` 回落桥接 | **工程手段** | 迁移期双宿主共存所需 |
| `AppResultBus` 的具体形态（有界 Map） | **工程实现** | 方向来自规范，形态是应用自选 |
| **`@AssistedInject` 路由参数** | **工程手段（非规范）** | miuix-nav 复用父级 `SavedStateRegistryOwner`（`NavEntryViewModel.kt:111`），不注入 androidx 的 `toRoute` 参数 |

> 注：miuix-**glass**（`GlassTopAppBar` 等组件）与导航迁移无关，本次不涉及。

---

## 5.9 阶段 3 前置完成记录（Round 2）

11 个 ViewModel 已全部改为 assisted 注入路由参数，调用点统一使用 Hilt 双泛型重载：

```kotlin
viewModel = hiltViewModel<ForumViewModel, ForumViewModel.Factory> {
    it.create(backStackEntry.toRoute<Destination.Forum>())
}
```

- VM 内 `savedStateHandle.toRoute` 残留：**0**
- 双泛型调用点：**11**
- `:app:compileDebugKotlin` 与 `:app:testDebugUnitTest`（含 Hilt 校验）通过

对应页面参数由「默认 `hiltViewModel()`」改为**必填**，避免在 NavDisplay 宿主下误用空构造。

---

## 5.10 阶段 3 关键阻塞与解法：JVM 目标（Round 3）

**现象**：把 `NavDisplay { entry<Destination.X> { … } }` 写进应用后编译报错

```
Cannot inline bytecode built with JVM target 21 into bytecode that is being built with JVM target 17
```

**原因**：`miuix-nav` 的 `NavEntryBuilder.entry<T>` 是 **inline reified** 函数，而该库以
**JVM 21** 编译；应用原先 `sourceCompatibility/targetCompatibility = 17`、`jvmTarget = JVM_17`，
无法内联 21 的字节码。

**解法（已验证）**：

1. `app/build.gradle.kts`：`sourceCompatibility/targetCompatibility = JavaVersion.VERSION_21`，
   `kotlin.compilerOptions.jvmTarget = JvmTarget.JVM_21`；
2. 构建必须使用 **JDK 21** 运行 Gradle（否则 javac 无法产出 21 目标），本机路径：
   `C:\Users\cbw21\.gradle\jdks\eclipse_adoptium-21-amd64-windows.2`；
   验证命令带 `-Dorg.gradle.java.home=<jdk21>`。

**证据**：一个只注册 `entry<Destination.DetailRoot>` 与 `entry<Destination.History>` 的探针文件
在上述配置下编译通过（0 错误），确认 inline DSL 可被应用内联。

> 后续需把 JDK 21 要求固化（Gradle toolchain 或 `org.gradle.java.home`），否则构建环境换机即失败。

---

## 5.11 阶段 3 首个宿主已切换（Round 4）

### 完成内容

1. **完整 entries**：`ui/page/MiuixAppDestinations.kt`，`NavEntryBuilder.appDestinations(navigator)`
   注册 21 个目的地（DetailRoot / AppTheme / History / Notification / Forum / ForumDetail /
   ForumRuleDetail / ForumSearchPost / Thread / ThreadStore / SubPosts / HotTopicList /
   HotTopicDetail / Search / UserFollowList / UserFansList / UserProfile / WebView / CopyText / Reply）。
   `Thread` 使用 `NavTransitions.expansion()`。
2. **ThreadActivity 宿主切换**：不再用 `NavHost` + `buildRootNavGraph`，改为
   `rememberNavBackStack<Destination>(DetailRoot)` + `NavDisplay` + `NavDisplayAppNavigator`；
   返回占位根时 `finish()`。
3. **构建 JDK 21 固化**（`gradle.properties`）：
   `java.toolchain(21)` 与 `kotlin.jvmToolchain(21)` 覆盖不了 AGP 的 `hiltJavaCompile`
   （报「无效的源发行版：21」），因此显式设置
   `org.gradle.java.home=C:/Users/cbw21/.gradle/jdks/eclipse_adoptium-21-amd64-windows.2`
   （properties 文件里用正斜杠，反斜杠会被当转义）。

### 验证

- `:app:compileDebugKotlin` ✅
- `:app:testDebugUnitTest` ✅（使用默认命令，无需再传 `-Dorg.gradle.java.home`）

### 仍未迁移

主宿主（`RootNavGraph`）、分栏宿主（`paneController`）、`MainPage` 嵌套标签宿主；
`Main` / `Settings` / `Login` / `Welcome` 四个目的地尚未进 entries；5 处深链接与
`navTransitionSource` 接线未做。

---

## 5.12 MainPage 已脱离 NavController（Round 5）

`MainPage` 与 `MainNavGraph` 改为接收 `AppNavigator`：

- `fun MainPage(navigator: AppNavigator, …)`；`Destination.Login` / `Destination.Search` 走
  `navigator.navigate` / `navigator.navigateDebounced`；
- `mainNavGraph(appNavigator = …)`；`animatedMainComposable` 内改为只发布
  `LocalAppNavigator`（不再发布旧的 `LocalNavController`）；
- 标签页仍用内部 `rememberNavController()` 的嵌套 `NavHost`（miuix-nav 文档允许嵌套 display，
  下一轮可整体替换为 `NavDisplay`）。

调试中遇到的两个命名陷阱，记录备查：

1. `NavGraphBuilder` 有 protected 成员 `navigator`，参数不能叫 `navigator`（会遮蔽），故改名
   `appNavigator`；
2. 全局重命名会把 `NotificationsPage(navigator = …)` 与 `NavHost(navController = …)` 的**命名实参**
   一起改掉，必须回头逐个修正。

验证：`:app:compileDebugKotlin` 与 `:app:testDebugUnitTest` 均通过。

---

## 5.13 WelcomeScreen 已迁移（Round 6）

`WelcomeScreen(navigator: AppNavigator)`：`popUpTo(navController.graph.id) + navigate` 改为
`navigator.popToRoot()`（bootstrap 流程要把向导自身从栈里清掉），登录分支再压入 `Destination.Login`。

至此根图的四个特殊目的地中，`Main`（Round 5）与 `Welcome`（本轮）已不依赖 `NavController`；
仅剩 `Settings`（嵌套子图）需要宿主内嵌 host，`Login` 已接受 `AppNavigator`。

### 教训

行级脚本删改 Kotlin 语句极易留下悬空括号：本轮把 `navigate(…){ popUpTo(…) }` 拆成两条语句时
删掉了 lambda 的 `}`，导致文件出现 64 个错误。涉及控制流/括号的改写必须整块替换，且改完立刻编译。

---

## 5.14 主宿主与分栏宿主已切换（Round 7）

### 结构变化

`RootNavGraph(backStack, navigator, settingsRepo)`：

- 主宿主：`NavDisplay(backStack, onBack = navigator.navigateUp(), effects = NavDisplayEffects(backdropColor = surface))`
  → `appDestinations(navigator)` + `Main` / `Welcome` / `Settings` / `Login` 四个额外 entry；
- 分栏右栏：独立 `rememberNavBackStack(DetailRoot)` + 第二个 `NavDisplay`，
  `paneOpen = 支持分栏 && paneBackStack.size > 1`；
- `openThread`：Kit → 系统窗口；分栏 → 先清到空根再 `paneBackStack.add(route)`（miuix-nav 要求栈内 key 唯一）；
  窄屏 → `navigator.navigate`；
- 结果回传：`ThreadPage` 写入的 `AppResultBus` 两条栈共享，删除了原先在
  `savedStateHandle` 之间搬键的逻辑，只保留 `ThreadResultSignal.notifyChanged()`；
- `Settings` 暂用内嵌 androidx `NavHost`（`SettingsHost`）作为孤岛；
- `MainActivityV2` 用 `rememberNavBackStack` 按「引导是否完成」选择起始页，深链接改走
  `deepLinkDestination(uri)` + `navigator.navigate`（miuix-nav 无 `navDeepLink`）。

### 验证

- `:app:compileDebugKotlin` ✅
- `:app:testDebugUnitTest` ✅
- `buildRootNavGraph` 已无调用方（阶段 5 删除）

---

## 5.15 阶段 4：Expansion 真实来源已接线（Round 8）

- 新增 `Modifier.threadExpansionSource(thread: ThreadItem, cornerRadius = 16.dp)`：
  `navTransitionSource(route = Destination.Thread(threadId = thread.id, forumId = thread.simpleForum.first), sourceKey = "thread-<id>")`。
  route 必须与点击时压栈的值**逐字段相等**（data class 相等性），因此 forumId 取自
  `simpleForum`，与 `createThreadClickListeners` 构造的 route 一致。
- `containerColor` 留空，由宿主 `NavDisplayEffects.backdropColor` 兜底，与目标页背景一致。
- 已接线 6 个来源：吧帖列表、动态个性化、关注、话题详情、热榜、用户帖子页。
- 删除临时实现：`ThreadExpansionFrame`、`ThreadCardBounds`、`sharedThreadCard`。
  目标侧（`ThreadContent` 首楼卡）与无 route 数据的入口（搜索结果、历史、通知）不再挂来源，
  由 Expansion 文档规定的「居中缩放 + 淡出」兜底。
- `Thread` 目的地已使用 `NavTransitions.expansion()`（Round 4）。

验证：`:app:compileDebugKotlin`、`:app:testDebugUnitTest` 均通过。

---

## 5.16 阶段 5 清理进展（Round 9）

### 已完成

- **Settings 子图迁移**：`SettingsDestination : NavKey`；`settingsGraph`（NavGraphBuilder）重写为
  `NavEntryBuilder.settingsDestinations(appNavigator, settingsRepo)`；`SettingsPage` /
  `TabletSettingsScreen` 改收 `AppNavigator`；`RootNavGraph.SettingsHost` 改为独立
  `NavDisplay`（`rememberNavBackStack<SettingsDestination>(Settings)`）。
- **删除死代码**：`buildRootNavGraph`、`animatedComposable`、`navDeepLink` 用法。
- **删除迁移期桥接**：`LocalNavController`、`ProvideNavigator(NavController)`、
  `NavController.setResult/consumeResult` 扩展、`NavControllerAppNavigator`、
  `rememberAppNavigator(NavController)`、`legacyController`、`launchUrl(NavController)` 重载。
  `currentAppNavigator` 现在直接读 `LocalAppNavigator`，缺失即报错（不再静默兜底）。
- **删除未使用的 vendored 导航栈**：`androidx/compose/material3/navigation/` 下
  `BottomSheetNavigator`、`BottomSheetNavigatorDestinationBuilder`、`ModalBottomSheetLayout`、
  `NavGraphBuilder`（全仓库无调用）。

### 剩余（唯一阻塞）

`MainPage` 的四个底部标签仍用嵌套 androidx `NavHost`，因为它依赖 `saveState`/`restoreState`
保留每个标签的返回栈与状态；miuix-nav 无对应 API。迁移方案需在下一轮定夺：

- 方案 A：单个嵌套 `NavDisplay`，切标签用 `replace` → 丢标签状态（不可接受）；
- 方案 B：四个常驻嵌套 `NavDisplay`（各自一条栈，仅切换可见性），状态保留，代价是四屏常驻组合；
- 方案 C：保留该嵌套 host 作为孤岛（miuix 文档支持嵌套），但 `androidx.navigation` 依赖无法移除。

验证：`:app:compileDebugKotlin`、`:app:testDebugUnitTest` 通过。

---

## 5.17 阶段 5 完成：androidx.navigation 已移除（Round 10）

### 标签宿主的处理（原阻塞）

`MainPage` 不再使用嵌套 `NavHost`，改为**常驻标签容器**：

- `selectedTab: MainDestination?`（`rememberSaveable`）+ `currentTab` 派生；
- 访问过的标签用 `mutableStateListOf` 记录并**始终保持组合**，切标签只改 `zIndex` + `alpha`，
  因此各标签的 `remember`/滚动位置/VM 全部保留；
- 隐藏标签之上放一层 `pointerInput` 全消费层（`zIndex = 0.5`），可见标签 `zIndex = 1`，
  保证隐藏标签收不到误触；
- `HomePage`/`ExplorePage` 是 `AnimatedVisibilityScope` 扩展函数，用常驻
  `AnimatedVisibility(visible = true, enter/exit = None)` 提供作用域，同时发布
  `LocalAnimatedVisibilityScope`；
- 返回键：非起始标签时切回起始标签。

### 其余清理

- `pendingDeepLink` 由 `NavDeepLinkRequest?` 改为 `Uri?`（`NavDeepLinkRequest` 是最后一个 androidx 导航类型）；
- 删除 `NavController.navigateDebounced` 扩展、`Destination.navTypeOf/navType` 帮助函数与 `NavType` 依赖；
- `app/build.gradle.kts` 移除 `androidx.navigation:navigation-compose`；
  保留 `androidx.hilt:hilt-navigation-compose`（提供 `hiltViewModel`，与导航实现无关）。

### 验证

| 项 | 结果 |
| :-- | :-- |
| 源码 `androidx.navigation` 引用 | 仅 2 处注释 |
| `:app:compileDebugKotlin` | ✅ |
| `:app:testDebugUnitTest` | ✅ |
| `:app:assembleRelease` | ✅ |
| APK v2/v3 签名 | ✅ 均为 true |

APK：`app-release.apk`，7,834,281 字节，SHA-256 `004968A88D25BC153FDEE16E1971BAAF8B94A8AD905203EC2C2860BCA6141DEC`。

### 待真机确认的行为

1. 底部四个标签来回切换后滚动位置与数据是否保留；
2. 隐藏标签是否会被误触（阻断层）；
3. 分栏右栏打开/关闭、旋转后帖子是否正常交回根栈；
4. 深链接（history / notifications / forum / favorite / search）是否直达；
5. 帖子页 Expansion 是否从被点的卡片位置展开。

---

## 5.18 崩溃修复：NavKey 多态序列化（Round 11）

**崩溃**：`Serializer for subclass 'Destination$Main' is not found in the polymorphic scope`，
发生在 `rememberNavBackStack` 首次组合时的 measure 阶段。

**原因**：`navBackStackSaver` 在调用点用 `serializer<List<T>>()` 构造 saver
（`miuix-nav/.../NavBackStack.kt:71`），这要求 `T` 是**带 `@Serializable` 的 sealed 层级**，
才能生成闭式多态序列化器。`Destination` 与 `SettingsDestination` 两个 sealed 接口本身漏了
`@Serializable`（子类都有，基类没有）。

**修复**：

1. `@Serializable sealed interface Destination : NavKey`
2. `@Serializable sealed interface SettingsDestination : NavKey`
3. 顺带修掉 `MainPage` 里 `rememberSaveable { mutableStateOf<MainDestination?>(null) }`——
   `MainDestination` 不可 Parcelable，保存时会抛异常；改为保存序号 `Int`（`-1` = 用起始页）。

**验证**：`:app:compileDebugKotlin` ✅，`:app:assembleRelease` ✅，v2/v3 验签通过。

新 APK：7,834,292 字节，SHA-256 `4C91A72DE645095E05D5C230225C49FCC4981A3364C5651F1468E32947C5EB20`。

---

## 5.19 底栏让位机制恢复（Round 12）

**现象**（用户录屏）：主页底栏不再在打开帖子等页面时让位。

**原因**：底栏可见性由 `MainNavigationSuiteScaffold` 的
`isPageTransitionSettled` 决定，它原本读 `LocalAnimatedVisibilityScope` 里
**每个目的地的 AnimatedContent 状态**（`currentState/targetState == Visible`）。迁移到
`NavDisplay` 后，宿主不再向内容暴露该状态；我在标签容器里为了给
`HomePage`/`ExplorePage` 提供 `AnimatedVisibilityScope` 而挂的常驻
`AnimatedVisibility(visible = true)` 让这个判断**恒为 true**，底栏因此永远不下沉。

**修复**：把「是否稳定」改成宿主驱动——

- `MainPage(transitionSettled: Boolean = true)`，透传给私有 `MainNavigationSuiteScaffold`；
- 根宿主 entry 传入 `backStack.lastOrNull() is Destination.Main`：
  根栈顶不是主页面时（帖子/搜索/设置等压在上面）立即让位，回来后再展开；
- 标签容器里的常驻 `AnimatedVisibility` 仅用于提供 scope，不再影响底栏判断。

**验证**：`:app:compileDebugKotlin` ✅、`:app:assembleRelease` ✅、v2/v3 验签通过。

APK：7,834,289 字节，SHA-256 `CE2CDAF70B9F5BA939583452FEE2D8AB91E1FA0A1213ED27D08EB114BC7D947F`。

---

## 5.20 崩溃修复：路由未注册（Round 13）

**崩溃**：`IllegalStateException: No entry { } registered for <route>`，发生在组合期的 Choreographer 帧。

**原因**：miuix-nav 的 `NavDisplay` 是按**每个 display 自己注册的 entry 表**渲染的，
未注册的 route 会直接抛异常。迁移时三处宿主注册不一致：

- 根宿主：`appDestinations` + `Main` / `Welcome` / `Settings` / `Login`；
- 分栏右栏：只有 `appDestinations`；
- 独立帖子窗口（`ThreadActivity`）：只有 `appDestinations`。

因此从分栏或独立帖子窗口里触发「登录」（`MainPage`/`WelcomeScreen` 会压
`Destination.Login`）或「设置」时，目标 display 没有对应 entry → 崩溃。

**修复**：`MiuixAppDestinations.kt` 新增 `allDestinations(navigator, settingsRepo, mainTransitionSettled)`，
把 `appDestinations` 与四个特殊目的地（含 `SettingsHost` 的内嵌 display）集中注册；
根宿主、分栏右栏、`ThreadActivity` 三处一律调用它，注册集合从此只有一份。

**验证**：`:app:compileDebugKotlin` ✅、`:app:assembleRelease` ✅、v2/v3 验签通过。

APK：7,834,285 字节，SHA-256 `3814D22C1E41F80FAEDF3CA1EDB28905C6D8ABEBBC391ED9E52352A8D3F9BB20`。

---

## 5.21 底栏让位时序修正（Round 14）

上一版虽然恢复了让位，但**时序不对**，还有一个隐藏 bug：

- `NavDisplay` 用 `remember(content) { NavEntryBuilder().apply(content) }` 只求值**一次**注册表，
  所以我在 `allDestinations(...)` 外面算的 `backStack.lastOrNull() is Destination.Main`
  被固化成常量（等于首次组合时的值 = `true`），之后永远不下沉。
- 即便按需读取，只判断「栈顶是不是主页面」也会让底栏在**返回动画刚开始**就冒出来，
  而旧行为是等转场彻底结束（`currentState/targetState` 都为 Visible）才恢复。

**修复**：改用库提供的官方信号 `LocalNavTransitionScope.current.isRunning`
（文档明确它是 composition-safe 的粗粒度转场信号，gesture + settle 期间恒为 true）：

```kotlin
entry<Destination.Main> {
    val navScope = LocalNavTransitionScope.current
    MainPage(
        navigator = navigator,
        transitionSettled = isMainOnTop() && !navScope.isRunning,
    )
}
```

- `isMainOnTop` 改为 **lambda**，在 entry 内容里按需读取（随 `backStack` 变化重组）；
- 推入其它页面：`isMainOnTop() == false` → 立即让位；
- 返回主页面：栈顶立刻变回主页面，但 `isRunning` 仍为 true → 等动画结束才恢复。

**验证**：`:app:compileDebugKotlin` ✅、`:app:assembleRelease` ✅、v2/v3 验签通过。

APK：7,834,294 字节，SHA-256 `A8F2CFE82ECCB0798511D92A83BB20DEF97B0F645D263D27A7C0E9E073CC4C64`。

---

## 5.22 崩溃修复：跨 display 推设置路由（Round 15）

**崩溃**：仍是 `No entry { } registered for <route>`。用 R8 映射表反查出真实类型：

```
com.huanchengfly.tieba.post.ui.page.settings.SettingsDestination$Settings -> tl7:
```

即缺的是 **`SettingsDestination.Settings`**，不是上一轮以为的 `Destination.*`。

**根因**：`UserPage`（「我」标签）直接把设置子路由压在**根栈**上，共 4 处：

```kotlin
navigator.navigateDebounced(SettingsDestination.Settings)
navigator.navigateDebounced(SettingsDestination.OKSign)
navigator.navigateDebounced(SettingsDestination.AccountManage)
navigator.navigateDebounced(SettingsDestination.About)
```

迁移前这些 key 属于根 NavHost 里的 `navigation<Destination.Settings>` 子图，所以能解析；
迁移后设置子图被搬进 `SettingsHost` 的内嵌 display，根 display 不再注册它们。

**修复**：`allDestinations` 里追加 `settingsDestinations(navigator, settingsRepo)`——
每个宿主都能直接渲染设置页（`SettingsHost` 的内嵌 display 保留，用于 `Destination.Settings` 入口）。

**排查方法记录**：这类 `No entry registered` 崩溃别猜 route，直接查
`app/build/outputs/mapping/release/mapping.txt` 里 `-> <混淆名>:` 即可定位到具体类。

**验证**：`:app:compileDebugKotlin` ✅、`:app:assembleRelease` ✅、v2/v3 验签通过。

APK：7,834,268 字节，SHA-256 `286BC3FDC8015B4B4B17DA2880A7991FB1F865D2621DAD7C83AD241A72C411D4`。

---

## 5.23 顶栏玻璃胶囊常显修复（Round 16）

**现象**（截图）：「我的」页与另一列表页的顶栏玻璃胶囊一直显示，未随滚动出现/消失。

**原因**：`TopAppBarPaged` 调用官方 `GlassTopAppBar(title, expandable, progressiveBlur, backdrop, scrollBehavior)`
这个便利重载**没有传 `isContentScrolled`**。库在该重载里用
`computedStateOf { scrollBehavior?.state?.let { … } ?: true }` 兜底——一旦页面没有提供
`scrollBehavior`（本项目页面都用自己的滚动状态），值就是 **true**，材质被钉死常显。

**修复**：`TopAppBarPaged` 改用带 `isContentScrolled` 的重载，并把它接到本页已有的
`canScrollBackward` 信号上；用 `derivedStateOf` 包一层，避免每个滚动像素都重组顶栏：

```kotlin
val contentScrolled by remember { derivedStateOf { canScrollBackward() } }
CompositionLocalProvider(LocalTopBarScrolled provides { contentScrolled }) {
    GlassTopAppBar(title = "", isContentScrolled = contentScrolled, …)
```

同一份信号也继续供 `LocalTopBarScrolled`（右侧玻璃按钮的浮动状态）使用。

**验证**：`:app:compileDebugKotlin` ✅、`:app:assembleRelease` ✅、v2/v3 验签通过。

APK：7,834,292 字节，SHA-256 `5E78B8C8F656772EA6CE0550396DDDC47483E0D781AD0811D6964B42B5CD1CFC`。

---

## 5.24 玻璃图标胶囊常显的真正根因（Round 17）

上一轮（§5.23）只修了 `TopAppBarPaged` 的 `isContentScrolled` 透传，但截图显示
**「我的」页右侧图标、屏蔽管理各页的返回图标**仍然常显。真正的原因在更下面一层：

`GlassTopBarScrollIcon`（`ui/miuix/MiuixBlurBar.kt`）当时是「完全委托」实现：

```kotlin
GlassIconButton(onClick = onClick, modifier = modifier, backdrop = effectiveBackdrop) { content() }
```

它**收下了 `isContentScrolled` 却没有使用**。而 `GlassIconButton` 的
`surfaceAlpha` 默认是 `1f`，材质因此恒为完全不透明 —— 所有经过这个封装的顶栏图标
（返回箭头、设置齿轮、签到、列表切换、更多菜单……）胶囊全部常显。

### 为什么「完全委托」不行

官方顶栏内部是靠 **internal** 的 `LocalGlassTopAppBarContext` 把
`materialProgress` 传给按钮的（`GlassIconButton.kt:90`）。自定义栏读不到这个 internal
上下文，所以必须自己把信号动画成进度，再通过**公开**的 `surfaceAlpha` 传进去。

### 修复

按官方同一条链路（`GlassTopAppBar.kt:396`）复刻：

```kotlin
val scrolled by remember { derivedStateOf { isContentScrolled() } }
val transition = updateTransition(scrolled, label = "glassTopBarButtonFloat")
val materialProgress by transition.animateFloat(
    transitionSpec = { GlassMotion.topBarButtonFloat() },
    label = "glassTopBarButtonMaterial",
) { if (it) 1f else 0f }

GlassIconButton(…, surfaceAlpha = materialProgress) { content() }
```

- 曲线与时长完全取自官方 `GlassMotion.topBarButtonFloat()`（350ms 线性），不是自造；
- 静止时 `materialProgress == 0f` → `GlassButtonSurface` 的 `opacity` 为 0，
  材质/描边/阴影一起消失（`GlassIconButton.kt:164,185`）；
- 阴影走 `shadowAlpha = surfaceAlpha * materialProgress`，同样随材质归零。

一处修复覆盖所有调用点（`UserPage`、`HomePage`、`BackNavigationIcon`、
`Toolbar`、`Menu`、`SubPostsPage`、`ForumPage`、`TopicDetailPage`、`UserProfilePage`、
`TranslucentThemeActivity`、`EditProfileActivity`）。

**验证**：`:app:compileDebugKotlin` ✅、`:app:assembleRelease` ✅、v2/v3 验签通过。

APK：7,834,285 字节，SHA-256 `2E2129F41D47A2F3BA978A91CE69C838033FC6202B1B7996F336DA847632F538`。

---

## 5.25 Expansion 圆角展开修复（Round 18）

**现象**：项目的帖子页展开是**直角**，miuix 官方 demo 的 Component expansion 是圆角。

**根因**：`NavTransitions.expansion()` 只负责「起点」半径（默认 28.dp），
**终点半径**来自宿主：`NavExpansionPreset.kt:42`

```kotlin
targetCornerRadius = { if (context.effects.enableCornerClip) context.effects.cornerClipRadius else 0.dp }
```

而 `NavDisplayEffects.cornerClipRadius` 默认就是 **`0.dp`**（`NavDisplayEffects.kt:67`），
文档写明「要跟随设备屏幕圆角请传 `rememberNavSystemCornerRadius()`」。
项目四处 `NavDisplayEffects(...)` 都只传了 `backdropColor`，于是运动帧从 28dp 一路收敛到 0 —— 直角。

### 修复（按官方语义区分两种宿主）

| 宿主 | `cornerClipRadius` | 依据 |
| :-- | :-- | :-- |
| 根宿主（`RootNavGraph`）、独立帖子窗口（`ThreadActivity`）、设置 display | `rememberNavSystemCornerRadius()` | 全窗口宿主 = 平台屏幕圆角 |
| 分栏右栏（pane） | 保持默认 `0.dp` | 内部分栏不是屏幕边缘，官方文档明确写 zero for an interior pane |

同时四处都显式设 `cornerClipMode = NavCornerClipMode.All`（卡片式展开需要四角，
默认的 `Leading` 只裁前缘两角）。

### 验证

`:app:compileDebugKotlin` ✅、`:app:assembleRelease` ✅、v2/v3 验签通过。

APK：7,817,914 字节，SHA-256 `4A73476A3535AA6EA5957148430600AFDC680248B31DB99296E4FDD3DA023072`。

---

## 5.26 崩溃修复：跨 sealed 层级序列化（Round 19）

**崩溃**（发生在 `ComponentActivity.onSaveInstanceState` → 退到后台时）：

```
Serializer for subclass 'tl7' is not found in the polymorphic scope of 'tm1'
```

映射表反查：`tm1` = `Destination`，`tl7` = `SettingsDestination$Privacy`。

**根因**：`SettingsDestination` 是**独立的** `NavKey` 封闭层级，而 `UserPage` 会把它
（`Settings` / `OKSign` / `AccountManage` / `About`）直接压进
`NavBackStack<Destination>`。保存时 saver 用 `serializer<List<Destination>>()`——
那是 **Destination 层级内**的封闭多态序列化器，不认识另一个层级的子类，于是进程被杀时崩溃。
（这也是为什么之前「点进去不崩、退到后台崩」。）

**修复**：把设置页并入 `Destination` 的层级：

```kotlin
@Serializable
sealed interface Destination : NavKey {
    …
    @Serializable
    sealed interface SettingsPage : Destination {
        @Serializable data object Settings : SettingsPage
        @Serializable data object About : SettingsPage
        …
    }
}
```

- 删除原 `page/settings/SettingsNavGraph.kt` 里的 `SettingsDestination` 声明；
- 全项目 9 个文件的引用改为 `Destination.SettingsPage.X`（为避免短名冲突，统一用完全限定名）；
- 设置 display 的栈改为 `rememberNavBackStack<Destination.SettingsPage>`（本身也是封闭层级）。

> **通用规则**：任何会被压进 `NavBackStack<T>` 的 route，**必须**是 `T` 自身
> sealed 层级里的子类型。miuix-nav 的 saver 用 `serializer<List<T>>()`，不会跨层级查找。

**验证**：`:app:compileDebugKotlin` ✅、`:app:assembleRelease` ✅、v2/v3 验签通过。

APK：7,834,278 字节，SHA-256 `189008D227427FA8B1F4706D978B32D0CC2D02EF6A86E4287ECE6376688E19B6`。

---

## 5.27 Expansion 直角的真正原因：缺 demo 的 32dp 回退（Round 20）

上一轮（§5.25）传了 `rememberNavSystemCornerRadius()`，但录屏显示展开**仍是直角**。
对照官方 demo（`example/shared/.../AppContent.kt:285-302`）发现了关键差异：

```kotlin
val navCornerRadius = if (isInMultiWindowMode()) 0.dp else rememberNavSystemCornerRadius()
NavDisplayEffects(
    // Fallback radius for platforms without screen corners.
    cornerClipRadius = if (isCrossActivityStyle && navCornerRadius <= 0.dp) 32.dp else navCornerRadius,
    cornerClipMode = NavCornerClipMode.All,
    ...
```

**官方 demo 明确预期「平台可能报告 0 圆角」并回退 32.dp**。本机（HyperOS）上
`rememberNavSystemCornerRadius()` 两条取值路径（`RoundedCorner` insets API 与
`rounded_corner_radius_bottom` 资源）都拿不到值 → 返回 0：
demo 有回退所以圆角正常，应用没有回退所以运动帧收敛成直角。这同时解释了
为什么官方 demo 在同一台设备上是圆角的。

### 修复（照抄 demo 标准）

三个全窗口宿主（根、独立帖子窗口、设置 display）统一：

```kotlin
val navCornerRadius = if (多窗口) 0.dp else rememberNavSystemCornerRadius()
val navCornerClipRadius = if (navCornerRadius <= 0.dp) 32.dp else navCornerRadius
NavDisplayEffects(cornerClipRadius = navCornerClipRadius, cornerClipMode = NavCornerClipMode.All, ...)
```

- 多窗口（分屏/悬浮窗）时置 0——窗口没有屏幕圆角，与 demo 一致；
- 分栏右栏维持 0.dp（内部分栏语义，官方文档 "zero for an interior pane"）；
- `cornerClipMode = All` 不变（卡片式四角）。

### 验证

`:app:compileDebugKotlin` ✅、`:app:assembleRelease` ✅、v2/v3 验签通过。

APK：7,834,289 字节，SHA-256 `F5BF839A4D6C5D1437CA823EABDBF2E02112E2CA9C685B6898E56A084CCE452F`。

---

## 6. 风险登记

| 风险 | 影响 | 缓解 |
| :-- | :-- | :-- |
| `toRoute` 参数注入缺失 | 11 个 ViewModel 直接崩溃/拿不到参数 | 阶段 1 之前先完成参数显式化（§3.1） |
| 中间态不可构建 | 阶段 1~3 期间无法出包 | 按批次推进，每批结束编译验证；阶段 3 一次性切换宿主 |
| 深链接失效 | 外部唤起打不开 | 阶段 3 前写好 URI → Destination 的解析并加测试 |
| 分栏/多入口 sourceKey 冲突 | 返回动画错乱 | 每个入口用唯一 `sourceKey` |
| 预测式返回行为变化 | 手势返回异常 | 迁移后单独回归，必要时先保持禁用 |
| Hilt ViewModel 生命周期 | 重复创建/泄漏 | 依赖 miuix-nav 的 per-entry owner，回归时检查 `onCleared` |

---

## 7. 验证命令

```powershell
# 编译
.\gradlew.bat :app:compileDebugKotlin

# 单元测试
.\gradlew.bat :app:testDebugUnitTest

# 出包 + 验签
.\gradlew.bat :app:assembleRelease
& "$env:LOCALAPPDATA\Android\Sdk\build-tools\37.0.0\apksigner.bat" verify --verbose `
  'app\build\outputs\apk\release\app-release.apk'
```

要求 `v2` 与 `v3` 均为 `true`。

---

## 8. 当前状态

| 阶段 | 状态 |
| :-- | :-- |
| 依赖 + `NavKey` + `AppNavigator` | ✅ 完成 |
| 阶段 1 页面签名迁移 | ✅ 完成（`LocalNavController` 已无读取方；剩余 `NavController` 仅宿主/桥接，属阶段 3） |
| 阶段 2 `NavDisplayAppNavigator` | ✅ 完成（委托 miuix `NavController` + `AppResultBus`；未接线，编译通过） |
| 阶段 3 宿主切换 | ✅ 主宿主、分栏、ThreadActivity 均已 NavDisplay；深链接已迁移（Settings 暂内嵌 androidx） |
| 阶段 4 Expansion 接线 | ✅ 来源已接线（6 个 feed），临时实现已删 |
| 阶段 5 清理 | ⬜ 未开始 |

> 阶段 4 完成前，应用继续使用「应用自记录卡片矩形」的临时展开实现（`ThreadExpansionFrame`）。
