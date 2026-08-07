# XR 盆栽模型展示项目

本项目基于 Android 官方 [Hello Android XR](https://github.com/android/xr-samples) 示例修改，实现了一个在 XR 空间中展示和交互的盆栽 Demo。

## 演示
### 启动软件：默认Home space界面
<p align="center">
  <img src="readme/home.png" alt="默认2D panel界面" width="80%">
</p>

### 点击右上角按钮进入Full space
<p align="center">
  <img src="readme/home_op.png" alt="点击右上角进入full space" width="40%">
  <img src="readme/full.png" alt="Full space" width="40%">
</p>

### 点击“Show bugdroid”按钮展示盆栽模型
<p align="center">
  <img src="readme/full_op.png" alt="点击“Show bugdroid”展示模型" width="40%">
  <img src="readme/model.png" alt="盆栽模型出现" width="40%">
</p>

### 捏住四角调整卡片尺寸
<p align="center">
  <img src="readme/modify_cd_size.gif" alt="调整卡片尺寸" width="80%">
</p>

### 拖拽边缘调整卡片位置
<p align="center">
  <img src="readme/modify_cd_location.gif" alt="拖拽卡片" width="80%">
</p>

### 拖拽模型底面调整模型位置
<p align="center">
  <img src="readme/modify_md_location.gif" alt="拖拽模型" width="80%">
</p>
> 演示了进入 Full Space、显示盆栽模型、移动卡片、调整卡片尺寸以及单独移动模型等操作。

## 功能介绍

本项目在 XR 空间中向用户展示一个 GLB 格式的盆栽模型，并提供与模型配套的空间卡片组件。用户可以：

- 从 Home Space 进入 Full Space。
- 显示或隐藏盆栽模型。
- 拖拽卡片，使卡片和盆栽模型一起移动。
- 拉伸卡片四角，自由调整卡片尺寸。
- 单独拖拽盆栽模型，调整模型在空间中的位置。

## 流程图

![项目总流程图](readme/main_flow.png)

## 架构设计

![项目架构图](readme/architecture.png)

### 架构说明

项目采用自上而下的分层架构。上层负责界面展示、用户交互和业务状态，下层提供 XR 运行环境、系统服务和设备能力。上层通过 Jetpack XR API 使用下层能力，不直接操作 XR 硬件。

#### 应用层

应用层负责界面展示、用户交互和状态管理。

**Jetpack Compose / Material 3**

用于构建按钮、卡片和文本等普通二维界面，并适配 Home Space 下的窗口布局。

**Jetpack Compose for XR**

用于构建 Full Space 空间界面，通过 `Subspace`、`SpatialPanel` 和 `SpatialGltfModel` 等 API 展示空间面板和盆栽模型。

**AndroidX ViewModel**

用于保存模型显示状态和变换参数。界面通过 `StateFlow` 订阅状态，并在状态变化后自动重组。

#### XR 能力层

XR 能力层向应用提供场景管理和现实环境感知能力。

**Jetpack XR SceneCore**

负责 XR 场景、空间环境和 3D 资源管理。本项目通过它切换 Home Space 与 Full Space，并控制透视模式和虚拟环境。

**ARCore for Jetpack XR**

提供平面、锚点、深度和手部追踪等现实世界感知能力。项目已引入该模块，但当前 Demo 尚未直接调用相关 API。

#### 基础层

Jetpack XR Runtime 提供统一的 XR `Session`、配置和生命周期能力，是 Compose for XR、SceneCore 和 ARCore 使用系统 XR 能力的基础。

#### 系统设备层

系统设备层提供应用运行所需的底层环境。

- Android Framework 提供 Activity、生命周期和资源管理。
- Android XR System Services 与 OpenXR Runtime 提供系统级 XR 服务。
- XR 设备提供相机、IMU、深度传感器、显示和输入等硬件能力。

## 核心类图

![项目核心类图](readme/class_diagram.png)

## 核心类职责

| 类 | 职责 |
| --- | --- |
| `HelloAndroidXRApp` | 作为应用 UI 入口，创建并监听 `BugdroidViewModel`，判断当前是否支持空间 UI，以决定使用 XR 或普通 2D 布局，并将状态和事件回调传给下层组件。 |
| `BugdroidViewModel` | 集中保存页面状态，接收显示、缩放、旋转、偏移和重置等用户操作，并通过 `StateFlow` 发布新状态。 |
| `BugdroidUiState` | 表示页面当前状态，本项目主要关注模型是否显示以及模型变换参数。 |
| `ModelTransform` | 聚合 3D 模型的缩放、旋转和空间偏移参数，作为 ViewModel 与模型组件之间的数据载体。 |
| `BugdroidModel` | 从 `assets` 加载 `plant.glb`，根据显示状态决定是否渲染，并使用 `PlanarEmbeddedSubspace` 将模型嵌入空间界面。 |
| `EnvironmentControls` | 显示 Home Space、Full Space、透视和虚拟环境按钮，将用户操作转交给 `EnvironmentController`。 |
| `EnvironmentController` | 封装 SceneCore 环境控制，负责切换空间模式、设置透视、加载环境资源以及应用自定义虚拟环境。 |

> 当前项目由官方 Bugdroid 示例修改而来，因此部分类和方法仍保留 `Bugdroid` 命名，但实际展示的是盆栽模型。

## 重要 API

| 类 | 成员或方法 | 作用 |
| --- | --- | --- |
| `HelloAndroidXRApp` | `HelloAndroidXRApp()` | 创建 `BugdroidViewModel`，通过 `collectAsState()` 订阅 `uiState`；使用 `LocalSpatialCapabilities.current.isSpatialUiEnabled` 判断设备能力，并选择 `SpatialLayout` 或 `NonSpatialTwoPaneLayout`。 |
| `BugdroidViewModel` | `_uiState` | 私有 `MutableStateFlow`，保存可修改的 `BugdroidUiState`。 |
| `BugdroidViewModel` | `uiState` | 对 UI 暴露只读 `StateFlow`，避免界面直接修改状态。 |
| `BugdroidViewModel` | `updateShowBugdroid()` | 对 `showBugdroid` 取反，用于显示或隐藏盆栽模型。 |
| `BugdroidViewModel` | `updateScale(newScale)` | 将缩放值限制在 `0.1f` 至 `5.0f`，然后更新 `ModelTransform.scale`。 |
| `BugdroidViewModel` | `updateRotation(newRotation)` | 限制旋转四元数各分量的输入范围，然后更新 `ModelTransform.rotation`。 |
| `BugdroidViewModel` | `updateOffset(newOffset)` | 将 X、Y、Z 偏移限制在 `-1500f` 至 `1500f`，然后更新 `ModelTransform.offset`。 |
| `BugdroidViewModel` | `resetModel()` | 将 `ModelTransform` 恢复为默认值，并停止模型动画状态。 |
| `BugdroidUiState` | `showBugdroid` | 控制当前是否显示盆栽模型，默认值为 `false`。 |
| `BugdroidUiState` | `modelTransform` | 保存当前模型的变换参数，默认创建 `ModelTransform()`。 |
| `ModelTransform` | `scale` | 模型缩放比例，默认值为 `1.0f`。 |
| `ModelTransform` | `rotation` | 模型旋转四元数，默认值为 `(0, 0, 0, 1)`。 |
| `ModelTransform` | `offset` | 模型相对面板的空间偏移，默认值为 `(0, 0, 400)`。 |
| `BugdroidModel` | `BugdroidModel()` | 获取当前 XR `Session`；只有 `Session` 存在且 `showBugdroid` 为 `true` 时才加载和显示模型。当前 `animateBugdroid` 对应的动画代码已被注释。 |
| `EnvironmentControls` | `EnvironmentControls(modifier)` | 获取 `LocalActivity` 和 `LocalSession`，创建并记住 `EnvironmentController`，预加载环境模型；根据是否处于空间模式显示虚拟环境、透视、Home Space 或 Full Space 按钮。 |
| `EnvironmentController` | `requestHomeSpaceMode()` | 调用 `xrSession.scene.requestHomeSpaceMode()`，请求返回 Home Space。 |
| `EnvironmentController` | `requestFullSpaceMode()` | 调用 `xrSession.scene.requestFullSpaceMode()`，请求进入 Full Space。 |
| `EnvironmentController` | `requestPassthrough()` | 将 `preferredPassthroughOpacity` 设置为 `1f`，显示现实世界透视画面。 |
| `EnvironmentController` | `requestCustomEnvironment(modelName)` | 在协程中读取已缓存的环境 GLB 和 IBL 天空盒，创建 `SpatialEnvironmentPreference`，应用虚拟环境并关闭透视。 |
| `EnvironmentController` | `loadModelAsset(modelName)` | 在协程中调用 `GltfModel.create()` 加载环境模型，并保存到 `assetCache`，避免重复加载。 |

## 迭代方向

- 在卡片组件中添加水量显示和浇水模块。
- 引入 SceneCore Entity，将卡片锚定在盆栽上，实现卡片跟随盆栽移动的视觉效果。
- 根据水量变化动态调整盆栽模型的颜色。

## License

本项目基于原示例项目的许可证发布，详情请查看 [LICENSE](LICENSE)。
