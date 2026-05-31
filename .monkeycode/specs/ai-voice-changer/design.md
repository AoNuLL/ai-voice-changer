# AI Voice Changer - Technical Design

Feature Name: ai-voice-changer
Updated: 2026-05-30

## Description

一款基于 AI 深度学习的 Android 实时语音变声应用，支持在语音通话、直播、游戏等场景中实时改变用户声音。应用采用 Clean Architecture 架构，使用 Jetpack Compose 构建 UI，ML Kit 和自研变声引擎处理音频。

## Architecture

```mermaid
graph TB
    subgraph Presentation
        UI[UI Layer - Jetpack Compose]
        VM[ViewModel]
    end
    
    subgraph Domain
        UC[Use Cases]
        ER[Entity & Repository Interfaces]
    end
    
    subgraph Data
        RL[Repository Implementations]
        DS[Data Sources - Local/Remote]
    end
    
    subgraph Core
        AC[Audio Capture - Oboe/Native]
        VC[Voice Changer Engine]
        AP[Audio Playback]
    end
    
    UI --> VM
    VM --> UC
    UC --> ER
    ER --> RL
    RL --> DS
    AC --> VC
    VC --> AP
```

## Technology Stack

| Layer | Technology |
|-------|------------|
| Language | Kotlin 1.9+ |
| UI | Jetpack Compose + Material 3 |
| Architecture | MVVM + Clean Architecture |
| DI | Hilt |
| Async | Kotlin Coroutines + Flow |
| Audio Capture | Oboe (low-latency audio) |
| Audio Processing | Custom DSP + TFLite |
| ML | TensorFlow Lite |
| Local Storage | Room Database + DataStore |
| Permissions | Accompanist Permissions |

## Components and Interfaces

### 1. Audio Pipeline (Core)

#### AudioCaptureManager
- 职责：管理麦克风音频捕获
- 接口：
  - `startCapture()` - 开始捕获
  - `stopCapture()` - 停止捕获
  - `setAudioSource(source: AudioSource)` - 设置音频源
  - `getAudioStream(): Flow<ShortArray>` - 音频流

#### VoiceChangerEngine
- 职责：AI 变声处理核心引擎
- 接口：
  - `loadModel(preset: VoicePreset)` - 加载变声模型
  - `process(audioData: ShortArray): ShortArray` - 处理音频
  - `setParameters(params: VoiceParams)` - 设置参数
  - `getLatency(): Long` - 获取延迟

#### AudioPlayerManager
- 职责：音频播放管理
- 接口：
  - `play(audioData: ByteArray)` - 播放音频
  - `stop()` - 停止播放
  - `setVolume(level: Float)` - 设置音量

### 2. Domain Layer

#### VoicePreset (Entity)
```kotlin
data class VoicePreset(
    val id: String,
    val name: String,
    val type: PresetType,
    val pitch: Float,        // 音调调整 -12 到 +12
    val speed: Float,        // 语速调整 0.5 到 2.0
    val formant: Float,      // 共振峰调整
    val modelPath: String?,   // AI 模型路径
    val isBuiltIn: Boolean,
    val iconRes: Int
)
```

#### VoiceParams (Entity)
```kotlin
data class VoiceParams(
    val pitch: Float = 0f,
    val speed: Float = 1f,
    val volume: Float = 1f,
    val intensity: Float = 1f
)
```

#### VoiceChangerRepository
```kotlin
interface VoiceChangerRepository {
    fun getPresets(): Flow<List<VoicePreset>>
    suspend fun saveCustomPreset(preset: VoicePreset)
    suspend fun deletePreset(presetId: String)
    suspend fun updateSettings(settings: AppSettings)
    fun getSettings(): Flow<AppSettings>
}
```

### 3. Use Cases

- `GetVoicePresetsUseCase` - 获取变声预设列表
- `ApplyVoicePresetUseCase` - 应用变声预设
- `SaveCustomPresetUseCase` - 保存自定义预设
- `StartVoiceChangerUseCase` - 启动变声
- `StopVoiceChangerUseCase` - 停止变声
- `RecordAudioUseCase` - 录音功能

### 4. Presentation Layer

#### MainScreen (UI)
- 变声预设选择区（横向滚动卡片列表）
- 当前选中预设高亮显示
- 快捷录音按钮
- 设置入口按钮

#### VoiceSettingsScreen (UI)
- 音调滑块 (-12 ~ +12)
- 语速滑块 (0.5x ~ 2.0x)
- 音量滑块 (0% ~ 200%)
- 变声强度滑块
- 实时预览功能

#### FloatingWindowService
- 悬浮窗服务
- 快速切换音色
- 开关变声

## Data Models

### Room Entities

```kotlin
@Entity(tableName = "voice_presets")
data class VoicePresetEntity(
    @PrimaryKey val id: String,
    val name: String,
    val type: String,
    val pitch: Float,
    val speed: Float,
    val formant: Float,
    val modelPath: String?,
    val isBuiltIn: Boolean,
    val iconName: String
)

@Entity(tableName = "settings")
data class SettingsEntity(
    @PrimaryKey val key: String,
    val value: String
)
```

### DataStore

```kotlin
data class AppSettings(
    val currentPresetId: String,
    val isFloatingWindowEnabled: Boolean,
    val isDarkTheme: Boolean,
    val outputDevice: OutputDevice,
    val inputDevice: InputDevice
)
```

## Correctness Properties

1. 音频处理延迟必须在 100ms 以内
2. CPU 占用不超过 30%
3. 内存占用不超过 200MB
4. 所有预设必须在 500ms 内加载完成
5. 录音文件必须完整保存，中途退出不丢失
6. 设置修改必须实时生效

## Error Handling

| Scenario | Handling |
|----------|----------|
| 麦克风权限被拒绝 | 显示权限引导弹窗 |
| AI 模型加载失败 | 回退到 DSP 模式，显示提示 |
| 悬浮窗权限被拒绝 | 禁用悬浮窗功能 |
| 设备不支持低延迟音频 | 显示警告提示 |
| 存储空间不足 | 提示用户清理空间 |
| 音频管线异常 | 自动重试 3 次，失败后提示用户 |

## Test Strategy

### Unit Tests
- ViewModel 业务逻辑测试
- Use Case 单元测试
- Repository 单元测试

### Integration Tests
- 音频管线集成测试
- 预设管理功能测试

### UI Tests
- Compose 组件测试
- 用户交互流程测试

### Performance Tests
- 延迟测试
- 内存占用测试
- CPU 占用测试

## File Structure

```
app/
├── src/main/
│   ├── java/com/voicechanger/
│   │   ├── di/                    # Hilt 模块
│   │   ├── data/
│   │   │   ├── local/             # Room + DataStore
│   │   │   └── repository/        # Repository 实现
│   │   ├── domain/
│   │   │   ├── model/              # 实体类
│   │   │   ├── repository/        # Repository 接口
│   │   │   └── usecase/           # Use Cases
│   │   ├── presentation/
│   │   │   ├── ui/
│   │   │   │   ├── main/          # 主界面
│   │   │   │   ├── settings/      # 设置界面
│   │   │   │   └── components/    # 可复用组件
│   │   │   └── viewmodel/         # ViewModels
│   │   ├── core/
│   │   │   ├── audio/
│   │   │   │   ├── capture/       # 音频捕获
│   │   │   │   ├── player/        # 音频播放
│   │   │   │   └── processor/     # 变声处理
│   │   │   └── engine/            # 变声引擎
│   │   └── service/
│   │       └── floating/          # 悬浮窗服务
│   └── res/
│       ├── drawable/              # 图标资源
│       └── values/                # 字符串/颜色
```

## Build Configuration

- Gradle: 8.2+
- AGP: 8.2.0
- Min SDK: 26 (Android 8.0)
- Target SDK: 34
- NDK: 25+
