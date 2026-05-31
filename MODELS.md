# AI 变声模型说明

## 模型准备

要使用真实的 AI 变声模型，需要：

### 1. 获取模型

可以使用以下开源项目训练模型：
- [RVC (Retrieval-based Voice Conversion)](https://github.com/RVC-Project/Retrieval-based-Voice-Conversion)
- [SO-VITS-SVC](https://github.com/svc-develop-team/so-vits-svc)
- [DiffSVC](https://github.com/prophesier/diff-svc)

### 2. 转换为 TFLite

训练完成后，使用 TensorFlow Lite 转换器：

```python
import tensorflow as tf

# 加载训练好的模型
model = tf.keras.models.load_model('your_model.h5')

# 转换为 TFLite
converter = tf.lite.TFLiteConverter.from_keras_model(model)
converter.optimizations = [tf.lite.Optimize.DEFAULT]
converter.target_spec.supported_ops = [
    tf.lite.OpsSet.TFLITE_BUILTINS,
    tf.lite.OpsSet.SELECT_TF_OPS
]
converter._experimental_lower_tensor_list_ops = False

tflite_model = converter.convert()

# 保存模型
with open('voice_model.tflite', 'wb') as f:
    f.write(tflite_model)
```

### 3. 放置模型

将转换后的模型文件放入 `app/src/main/assets/models/` 目录：

```
app/src/main/assets/models/
├── loli_voice.tflite
├── yujie_voice.tflite
├── qingshu_voice.tflite
├── dashu_voice.tflite
├── robot_voice.tflite
├── cartoon_voice.tflite
├── monster_voice.tflite
└── baby_voice.tflite
```

## 模型架构要求

### 输入格式
- 采样率: 16000 Hz
- 音频长度: 256 样本 (约 16ms)
- 格式: Float32 归一化到 [-1, 1]

### 输出格式
- 采样率: 16000 Hz  
- 音频长度: 256 样本
- 格式: Float32 归一化到 [-1, 1]

## 当前实现

应用当前使用 DSP (数字信号处理) 算法进行变声：

- **音调调整**: 基于重采样算法
- **语速调整**: 时间拉伸算法
- **共振峰调整**: 频谱修改

AI 模式可作为备选，当 TFLite 模型可用时自动启用。
