# MiniCUI 点击变色功能实现总结

## ✅ 已完成的工作

### 1. 核心框架类 (4 个)

```
app/src/main/java/com/nexa/minicui/core/
├── OSTarget.kt              ✅ 接口定义
├── OSBaseHelper.kt          ✅ Helper 基类
├── AtomicLevelHelper.kt     ✅ 协调器
└── IOSTheme.kt              ✅ 主题接口
```

### 2. 功能 Helper 类 (3 个)

```
app/src/main/java/com/nexa/minicui/core/
├── OSViewStateHelper.kt     ✅ 状态管理
├── OSColorHelper.kt         ✅ 颜色处理
└── OSTextHelper.kt          ✅ 文本处理
```

### 3. 自定义控件 (1 个)

```
app/src/main/java/com/nexa/minicui/widget/
└── OSTextView.kt      ✅ 支持点击变色的 TextView
```

### 4. 资源文件 (5 个)

```
app/src/main/res/values/
├── attrs.xml                ✅ 属性声明
├── core_text_attrs.xml      ✅ 文本属性定义
├── core_color_scheme.xml    ✅ 14 态颜色数组
├── core_alpha_scheme.xml    ✅ 透明度数组
└── colors.xml               ✅ 颜色定义（已更新）
```

### 5. 示例代码 (2 个)

```
app/src/main/
├── res/layout/
│   └── activity_simple_color_click.xml    ✅ 布局文件
└── java/com/nexa/minicui/app/
    └── SimpleColorClickActivity.kt        ✅ Activity 代码
```

---

## 📝 文件清单

### Kotlin 文件 (8 个)

| 文件 | 行数 | 作用 |
|------|------|------|
| `core/OSTarget.kt` | 6 | 接口定义 |
| `core/OSBaseHelper.kt` | 27 | Helper 基类 |
| `core/AtomicLevelHelper.kt` | 98 | 协调所有 Helper |
| `core/IOSTheme.kt` | 7 | 主题接口 |
| `core/OSViewStateHelper.kt` | 95 | 状态管理 |
| `core/OSColorHelper.kt` | 86 | 颜色处理 |
| `core/OSTextHelper.kt` | 113 | 文本处理 |
| `widget/OSTextView.kt` | 62 | 自定义 TextView |

### XML 资源文件 (5 个)

| 文件 | 作用 |
|------|------|
| `values/attrs.xml` | 声明 `core_text_attr` 属性 |
| `values/core_text_attrs.xml` | 定义 `OSTextAttr` 和 `CoreTextAttr` |
| `values/core_color_scheme.xml` | 14 态颜色数组 `core_color_foreground` |
| `values/core_alpha_scheme.xml` | 透明度数组 `core_color_common_alpha_1` |
| `values/colors.xml` | 颜色定义（添加了 4 个颜色） |

---

## 🎯 核心功能实现

### 工作流程

```
用户点击 OSTextView的按钮
    ↓
onClick() 触发
    ↓
it.isActivated = !it.isActivated (false → true)
    ↓
Android 系统检测到状态变化
    ↓
调用 View.drawableStateChanged()
    ↓
View.drawableState 更新 (IntArray)
    ↓
OSTextView.drawableStateChanged()
    ↓
mHelper.drawableStateChanged(drawableState: IntArray)
    ↓
AtomicLevelHelper 通知 OSViewStateHelper.updateViewState()
    ↓
OSViewStateHelper 更新内部缓存 mViewState (IntArray)
    ↓
OSViewStateHelper.getViewStateIndex(HELPER_TYPE_TEXT)
    ↓
计算状态索引:
    - isDisabled() → false
    - isActivated() → true  ← 检查 mViewState.contains(state_activated)
    - → 返回 INDEX_ACTIVE = 5
    ↓
OSTextHelper.onStateChange(5, 1)
    ↓
setTextColorWithState(colorArrayRes, 5)
    ↓
OSColorHelper.getColor(arrayId, alphaArrayId, 5)
    ↓
从 core_color_foreground 数组取索引 5 的颜色
    ↓
从 core_color_common_alpha_1 数组取索引 5 的透明度
    ↓
返回 @color/text_active (蓝色 #FF0078D4)
    ↓
textView.setTextColor(color)
    ↓
✅ 文本变成蓝色！
```

---

## 🚀 使用方法

### 方法 1: 在布局中使用

```xml
<com.nexa.minicui.widget.OSTextView
    android:id="@+id/tv_click"
    android:layout_width="wrap_content"
    android:layout_height="wrap_content"
    android:text="点击我变色"
    android:textSize="32sp"
    android:clickable="true"
    android:focusable="true" />
```

### 方法 2: 在代码中切换颜色

```kotlin
val tv = findViewById<OSTextView>(R.id.tv_click)
tv.setOnClickListener {
    tv.isActivated = !tv.isActivated  // ← 切换状态
}
```

---

## 📊 状态索引对照表

| isActivated | drawableState | viewStateIndex | 颜色 |
|-------------|---------------|----------------|------|
| false | 0 | 0 | @color/text_normal (黑色) |
| true | 0x00000100 | 5 | @color/text_active (蓝色) |

---

## 🔍 测试步骤

### 1. 构建项目
```bash
cd D:\Work\Nexa1024Projects\MiniCUI
./gradlew :app:assembleDebug
```

### 2. 安装到设备
```bash
./gradlew :app:installDebug
```

### 3. 启动 Activity
```bash
adb shell am start -n com.nexa.minicui.app/.SimpleColorClickActivity
```

### 4. 测试点击
- 点击 "点击我变色" 文本
- 观察颜色从黑色变为蓝色
- 再次点击，颜色变回黑色

---

## 📱 预期效果

```
初始状态：
┌────────────────────┐
│                    │
│    点击我变色        │  ← 黑色文本 (#FF000000)
│                    │
└────────────────────┘

点击后：
┌────────────────────┐
│                    │
│    点击我变色        │  ← 蓝色文本 (#FF0078D4)
│                    │
└────────────────────┘
```

---

## 关键发现
- ⚠️ `drawableState` 中**没有** `state_disabled`
- ✅ disabled 状态通过 `!view.isEnabled` 判断
- ✅ 其他状态通过 `mViewState.contains(state_xxx)` 判断


## 🔍 Android drawableState 详解

### drawableState 中实际包含的状态

```kotlin
// View 被激活时
drawableState = intArrayOf(
    android.R.attr.state_activated,     // ✅ 有
    android.R.attr.state_enabled,       // ✅ 有
    android.R.attr.state_window_focused // ✅ 有
)

// View 被 disabled 时
drawableState = intArrayOf(
    // ❌ 没有 state_disabled
    // ❌ 也没有 state_enabled
    android.R.attr.state_window_focused // ✅ 有
)
```

### 状态检查方法对照

| 状态 | 在 drawableState 中？ | 检查方法 |
|------|---------------------|---------|
| `pressed` | ✅ 是 | `contains(state_pressed)` |
| `focused` | ✅ 是 | `contains(state_focused)` |
| `selected` | ✅ 是 | `contains(state_selected)` |
| `activated` | ✅ 是 | `contains(state_activated)` |
| `enabled` | ✅ 是 | `contains(state_enabled)` |
| `disabled` | ❌ 否 | `!isEnabled` 或 `!contains(state_enabled)` |

---

## 🐛 调试技巧

### 1. 查看日志
```bash
adb logcat | grep -E "OSTextView|OSTextHelper|OSColorHelper|ColorDemo"
```

### 2. 验证资源
```kotlin
// 在 OSTextView.init{} 中添加
Log.d(TAG, "colorArray=${R.array.core_color_foreground}")
Log.d(TAG, "alphaArray=${R.array.core_color_common_alpha_1}")
```

### 3. 检查状态
```kotlin
// 在 drawableStateChanged() 中添加
Log.d(TAG, "drawableState=$drawableState")
Log.d(TAG, "isActivated=$isActivated")
```

---

## 💡 扩展功能

### 添加更多颜色状态

修改 `core_color_scheme.xml`：
```xml
<array name="core_color_foreground">
    <item>@color/text_normal</item>   <!-- 0 normal -->
    <item>@color/text_selected</item>  <!-- 1 selected -->
    <item>@color/text_focus</item>     <!-- 2 focus -->
    <!-- ... -->
</array>
```

### 支持按下状态变色

```kotlin
tv.setOnTouchListener { v, event ->
    when (event.action) {
        MotionEvent.ACTION_DOWN -> v.isPressed = true
        MotionEvent.ACTION_UP -> v.isPressed = false
    }
    false
}
```

---

## 📚 依赖关系

```
OSTextView
    ├── AtomicLevelHelper (协调器)
    │   ├── OSBaseHelper (基类)
    │   ├── OSTarget (接口)
    │   ├── OSViewStateHelper (状态)
    │   │   └── IOSTheme (主题接口)
    │   ├── OSColorHelper (颜色)
    │   └── OSTextHelper (文本)
    │       ├── R.array.core_color_foreground
    │       └── R.array.core_color_common_alpha_1
    └── AppCompatTextView (Android 原生)
```
