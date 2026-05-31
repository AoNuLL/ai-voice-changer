# 需求实施计划

- [ ] 1. 设置项目结构与构建配置
  - [ ] 1.1 创建 Android 项目基础结构，配置 Gradle wrapper
  - [ ] 1.2 配置 build.gradle 和 app/build.gradle，添加依赖
  - [ ] 1.3 设置 Hilt 依赖注入模块
  - [ ] 1.4 配置 NDK 和 CMake 用于原生音频处理
  - [ ] 1.5 添加 TensorFlow Lite 依赖

- [ ] 2. 实现数据层
  - [ ] 2.1 创建 Room 数据库实体 (VoicePresetEntity, SettingsEntity)
  - [ ] 2.2 实现 DAO 接口和 Database 类
  - [ ] 2.3 创建 DataStore 偏好设置管理
  - [ ] 2.4 实现 VoiceChangerRepository 接口

- [ ] 3. 实现领域层
  - [ ] 3.1 创建领域模型 (VoicePreset, VoiceParams, AppSettings, PresetType)
  - [ ] 3.2 实现 GetVoicePresetsUseCase
  - [ ] 3.3 实现 ApplyVoicePresetUseCase
  - [ ] 3.4 实现 SaveCustomPresetUseCase
  - [ ] 3.5 实现 StartVoiceChangerUseCase 和 StopVoiceChangerUseCase

- [ ] 4. 实现音频核心管线
  - [ ] 4.1 实现 AudioCaptureManager 音频捕获
  - [ ] 4.2 实现 VoiceChangerEngine 变声引擎 (DSP + AI)
  - [ ] 4.3 实现 AudioPlayerManager 音频播放
  - [ ] 4.4 集成 Oboe 实现低延迟音频

- [ ] 5. 实现 Presentation 层
  - [ ] 5.1 创建 MainViewModel
  - [ ] 5.2 创建 SettingsViewModel
  - [ ] 5.3 实现 MainScreen 主界面 (Compose)
  - [ ] 5.4 实现 SettingsScreen 设置界面 (Compose)
  - [ ] 5.5 创建 VoicePresetCard 等可复用组件

- [ ] 6. 实现悬浮窗服务
  - [ ] 6.1 创建 FloatingWindowService 悬浮窗服务
  - [ ] 6.2 实现悬浮窗 UI 布局
  - [ ] 6.3 实现悬浮窗控制逻辑

- [ ] 7. 权限与配置
  - [ ] 7.1 实现麦克风权限请求
  - [ ] 7.2 实现悬浮窗权限请求
  - [ ] 7.3 配置 AndroidManifest.xml 权限

- [ ] 8. 检查点 - 确认项目可编译
  - [ ] 8.1 运行 assembleDebug 构建，确认无编译错误

- [ ] 9. 添加资源与图标
  - [ ] 9.1 添加预设音色图标资源
  - [ ] 9.2 配置 strings.xml 和 colors.xml
  - [ ] 9.3 添加内置预设音色数据

- [ ] 10. 优化与测试
  - [ ]* 10.1 编写 ViewModel 单元测试
  - [ ]* 10.2 编写 UseCase 单元测试
  - [ ]* 10.3 性能测试与优化
