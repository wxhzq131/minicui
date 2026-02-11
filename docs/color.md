# 色系在项目代码中的具体实现

## 概述

本文档详细说明了 CommonUI 项目中色系（Color System）的架构设计和具体实现方式。色系统一管理应用中所有颜色，并与 View 状态关联，实现状态变化时颜色的自动切换。

---

## 色系的位置和结构

### 1. 配置文件（XML 层）

**位置**: `commonui/src/main/res/values/core_color_scheme.xml`

每个色系都是包含 **14 个元素**的数组，对应 14 种 View 状态：

```xml
<array name="core_color_common_bg_1">
    <item>@color/color_common_1</item>   <!--0 normal-->
    <item>@color/color_common_1</item>   <!--1 selected-->
    <item>@color/color_common_1</item>   <!--2 focus-->
    <item>@color/color_common_1</item>   <!--3 disable-->
    <item>@color/color_common_1</item>   <!--4 press-->
    <item>@color/color_common_1</item>   <!--5 active-->
    <item>@color/color_common_1</item>   <!--6 accelerated-->
    <item>@color/color_common_1</item>   <!--7 hovered-->
    <item>@color/color_common_1</item>   <!--8 drag_can_accept-->
    <item>@color/color_common_1</item>   <!--9 drag_hovered-->
    <item>@color/color_common_1</item>   <!--10 long_click-->
    <item>@color/color_common_1</item>   <!--11 select&press-->
    <item>@color/color_common_1</item>   <!--12 active&press -->
    <item>@color/color_common_1</item>   <!--13 select&disable -->
</array>
```

**内置色系类型**:
- `core_color_brand` - 品牌色
- `core_color_warn` - 警告色
- `core_color_tip` - 提示色
- `core_color_success` - 成功色
- `core_color_foreground` - 前景色
- `core_color_common_bg_1/2/4/6/7` - 背景色系
- `core_color_common_text_1/2` - 文本色系

### 2. 状态索引定义

**位置**: `OSViewStateHelper.kt`

```kotlin
companion object {
    const val INDEX_NORMAL = 0          // 正常状态
    const val INDEX_SELECTED = 1        // 选中状态
    const val INDEX_FOCUS = 2           // 焦点状态
    const val INDEX_DISABLE = 3         // 禁用状态
    const val INDEX_PRESS = 4           // 按压状态
    const val INDEX_ACTIVE = 5          // 激活状态
    const val INDEX_ACCELERATED = 6     // 加速状态
    const val INDEX_HOVERED = 7         // 悬停状态
    const val INDEX_DRAG_CAN_ACCEPT = 8 // 拖拽可接受
    const val INDEX_DRAG_HOVERED = 9    // 拖拽悬停
    const val INDEX_LONG_CLICK = 10     // 长按状态
    const val INDEX_SELECT_PRESS = 11   // 选中&按压
    const val INDEX_ACTIVE_PRESS = 12   // 激活&按压
    const val INDEX_SELECT_DISABLE = 13 // 选中&禁用
}
```

### 3. 核心管理类

**位置**: `commonui/src/main/java/space/syncore/commonui/core/color/OSColorHelper.kt`

**关键数据结构**:

```kotlin
// 存储所有色系的配置
val COLOR_CONFIG_MAP = LinkedHashMap<Int, Map<Int,Int>>()
// 结构: [色系数组ID: Map<状态索引, 颜色ResID>]

// 存储透明度配置
val ALPHA_CONFIG_MAP = LinkedHashMap<Int, Map<Int,Int>>()
// 结构: [透明度数组ID: Map<状态索引, 透明度值>]
```

**核心方法**:

```kotlin
fun getColor(colorAttrId: Int?, alphaAttrId: Int?, viewStateIndex: Int): Int
```

**参数说明**:
- `colorAttrId`: 色系数组的资源 ID（如 `R.array.core_color_common_text_1`）
- `alphaAttrId`: 透明度数组的资源 ID（可选）
- `viewStateIndex`: 当前视图的状态索引（0-13）

**返回值**: 组合了颜色和透明度的 RGBA 整数值

---

## 色系的工作流程

### 1. 初始化阶段

```
OSColorHelper.loadColorConfig()
    ↓
加载 core_color_scheme.xml 中的所有色系数组
    ↓
解析为 COLOR_CONFIG_MAP
    ↓
结构: {色系ID: {状态索引: 颜色ResID}}
```

**代码实现** (`OSColorHelper.kt:161-177`):

```kotlin
fun loadColorConfig(context: Context) {
    COLOR_CONFIG_MAP.takeIf { it.isEmpty() }?.apply {
        COLOR_CONFIG.forEach { id ->
            this[id] = ColorUtils.loadColorResIDArrayToMap(context, id, LinkedHashMap())
        }
    }
    ALPHA_CONFIG_MAP.takeIf { it.isEmpty() }?.apply {
        ALPHA_CONFIG.forEach { id ->
            this[id] = ArrayUtils.loadIntegerArrayToMap(context, id, LinkedHashMap())
        }
    }
}
```

### 2. 使用阶段

以 `OSTextView` 设置文本颜色为例：

```
OSTextHelper.setTextColorWithState()
    ↓
OSColorHelper.getColor(colorArrayId, alphaArrayId, stateIndex)
    ↓
从 COLOR_CONFIG_MAP[色系ID][状态索引] 获取颜色 ResID
    ↓
从 ALPHA_CONFIG_MAP[透明度ID][状态索引] 获取透明度
    ↓
计算出最终 RGBA 颜色值
    ↓
应用到 TextView
```

**代码实现** (`OSTextHelper.kt:209-225`):

```kotlin
private fun setTextColorWithState(colorID: Int?, viewStateIndex: Int) {
    if (colorID == INVALID_ATTR_ID) return

    // 获取颜色（包含透明度处理）
    val color = getColorHelper()?.getColor(
        colorID,              // 色系ID
        textColorAlphaArrayRes, // 透明度色系ID
        viewStateIndex         // 当前状态索引
    )

    // 应用颜色到 TextView
    getTarget()?.let { target ->
        when (target) {
            is TextView -> color?.takeIf { it != OSColorHelper.INVALID_COLOR }?.let {
                target.setTextColor(it)
                target.paint.color = it
            }
            is OsBaseDrawable -> color?.takeIf { it != OSColorHelper.INVALID_COLOR }?.let {
                target.getTextPaint()?.setColor(it)
            }
        }
    }
}
```

### 3. 状态切换阶段

```
View 状态变化 (如用户点击)
    ↓
onStateChange(state, inOrOutStatus)
    ↓
根据新的状态索引调用 setTextColorWithState()
    ↓
从色系中获取新状态对应的颜色
    ↓
自动更新视图颜色
```

---

## 色系的二维数组结构

文档中提到的"二维数组"实际上体现在以下映射结构：

```kotlin
COLOR_CONFIG_MAP = {
    R.array.core_color_warn: {
        0 → @color/color_common_warn,   // normal 状态
        1 → @color/color_common_warn,   // selected 状态
        2 → @color/color_common_warn,   // focus 状态
        3 → @color/color_common_warn,   // disable 状态
        ...
        13 → @color/color_common_warn   // select&disable 状态
    },
    R.array.core_color_common_bg_1: {
        0 → @color/color_common_1,
        1 → @color/color_common_1,
        ...
    },
    R.array.core_color_common_text_1: {
        0 → @color/color_common_foreground,
        1 → @color/color_common_2,      // selected 状态使用不同颜色
        ...
    }
}
```

**第一维**: 不同的色系（warn、text、bg_1、bg_2 等）
**第二维**: 该色系在不同状态下的颜色值（0-13 共 14 种状态）

---

## 完整示例

### 示例 1: 不同状态的文本颜色变化

**色系定义** (`core_color_scheme.xml:168-183`):

```xml
<array name="core_color_common_text_1">
    <item>@color/color_common_foreground</item>   <!--0 normal: 默认前景色-->
    <item>@color/color_common_2</item>            <!--1 selected: 选中时变为背景色2-->
    <item>@color/color_common_foreground</item>   <!--2 focus-->
    <item>@color/color_common_foreground</item>   <!--3 disable-->
    <item>@color/color_common_foreground</item>   <!--4 press-->
    <item>@color/color_common_2</item>            <!--5 active: 激活时也变为背景色2-->
    ...
</array>
```

**效果**: 当该文本视图被选中时（状态索引变为 1），文本颜色会自动从前景色切换为 `color_common_2`。

### 示例 2: 背景色在不同状态下的变化

**色系定义** (`core_color_scheme.xml:118-133`):

```xml
<array name="core_color_common_bg_4">
    <item>@color/color_common_2</item>            <!--0 normal-->
    <item>@color/color_common_brand</item>        <!--1 selected: 选中时变为品牌色-->
    <item>@color/color_common_2</item>            <!--2 focus-->
    <item>@color/color_common_2</item>            <!--3 disable-->
    <item>@color/color_common_2</item>            <!--4 press-->
    <item>@color/color_common_brand</item>        <!--5 active: 激活时也变为品牌色-->
    ...
</array>
```

**效果**: 按钮在普通状态显示 `color_common_2`，选中/激活时变为品牌色，提供视觉反馈。

---

## 透明度处理

色系统还支持独立的透明度配置，与颜色值分离：

**透明度配置** (`core_color_common_alpha.xml`):

```xml
<array name="core_color_common_alpha_1">
    <item>100</item>  <!--0 normal: 不透明-->
    <item>80</item>   <!--1 selected: 80% 不透明度-->
    <item>100</item>  <!--2 focus-->
    <item>50</item>   <!--3 disable: 半透明-->
    ...
</array>
```

**颜色合成逻辑** (`OSColorHelper.kt:72-79`):

```kotlin
val alpha = (alphas?.get(viewStateIndex) ?: defaultAlpha).coerceIn(0, 100) * 255 / 100
val color = colorsResIDArray?.get(viewStateIndex)?.let { getResIDColor(context, it) } ?: defaultColor

var rgbaColor = INVALID_COLOR

if (color != INVALID_COLOR) {
    rgbaColor = (alpha shl 24) or (color and 0x00FFFFFF)
}
return rgbaColor
```

**说明**: 将透明度（0-100）转换为 8 位 alpha 值（0-255），与 RGB 颜色值组合成 32 位 RGBA 整数。

---

## 日夜间模式支持

`OSColorHelper` 支持日夜间模式切换：

**实现方式** (`OSColorHelper.kt:94-121`):

```kotlin
private fun createModeContext(): Context? {
    val targetContext = when (val target = getTarget()) {
        is View -> target.context
        is OsBaseDrawable -> target.getContextWeakReference()?.get()
        else -> null
    } ?: return null

    val isManualModeChange = getTarget()?.getTargetAtomicLevelHelper()?.isManualModeChange

    return when (isManualModeChange) {
        UI_MODE_NIGHT_INDEX -> targetContext.getNightModeContext()
        UI_MODE_DAY_INDEX -> targetContext.getDayModeContext()
        else -> targetContext
    }
}
```

**说明**: 根据 `isManualModeChange` 标志，使用对应的 Context 实例来获取颜色资源，从而实现日夜间模式切换。

---

## APP 层自定义色系

APP 可以定义自己的色系并通过 `OSColorHelper` 使用：

**定义自定义色系** (`app/res/values/custom_color.xml`):

```xml
<array name="app_color_custom">
    <item>@color/app_color_1</item>   <!--0 normal-->
    <item>@color/app_color_2</item>   <!--1 selected-->
    ...
</array>
```

**使用方式**:

```kotlin
// 在 Style 中引用
<item name="os_text_color_style">@style/text_color_custom</item>

// 在 text_color_custom Style 中
<style name="text_color_custom">
    <item name="core_text_color">@array/app_color_custom</item>
    <item name="core_text_color_alpha">@array/app_color_alpha</item>
</style>
```

`OSColorHelper.getColor()` 会自动加载非通用色系：

```kotlin
if (colorsResIDArray == null && colorAttrId != null) {
    context?.let {
        colorsResIDArray = ColorUtils.loadColorResIDArrayToMap(it, colorAttrId, LinkedHashMap())
    }
}
```

---

## 设计优势

1. **统一管理**: 所有颜色通过色系统一管理，便于主题切换和品牌统一
2. **状态自动映射**: View 状态变化自动对应到不同颜色，无需手动判断
3. **透明度独立**: 颜色和透明度分开配置，灵活组合
4. **支持日夜间模式**: 通过 Context 切换实现主题模式
5. **可扩展**: APP 层可自定义色系，框架自动加载
6. **性能优化**: 使用缓存机制（COLOR_CONFIG_MAP），避免重复解析资源
7. **类型安全**: 通过常量定义状态索引，避免硬编码数字

---

## 工具类

**位置**: `commonui/src/main/java/space/syncore/commonui/utils/ColorUtils.kt`

**主要方法**:

```kotlin
// 加载颜色数组为 IntArray
fun loadColorArray(context: Context, resId: Int): IntArray?

// 加载颜色数组为 Map<状态索引, 颜色值>
fun loadColorArrayToMap(context: Context, resId: Int, map: LinkedHashMap<Int, Int>): LinkedHashMap<Int, Int>

// 加载颜色资源 ID 数组为 Map<状态索引, 颜色ResID>
fun loadColorResIDArrayToMap(context: Context, resId: Int, map: LinkedHashMap<Int, Int>): LinkedHashMap<Int, Int>

// 解析色系配置，返回 (颜色ResID, 透明度ResID) 对
fun parseColorScheme(context: Context, resId: Int): Pair<Int, Int>

// 扩展函数：从色系配置获取颜色
fun AtomicLevelHelper.getColor(colorScheme: Pair<Int, Int>, index: Int): Int?
```

---

## 相关文件清单

### 核心代码文件
- `commonui/src/main/java/space/syncore/commonui/core/color/OSColorHelper.kt` - 色系核心管理类
- `commonui/src/main/java/space/syncore/commonui/core/viewState/OSViewStateHelper.kt` - 状态管理
- `commonui/src/main/java/space/syncore/commonui/core/text/OSTextHelper.kt` - 文本颜色应用
- `commonui/src/main/java/space/syncore/commonui/utils/ColorUtils.kt` - 颜色工具类

### 资源配置文件
- `commonui/src/main/res/values/core_color_scheme.xml` - 色系配置（14种状态 × N种色系）
- `commonui/src/main/res/values/core_color_common_alpha.xml` - 透明度配置
- `commonui/src/main/res/values/colors.xml` - 具体颜色值定义

### 文档
- `docs/Style推演.md` - 色系设计原理文档
- `docs/color.md` - 本文档

---

## 总结

CommonUI 的色系统是一个将 **颜色配置**、**View 状态**、**透明度** 三者关联起来的完整系统：

- **色系** = 包含 14 种状态的颜色数组
- **状态管理** = 通过 `OSViewStateHelper` 维护当前状态索引
- **颜色获取** = `OSColorHelper.getColor(色系ID, 透明度ID, 状态索引)`
- **自动应用** = 状态变化时自动调用 `onStateChange()` 更新颜色

这种设计使得开发者无需关心状态切换时的颜色逻辑，只需定义好色系配置，框架会自动处理状态与颜色的映射关系。
