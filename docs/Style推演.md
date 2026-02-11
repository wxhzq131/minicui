# 基于Style设计及其推演落地

**作者：** 吴喜贤、苏日升
**所属组织：** 星河智联汽车科技有限公司 - 技术中心应用开发部
**修改时间：** 2025年1月13日
**分类：** 1、CommonUI详细设计 - 资源&配置层

---

## 文档概述

本文讨论了基于 Style 设计及其推演落地的相关内容，包括 APP 使用 commonui 的方式、架构介绍、Style 引用、色系创建，以及 APP 变更与车型变更的推演落地方法。

### 核心要点：

1. **APP 使用 commonui 方式**：commonui 对外提供全部 UI 效果对应组件的 Style 配置文件，app 接入方按 UI 效果在组件配置对应 Style 即可，还通过组件 + UI 图指定 UI 图里组件对应的 style 名称。

2. **Style 引用关系**：原子能力层、组件层、领域业务层存在 Style 相互引用关系，可通过自定义命名空间调用系统接口获取自定义属性值。

3. **色系创建**：色系是 app 所有颜色基础，是二维数组且需和 view 状态关联。

4. **APP 变更推演**：以地图 AH8 色系为例，通用全量提供 Style 的方法，可用 python + Selenium 脚本遍历应用、模块、界面、元素，模拟点击识别信息，自动或人工产出颜色表格，再处理为色系矩阵。

5. **车型变更推演**：以地图 T68 为例，APP 提供全量 Style 时，用脚本或人工获取相关清单和色系矩阵，车型和 app 变更关键在于属性使用和预留槽位情况。

6. **UI 切换方法**：带着变更关键点，按流程实现 UI 最小代价快速切换，如获取表格后运行脚本让配置在对应车型生效，资源类同理。

---

## 目录

- [APP如何使用commonui](#app如何使用commonui)
- [组件Style+UI截图映射关系](#组件styleui截图映射关系)
- [架构介绍](#架构介绍)
- [重点介绍](#重点介绍)
- [Style引用介绍](#style引用介绍)
- [色系创建介绍](#色系创建介绍)
- [APP变更与车型变更推演落地](#app变更与车型变更推演落地)
  - [app变更推演](#app变更推演)
  - [车型变更推演](#车型变更推演)

---

## APP如何使用commonui

### 设计理念

我们希望 UI 能够配合把 style 的名称直接写到蓝湖对应的组件上，但是也要准备 UI 没有这么做之前我们如何整体工作量最小，app 接入方如何最小代价。

### 核心方案

**commonui 对外提供全部 UI 效果对应所有的组件的 Style 配置文件**，app 接入只需要按照 UI 效果，直接在组件配置对应的 Style 即可。

### 代码示例

```xml
<space.syncore.commonui.widget.OSButton
    android:id="@+id/button1"
    android:layout_width="wrap_content"
    android:layout_height="wrap_content"
    android:text="无标题双按钮弹窗样式"
    style="@style/button_style_default"
    android:layout_marginTop="20dp" />
```

### UI映射方式

commonui 对外提供全量的 Style，同时通过：**组件 + UI 图**的形式指定 UI 图里面的组件对应的 style 名称来使用。

---

## 组件Style+UI截图映射关系

### button 对外清单示例：

1. `bt_style_normal`
2. `bt_style_normal_text_active`
3. `bt_style_second`
4. `bt_style_second_text_active`

### button 的 style 与 UI 的映射关系

![](./images/01.png)
![](./images/02.png)
![](./images/03.PNG)
![](./images/04.PNG)

# 架构介绍
![](./images/05.PNG)

## Style引用介绍

原子能力层、组件层、领域业务层都存在Style的相互引用的关系，基于Style复用、工作量和Android本身的属性管理，可以通过给自定义命名空间，然后调用系统的obtainStyledAttributes接口获取自定义属性。由于Android对属性获取是通过命名空间获取的，**在实际开发中，需要传递对应的命名空间的定义**。例如在button的style中需要获取动效原子能力的style自定义的值，是需要通过传入自定义的属性

![](./images/06.PNG)

## 色系创建介绍

### 核心概念

![](./images/07.PNG)

色系是 app 所有颜色的基础，包括背景、边框、字体等的颜色，**色系本身是一个二维数组，需要和 view 的状态关联**。

### 关键特性

- **二维数组结构**：色系使用二维数组存储，第一维表示不同的色系，第二维表示不同的状态
- **状态关联**：每个色系都需要与 view 的各种状态（normal, selected, pressed, disable等）对应
- **全局统一**：色系是 app 所有颜色的基础，提供统一的颜色管理

## APP变更与车型变更推演落地
![](./images/08.PNG)

### app变更推演

#### 示例场景

以地图 **AH8 色系**为例

#### 适用范围

该方法，通用于原子能力层、组件层等所有层级对于 Style 全量提供的方法。

#### 实施方案

##### 1. 脚本工具

使用 **python + Selenium** 进行自动化处理

##### 2. 遍历流程

**a. 遍历应用**
![](./images/09.PNG)

**b. 遍历应用内部的模块**
![](./images/10.PNG)

**c. 遍历点击模块内部的界面**
![](./images/11.PNG)


**e. 模拟点击**
![](./images/12.PNG)

**f. 识别组件名称、颜色等信息**
![](./images/13.PNG)

**g. 识别高亮信息**
![](./images/14.PNG)

**h. python 自动产出颜色表格**
![](./images/15.PNG)

**i. 人工复制颜色信息**
![](./images/16.PNG)

**j. 输出产物**
![](./images/17.PNG)

### 车型变更推演



以地图 **T68** 的色系为例

由于commonui对外提供全量Style，会使用脚本（人工）获取到《分支代码中的xml界面与os组件的Style使用清单》、《OS组件style与原子能力使用清单》和《色系矩阵》

#### 车型的变更关键要点

车型和 app 变更关键在于：
- **属性使用情况**，属性或style被谁用了，体现在哪个页面，当前变更是否影响，直接替换属性值是否正确
- **预留槽位情况**，目前预留的槽位是否够用，不够用就要重新走上面的变更推演


![](./images/18.PNG)

---
例子
AH8 6.0

![](./images/19.PNG)

T68 5.0
获取到T68 5.0的表格，直接在对应分支代码运行表格转xml的代码脚本，利用android的编译覆盖特性，从而让给配置直接在T68生效

**同理**，资源类，如图片，动效资源也是如此