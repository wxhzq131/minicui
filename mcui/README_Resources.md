# values文件夹说明

## 一、attrs_export

### os_<attr>

对外暴露属性
```
app:os_text_color="@style/os_text_color_brand"
```

### core_<attr>

对内组装style，不对外暴露
```
<style name="os_text_color_normal">
    <item name="core_text_color">@array/core_scheme_text_color_normal</item>
    <item name="core_text_alpha">@array/core_scheme_text_alpha_normal</item>
</style>
```

## 二、attr_styles

对外提供的原子能力层style, os_styles_<attr>，例如
```
app:os_text_color="@style/os_text_color_brand"
```

## 三、scheme

视觉属性需要响应状态变化，就需要一个scheme来进行映射

### core_scheme_helper_weight_array.xml

特殊的权重表，当view状态是press，获取到item值是4

```
<array name="state_default_weight_array">
    <item>13</item>  <!--13 select&disable -->
    <item>12</item>  <!--12 active&press -->
    <item>11</item>  <!--11 select&press-->
    <item>10</item>  <!--10 long_click-->
    <item>4</item>   <!--4 press-->
    <item>1</item>   <!--1 selected-->
    <item>5</item>   <!--5 active-->
    <item>3</item>   <!--3 disable-->
    <item>2</item>   <!--2 focus-->
    <item>6</item>   <!--6 accelerated-->
    <item>7</item>   <!--7 hovered-->
    <item>8</item>   <!--8 drag_can_accept-->
    <item>9</item>   <!--9 drag_hovered-->
    <item>0</item>   <!--0 normal-->
</array>
```

### core_scheme_text_colors.xml

上面提到状态是press，值是4，那么就映射到这个array[4],再通过一些列方法获取到text_color，将color设置回view本身

```
<array name="core_scheme_text_color_normal">
    <item>@color/color_text_normal</item>   <!--0 normal-->
    <item>@color/color_text_normal</item>   <!--1 selected-->
    <item>@color/color_text_normal</item>   <!--2 focus-->
    <item>@color/color_text_normal</item>   <!--3 disable-->
    <item>@color/color_text_normal</item>   <!--4 press-->
    <item>@color/color_text_normal</item>   <!--5 active-->
    <item>@color/color_text_normal</item>   <!--6 accelerated-->
    <item>@color/color_text_normal</item>   <!--7 hovered-->
    <item>@color/color_text_normal</item>   <!--8 drag_can_accept-->
    <item>@color/color_text_normal</item>   <!--9 drag_hovered-->
    <item>@color/color_text_normal</item>   <!--10 long_click-->
    <item>@color/color_text_normal</item>   <!--11 select&press-->
    <item>@color/color_text_normal</item>   <!--12 active&press -->
    <item>@color/color_text_normal</item>   <!--13 select&disable -->
</array>
```

### 其他scheme同理

## basic

放置基础色系，透明度，尺寸，形状类型等基础数据的位置，与view无关，仅为最基础的值，因为尺寸，颜色，
透明度之类的，都会相对固定，可以统一管理。

例如：错误使用红色，整个系统的错误色都是基于一个红色，配合透明度进行控制

## widget_styles

对外提供统一的控件预设样式

```
style="@style/os_text_view_heading_brand"
```