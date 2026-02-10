# 资源系统架构说明

## 概述

采用分层资源系统设计，通过 6 层架构实现灵活的样式配置和状态管理。开发者可以使用预设的控件样式，也可以通过组合原子样式创建自定义效果。

## 使用示例

在 XML 中使用 OSTextView：

```xml
<com.nexa.minicui.widget.OSTextView
    android:id="@+id/tv1"
    android:layout_width="wrap_content"
    android:layout_height="wrap_content"
    android:text="品牌色-标题"
    style="@style/os_text_style_brand_heading"
    />

<com.nexa.minicui.widget.OSTextView
    android:id="@+id/tv2"
    android:layout_width="wrap_content"
    android:layout_height="wrap_content"
    android:text="原子样式覆盖，品牌色-标题 -> 普通色-普通文本"
    style="@style/os_text_style_brand_heading"
    app:core_text_size="@style/core_style_text_size_plaintext"
    app:core_text_color="@style/core_style_text_color_normal"
    />
```

## 资源文件层级（6层架构）

### 第 1 层：基础值层 (basic_)

定义最基础的属性值，如颜色、透明度、尺寸等。

**文件示例：**
- `basic_text_colors.xml` - 定义颜色值（#0A1532、#0078D4 等）
- `basic_text_alpha.xml` - 定义透明度值
- `basic_text_dimens.xml` - 定义尺寸值（14sp、16sp 等）

**作用：** 提供原子级的基础数据供上层引用。

---

### 第 2 层：状态方案层 (core_schemes_)

基于状态索引返回对应的属性数组。这是整个系统的核心层。

#### 2.1 特殊方案：core_schemes_view_state.xml

根据视图状态（View States）通过权重计算，输出一个**状态索引**。

```xml
<array name="core_scheme_helper_default">
    <item>13</item> <!--13 select&disable -->
    <item>12</item> <!--12 active&press -->
    <item>11</item> <!--11 select&press-->
    <item>10</item> <!--10 long_click-->
    <!-- ... 按权重排序 -->
    <item>0</item>  <!--0 normal-->
</array>
```

**作用：** 当 View 状态改变时，系统根据权重数组计算出当前应该使用的状态索引（0-13），然后将此索引传递给其他 scheme。

#### 2.2 普通属性方案

根据状态索引返回对应的属性值数组。

**文件示例：**
- `core_schemes_text_colors.xml` - 14态颜色数组
- `core_schemes_text_alphas.xml` - 14态透明度数组
- `core_schemes_text_size.xml` - 14态尺寸数组

```xml
<array name="core_scheme_text_color_brand">
    <item>@color/color_text_brand</item>   <!--0 normal-->
    <item>@color/color_text_brand</item>   <!--1 selected-->
    <!-- ... 共14个状态 -->
    <item>@color/color_text_brand</item>   <!--13 select&disable -->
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

---

### 第 3 层：属性声明层 (core_attrs_)

声明自定义属性，供控件在 XML 中使用。

**文件示例：** `core_attrs_text.xml`

```xml
<declare-styleable name="core_attrs_text">
    <attr name="core_text_color" format="reference" />
    <attr name="core_text_size" format="reference" />
</declare-styleable>
```

**作用：** 定义 `app:core_text_color`、`app:core_text_size` 等属性，使其可以在 XML 中被赋值。

---

### 第 4 层：原子样式层 (core_styles_)

将属性和 scheme 组合包装成独立的样式（Style）。

**文件示例：** `core_styles_text_color.xml`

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

**作用：**
- 对外提供可复用的原子样式
- 对上层控件样式提供组合能力

**使用方式：**
```
app:core_text_color="@style/core_style_text_color_brand"
```

---

### 第 5 层：控件属性声明层 (os_attrs_)

为具体控件声明专属属性。

**文件示例：** `os_attrs_text_view.xml`

```xml
<declare-styleable name="os_attrs_text_view">
    <!-- text 的 size、color 在 core_attrs_text 中已定义 -->
    <!-- 其他 TextView 专属属性可在此定义，如背景色、动画等 -->
</declare-styleable>
```

**作用：** 定义控件特有的属性（text 相关属性已在 core_attrs_text 中定义，无需重复）。

---

### 第 6 层：控件预设样式层 (os_styles_)

通过组合多个 `core_style_*` 原子样式，生成控件可直接使用的完整样式。

**文件示例：** `os_styles_text_view.xml`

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

**作用：** 提供开箱即用的控件样式。

**使用方式：**
```
style="@style/os_text_style_brand_heading"
```

---

## 数据流向图

```
┌─────────────────────────────────────────────────────────┐
│                     View 状态改变                         │
└─────────────────────┬───────────────────────────────────┘
                      │
                      ▼
┌─────────────────────────────────────────────────────────┐
│           core_schemes_view_state (权重计算)              │
│               输出: stateIndex (0-13)                    │
└─────────────────────┬───────────────────────────────────┘
                      │
                      ▼
┌─────────────────────────────────────────────────────────┐
│           core_schemes_* (属性方案层)                     │
│  ┌─────────────────┬─────────────────┬──────────────┐   │
│  │ text_colors     │ text_alphas     │ text_size    │   │
│  │ [stateIndex]    │ [stateIndex]    │ [stateIndex] │   │
│  └─────────────────┴─────────────────┴──────────────┘   │
└─────────────────────┬───────────────────────────────────┘
                      │
                      ▼
┌─────────────────────────────────────────────────────────┐
│           core_styles_* (原子样式层)                      │
│           core_style_text_color_brand                   │
│           core_style_text_size_heading                  │
└─────────────────────┬───────────────────────────────────┘
                      │
                      ▼
┌─────────────────────────────────────────────────────────┐
│           os_styles_* (控件预设样式层)                     │
│           os_text_style_brand_heading                   │
│           = color_brand + size_heading                  │
└─────────────────────────────────────────────────────────┘
```

## 命名规范

| 前缀 | 用途 | 示例 |
|-----|------|------|
| `basic_*` | 基础值（颜色、尺寸、透明度） | `basic_text_colors.xml` |
| `core_schemes_*` | 状态方案数组 | `core_schemes_text_colors.xml` |
| `core_attrs_*` | 属性声明 | `core_attrs_text.xml` |
| `core_styles_*` | 原子样式 | `core_styles_text_color.xml` |
| `os_attrs_*` | 控件属性声明 | `os_attrs_text_view.xml` |
| `os_styles_*` | 控件预设样式 | `os_styles_text_view.xml` |

## 扩展指南

### 添加新的颜色方案

1. 在 `basic_text_colors.xml` 中定义颜色值
2. 在 `core_schemes_text_colors.xml` 中创建 14 态数组
3. 在 `core_styles_text_color.xml` 中创建样式
4. 在 `os_styles_text_view.xml` 中组合使用

### 添加新的控件

1. 创建 `os_attrs_<widget_name>.xml` 声明控件属性
2. 创建所需的 `core_schemes_<attr_name>.xml`
3. 创建 `core_styles_<attr_name>.xml` 样式
4. 创建 `os_styles_<widget_name>.xml` 预设样式
