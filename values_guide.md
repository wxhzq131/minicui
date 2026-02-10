# 文件名前缀说明

## os_开头 预设样式

在xml中可以这样使用
```xml
<com.nexa.minicui.widget.OSTextView
        android:id="@+id/tv2"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:text="按下蓝色，抬起黑色"
        style="@style/os_text_style_normal"
        app:core_text_size="@style/os_styles_text_size_normal"
        />
```

- os_attrs_<widget_name>
  - 控件可以使用什么属性
- os_styles_<widget_name>
  - 控件的预定义样式
- os_styles_<attr_name>
  - 属性使用什么组合style

## core_开头 原子样式
外部可以调用，上层os也可以通过组装获得更多的预定义样式
- core_schemes_view_state
  - 根据viewstate匹配出一个index，这个index要传给所有helper，helper查找其他scheme数组的值，从而获得实际的颜色值，文字大小等等
  - 建议只有一个文件，里面写上与helper对应的权重
- core_schemes_<attr_name>
  - viewstate与attr的适配器
- core_attrs_<widget_name>
  - 给控件提供底层的原子能力，也向上层提供组合style的能力

### scheme关系
```
state_weight_scheme ──┐
│                     │
↓                     │
stateIndex ←──────────┘
│
↓
color_scheme[stateIndex]
```

## basic_开头 属性的基础值

- basic_colors
  - 颜色值
- basic_alpha
  - 透明度
- basic_dimens
  - 尺寸