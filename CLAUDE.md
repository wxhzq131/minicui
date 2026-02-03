# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## 项目概述

MiniCUI 是一个 Android UI 框架/库，提供简化的、状态感知的组件系统，具备高级主题能力。该库使用 16 状态主题模型（正常、选中、焦点、禁用、按压、激活、加速、悬停、拖拽状态、长按、组合状态和选中状态），并支持基于权重的优先级解析。

**技术栈**: Kotlin、Android SDK (最小 29，目标 36)、Gradle (Kotlin DSL)、AndroidX (View Binding)

## 构建命令

```bash
# 构建整个项目
./gradlew build

# 构建调试 APK
./gradlew assembleDebug

# 运行单元测试
./gradlew test

# 运行设备测试（需要连接设备/模拟器）
./gradlew connectedCheck

# 清理构建产物
./gradlew clean

# 构建特定模块
./gradlew :minicui:build    # 库模块
./gradlew :app:build        # 应用模块
```

## 项目结构

### 多模块架构

- **`app/`** - 演示应用模块 (com.nexa.minicui.app)
  - MainActivity 和 OSTextViewActivity 用于测试组件
  - 依赖 minicui 库模块

- **`minicui/`** - 核心库模块 (com.nexa.minicui)
  - 可复用的 UI 组件
  - 主题系统配置资源

### 核心组件

- **`OSTextView.kt`** - 支持状态主题的自定义 AppCompatTextView (minicui/src/main/java/com/nexa/minicui/widget/OSTextView.kt)

### 资源配置系统 (4层依赖架构)

```
第1层 - 基础定义层
├── colors.xml
│   └── 定义: text_normal, text_selected, text_active, text_disable
└── attrs.xml
    └── 声明: core_text_attr (全局属性)

第2层 - 状态方案层 (依赖第1层)
├── core_color_scheme.xml
│   └── 引用: colors.xml (@color/text_*)
│   └── 输出: core_color_foreground[14] - 14态颜色数组
└── core_alpha_scheme.xml
    └── 输出: core_color_common_alpha_1[14] - 14态透明度数组

第3层 - 样式属性层 (依赖第2层)
└── core_text_attrs.xml
    └── 声明: CoreTextAttr (core_text_color, core_text_color_alpha)

第4层 - 组件使用层
└── OSTextView.kt
    └── 读取: core_text_color → core_color_scheme.xml
    └── 读取: core_text_color_alpha → core_alpha_scheme.xml
```

**14 个视图状态的数组索引顺序：**

| 索引 | 状态 | 说明 |
|-----|------|------|
| 0 | normal | 正常 (默认) |
| 1 | selected | 选中 |
| 2 | focus | 焦点 |
| 3 | disable | 禁用 |
| 4 | press | 按压 |
| 5 | active | 激活 |
| 6 | accelerated | 加速 |
| 7 | hovered | 悬停 |
| 8 | drag_can_accept | 拖拽可接受 |
| 9 | drag_hovered | 拖拽悬停 |
| 10 | long_click | 长按 |
| 11 | select&press | 选中 & 按压 (组合态) |
| 12 | active&press | 激活 & 按压 (组合态) |
| 13 | select&disable | 选中 & 禁用 (组合态) |

## 仓库配置

本项目使用阿里云 Maven 镜像以加快国内构建速度：
- `https://maven.aliyun.com/repository/google`
- `https://maven.aliyun.com/repository/public`
- `https://maven.aliyun.com/repository/gradle-plugin`

## 开发注意事项

- **View Binding** 在两个模块中均已启用
- **Java 11** 兼容性（源码和目标）
- **Kotlin DSL** 用于所有 Gradle 脚本 (build.gradle.kts，而非 build.gradle)
- 该库处于早期开发阶段 - 最近重构时移除了许多辅助类
- 当前实现较为简单 - OSTextView 有基础的颜色初始化，但完整的状态系统尚未完全连接
