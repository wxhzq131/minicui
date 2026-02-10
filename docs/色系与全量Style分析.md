# 色系与全量Style分析

## 一、分析目标
+ 理解 **色系** 与**全量Style**核心原理和设计思路
+ 掌握**OSColorHelper**的业务流程
+ 核心产出：场景demo演示，源码分析

---

## 二、色系设计

### 核心原理

色系系统基于**语义化颜色命名**和**状态映射**两层设计：

1. **语义化颜色**：定义具有明确含义的基础颜色值
2. **状态映射**：将 14 种视图状态映射到对应的颜色值

**数据结构：**
```
基础颜色 (basic_text_colors.xml)
    ↓
颜色方案 (core_schemes_text_colors.xml)
    ↓
颜色样式 (core_styles_text_color.xml)
    ↓
控件样式 (os_styles_text_view.xml)
```

### 设计思路

#### 2.1 基础色系定义（basic_text_colors.xml）

定义 6 种语义化颜色，每种颜色对应不同的使用场景：

```xml
<!-- normal色系：普通文本 -->
<color name="color_text_normal">#0A1532</color>

<!-- contrast色系：对比色（如白色背景上） -->
<color name="color_text_contrast">#ffffff</color>

<!-- brand色系：品牌色 -->
<color name="color_text_brand">#0078D4</color>

<!-- error色系：错误提示 -->
<color name="color_text_error">#D93A31</color>

<!-- tip色系：警告提示 -->
<color name="color_text_tip">#E58F17</color>

<!-- success色系：成功提示 -->
<color name="color_text_success">#27A161</color>
```

#### 2.2 颜色方案数组（core_schemes_text_colors.xml）

为每种色系创建 14 态颜色数组，索引对应视图状态：

```xml
<array name="core_scheme_text_color_brand">
    <item>@color/color_text_brand</item>   <!--0 normal-->
    <item>@color/color_text_brand</item>   <!--1 selected-->
    <item>@color/color_text_brand</item>   <!--2 focus-->
    <!-- ... 共14个状态 -->
</array>
```

**14 个视图状态索引：**

| 索引 | 状态 | 说明 |
|-----|------|------|
| 0 | normal | 正常（默认） |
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
| 11 | select&press | 选中 & 按压（组合态） |
| 12 | active&press | 激活 & 按压（组合态） |
| 13 | select&disable | 选中 & 禁用（组合态） |

### 关键设计特点

#### 特点 1：色系与状态解耦
- 同一色系可以应用于不同状态
- 不同色系可以共享相同的状态逻辑
- 扩展新色系只需定义新的基础颜色和方案数组

#### 特点 2：组合灵活
颜色样式 = 颜色方案 + 透明度方案：

```xml
<style name="core_style_text_color_normal">
    <item name="core_text_color">@array/core_scheme_text_color_normal</item>
    <item name="core_text_alpha">@array/core_scheme_text_alpha_normal</item>
</style>
```

---

## 三、全量Style分析

### 核心原理

全量 Style 系统采用**分层组合**设计，将不同维度的样式（颜色、大小、透明度等）分离，通过组合实现复用。

**架构层级：**

```
┌─────────────────────────────────────────┐
│  第 6 层：控件预设样式 (os_styles_*)      │  ← 开箱即用
│  os_text_style_brand_heading            │
└─────────────────┬───────────────────────┘
                  │ 组合
┌─────────────────┴───────────────────────┐
│  第 4 层：原子样式 (core_styles_*)       │  ← 可复用单元
│  core_style_text_color_brand            │
│  core_style_text_size_heading           │
└─────────────────┬───────────────────────┘
                  │ 引用
┌─────────────────┴───────────────────────┐
│  第 2 层：状态方案 (core_schemes_*)      │  ← 14态数组
│  core_scheme_text_color_brand[14]       │
│  core_scheme_text_size_heading[14]      │
└─────────────────┬───────────────────────┘
                  │ 引用
┌─────────────────┴───────────────────────┐
│  第 1 层：基础值 (basic_*)               │  ← 原子值
│  color_text_brand                       │
│  size_32                                │
└─────────────────────────────────────────┘
```

### 设计思路

#### 3.1 原子样式层（core_styles_*）

将单一维度的样式封装为独立的 style：

**颜色样式：**
```xml
<style name="core_style_text_color_normal">
    <item name="core_text_color">@array/core_scheme_text_color_normal</item>
    <item name="core_text_alpha">@array/core_scheme_text_alpha_normal</item>
</style>

<style name="core_style_text_color_brand">
    <item name="core_text_color">@array/core_scheme_text_color_brand</item>
    <item name="core_text_alpha">@array/core_scheme_text_alpha_brand</item>
</style>
```

**尺寸样式：**
```xml
<style name="core_style_text_size_heading">
    <item name="core_text_size">@array/core_scheme_text_size_heading</item>
</style>

<style name="core_style_text_size_plaintext">
    <item name="core_text_size">@array/core_scheme_text_size_plaintext</item>
</style>
```

#### 3.2 控件预设样式层（os_styles_*）

通过组合原子样式，生成完整的控件样式：

```xml
<!-- 品牌色 + 标题大小 -->
<style name="os_text_style_brand_heading">
    <item name="core_text_color">@style/core_style_text_color_brand</item>
    <item name="core_text_size">@style/core_style_text_size_heading</item>
</style>

<!-- 普通色 + 正文大小 -->
<style name="os_text_style_normal_plaintext">
    <item name="core_text_color">@style/core_style_text_color_normal</item>
    <item name="core_text_size">@style/core_style_text_size_plaintext</item>
</style>
```

### 关键设计特点

**组合数量计算：**
- 2 种颜色 × 2 种大小 = 4 种预设样式
- 3 种颜色 × 3 种大小 = 9 种预设样式
- n 种颜色 × m 种大小 x i种属性1 x j种属性2 x ...  = 多维度的预设样式

**状态转换**

所有样式都自动响应 14 种视图状态

```xml
<!-- 只需定义样式，状态变化自动生效 -->
<style name="os_text_style_brand_heading">
    <item name="core_text_color">@style/core_style_text_color_brand</item>
    <item name="core_text_size">@style/core_style_text_size_heading</item>
</style>
```

当 View 状态改变时（如按压、禁用），自动从对应的数组索引获取颜色/大小。

---

## 四、OSColorHelper 源码分析

### 4.1 类职责

`OSColorHelper` 负责从颜色 scheme 中解析并应用颜色值，包括：

1. 加载颜色资源配置到内存（Map 结构）
2. 根据状态索引获取对应颜色
3. 合并颜色和透明度
4. 处理默认值和异常情况

### 4.2 核心数据结构

#### SCHEMEID_COLORRESIDARRAY_MAP

```kotlin
val SCHEMEID_COLORRESIDARRAY_MAP = LinkedHashMap<Int, Map<Int,Int>>()
```

**结构：**
```
Key: Int   → array 资源 ID（如 R.array.core_scheme_text_color_brand）
Value: Map → 状态索引 → 颜色资源 ID

示例：
{
    R.array.core_scheme_text_color_brand: {
        0: R.color.color_text_brand,    // normal
        1: R.color.color_text_brand,    // selected
        2: R.color.color_text_brand,    // focus
        ...
        13: R.color.color_text_brand    // select&disable
    },
    R.array.core_scheme_text_color_normal: {
        0: R.color.color_text_normal,
        ...
    }
}
```

#### SCHEMEID_ALPHARESIDARRAY_MAP

```kotlin
val SCHEMEID_ALPHARESIDARRAY_MAP = LinkedHashMap<Int, Map<Int,Int>>()
```

**结构：** 同上，存储透明度资源 ID（0-100）

### 4.3 初始化流程

#### loadColorConfig 方法

```kotlin
fun loadColorConfig(context: Context) {
    SCHEMEID_COLORRESIDARRAY_MAP.takeIf { it.isEmpty() }?.apply {
        COLOR_RES_ID_ARRAY.forEach { resId ->
            // 将 array 资源加载为 Map<状态索引, 资源ID>
            this[resId] = ResourcesUtils.loadColorResIDArrayToMap(context, resId, LinkedHashMap())
        }
    }
    // 同样加载透明度配置
    SCHEMEID_ALPHARESIDARRAY_MAP.takeIf { it.isEmpty() }?.apply {
        ARRAY_RES_ID_ARRAY.forEach { resId ->
            this[resId] = ResourcesUtils.loadColorResIDArrayToMap(context, resId, LinkedHashMap())
        }
    }
}
```

**COLOR_RES_ID_ARRAY：**
```kotlin
val COLOR_RES_ID_ARRAY: MutableList<Int> = mutableListOf(
    R.array.core_scheme_text_color_brand,
    R.array.core_scheme_text_color_normal,
)
```

**ResourcesUtils.loadColorResIDArrayToMap：**
```kotlin
fun loadColorResIDArrayToMap(context: Context, resId: Int, map: LinkedHashMap<Int,Int>): LinkedHashMap<Int,Int> {
    val typedArray = context.resources.obtainTypedArray(resId)
    for (i in 0 until typedArray.length()) {
        map[i] = typedArray.getResourceId(i, 0)  // 索引 i 即状态索引
    }
    typedArray.recycle()
    return map
}
```

### 4.4 颜色获取流程

#### getColor 方法

```kotlin
fun getColor(colorSchemeID: Int?, alphaSchemeID: Int?, viewStateIndex: Int): Int {
    // 1. 获取 Context
    val context = when (val target = getTarget()) {
        is View -> target.context
        else -> null
    }

    // 2. 处理未设置颜色的情况
    if (colorSchemeID == INVALID_ATTR_ID || colorSchemeID == null) {
        val stateAlphaMap = SCHEMEID_ALPHARESIDARRAY_MAP[alphaSchemeID]
        val defaultAlpha = (stateAlphaMap?.get(0) ?: 100)
        val alpha = stateAlphaMap?.get(viewStateIndex)?.let {
            getAlphaFromAlphaId(context, it)
        } ?: defaultAlpha
        // 返回黑色（默认文本颜色）
        return (alpha shl 24) or 0x000000
    }

    // 3. 获取颜色资源 ID
    val stateColorMap = SCHEMEID_COLORRESIDARRAY_MAP[colorSchemeID]
    val defaultColor = stateColorMap?.get(0)?.let {
        getColorFromResId(context, it)
    } ?: 0xFF000000.toInt()
    val color = stateColorMap?.get(viewStateIndex)?.let {
        getColorFromResId(context, it)
    } ?: defaultColor

    // 4. 获取透明度值
    val stateAlphaMap = SCHEMEID_ALPHARESIDARRAY_MAP[alphaSchemeID]
    val defaultAlpha = (stateAlphaMap?.get(0) ?: 100)
    val alpha = stateAlphaMap?.get(viewStateIndex)?.let {
        getAlphaFromAlphaId(context, it)
    } ?: defaultAlpha

    // 5. 合并颜色和透明度
    val rgbaColor = (alpha shl 24) or (color and 0x00FFFFFF)

    return rgbaColor
}
```

**流程图：**
```
输入: colorSchemeID, alphaSchemeID, viewStateIndex
         │
         ▼
colorSchemeID == null?
        │
是 → 返回黑色（带透明度）
        │
否 → 获取 stateColorMap[colorSchemeID]
        │
        ▼
获取 color = stateColorMap[viewStateIndex]
        │
        ▼
获取 stateAlphaMap[alphaSchemeID]
        │
        ▼
获取 alpha = stateAlphaMap[viewStateIndex]
        │
        ▼
合并: rgba = (alpha << 24) | (color & 0x00FFFFFF)
        │
        ▼
返回 rgbaColor
```

---

## 五、场景演示

### 场景 1：使用预设样式

```xml
<com.nexa.minicui.widget.OSTextView
    android:id="@+id/tv1"
    android:layout_width="wrap_content"
    android:layout_height="wrap_content"
    android:text="品牌色-普通文本"
    style="@style/os_text_style_brand_plaintext"
    />
```

**效果：** 应用品牌色 + 正文大小，状态变化时自动更新颜色和透明度。

### 场景 2：覆盖单个属性

```xml
<com.nexa.minicui.widget.OSTextView
    android:id="@+id/tv6"
    android:layout_width="wrap_content"
    android:layout_height="wrap_content"
    android:text="普通色-标题heading-颜色覆盖为品牌色"
    style="@style/os_text_style_normal_heading"  <!-- 基础样式 -->
    app:core_text_color="@style/core_style_text_color_brand"  <!-- 覆盖颜色 -->
    />
```

**效果：** 保持标题大小，颜色改为品牌色。

### 场景 3：不使用任何样式

```xml
<com.nexa.minicui.widget.OSTextView
    android:id="@+id/tv7"
    android:layout_width="wrap_content"
    android:layout_height="wrap_content"
    android:text="未设置样式"
    />
```

**效果：** 使用默认颜色（黑色）和默认大小（20sp）。

---

