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

### 资源配置系统

该库使用基于 XML 的复杂主题配置系统：

- **`basic_colors.xml`** - 基础颜色定义 (color_normal, color_selected, color_disabled, color_pressed)
- **`basic_dimens.xml`** - 尺寸定义
- **`basic_alphas.xml`** - 透明度值
- **`os_weight_view_state.xml`** - 16 个视图状态的优先级顺序（状态组合具有更高优先级）
- **`os_weight_color.xml`** - 颜色状态优先级映射
- **`os_weight_text_size.xml`** - 文字大小状态优先级
- **`os_scheme_*.xml`** - 基于方案的主题配置

16 个视图状态的优先级顺序（从高到低）：
1. 选中 & 禁用 (13)
2. 激活 & 按压 (12)
3. 选中 & 按压 (11)
4. 长按 (10)
5. 长按 (15) - 备用
6. 勾选 (14)
7. 按压 (4)
8. 选中 (1)
9. 激活 (5)
10. 禁用 (3)
11. 焦点 (2)
12. 加速 (6)
13. 悬停 (7)
14. 拖拽可接受 (8)
15. 拖拽悬停 (9)
16. 正常 (0) - 默认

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
