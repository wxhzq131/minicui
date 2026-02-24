# Path 使用 Demo - 完整指南

这是一个简化的 Android demo，展示如何使用 Path 类生成形状，以及如何在多个 Helper 之间协作。

## 📁 文件清单

```
docs/demo/
├── OSShapeHelper.kt                # 形状路径生成器
├── OSBorderHelper.kt               # 边框绘制器
├── ShapeBorderDemoView.kt          # 自定义 View
├── ShapeBorderDemoActivity.kt      # Demo Activity
├── activity_shape_border_demo.xml  # 布局文件
└── README.md                       # 本文件
```

## 🎯 核心概念

### 1. Path 是什么？
Path 是 Android 中用于描述几何路径的对象。它可以存储：
- 直线
- 曲线（贝塞尔曲线）
- 矩形、椭圆、圆角矩形等形状

### 2. 为什么使用 Path？
- **性能优化**：复用 Path 对象，避免重复创建
- **复杂形状**：支持各种复杂图形
- **跨组件共享**：一个 Path 可以被多个组件使用（绘制、剪裁、动画等）

## 📦 使用方法

### 步骤 1：复制文件到你的项目

将以下文件复制到你的 Android 项目：

```
你的项目/
└── app/src/main/java/com/demo/path/
    ├── OSShapeHelper.kt
    ├── OSBorderHelper.kt
    ├── ShapeBorderDemoView.kt
    └── ShapeBorderDemoActivity.kt
```

布局文件复制到：
```
你的项目/
└── app/src/main/res/layout/
    └── activity_shape_border_demo.xml
```

### 步骤 2：修改包名

如果你的项目包名不是 `com.demo.path`，请修改每个文件的第一行：

```kotlin
// 原来的包名
package com.demo.path

// 改为你的包名
package com.yourcompany.yourapp
```

### 步骤 3：注册 Activity

在 `AndroidManifest.xml` 中注册：

```xml
<activity
    android:name="com.demo.path.ShapeBorderDemoActivity"
    android:exported="true">
    <intent-filter>
        <action android:name="android.intent.action.MAIN" />
        <category android:name="android.intent.category.LAUNCHER" />
    </intent-filter>
</activity>
```

### 步骤 4：添加依赖（如果需要）

如果使用 Kotlin synthetic（View binding），在 `build.gradle` 中添加：

```gradle
plugins {
    id 'kotlin-android-extensions'
}
```

或者使用 ViewBinding 替代 synthetic。

### 步骤 5：运行

编译并运行项目，你将看到一个交互式界面，可以：
- 切换不同形状
- 调整圆角半径
- 调整边框宽度和颜色
- 实时预览效果

## 🔍 核心代码解析

### OSShapeHelper - 生成 Path

```kotlin
class OSShapeHelper {
    private val path = Path()  // ✅ 复用对象

    fun updatePath(width: Int, height: Int) {
        path.reset()  // ✅ 清空而不是重新创建

        when (shapeType) {
            ShapeType.RECTANGLE -> {
                path.addRect(bounds, Path.Direction.CW)  // 矩形
            }
            ShapeType.OVAL -> {
                path.addOval(bounds, Path.Direction.CW)  // 椭圆
            }
            ShapeType.ROUND_RECT -> {
                path.addRoundRect(bounds, radius, radius, Path.Direction.CW)  // 圆角矩形
            }
        }
    }

    fun getShapePath(): Path = path  // 对外提供接口
}
```

**关键点**：
- ✅ 复用 Path 对象（`reset()` 而非重新创建）
- ✅ 使用 `Path.Direction.CW`（顺时针）构建路径

### OSBorderHelper - 使用 Path

```kotlin
class OSBorderHelper {
    private var shapePath: Path? = null
    private val borderPaint = Paint()

    init {
        borderPaint.style = Paint.Style.STROKE  // 描边模式
        borderPaint.strokeWidth = 8f            // 边框宽度
    }

    fun setShapePath(path: Path?) {
        this.shapePath = path  // 接收来自 OSShapeHelper 的 Path
    }

    fun draw(canvas: Canvas) {
        shapePath?.let {
            canvas.drawPath(it, borderPaint)  // ✅ 使用 Path 绘制
        }
    }
}
```

**关键点**：
- ✅ `Paint.Style.STROKE` 表示只描边不填充
- ✅ `canvas.drawPath()` 沿着 Path 轮廓绘制

### Helper 协作流程

```kotlin
class ShapeBorderDemoView : View {
    private val shapeHelper = OSShapeHelper()
    private val borderHelper = OSBorderHelper()

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        // 步骤1：生成 Path
        shapeHelper.updatePath(w, h)

        // 步骤2：传递 Path
        borderHelper.setShapePath(shapeHelper.getShapePath())
    }

    override fun onDraw(canvas: Canvas) {
        // 步骤3：使用 Path 绘制
        borderHelper.draw(canvas)
    }
}
```

## 📘 Path 方法详解

### 1. Path.reset()

```kotlin
path.reset()
```

**作用**：清空 Path 内部所有内容（点、线、曲线）

**优化要点**：
```kotlin
// ✅ 好的做法 - 复用对象
private val path = Path()
fun update() {
    path.reset()  // 只清空数据，对象还在
}

// ❌ 不好的做法 - 重复创建
fun update(): Path {
    return Path()  // 每次创建新对象，增加 GC 压力
}
```

### 2. Path.addRect()

```kotlin
path.addRect(rect, Path.Direction.CW)
```

**参数**：
- `rect: RectF` - 矩形的边界
- `dir: Direction` - 路径构建方向
  - `CW`（Clockwise）- 顺时针
  - `CCW`（Counter-Clockwise）- 逆时针

**方向的影响**：
- 剪裁操作的内外判断
- 填充规则（WINDING vs EVEN_ODD）
- 自相交路径的处理

### 3. Path.addOval()

```kotlin
path.addOval(oval, Path.Direction.CW)
```

**参数**：
- `oval: RectF` - 椭圆的外接矩形

**示例**：
```kotlin
// 正方形外接矩形 → 圆形
path.addOval(RectF(0f, 0f, 100f, 100f), Path.Direction.CW)

// 长方形外接矩形 → 椭圆
path.addOval(RectF(0f, 0f, 200f, 100f), Path.Direction.CW)
```

### 4. Path.addRoundRect() - 重载1

```kotlin
path.addRoundRect(rect, rx, ry, Path.Direction.CW)
```

**参数**：
- `rect: RectF` - 矩形边界
- `rx: Float` - x 轴方向的圆角半径
- `ry: Float` - y 轴方向的圆角半径

**示例**：
```kotlin
// 标准圆角（rx = ry）
path.addRoundRect(bounds, 20f, 20f, Path.Direction.CW)

// 椭圆圆角（rx ≠ ry）
path.addRoundRect(bounds, 30f, 10f, Path.Direction.CW)
```

### 5. Path.addRoundRect() - 重载2

```kotlin
path.addRoundRect(rect, radii, Path.Direction.CW)
```

**参数**：
- `rect: RectF` - 矩形边界
- `radii: FloatArray` - **8 个浮点数**，每个角的 x 和 y 半径
- `dir: Direction` - 路径方向

**radii 数组结构**：
```
索引 0,1: 左上角 (x, y)
索引 2,3: 右上角 (x, y)
索引 4,5: 右下角 (x, y)
索引 6,7: 左下角 (x, y)
```

**角顺序**（顺时针）：
```
[0,1]        [2,3]
 左上 ────── 右上
  │           │
  │           │
  │           │
[6,7]        [4,5]
 左下 ────── 右下
```

**示例**：
```kotlin
path.addRoundRect(
    bounds,
    floatArrayOf(
        30f, 30f,   // 左上角
        10f, 10f,   // 右上角
        10f, 10f,   // 右下角
        30f, 30f    // 左下角
    ),
    Path.Direction.CW
)
```

## 🎨 运行效果

运行后你将看到：

1. **形状选择器**：切换矩形、椭圆、圆角矩形、自定义圆角
2. **圆角滑块**：调整圆角半径（0-100px）
3. **边框宽度滑块**：调整边框粗细（0-50px）
4. **颜色按钮**：快速切换红、绿、蓝、黑四种颜色
5. **预览区域**：实时显示效果
6. **信息面板**：显示当前配置参数

## 📚 扩展阅读

### Path 其他常用方法

```kotlin
// 移动到起点
path.moveTo(x, y)

// 画直线到某点
path.lineTo(x, y)

// 画贝塞尔曲线
path.quadTo(controlX, controlY, endX, endY)  // 二次贝塞尔
path.cubicTo(c1x, c1y, c2x, c2y, endX, endY)  // 三次贝塞尔

// 画弧线
path.arcTo(rect, startAngle, sweepAngle)

// 闭合路径
path.close()

// 填充规则
path.fillType = Path.FillType.WINDING  // 默认
path.fillType = Path.FillType.EVEN_ODD  // 奇偶规则
```

### 实际应用场景

1. **自定义控件**：非标准形状的按钮、卡片
2. **图表绘制**：折线图、饼图、曲线图
3. **动画效果**：路径动画、形变动画
4. **剪裁操作**：图片圆角、不规则剪裁
5. **手势识别**：绘制手势路径

## ❓ 常见问题

### Q: 为什么要用 Path.Direction.CW？
A: 顺时针方向是 Android 推荐的标准，与系统 UI 组件保持一致。影响剪裁、填充等操作的结果。

### Q: Path 对象可以多次使用吗？
A: 可以！使用 `reset()` 清空后复用，这是性能优化的关键。

### Q: 如何绘制填充的形状？
A: 设置 Paint 的 style：
```kotlin
paint.style = Paint.Style.FILL  // 填充
paint.style = Paint.Style.STROKE  // 描边
paint.style = Paint.Style.FILL_AND_STROKE  // 填充+描边
```

### Q: radii 数组长度必须是 8 吗？
A: 是的！8 个浮点数对应 4 个角的 x 和 y 半径。

## 📝 总结

这个 demo 展示了：
1. ✅ **Path 的复用优化** - 使用 `reset()` 而非重新创建
2. ✅ **Helper 协作模式** - OSShapeHelper → OSBorderHelper
3. ✅ **Path 核心方法** - `addRect()`, `addOval()`, `addRoundRect()`
4. ✅ **Path.Direction** - 顺时针方向的重要性
5. ✅ **实际应用场景** - 自定义控件绘制

希望这个 demo 能帮助你理解 Path 的使用！
