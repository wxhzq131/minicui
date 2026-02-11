# CommonUI绘制与动效参考指南

本文档分析 [android-open-source-project-analysis](https://github.com/suceser/android-open-source-project-analysis) 仓库中与 commonui 相关的核心内容，帮助你理解 Android 绘制与动效机制，从而掌握 commonui 的设计原理。

## 📋 快速导航

- [整体架构概览](#整体架构概览) - **推荐首先阅读**
- [学习路径规划](#学习路径规划) - 选择适合你的学习路线
- [绘制基础](#一绘制基础-canvaspaintpath) - 理解 commonui 的视觉渲染
- [交互与动效](#二交互与动效-animationstate) - 理解 commonui 的动态效果
- [动效分类与性能优化](#三动效分类与性能优化) - RecyclerView优化、模块隔离设计 ⭐
- [进阶主题](#四进阶主题) - Target收集、状态拓展、Lottie集成 ⭐
- [核心模块映射](#核心模块映射) - commonui 与 Android 原生的对应关系

---

## 整体架构概览

### commonui 是什么？

commonui 是一个 **Android UI 组件库**，提供 **iOS 风格**的控件和动效。它的核心是通过扩展 Android 的 View 绘制和动画系统，实现了一套原子级的辅助模块架构。

```
┌─────────────────────────────────────────────────────────────┐
│                     commonui 架构图                          │
├─────────────────────────────────────────────────────────────┤
│                                                               │
│  ┌─────────────────────────────────────────────────────┐   │
│  │              AtomicLevelHelper                       │   │
│  │  （原子级辅助模块管理器 - 核心调度中心）              │   │
│  └─────────────────────────────────────────────────────┘   │
│                          ↓                                  │
│  ┌─────────────────────────────────────────────────────┐   │
│  │         按固定顺序调用的 Helper 模块                  │   │
│  ├─────────────────────────────────────────────────────┤   │
│  │  1. OSViewStateHelper  - 状态管理（必须第一个）       │   │
│  │  2. OSColorHelper       - 颜色管理                    │   │
│  │  3. OSShapeHelper       - 形状/Drawable 管理         │   │
│  │  4. OsShadowHelper      - 阴影渲染                   │   │
│  │  5. OSBorderHelper      - 边框渲染                   │   │
│  │  6. OSFillingHelper     - 背景/前景填充              │   │
│  │  7. OSAnimationHelper   - 动画框架 ⭐                │   │
│  │  8. OSTextHelper        - 文本渲染                   │   │
│  │  9. OSLayoutEdgeHelper  - 可滚动容器边缘效果         │   │
│  └─────────────────────────────────────────────────────┘   │
│                          ↓                                  │
│  ┌─────────────────────────────────────────────────────┐   │
│  │                   Android View                       │   │
│  │           (extends View / TextView / etc.)           │   │
│  └─────────────────────────────────────────────────────┘   │
│                                                               │
└─────────────────────────────────────────────────────────────┘
```

### 关键设计特点

| 特性 | 说明 | 对应 Android 原生 |
|------|------|------------------|
| **分层渲染** | 阴影 → 边框 → 填充 → 内容 → 前景 | `View.draw()` 六步流程 |
| **状态驱动** | 权重系统自动计算当前状态 | `drawableStateChanged()` |
| **配置化** | XML Style 集中管理样式和动画 | `res/values/styles.xml` |
| **iOS 风格** | 自定义缓动函数、视觉样式 | 无原生对应 |
| **原子化模块** | 每个 Helper 职责单一、可组合 | 无原生对应 |
| **性能优化** | Canvas变换代替布局、对象池复用 | 无原生对应（⭐核心优势） |

### 文档结构

```
docs/
├── 03Android界面开发：View自定义实践绘制篇.md  ← 绘制基础
├── 04Android界面开发：View自定义实践交互篇.md  ← 交互与动效
└── android-open-source-project-analysis-guide.md  ← 本文档（含性能优化、进阶主题）
```

**新增章节**：
- **三、动效分类与性能优化** - RecyclerView 优化、模块隔离设计
- **四、进阶主题** - Target 收集、状态拓展（16位 vs 10位）、Lottie 集成、常见问题 FAQ

**学习顺序**：先绘制 → 后交互 → 性能优化 → 进阶主题 → 结合源码理解

---

## 学习路径规划

### 路径 A：快速上手（1-2 天）

**适合**：需要快速理解 commonui 原理的开发者

```
1. 阅读本文档的「整体架构概览」 ← 你在这里
   ↓
2. 查看「核心模块映射」表
   ↓
3. 按需查阅绘制篇/交互篇的具体章节
   ↓
4. 对照 commonui 源码阅读
```

### 路径 B：系统学习（5-7 天）

**适合**：想全面掌握底层原理的开发者

```
第一天：绘制基础
  ├─ View 绘制流程
  ├─ Paint 类详解
  ├─ Canvas 类详解
  └─ Path 类详解

第二天：视觉样式
  ├─ 颜色处理（Shader、ColorFilter）
  ├─ 特殊效果（阴影、模糊、PathEffect）
  └─ 对照 commonui 的视觉 Helper

第三天：交互基础
  ├─ 触摸事件分发机制
  ├─ View 状态系统
  └─ OSViewStateHelper 实现

第四天：动画系统
  ├─ View Animation 原理
  ├─ Property Animation 原理
  ├─ 插值器与动画曲线
  └─ OSAnimationHelper 实现

第五天：性能优化 ⭐
  ├─ RecyclerView 动效优化（1次布局+19次动效）
  ├─ 模块隔离设计
  ├─ dispatchAnimation 接口
  └─ 对象池模式

第六天：进阶主题 ⭐
  ├─ Target 信息收集机制
  ├─ 状态拓展（16位 vs 10位）
  ├─ Lottie 动画集成
  └─ 常见问题 FAQ

第七天：综合实践
  ├─ 阅读示例代码
  ├─ 运行 demo 项目
  └─ 尝试自定义控件
```

### 路径 C：问题驱动

**适合**：在开发中遇到具体问题需要解决

| 问题 | 查看章节 | 新增 |
|------|---------|------|
| 如何绘制圆角矩形？ | 绘制篇 4.1 Path 添加图形 | |
| 如何实现渐变背景？ | 绘制篇 2.1 Shader | |
| 如何添加阴影效果？ | 绘制篇 2.3 setShadowLayer | |
| 如何实现按下动画？ | 交互篇 三、状态管理与动画触发 | |
| 如何自定义缓动函数？ | 交互篇 四、插值器与动画曲线 | |
| RecyclerView 动画卡顿？ | 三、3.2 RecyclerView 动效优化 ⭐ | ✨ |
| 如何实现手势跟随？ | 三、3.1 操作动效（手势动效） ⭐ | ✨ |
| 如何自定义原子动效？ | 四、4.4 FAQ - Q3 ⭐ | ✨ |
| 动画结束后如何保持状态？ | 四、4.4 FAQ - Q4 ⭐ | ✨ |
| 如何实现长按动效？ | 四、4.2 状态拓展 ⭐ | ✨ |
| 动画卡顿怎么优化？ | 交互篇 五、动画性能优化 / 三、3.5 性能优化总结 ⭐ | ✨ |

---

## 一、绘制基础（Canvas、Paint、Path）

> **为什么先学绘制？**
>
> 绘制是动画的基础。commonui 的动效本质上是通过 Canvas 的几何变换逐帧绘制的。不理解绘制就无法理解动画。
>
> **对应文档**：`03Android界面开发：View自定义实践绘制篇.md`

### 1.1 View 绘制流程

**Android 原生流程**：

```java
// View.draw() 完整的六步流程
1. drawBackground()    - 绘制背景
2. onDraw()            - 绘制主体内容
3. dispatchDraw()      - 绘制子 View（仅 ViewGroup）
4. onDrawForeground()  - 绘制前景（滚动条、边缘效果）
```

**补充说明**：
- 第 2 步 `onDraw()` 之前会先执行 `canvas.save()` 保存画布状态
- 第 4 步 `onDrawForeground()` 之后会执行 `canvas.restoreToCount()` 恢复画布状态
- 这一对 `save()` 和 `restoreToCount()` 操作保证了绘制状态的正确性
- 如果是 ViewGroup，`dispatchDraw()` 会遍历并绘制所有子 View

**commonui 的扩展**：

```kotlin
// AtomicLevelHelper.draw() - 按顺序调用各个 Helper
fun draw(canvas: Canvas) {
    helperList.forEach { it.draw(canvas) }
    // 实际执行顺序：
    // 1. OsShadowHelper.draw()      - 阴影
    // 2. OSShapeHelper.draw()       - 形状
    // 3. OSBorderHelper.draw()      - 边框
    // 4. OSFillingHelper.draw()     - 填充
    // 5. 内容层绘制（如文字）
    // 6. 前景层绘制
}
```

**关键理解**：
- commonui 通过控制绘制顺序实现分层渲染
- 每个 Helper 职责单一，只负责绘制自己的层
- 这正是 Android View 绘制流程的扩展

**文档位置**：绘制篇 → 一、View

### 1.2 Paint 类 - 画笔控制

Paint 是绘制工具，对应 commonui 的各个视觉 Helper。

#### 颜色处理

| Paint 方法 | 作用 | 对应 commonui | 文档位置 |
|-----------|------|--------------|---------|
| `setShader(Shader)` | 着色器（渐变） | `OSFillingHelper` | 绘制篇 2.1 |
| `setColorFilter()` | 颜色过滤 | `OSColorHelper` | 绘制篇 2.1 |
| `setXfermode()` | 图像混合 | `OSColorHelper` | 绘制篇 2.1 |

**常见 Shader**：

```java
// 线性渐变
new LinearGradient(x0, y0, x1, y1, color0, color1, TileMode.CLAMP)

// 辐射渐变
new RadialGradient(centerX, centerY, radius, centerColor, edgeColor, TileMode)

// 位图着色
new BitmapShader(bitmap, TileModeX, TileModeY)
```

#### 特殊效果

| Paint 方法 | 作用 | 对应 commonui | 文档位置 |
|-----------|------|--------------|---------|
| `setShadowLayer()` | 阴影效果 | `OsShadowHelper` | 绘制篇 2.3 |
| `setMaskFilter()` | 图层遮罩（模糊） | - | 绘制篇 2.3 |
| `setPathEffect()` | 路径轮廓效果 | `OSBorderHelper` | 绘制篇 2.3 |

**常见 PathEffect**：

```java
// 圆角拐角
new CornerPathEffect(radius)

// 虚线效果
new DashPathEffect(new float[]{20, 10, 5, 10}, 0)
```

**文档位置**：绘制篇 → 二、Paint

### 1.3 Canvas 类 - 绘制操作

Canvas 是绘制表面，对应 commonui 的绘制执行层。

#### 基础绘制方法

```java
canvas.drawCircle(cx, cy, radius, paint)      // 圆形
canvas.drawRect(left, top, right, bottom, paint)  // 矩形
canvas.drawPath(path, paint)                  // 自定义路径
canvas.drawText(text, x, y, paint)            // 文字
```

#### 范围裁切

```java
canvas.save()
canvas.clipRect(left, top, right, bottom)  // 矩形裁切
canvas.clipPath(path)                      // 路径裁切
// 绘制内容（只显示在裁切区域内）
canvas.restore()
```

**对应 commonui**：`OSShapeHelper` 的形状裁切功能

#### 几何变换（动画基础）

```java
canvas.save()
canvas.translate(dx, dy)    // 平移
canvas.rotate(degrees)      // 旋转
canvas.scale(sx, sy)        // 缩放
canvas.skew(sx, sy)         // 扭曲
// 绘制内容
canvas.restore()
```

**重要特性**：
- Canvas 几何变换的顺序是**相反的**
- 代码中写的顺序，执行时是反的
- 这是理解动画的关键

**对应 commonui**：`OSAnimation` 动画通过 Canvas 变换实现

**文档位置**：绘制篇 → 三、Canvas

### 1.4 Path 类 - 路径描述

Path 描述绘制路径，对应 `OSShapeHelper` 的形状管理。

#### 添加图形

```java
path.addCircle(x, y, radius, dir)       // 圆形
path.addRect(left, top, right, bottom, dir)  // 矩形
path.addRoundRect(...)                 // 圆角矩形
path.addArc(...)                       // 弧线
```

#### 画线（贝塞尔曲线）

```java
// 二阶贝塞尔曲线（1个控制点）
path.quadTo(x1, y1, x2, y2)

// 三阶贝塞尔曲线（2个控制点）
path.cubicTo(x1, y1, x2, y2, x3, y3)
```

**应用场景**：
- 波浪效果（WaveView 示例）
- 弹性动画
- 自定义形状

**文档位置**：绘制篇 → 四、Path

---

## 二、交互与动效（Animation、State）

> **前置知识**：理解 Canvas 的基本使用和几何变换是理解动效的前提。

**对应文档**：`04Android界面开发：View自定义实践交互篇.md`

### 2.1 触摸事件分发

**Android 事件分发流程**：

```
Activity
  ↓
DecorView
  ↓
ViewGroup.dispatchTouchEvent()
  ├→ onInterceptTouchEvent() - 是否拦截？
  │    ├→ YES → 自身处理 onTouchEvent()
  │    └→ NO  → 继续分发给子 View
  ↓
View.onTouchEvent()
```

**对应 commonui**：

```kotlin
// OSViewStateHelper.onTouchEvent() - 禁用状态点击处理
private fun handleDisableClick(event: MotionEvent): Boolean {
    // 即使 View 禁用，如果是纯点击（未滑动），仍然触发
    if (!targetView.isEnabled && targetView.isContextClickable && !isMoved) {
        targetView.performClick()
        return true
    }
}
```

**文档位置**：交互篇 → 一、View 事件分发机制

### 2.2 动画系统架构

**Android 动画体系**：

| 类型 | API | 特点 | 使用场景 |
|------|-----|------|---------|
| View Animation | `Animation` | 早期 API，只改变视觉效果 | 简单的视图动画 |
| Property Animation | `Animator` | Android 3.0+，真实改变属性 | 复杂动画、交互反馈 |
| Drawable Animation | `AnimationDrawable` | 帧动画 | 加载动画、序列图 |

**commonui 的选择**：
- 主要基于 `View Animation`（继承 `Animation` 类）
- 支持 `Property Animation` 的属性修改能力
- 扩展了自定义插值器和动画效果

**核心源码分析**：

```java
// Animation.java - Android 源码核心流程
public boolean getTransformation(long currentTime, Transformation outTransformation) {
    // 计算归一化时间 (0.0 ~ 1.0)
    float normalizedTime = (currentTime - mStartTime) / (float) duration;

    // 应用插值器
    float interpolatedTime = mInterpolator.getInterpolation(normalizedTime);

    // 关键方法：子类实现具体的变换逻辑
    applyTransformation(interpolatedTime, outTransformation);
}
```

**对应 commonui 实现**：

```kotlin
// OSAnimation.kt - commonui 核心实现
abstract class OSAnimation(val start: Float, val end: Float, val direction: Int) : Animation() {
    protected var mCurrent = start

    override fun applyTransformation(interpolatedTime: Float, t: Transformation) {
        mCurrent = start + (end - start) * interpolatedTime
    }
}
```

**设计亮点**：
- 通过 `mCurrent` 保存当前值，支持动画衔接
- `subAnimation()` 方法从当前状态平滑过渡到目标状态

**文档位置**：交互篇 → 二、动画系统架构

### 2.3 状态管理与动画触发

**Android 原生状态系统**：

```java
// View.java - 状态定义
public static final int[] PRESSED_STATE_SET = {
    com.android.internal.R.attr.state_pressed
};
public static final int[] SELECTED_STATE_SET = {
    com.android.internal.R.attr.state_selected
};
// ... 更多状态
```

**StateListAnimator**（Android 5.0+）：

```xml
<!-- res/animator/state_animator.xml -->
<selector>
    <item android:state_pressed="true">
        <objectAnimator
            android:propertyName="scaleX"
            android:duration="100"
            android:valueTo="0.9" />
    </item>
    <item>
        <objectAnimator
            android:propertyName="scaleX"
            android:duration="100"
            android:valueTo="1.0" />
    </item>
</selector>
```

**commonui 的状态驱动动画**：

```kotlin
// OSViewStateHelper.kt - 状态权重系统
fun drawableStateChanged(drawableState: IntArray) {
    mHelperContext.get()?.getAllHelpers()?.forEach { helper ->
        // 1. 获取该 Helper 的状态权重配置
        val stateWeightConfig = STATE_DEFAULT_WEIGHT_CONFIG_MAP[helper.getHelperType()]

        // 2. 计算 State Binary（位掩码）
        val stateBinary = getStateBinary(drawableState)

        // 3. 分发状态变化
        dispatchStateEnter(stateWeightConfig, stateBinary, helper)
    }
}
```

**状态二进制表示**（位掩码优化）：

```kotlin
companion object {
    private const val BINARY_NORMAL        = 0b000000000000
    private const val BINARY_SELECT        = 0b010000000000
    private const val BINARY_FOCUS         = 0b001000000000
    private const val BINARY_DISABLE       = 0b000100000000
    private const val BINARY_PRESS         = 0b000010000000
    // ... 通过位运算快速判断状态组合
}
```

**动画触发流程**：

```
状态变化 → OSViewStateHelper.drawableStateChanged()
         ↓
       计算状态权重 → mHelperPreViewState[key]
         ↓
    OSAnimationHelper.onStateChange(state)
         ↓
    从 mSceneConfigTarget[state] 获取动画配置
         ↓
      ViewAnimationCompat.dispatchAnimation()
         ↓
    OSAnimation.applyTransformation() 每帧计算
```

**文档位置**：交互篇 → 三、状态管理与动画触发

### 2.4 插值器与动画曲线

**Interpolator 原理**：

```java
// Interpolator.java - Android 源码
public interface Interpolator extends TimeInterpolator {
    // 只有一个方法：输入 0~1，返回 0~1
    float getInterpolation(float input);
}
```

**在动画中的应用**：

```java
// Animation.java
boolean getTransformation(long currentTime, Transformation outTransformation) {
    float normalizedTime = (currentTime - mStartTime) / (float) duration;
    // 应用插值器
    float interpolatedTime = mInterpolator.getInterpolation(normalizedTime);
    // 使用插值后的时间
    applyTransformation(interpolatedTime, outTransformation);
}
```

**commonui 的缓动函数库**：

```kotlin
// EaseInOutCubicInterpolator.kt
class EaseInOutCubicInterpolator : Interpolator {
    override fun getInterpolation(t: Float): Float {
        return easeInOutCubic(t.toDouble()).toFloat()
    }

    private fun easeInOutCubic(x: Double): Double {
        return if (x < 0.5) {
            4 * x * x * x  // 前半段：三次方加速
        } else {
            1 - Math.pow(-2 * x + 2, 3.0) / 2  // 后半段：三次方减速
        }
    }
}
```

**完整缓动函数库**：

| commonui | 效果 | Android 原生 | 差异 |
|----------|------|-------------|------|
| EaseInOutCubic | 三次缓动 | AccelerateDecelerateInterpolator | cubic 更平滑 |
| EaseInOutElastic | 弹性缓动 | - | 原生无 |
| EaseInSine | 缓入 | - | 原生无 |
| EaseOutSine | 缓出 | - | 原生无 |

**文档位置**：交互篇 → 四、插值器与动画曲线

### 2.5 动画性能优化

**硬件加速**：

```xml
<!-- AndroidManifest.xml - 全局启用 -->
<application android:hardwareAccelerated="true">

<!-- 单个 View -->
<View android:layerType="hardware" />
```

**commonui 的优化策略**：

```kotlin
// OSAnimationHelper.kt - 可见性检查
internal fun dispatchVisibilityChanged(visibility: Int) {
    val target = mFriend.get() as? View ?: return
    if (visibility == View.VISIBLE) resumeAnimation()
    else target.clearAnimation() // 不可见时停止动画
}
```

**对象池模式**：

```kotlin
// AnimInfo.kt - 对象池实现
companion object {
    private var sPool: AnimInfo? = null
    private const val MAX_POOL_SIZE = 50

    fun obtain(): AnimInfo {
        synchronized(sPoolSync) {
            if (sPool != null) {
                val animInfo = sPool!!
                sPool = animInfo.next
                sPoolSize--
                return animInfo
            }
        }
        return AnimInfo()
    }
}
```

**内存优化效果**：
- 减少 GC 压力
- 避免动画卡顿
- 提升帧率稳定性

**文档位置**：交互篇 → 五、动画性能优化

---

## 三、动效分类与性能优化

> **为什么需要单独章节讲解？**
>
> commonui 的动效系统不仅仅是动画，更是一种**性能优化策略**。通过 Canvas 变换代替触发布局，commonui 实现了极致的性能优化。

### 3.1 动效分类：状态动效 vs 操作动效

commonui 将动效分为两大类，对应不同的触发机制和实现方式。

#### 状态动效

**定义**：由 View 状态变化触发的动画

| 状态 | 说明 | 触发时机 |
|------|------|---------|
| NORMAL | 普通状态 | 默认状态 |
| PRESSED | 按下状态 | 手指按下 |
| SELECTED | 选中状态 | 被选中 |
| DISABLED | 禁用状态 | setEnabled(false) |
| FOCUSED | 聚焦状态 | 获得焦点 |

**实现原理**：

```kotlin
// OSViewStateHelper.kt - 状态变化触发
fun drawableStateChanged(drawableState: IntArray) {
    // 1. 计算状态权重
    val stateBinary = getStateBinary(drawableState)

    // 2. 分发状态变化
    dispatchStateEnter(stateWeightConfig, stateBinary, helper)
}

// OSAnimationHelper.kt - 监听状态变化触发动画
override fun onStateChange(state: Int, inOrOutStatus: Int) {
    mState = if (inOrOutStatus == 1) state else -state
    processAnimationConfig(mState, mFriend.get())
}
```

**特点**：
- ✅ 配置驱动（XML Style）
- ✅ 复用状态处理能力
- ✅ 不触发布局（Canvas 变换）
- ✅ 性能最优

**文档位置**：交互篇 → 三、状态管理与动画触发

#### 操作动效（手势动效）

**定义**：由用户手势操作触发的动画

| 手势 | 说明 | 应用场景 |
|------|------|---------|
| 滑动 | 手指拖动 | 列表滚动跟随 |
| 边缘滑动 | 滑到边界 | 回弹效果 |
| 长按 | 长按触发 | 长按菜单展开 |
| 拖拽 | 拖拽移动 | 拖拽排序 |

**实现原理**：

```kotlin
// IMoveAnimation.kt - 手势动效接口
interface IMoveAnimation {
    // 手指移动时触发（实时跟随）
    fun onMoveEvent(ex: Float, ey: Float, moveX: Float, moveY: Float)

    // 边缘移动时触发（如 RecyclerView 滑到边界）
    fun onEdgeMoveEvent(ex: Float, ey: Float, moveX: Float, moveY: Float)

    // 手指停止时触发
    fun onMoveStop(ex: Float, ey: Float)

    // 绘制动效（不触发布局）
    fun draw(canvas: Canvas)
}
```

**示例：RecyclerView 边缘回弹**

```kotlin
// OSLayoutEdgeHelper.kt
override fun onEdgeMoveEvent(ex: Float, ey: Float, moveX: Float, moveY: Float) {
    // 1. 计算边缘偏移量（阻尼效果）
    val offset = calculateEdgeOffset(moveX, moveY)

    // 2. 通过 Canvas 变换实现回弹（不触发布局）
    canvas.translate(offset.x, offset.y)

    // 3. 触发重绘
    invalidate()
}
```

**特点**：
- ⚠️ 需要熟悉 View 手势逻辑
- ✅ 实时跟随用户操作
- ✅ 不触发布局（Canvas 变换）
- ⚠️ 复杂度略高

**文档位置**：交互篇 → 二、触摸事件分发机制

#### 对比总结

| 特性 | 状态动效 | 操作动效（手势动效） |
|------|---------|-------------------|
| **触发方式** | 状态变化 | 手势操作 |
| **实时性** | 配置驱动 | 实时跟随 |
| **性能** | Canvas 变换 | Canvas 变换 |
| **复杂度** | 低 | 中（需处理手势） |
| **适用场景** | 按钮反馈、状态切换 | 列表滚动、边缘效果 |

---

### 3.2 RecyclerView 动效优化：减少布局开销

**这是 commonui 最重要的性能优化之一！**

#### 问题：原生实现的性能瓶颈

假设实现一个 **RecyclerView 吸附效果**（Snap 效果）：

- 动画时长：300ms
- 帧率：60fps
- 总帧数：300ms × 60fps = **19 帧**

**原生实现的性能问题**：

```
帧1: requestLayout() → measure() → layout() → 动画绘制
帧2: requestLayout() → measure() → layout() → 动画绘制
帧3: requestLayout() → measure() → layout() → 动画绘制
...
帧19: requestLayout() → measure() → layout() → 动画绘制

总计：19次布局 + 19次绘制 = 性能瓶颈 ❌
```

**为什么每次都触发布局？**
- 原生 `ObjectAnimator` 修改 View 属性时会触发 `requestLayout()`
- `requestLayout()` 会触发整个 View 树的 measure 和 layout
- 这是非常昂贵的操作

#### commonui 的优化方案

**核心思路**：通过 **Canvas 变换** 代替属性修改，不触发布局

```kotlin
// OSAnimation.kt - 只修改绘制矩阵
abstract class OSAnimation(val start: Float, val end: Float, val direction: Int) : Animation() {
    protected var mCurrent = start

    override fun applyTransformation(interpolatedTime: Float, t: Transformation) {
        // 只计算当前值，不修改 View 属性
        mCurrent = start + (end - start) * interpolatedTime
    }
}

// OSAlphaAnimation.kt - 透明度动画示例
class OSAlphaAnimation(start: Float, end: Float) : OSAnimation(start, end, X) {
    override fun applyTransformation(interpolatedTime: Float, t: Transformation) {
        super.applyTransformation(interpolatedTime, t)
        t.alpha = mCurrent  // 只修改 Transformation 的 alpha
        // 不调用 view.setAlpha()，所以不触发布局
    }
}
```

**优化效果**：

```
commonui 实现：
帧1:  1次布局 → 19次动画绘制（通过 Canvas 变换）
帧2:  直接绘制（复用布局结果）
帧3:  直接绘制
...
帧19: 直接绘制

总计：1次布局 + 19次绘制 = 减少18次布局开销 ⚡
```

**性能提升**：

| 场景 | 原生实现 | commonui 实现 | 性能提升 |
|------|---------|---------------|---------|
| RecyclerView 吸附 | 19次布局 + 19次绘制 | **1次布局 + 19次绘制** | **减少18次布局** |
| 状态切换动画 | 每次 requestLayout | Canvas 变换 | 避免布局开销 |
| 手势跟随动画 | 实时 requestLayout | Canvas 变换 | 流畅跟随 |

#### 适用场景

✅ **推荐使用 commonui 动效的场景**：
- RecyclerView 滑动吸附效果
- 列表项状态切换动画
- 手势跟随动画
- 边缘回弹效果
- 所有不影响布局的视觉动画

❌ **不适用场景**：
- 需要改变 View 尺寸的动画（如高度展开）
- 需要重新计算位置的动画（如布局调整）

---

### 3.3 模块隔离设计

#### 设计理念

commonui 动效系统采用**模块隔离**设计，将"信息收集"与"动效执行"分离：

```
┌─────────────────────────────────────────────────────┐
│           外部责任（View / Drawable）               │
│                                                       │
│  1. 收集 target 信息（位置、方向、尺寸）            │
│  2. 启动动效（调用 dispatchAnimation）              │
│                                                       │
└──────────────────────┬──────────────────────────────┘
                       │
                       ↓ Target 信息
┌─────────────────────────────────────────────────────┐
│         动效原子层（只关心 target）                  │
│                                                       │
│  ┌───────────────────────────────────────────┐     │
│  │      OSAnimationHelper                   │     │
│  │  - 解析 XML 动效配置                    │     │
│  │  - 分发动效到 View/Drawable              │     │
│  └───────────────────────────────────────────┘     │
│                       ↓                             │
│  ┌───────────────────────────────────────────┐     │
│  │      OSEffect（原子动效）                │     │
│  │  - draw() - 绘制动效                    │     │
│  │  - onMoveEvent() - 手势跟随              │     │
│  └───────────────────────────────────────────┘     │
│                                                       │
│  统一接口：dispatchAnimation()                     │
└─────────────────────────────────────────────────────┘
```

#### 核心优势

1. **代码复用**
   - View、ViewGroup、Drawable 使用同一套动效代码
   - 保证所有 target 的动效行为一致

2. **降本增效**
   - 减少开发和维护成本
   - 新增动效只需实现 OSEffect 接口

3. **便于拓展**
   - 添加新动效不影响外部代码
   - 支持长按动效等原生不支持的功能

4. **高内聚低耦合**
   - 动效层只关心 target 信息
   - 外部只负责收集和启动

#### Target 信息收集

```kotlin
// OSTarget 接口 - 定义 target 必须提供的信息
interface OSTarget

// View 和 Drawable 都实现此接口
// 动效层通过 WeakReference<OSTarget> 持有 target
// 优点：避免内存泄漏，支持多种 target 类型
```

---

### 3.4 dispatchAnimation 接口详解

#### 接口设计

```kotlin
// IAnimationHelper.kt
interface IAnimationHelper {
    /**
     * 分发动效到目标
     *
     * @param target 动效目标（View 或 Drawable）
     * @param list 动效配置列表（AnimInfo）
     * @param callback 动画回调（开始、结束、取消等）
     */
    fun dispatchAnimation()
}
```

#### 执行流程

```
1. 收集 Target 信息
   ├─ View: bounds, visibility, location
   └─ Drawable: bounds, isVisible
   ↓
2. 构建 AnimTargetInfo
   ├─ 从 mSceneConfigTarget[state] 获取配置
   └─ 克隆 AnimInfo（对象池复用）
   ↓
3. 调用 dispatchAnimation()
   ├─ 检查目标有效性（可见性检查）
   ├─ 根据 target 类型分发
   ↓
4. 分发到具体处理器
   ├─ View → ViewAnimationCompat
   │   ├─ OSAlphaAnimation
   │   ├─ OSScaleAnimation
   │   ├─ OSRotateAnimation
   │   └─ OSTranslateAnimation
   └─ Drawable → DrawableAnimationCompat
   │   └─ OSLottieAnimation
   ↓
5. 应用动画效果
   ├─ 状态动效：通过 onStateChange() 触发
   └─ 手势动效：通过 onMoveEvent() 触发
   ↓
6. 逐帧绘制（通过 Canvas 变换，不触发布局）
```

#### 关键代码

```kotlin
// OSAnimationHelper.kt:153-163
@MainThread
fun dispatchAnimation() {
    if (Thread.currentThread() != Looper.getMainLooper().thread) return

    // 遍历所有待执行动效
    mPendingAnimTargetInfoMap.forEach { (target, list) ->
        if (list.isEmpty()) return@forEach

        // 检查目标有效性
        if (!checkTargetValid(target)) return@forEach

        // 根据 target 类型分发
        when (target) {
            is View -> ViewAnimationCompat.dispatchAnimation(target, list, mInnerCallback)
            is Drawable -> DrawableAnimationCompat.dispatchAnimation(target, list, mInnerCallback)
        }

        // 清空已处理的动效
        list.clear()
    }
}
```

#### 设计优势

| 优势 | 说明 |
|------|------|
| **统一入口** | 所有动效通过同一接口触发 |
| **类型安全** | 编译时检查目标类型 |
| **易于扩展** | 添加新动效类型只需扩展 when 分支 |
| **性能优化** | 可见性检查、对象池复用 |

---

### 3.5 性能优化总结

#### commonui 的性能优化策略

| 优化项 | 原生问题 | commonui 方案 | 性能提升 |
|-------|---------|--------------|---------|
| **布局开销** | 每次动画都触发 requestLayout | Canvas 变换，不触发布局 | **减少布局** |
| **对象创建** | 频繁创建动画对象 | 对象池模式（AnimInfo.obtain()） | **减少 GC** |
| **过度绘制** | 不控制绘制区域 | invalidate(dirtyRect) 精确刷新 | **减少绘制** |
| **可见性** | 不可见仍执行动画 | dispatchVisibilityChanged() | **节省资源** |
| **内存泄漏** | 持有 View 引用 | WeakReference<OSTarget> | **避免泄漏** |

#### 性能数据

- **RecyclerView 吸附效果**：减少 **18次布局**（19次 → 1次）
- **对象池复用**：缓存 50 个 AnimInfo 对象
- **内存抖动**：避免动画中创建对象
- **帧率稳定性**：通过 Canvas 变换保持 60fps

#### 最佳实践

1. ✅ **优先使用状态动效**（性能最优）
2. ✅ **手势动效使用 Canvas 变换**
3. ✅ **复用 AnimInfo 对象**（对象池）
4. ✅ **及时回收动画资源**
5. ❌ **避免在动画中创建对象**
6. ❌ **避免在动画中触发 requestLayout**

---

## 四、进阶主题

### 4.1 Target 信息收集机制

#### 为什么需要 Target 信息？

动效的核心是**对可视范围内的 target 进行信息收集**，基于这些信息可以做任意效果。

```kotlin
// 动效需要的 target 信息
data class TargetInfo(
    val bounds: Rect,        // 边界信息
    val location: IntArray,  // 屏幕位置
    val visibility: Int,     // 可见性
    val pivotX: Float,       // 旋转中心 X
    val pivotY: Float,       // 旋转中心 Y
    val alpha: Float         // 透明度
)
```

#### 信息收集时机

```kotlin
// ViewAnimationCompat.kt
internal fun dispatchAnimation(target: View, list: List<AnimInfo>, callback: IAnimationCallback) {
    // 1. 检查目标有效性
    if (target.visibility != View.VISIBLE) return

    // 2. 收集 target 信息
    val bounds = getTargetBounds(target)
    val location = intArrayOf(target.left, target.top)

    // 3. 应用动效（使用收集到的信息）
    applyAnimation(target, list, bounds, location)
}
```

#### 信息收集的性能考虑

- ✅ **懒加载**：只在需要时收集
- ✅ **缓存机制**：避免重复计算
- ✅ **精确刷新**：invalidate(dirtyRect)

---

### 4.2 状态拓展：16 位 vs 10 位

#### 原生状态系统的限制

Android 原生状态系统使用 `int[]` 数组表示状态，理论上支持无限状态，但实际只定义了 **10 个常用状态**：

```java
// View.java
public static final int[] PRESSED_STATE_SET = { R.attr.state_pressed };
public static final int[] SELECTED_STATE_SET = { R.attr.state_selected };
public static final int[] FOCUSED_STATE_SET = { R.attr.state_focused };
public static final int[] ENABLED_STATE_SET = { R.attr.state_enabled };
// ... 共 10 个
```

**限制**：
- 无法同时表示多种状态组合（如 PRESSED + SELECTED）
- 无法扩展自定义状态（如长按状态）

#### commonui 的状态拓展

commonui 通过 **位掩码** 表示状态，支持 **16 位状态组合**：

```kotlin
// OSViewStateHelper.kt - 状态二进制表示
companion object {
    private const val BINARY_NORMAL        = 0b000000000000  // 第0位
    private const val BINARY_SELECT        = 0b010000000000  // 第11位
    private const val BINARY_FOCUS         = 0b001000000000  // 第10位
    private const val BINARY_DISABLE       = 0b000100000000  // 第9位
    private const val BINARY_PRESS         = 0b000010000000  // 第8位
    private const val BINARY_ACTIVE        = 0b000001000000  // 第7位
    private const val BINARY_ACCELERATE    = 0b000000100000  // 第6位
    private const val BINARY_HOVER         = 0b000000010000  // 第5位
    private const val BINARY_DRAG_CAN_ACCEPT = 0b000000001000  // 第4位
    private const val BINARY_DRAG_HOVERED  = 0b000000000100  // 第3位
    private const val BINARY_LONG_CLICK    = 0b000000000010  // 第2位
    private const val BINARY_CHECKED       = 0b000000000001  // 第1位

    // 组合状态示例
    private const val BINARY_PRESS_SELECT  = 0b010010000000  // PRESSED + SELECTED
    private const val BINARY_PRESS_ACTIVE  = 0b000011000000  // PRESSED + ACTIVE
}
```

**优势**：

| 特性 | 原生（10位） | commonui（16位） |
|------|-------------|----------------|
| **状态数量** | 10 个 | 16 个 |
| **组合状态** | ❌ 难以表示 | ✅ 通过位运算支持 |
| **自定义状态** | ❌ 不支持 | ✅ 可扩展 |
| **长按状态** | ❌ 不支持 | ✅ 支持 |
| **性能** | O(n) 遍历 | O(1) 位运算 |

#### 应用场景：长按动效

**原生问题**：长按会立即触发 PRESSED 状态，无法区分"按下"和"长按生效后"

**commonui 方案**：通过状态拓展支持

```kotlin
// OSViewStateHelper.kt
fun drawableStateChanged(drawableState: IntArray) {
    // 1. 检测长按状态
    val isLongClick = detectLongClick(drawableState)

    // 2. 扩展状态数组（添加 LONG_CLICK_STATE_ATTR_ID）
    val realDrawableState = if (isLongClick) {
        drawableState + LONG_CLICK_STATE_ATTR_ID
    } else {
        drawableState
    }

    // 3. 计算状态权重
    val stateBinary = getStateBinary(realDrawableState)

    // 4. 长按状态有更高优先级
    if (stateBinary and BINARY_LONG_CLICK != 0) {
        // 触发长按动效
        dispatchStateEnter(LONG_CLICK_WEIGHT, stateBinary, helper)
    }
}
```

---

### 4.3 Lottie 动画集成

#### Lottie 简介

Lottie 是 Airbnb 开源的开源库，用于在 Android 上渲染 After Effects 动画。

#### commonui 的集成

```kotlin
// OSLottieDrawable.kt - Lottie 动画支持
class OSLottieDrawable : OSAnimationDrawable() {

    private var lottieAnimation: LottieAnimationView? = null

    // 从 JSON 文件加载动画
    fun fromJson(jsonResId: Int) {
        val json = parseJson(jsonResId)
        lottieAnimation = LottieAnimationView(context)
        lottieAnimation?.setAnimation(json)
    }

    // 控制动画播放
    override fun playAnimation() {
        lottieAnimation?.playAnimation()
    }

    override fun pauseAnimation() {
        lottieAnimation?.pauseAnimation()
    }
}
```

#### 使用示例

```xml
<!-- res/values/styles.xml -->
<style name="LottieAnimationStyle">
    <item name="os_lottie_rawRes">@raw/check_animation</item>
    <item name="os_lottie_autoPlay">true</item>
</style>
```

```kotlin
// 在代码中使用
val lottieDrawable = OSLottieDrawable()
lottieDrawable.fromJson(R.raw.check_animation)
view.setBackground(lottieDrawable)
lottieDrawable.playAnimation()
```

#### 与状态动效的结合

```kotlin
// 状态变化时播放 Lottie 动画
override fun onStateChange(state: Int, inOrOutStatus: Int) {
    if (state == STATE_CHECKED && inOrOutStatus == 1) {
        // 播放选中动画
        lottieDrawable.playAnimation()
    }
}
```

**文档位置**：commonui 源码 → `core/animation/drawable/OSLottieDrawable.kt`

---

### 4.4 常见问题 FAQ

#### Q1：为什么 commonui 的动画不触发布局？

**A**：commonui 通过修改 `Transformation` 对象而不是 View 属性来实现动画。`Transformation` 只影响绘制矩阵，不触发布局流程。

```kotlin
// ❌ 原生方式：触发布局
view.alpha = 0.5f  // 触发 requestLayout()

// ✅ commonui 方式：只修改绘制
t.alpha = 0.5f  // 只影响当前绘制，不触发布局
```

#### Q2：RecyclerView 滚动时动画卡顿怎么办？

**A**：确保使用 `OSLayoutEdgeHelper` 并开启硬件加速：

```kotlin
// 1. 开启硬件加速
recyclerView.setLayerType(View.LAYER_TYPE_HARDWARE, null)

// 2. 使用 OSLayoutEdgeHelper 实现边缘效果
val edgeHelper = OSLayoutEdgeHelper(recyclerView)
edgeHelper.onEdgeMoveEvent(ex, ey, moveX, moveY)
```

#### Q3：如何自定义原子动效？

**A**：实现 `OSEffect` 接口：

```kotlin
class MyCustomEffect : OSEffect {

    override fun draw(canvas: Canvas) {
        // 绘制自定义效果
        canvas.drawCircle(centerX, centerY, radius, paint)
    }

    override fun onMoveEvent(ex: Float, ey: Float, moveX: Float, moveY: Float) {
        // 处理移动事件
        centerX += moveX
        centerY += moveY
    }

    override fun onMoveStop(ex: Float, ey: Float) {
        // 处理停止事件
    }
}

// 注册动效
animationHelper.registerEffect("myEffect", MyCustomEffect())
```

#### Q4：动画结束后如何保持状态？

**A**：设置 `fillAfter = true`

```kotlin
val anim = OSScaleAnimation(0.8f, 1.0f)
anim.fillAfter = true  // 动画结束后保持最终状态
anim.duration = 300
view.startAnimation(anim)
```

#### Q5：如何实现动画链式执行？

**A**：使用 `AnimatorSet` 或回调：

```kotlin
// 方式1：使用 AnimatorSet
val set = AnimatorSet()
set.playSequentially(anim1, anim2, anim3)
set.start()

// 方式2：使用回调
anim1.addListener(object : AnimationListener {
    override fun onAnimationEnd(animation: Animation) {
        anim2.start()
    }
})
```

---

## 核心模块映射

### commonui Helper → Android 原生 API

| commonui 组件 | 对应的 Android 原生 API | 文档位置 | 优先级 |
|---|---|---|---|
| **OsShadowHelper** | Paint.setShadowLayer() | 绘制篇 2.3 | ⭐⭐⭐ |
| **OSBorderHelper** | Paint.setStyle(STROKE)<br>PathEffect | 绘制篇 2.3 | ⭐⭐⭐ |
| **OSFillingHelper** | Paint.setShader()<br>LinearGradient | 绘制篇 2.1 | ⭐⭐⭐ |
| **OSShapeHelper** | Path (addCircle, addRect等)<br>Canvas.clipPath() | 绘制篇 3.2, 4 | ⭐⭐⭐ |
| **OSColorHelper** | Paint.setColor()<br>ColorFilter | 绘制篇 2.1 | ⭐⭐ |
| **OSAnimationHelper** | Canvas 变换 (translate/rotate/scale)<br>Camera 3D 变换 | 交互篇 2.2 | ⭐⭐⭐ |
| **OSTextHelper** | Paint 文字处理<br>drawTextOnPath() | 绘制篇 2.2 | ⭐⭐ |
| **AtomicLevelHelper.draw()** | View.draw() 六步流程 | 绘制篇 1.1 | ⭐⭐⭐ |
| **OSViewStateHelper** | View.drawableStateChanged()<br>状态权重计算 | 交互篇 2.3 | ⭐⭐⭐ |

### 关键概念对应

#### 1. 分层渲染

**commonui 的渲染顺序**：
```
阴影 → 边框 → 填充 → 内容 → 前景
```

**Android View 的绘制顺序**：
```
drawBackground() → onDraw() → dispatchDraw() → onDrawForeground()
```

**理解要点**：
- commonui 通过控制 draw() 方法的调用顺序实现分层
- 每个 Helper 负责绘制自己的层
- 这正是 Android View 绘制流程的扩展和应用

#### 2. 状态驱动的样式变化

**commonui**：
- `OSViewStateHelper` 计算状态权重
- 各个 Helper 根据 onStateChange() 更新样式
- 支持 NORMAL、PRESSED、DISABLED 等状态

**Android 原生**：
- View 的 `drawableStateChanged()` 方法
- Drawable 的 state array 机制
- 通过 `setState()` 改变状态

#### 3. 动画系统

**commonui**：
- 基于状态变化自动触发动画
- 支持 ALPHA、SCALE、ROTATE、TRANSLATE 效果
- 自定义插值器（EaseInOutCubic 等）

**Android 原生**：
- Animator/AnimatorSet
- ViewPropertyAnimator
- Interpolator 插值器系统

**对应关系**：
- commonui 的动画配置对应 Android 的 Animator
- commonui 的插值器对应 Android 的 Interpolator
- commonui 通过 Canvas 变换实现动画，本质上是逐帧绘制

---

## 示例代码

### 绘制示例

**DrawView.java** - 基础绘制示例
- 简单的圆形绘制
- Paint 基本配置
- 路径：`demo/src/main/java/.../ui/DrawView.java`

**LabelImageView.java** - 图片标签效果
- 演示 super.onDraw() 前后绘制的区别
- Path 的使用
- 文字沿路径绘制
- 路径：`demo/src/main/java/.../ui/LabelImageView.java`

### 动画示例

**WaveView.java** - 贝塞尔曲线波浪动画
- 二阶贝塞尔曲线使用
- 控制点动态变化
- 连续动画实现
- 路径：`demo/src/main/java/.../ui/bazier/WaveView.java`

**RippleLayout.java** - 水面涟漪动画
- drawBitmapMesh 的使用
- 顶点坐标动态计算
- 路径：`demo/src/main/java/.../ui/RippleLayout.java`

---

## 关于 RenderNode

### 仓库中没有涉及 RenderNode

经过搜索，**这个仓库中没有提到 RenderNode**。

### ✅ 仓库中涉及的内容

- **应用层绘制实践** - View 自定义的 onDraw()、Paint、Canvas、Path 使用
- **View 绘制流程** - View.draw() 的六步流程
- **硬件加速的概念** - 仅在性能优化中提到"启用硬件加速"
- **过度绘制优化** - 如何减少 GPU 资源浪费

### ❌ 仓库中没有涉及的内容

- **RenderNode** - Android 硬件加速的核心组件
- **DisplayList / DisplayListCanvas** - 硬件加速绘制指令
- **RenderThread** - 独立的渲染线程
- **OpenGL ES 渲染管线** - 底层图形渲染
- **硬件加速的底层实现** - ThreadRenderer、OpenGLRenderer

### 为什么没有这些内容？

这个仓库的定位是：
- **目标读者**：应用层开发者
- **分析版本**：Android 7.1.1_r28
- **侧重点**：如何使用 View 系统进行自定义绘制，而不是底层渲染机制

### 如果想深入了解 RenderNode

**1. Android 官方源码**（frameworks/base/libs/hwui/）
- `RenderNode.h/cpp` - RenderNode 实现
- `DisplayListCanvas.cpp` - DisplayList 构建
- `OpenGLRenderer.cpp` - OpenGL 渲染器
- `ThreadRenderProxy.cpp` - 渲染线程代理

**2. 关键技术点**
- RenderNode 如何构建 DisplayList
- RenderThread 如何异步执行绘制命令
- 硬件加速缓存机制
- ProjectionCapture 和硬件加速 invalidate

**3. 推荐资源**
- Android 官方文档：Hardware Acceleration
- 《Android 开发艺术探索》- 任玉刚
- 《深入理解 Android 卷III》- 张鸿洋
- Gityuan 博客：Android 显示机制

---

## 学习建议

### 对于 commonui 开发

1. **优先学习应用层绘制**
   - 这个仓库非常适合学习 Paint、Canvas、Path 的使用
   - 理解 View 绘制流程对理解 commonui 的 Helper 系统至关重要

2. **重点关注以下部分**
   - Paint 的颜色和特效（对应 commonui 的视觉样式）
   - Canvas 的几何变换（对应 commonui 的动画）
   - Path 的使用（对应 commonui 的形状管理）

3. **结合源码学习**
   - 阅读这个仓库的文档理解原理
   - 查看 commonui 源码看实际应用
   - 运行 demo 项目看效果

### 对于渲染底层

1. **不需要急于深入 RenderNode**
   - 应用层开发可以不需要了解硬件加速细节
   - 专注于理解 View 绘制流程已经足够

2. **如果想深入**
   - 先掌握应用层绘制（Paint、Canvas）
   - 再学习硬件加速原理（RenderNode、DisplayList）
   - 最后研究 OpenGL ES 渲染管线

---

## 总结

这个仓库的核心价值在于：

✅ **深入浅出地讲解了应用层绘制**
- Paint、Canvas、Path 的详细使用
- View 自定义的实践方法
- 大量实例代码和效果图

✅ **帮助理解 commonui 的设计原理**
- Helper 系统是对 View 绘制流程的扩展
- 视觉样式系统基于 Paint 的各种特性
- 动画系统基于 Canvas 的几何变换

❌ **没有涉及硬件加速底层**
- 不包含 RenderNode 相关内容
- 不包含 DisplayList 构建过程
- 不包含 RenderThread 异步渲染

**推荐学习策略**：
1. 用这个仓库理解应用层绘制机制
2. 结合 commonui 源码理解设计模式
3. 需要时再深入硬件加速底层机制

---

## 参考链接

- [android-open-source-project-analysis GitHub 仓库](https://github.com/suceser/android-open-source-project-analysis)
- [在线阅读地址](https://zread.ai/suceser/android-open-source-project-analysis)
- [Android 官方文档 - 动画与图形](https://developer.android.com/guide/topics/graphics/overview)
- [easings.net - 缓动函数可视化](https://easings.net/)
- [cubic-bezier.com - 贝塞尔曲线工具](https://cubic-bezier.com/)
