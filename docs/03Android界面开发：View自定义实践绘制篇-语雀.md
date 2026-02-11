# Android界面开发：View自定义实践绘制篇

> **文档说明**：本文档基于 Android 源码和官方文档，深入分析 View 绘制机制，并结合 commonui 项目的视觉渲染实践，帮助理解 iOS 风格控件的实现原理。

**关于作者**

> 本文档基于 [android-open-source-project-analysis](https://github.com/suceser/android-open-source-project-analysis) 仓库的分析框架，结合 [commonui](https://github.com/your-org/commonui) 项目的实际实现编写。

---

## 文章目录

- 一 View
  - 1.1 View 绘制流程
  - 1.2 自定义 View 的绘制时机
  - 1.3 commonui 的分层渲染设计
- 二 Paint
  - 2.1 颜色处理
  - 2.2 文字处理
  - 2.3 特殊效果处理
- 三 Canvas
  - 3.1 界面绘制方法
  - 3.2 范围裁切
  - 3.3 几何变换
- 四 Path
  - 4.1 添加图形
  - 4.2 画线（直线或曲线）
  - 4.3 辅助设置和计算

**前置阅读**

- [Android官方文档 - Canvas and Drawables](https://developer.android.com/guide/topics/graphics/2d-graphics)
- [Android官方文档 - Paint](https://developer.android.com/reference/android/graphics/Paint)

**系列文章**

- [01Android界面开发：View自定义实践概览](https://github.com/guoxiaoxing/android-open-source-project-analysis/blob/master/doc/Android应用开发实践篇/Android界面开发/01Android界面开发：View自定义实践概览.md)
- [02Android界面开发：View自定义实践布局篇](https://github.com/guoxiaoxing/android-open-source-project-analysis/blob/master/doc/Android应用开发实践篇/Android界面开发/02Android界面开发：View自定义实践布局篇.md)
- [04Android界面开发：View自定义实践交互篇](https://github.com/guoxiaoxing/android-open-source-project-analysis/blob/master/doc/Android应用开发实践篇/Android界面开发/04Android界面开发：View自定义实践交互篇.md) - 理解动效与状态管理

**文章源码**

- [DrawView](https://github.com/guoxiaoxing/android-open-source-project-analysis/blob/master/demo/src/main/java/com/guoxiaoxing/android/framework/demo/application/ui/DrawView.java) - 基础绘制示例
- [WaveView](https://github.com/guoxiaoxing/android-open-source-project-analysis/blob/master/demo/src/main/java/com/guoxiaoxing/android/framework/demo/application/ui/bazier/WaveView.java) - 贝塞尔曲线应用
- [RippleLayout](https://github.com/guoxiaoxing/android-open-source-project-analysis/blob/master/demo/src/main/java/com/guoxiaoxing/android/framework/demo/application/ui/RippleLayout.java) - Canvas 高级应用
- [LabelImageView](https://github.com/guoxiaoxing/android-open-source-project-analysis/blob/master/demo/src/main/java/com/guoxiaoxing/android/framework/demo/application/ui/LabelImageView.java) - 绘制顺序实践

**综合实例**

本文提供了三个综合性的完整实例来辅助理解：

- View绘制 - 图片标签效果实现（理解绘制顺序）
- Canvas绘图 - 水面涟漪效果实现（理解 drawBitmapMesh）
- 二阶贝塞尔曲线的应用 - 杯中倒水效果实现（理解贝塞尔曲线）

第一次阅览本系列文章，请参见[导读](https://github.com/guoxiaoxing/android-open-source-project-analysis/blob/master/doc/导读.md)，更多文章请参见[文章目录](https://github.com/guoxiaoxing/android-open-source-project-analysis/blob/master/README.md)。

---

## 一 View

### 1.1 View 绘制流程

我们讨论的第一个问题就是View/ViewGroup的绘制顺序问题，绘制在View.draw()方法里调用的，具体的执行顺序是：

1. drawBackground()：绘制背景，不能重写
2. onDraw()：绘制主体内容
3. dispatchDraw()：绘制子View（仅 ViewGroup）
4. onDrawForeground()：绘制前景（滚动条、边缘效果）

**补充说明**：
- 第2步 onDraw() 之前会先执行 canvas.save() 保存画布状态
- 第4步 onDrawForeground() 之后会执行 canvas.restoreToCount() 恢复画布状态
- 这一对 save() 和 restoreToCount() 操作保证了绘制状态的正确性
- 如果是 ViewGroup，dispatchDraw() 会遍历并绘制所有子 View

**源码分析**：

```java
// View.java - draw() 核心实现
public void draw(Canvas canvas) {
    // 1. 绘制背景
    drawBackground(canvas);

    // 2. 保存画布状态
    int saveCount;
    if (!dirtyOpaque) {
        saveCount = canvas.save();
    }

    // 3. 绘制内容
    onDraw(canvas);

    // 4. 绘制子 View（仅 ViewGroup 有实现）
    dispatchDraw(canvas);

    // 5. 绘制前景
    onDrawForeground(canvas);

    // 6. 恢复画布状态
    if (!dirtyOpaque) {
        canvas.restoreToCount(saveCount);
    }
}
```

### 1.2 自定义 View 的绘制时机

我们如果继承View来实现自定义View。View类的onDraw()是空实现，所以我们的绘制代码写在super.onDraw(canvas)的前面或者后面都没有关系，如下所示：

```kotlin
class DrawView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {
    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        //绘制代码，写在super.onDraw(canvas)前后均可
    }
}
```

但是如果我们继承特定的控件，例如TextView。我们就需要去考虑TextView的绘制逻辑。

```kotlin
class DrawView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : AppCompatTextView(context, attrs, defStyleAttr) {
    override fun onDraw(canvas: Canvas) {
        //写在前面，DrawView的绘制会先于TextView的绘制，TextView绘制的内容可以会覆盖DrawView
        super.onDraw(canvas)
        //写在后面，DrawView的绘制会晚于TextView的绘制，DrawView绘制的内容可以会覆盖TextView
    }
}
```

- 写在前面，DrawView的绘制会先于TextView的绘制，TextView绘制的内容可以会覆盖DrawView
- 写在后面，DrawView的绘制会晚于TextView的绘制，DrawView绘制的内容可以会覆盖TextView

具体怎么做取决于你实际的需求，例如你如果想给TextView加个背景，就写在super.onDraw(canvas)前面，想给TextView前面加些点缀，就写在super.onDraw(canvas)后面。

**绘制时机总结**：
- `draw()`：super.draw()之前，被背景盖住；super.draw()后，盖住前景
- `onDraw()`：super.onDraw()之前，背景与主体内容之前；super.onDraw()之后，主体内容和子View之间
- `dispatchDraw()`：super.dispatchDraw()之前，主体内容和子View之间；super.dispatchDraw()之后，子View和前景之间
- `onDrawForeground()`：super.onDrawForeground()之前，子View和前景之间；super.onDrawForeground()之后，盖住前景

**实践示例：LabelImageView - 绘制顺序的应用**

下面通过一个完整的示例来演示绘制时机的重要性。LabelImageView 在 ImageView 右上角添加一个梯形标签，展示了如何通过在 `super.onDraw()` 之后绘制内容来实现覆盖效果。

<!-- 这是一张图片，ocr 内容为： -->
![](https://cdn.nlark.com/yuque/0/2026/png/49202864/1770621144581-451fe09d-bb66-4eca-a83a-5f7483b95ed5.png)

```kotlin
class LabelImageView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : AppCompatImageView(context, attrs, defStyleAttr) {

    /**
     * 梯形距离左上角的长度
     */
    private val LABEL_LENGTH = 100

    /**
     * 梯形斜边的长度
     */
    private val LABEL_HYPOTENUSE_LENGTH = 100

    private val textPaint = Paint()
    private val backgroundPaint = Paint()
    private val pathText = Path()
    private val pathBackground = Path()

    init {
        initPaints()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        //计算路径
        calculatePath(measuredWidth, measuredHeight)
        canvas.drawPath(pathBackground, backgroundPaint)
        canvas.drawTextOnPath("Hot", pathText, 100f, -20f, textPaint)
    }

    override fun onDrawForeground(canvas: Canvas) {
        super.onDrawForeground(canvas)
    }

    /**
     * 计算路径              x1   x2
     * ................................    distance（标签离右上角的垂直距离）
     * .                      .    .  .
     * .                        .    .. y1
     * .                          .   .
     * .                            . .
     * .                              . y2    height(标签垂直高度)
     * .                              .
     * ................................
     */
    private fun calculatePath(measuredWidth: Int, measuredHeight: Int) {
        val top = 185
        val right = measuredWidth

        val x1 = right - LABEL_LENGTH - LABEL_HYPOTENUSE_LENGTH
        val x2 = right - LABEL_HYPOTENUSE_LENGTH
        val y1 = top + LABEL_LENGTH
        val y2 = top + LABEL_LENGTH + LABEL_HYPOTENUSE_LENGTH

        pathText.reset()
        pathText.moveTo(x1.toFloat(), top.toFloat())
        pathText.lineTo(right.toFloat(), y2.toFloat())
        pathText.close()

        pathBackground.reset()
        pathBackground.moveTo(x1.toFloat(), top.toFloat())
        pathBackground.lineTo(x2.toFloat(), top.toFloat())
        pathBackground.lineTo(right.toFloat(), y1.toFloat())
        pathBackground.lineTo(right.toFloat(), y2.toFloat())
        pathBackground.close()
    }

    private fun initPaints() {
        textPaint.textSize = 50f
        textPaint.isFakeBoldText = true
        textPaint.color = Color.WHITE

        backgroundPaint.color = Color.RED
        backgroundPaint.style = Paint.Style.FILL
    }
}
```

**关键点说明**：
- 在 `super.onDraw(canvas)` 之后绘制标签，确保标签覆盖在图片内容之上
- 使用 `Path` 描述梯形和文字路径
- 通过 `drawPath()` 和 `drawTextOnPath()` 实现自定义绘制效果
- 如果需要在前景之上绘制，可以重写 `onDrawForeground()` 方法

### 1.3 commonui 的分层渲染设计

> **深入学习**：建议先阅读 [CommonUI核心绘制架构分析](./CommonUI核心绘制架构分析.md)，理解 OSShapeHelper、OSBorderHelper、OSFillingHelper、OsShadowHelper 等核心绘制 Helper 的设计思路。

commonui 通过 **AtomicLevelHelper** 实现了精细化的分层渲染，扩展了 Android 原生的绘制流程。

**数据依赖关系（核心）**：

```kotlin
// OSShapeHelper 是数据基础，其他绘制 Helper 依赖它提供的 Path
class OSShapeHelper : OSBaseHelper {
    private val shapePath = Path()

    fun getShapePath(): Path {
        // 根据圆角、形状类型等生成 Path
        return shapePath
    }
}

// OSBorderHelper 依赖 OSShapeHelper 的 Path
class OSBorderHelper : OSBaseHelper {
    private fun updatePath() {
        mHelperContext.getHelper<OSShapeHelper>(HELPER_TYPE_SHAPE)
            ?.getShapePath()?.let { path ->
                borderPath.reset()
                borderPath.addPath(path)  // 使用 OSShapeHelper 提供的 Path
            }
    }
}

// OSFillingHelper 也依赖 OSShapeHelper 的 Path
class OSFillingHelper : OSBaseHelper {
    private fun updatePath() {
        mHelperContext.getHelper<OSShapeHelper>(HELPER_TYPE_SHAPE)
            ?.getShapePath()?.let { path ->
                fillingEffectAttr?.updatePath(path)  // 使用 OSShapeHelper 提供的 Path
            }
    }
}
```

**绘制执行顺序**（通过 LayerDrawable 或 Canvas 变换实现）：

```
┌─────────────────────────────────────────┐
│         commonui 分层渲染架构               │
├─────────────────────────────────────────┤
│  基础层：OSShapeHelper                  │ → 生成 Path（数据基础）│
├─────────────────────────────────────────┤
│  Layer 1: OsShadowHelper               │ → 使用 Path 绘制阴影  │
│  Layer 2: OSFillingHelper              │ → 使用 Path 填充背景  │
│  Layer 3: OSBorderHelper               │ → 使用 Path 绘制边框  │
│  Layer 4: 内容层（OSTextHelper等）      │ → 绘制文字等内容      │
│  Layer 5: 前景层（onDrawForeground）   │ → 前景装饰效果        │
└─────────────────────────────────────────┘
```

**与 Android 原生的对应关系**：

| commonui 层级 | Android 原生对应 | 说明 |
|-------------|-----------------|------|
| **基础层** | Path 对象 | OSShapeHelper 生成和管理 Path |
| 阴影层 | setShadowLayer() | 使用 Path 绘制阴影效果 |
| 填充层 | setShader() + drawPath() | 使用 Path 进行渐变填充 |
| 边框层 | setStyle(STROKE) + drawPath() | 使用 Path 绘制描边 |
| 内容层 | onDraw() | View 的主体内容 |
| 前景层 | onDrawForeground() | 前景装饰 |

**关键设计理念**：
1. **数据与渲染分离**：OSShapeHelper 负责数据（Path），其他 Helper 负责渲染
2. **单向数据流**：Path 从 OSShapeHelper 流向 Border/Filling 等渲染 Helper
3. **通过 LayerDrawable 组合**：利用 Android 的 LayerDrawable 实现层叠效果
4. **状态驱动**：通过 OSViewStateHelper 实现样式自动切换

## 二 Paint
> Paint：顾名思义，画笔，通过Paint可以对绘制行为进行控制。
>

Paint有三种构造方法

```java
public class Paint {
      //空的构造方法
      public Paint() {
          this(0);
      }

      //传入flags来构造Paint，flags用来控制Paint的行为，例如：抗锯齿等
      public Paint(int flags) {
          mNativePaint = nInit();
          NoImagePreloadHolder.sRegistry.registerNativeAllocation(this, mNativePaint);
          setFlags(flags | HIDDEN_DEFAULT_PAINT_FLAGS);
          // TODO: Turning off hinting has undesirable side effects, we need to
          //       revisit hinting once we add support for subpixel positioning
          // setHinting(DisplayMetrics.DENSITY_DEVICE >= DisplayMetrics.DENSITY_TV
          //        ? HINTING_OFF : HINTING_ON);
          mCompatScaling = mInvCompatScaling = 1;
          setTextLocales(LocaleList.getAdjustedDefault());
      }

      //传入另外一个Paint来构造新的Paint
      public Paint(Paint paint) {
          mNativePaint = nInitWithPaint(paint.getNativeInstance());
          NoImagePreloadHolder.sRegistry.registerNativeAllocation(this, mNativePaint);
          setClassVariablesFrom(paint);
      }
}
```

### 2.1 颜色处理类
在Paint类中，处理颜色主要有三个方法。

+ setShader(Shader shader)：用来处理颜色渐变
+ setColorFilter(ColorFilter filter)：用来基于颜色进行过滤处理；
+ setXfermode(Xfermode xfermode) 用来处理源图像和 View 已有内容的关系

#### setShader(Shader shader)
> 着色器是图像领域的一个通用概念，它提供的是一套着色规则。
>

```java
public Shader setShader(Shader shader)
```

着色器具体由Shader的子类实现：

**LinearGradient - 线性渐变**

```java
public LinearGradient(float x0, float y0, float x1, float y1, int color0, int color1, TileMode tile)
```

+ x0 y0 x1 y1：渐变的两个端点的位置
+ color0 color1 是端点的颜色
+ tile：端点范围之外的着色规则，类型是 TileMode。TileMode 一共有 3 个值可选： CLAMP, MIRROR 和 REPEAT。

举例

<!-- 这是一张图片，ocr 内容为： -->
![](https://cdn.nlark.com/yuque/0/2026/png/49202864/1770621241407-4533abca-0c12-4200-85b4-32de0fdeaf57.png)

```java
//线性渐变
Shader shader1 = new LinearGradient(0, 100, 200, 100, Color.RED, Color.BLUE, Shader.TileMode.CLAMP);
paint1.setShader(shader1);

Shader shader2 = new LinearGradient(0, 600, 200, 600, Color.RED, Color.BLUE, Shader.TileMode.MIRROR);
paint2.setShader(shader2);

Shader shader3 = new LinearGradient(0, 1100, 200, 1100, Color.RED, Color.BLUE, Shader.TileMode.REPEAT);
paint3.setShader(shader3);

canvas.drawRect(0, 100, 1000, 500, paint1);
canvas.drawRect(0, 600, 1000, 1000, paint2);
canvas.drawRect(0, 1100, 1000, 1500, paint3);
```

**SweepGradient - 辐射渐变**

```java
public RadialGradient(float centerX, float centerY, float radius, int centerColor, int edgeColor, @NonNull TileMode tileMode)
```

+ centerX centerY：辐射中心的坐标
+ radius：辐射半径
+ centerColor：辐射中心的颜色
+ edgeColor：辐射边缘的颜色
+ tileMode：辐射范围之外的着色模式

举例

<!-- 这是一张图片，ocr 内容为： -->
![](https://cdn.nlark.com/yuque/0/2026/png/49202864/1770621279630-7478a070-73e3-40d5-8a16-c34ac4c008ca.png)

```java
//辐射渐变
Shader shader1 = new RadialGradient(0, 100, 200, Color.RED, Color.BLUE, Shader.TileMode.CLAMP);
paint1.setShader(shader1);

Shader shader2 = new RadialGradient(0, 600, 200, Color.RED, Color.BLUE, Shader.TileMode.MIRROR);
paint2.setShader(shader2);

Shader shader3 = new RadialGradient(0, 1100, 200, Color.RED, Color.BLUE, Shader.TileMode.REPEAT);
paint3.setShader(shader3);

canvas.drawRect(0, 100, 1000, 500, paint1);
canvas.drawRect(0, 600, 1000, 1000, paint2);
```

**BitmapShader - 位图着色**

使用位图的像素来填充图形或者文字。

```java
 public BitmapShader(@NonNull Bitmap bitmap, TileMode tileX, TileMode tileY)
```

+ bitmap：用来做模板的 Bitmap 对象
+ tileX：横向的 TileMode
+ tileY：纵向的 TileMode。

举例

<!-- 这是一张图片，ocr 内容为： -->
![](https://cdn.nlark.com/yuque/0/2026/png/49202864/1770621323250-d1941867-1876-43e3-9c69-9e21fe0a723d.png)

BitmapShader是一个很有用的类，可以利用该类做各种各样的图片裁剪。

```java
//位图着色
Shader shader1 = new BitmapShader(bitmap, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP);
paint1.setShader(shader1);

//绘制圆形
canvas.drawCircle(500, 500, 300, paint1);
```

**ComposeShader - 组合Shader**

ComposeShader可以将连个Shader组合在一起。

```java
public ComposeShader(Shader shaderA, Shader shaderB, PorterDuff.Mode mode)
```

+ shaderA, shaderB：两个相继使用的 Shader
+ mode: 两个 Shader 的叠加模式，即 shaderA 和 shaderB 应该怎样共同绘制。它的类型是PorterDuff.Mode。

PorterDuff.Mode用来指定两个Shader叠加时颜色的绘制策略，它有很多种策略，也就是以一种怎样的模式来与原图像进行合成，具体如下：

蓝色矩形为原图像，红色圆形为目标图像。

<!-- 这是一张图片，ocr 内容为： -->
![](https://cdn.nlark.com/yuque/0/2026/png/49202864/1770621444177-33da5218-0473-4015-a5be-c140a8aeeb00.png)

<!-- 这是一张图片，ocr 内容为： -->
![](https://cdn.nlark.com/yuque/0/2026/png/49202864/1770621449321-a99cca47-10c4-4f95-8bda-0e26c7501e86.png)

更多细节可以参见[PorterDuff.Mode官方文档](https://developer.android.com/reference/android/graphics/PorterDuff.Mode.html)。

#### setColorFilter(ColorFilter filter)
> 颜色过滤器可以将颜色按照一定的规则输出，常见于各种滤镜效果。
>

```java
public ColorFilter setColorFilter(ColorFilter filter)
```

我们通常使用的是ColorFilter的三个子类：

**LightingColorFilter - 模拟光照效果**

```java
public LightingColorFilter(int mul, int add)
```

mul 和 add 都是和颜色值格式相同的 int 值，其中 mul 用来和目标像素相乘，add 用来和目标像素相加。

举例

<!-- 这是一张图片，ocr 内容为： -->
![](https://cdn.nlark.com/yuque/0/2026/png/49202864/1770621537422-bea384ef-f146-4f03-b493-d17b5eae36ec.png)

```java
//颜色过滤器
ColorFilter colorFilter1 = new LightingColorFilter(Color.RED, Color.BLUE);
paint2.setColorFilter(colorFilter1);

canvas.drawBitmap(bitmapTimo, null, rect1, paint1);
canvas.drawBitmap(bitmapTimo, null, rect2, paint2);
```

**PorterDuffColorFilter - 模拟颜色混合效果**

```java
public PorterDuffColorFilter(@ColorInt int color, @NonNull PorterDuff.Mode mode)
```

PorterDuffColorFilter指定一种颜色和PorterDuff.Mode来与源图像就行合成，也就是以一种怎样的模式来与原图像进行合成，我们在上面已经讲过这个内容。

举例

```java
//我们在使用Xfermode的时候也是使用它的子类PorterDuffXfermode
Xfermode xfermode = new PorterDuffXfermode(PorterDuff.Mode.DST_IN);
canvas.drawBitmap(rectBitmap, 0, 0, paint); // 画方
paint.setXfermode(xfermode); // 设置 Xfermode
canvas.drawBitmap(circleBitmap, 0, 0, paint); // 画圆
paint.setXfermode(null); // 用完及时清除 Xfermode
```

**ColorMatrixColorFilter - 颜色矩阵过滤**

ColorMatrixColorFilter使用一个颜色矩阵ColorMatrix来对象图像进行处理。

```java
public ColorMatrixColorFilter(ColorMatrix matrix)
```

ColorMatrix是一个4x5的矩阵

```java
[ a, b, c, d, e,
  f, g, h, i, j,
  k, l, m, n, o,
  p, q, r, s, t ]
```

通过计算，ColorMatrix可以对要绘制的像素进行转换，如下：

```java
R' = a*R + b*G + c*B + d*A + e;
G' = f*R + g*G + h*B + i*A + j;
B' = k*R + l*G + m*B + n*A + o;
A' = p*R + q*G + r*B + s*A + t;
```

利用ColorMatrixColorFilter(可以实现很多炫酷的滤镜效果。

#### setXfermode(Xfermode xfermode)
Paint.setXfermode(Xfermode xfermode)方法，它也是一种混合图像的方法。

> Xfermode 指的是你要绘制的内容和 Canvas 的目标位置的内容应该怎样结合计算出最终的颜色。但通俗地说，其实就是要你以绘制的内容作为源图像，以View中已有的内容作为目标图像，选取一个PorterDuff.Mode作为绘制内容的颜色处理方案。
>

**小结**

关于PorterDuff.Mode，我们已经提到

+ ComposeShader：混合两个Shader
+ PorterDuffColorFilter：增加一个单色的ColorFilter
+ Xfermode：指定原图像与目标图像的混合模式

这三种以不同的方式来使用PorterDuff.Mode，但是原理都是一样的。

**commonui 的颜色处理对应**：

| Android 原生 | commonui 实现 | 说明 |
|-------------|--------------|------|
| setShader() | OSFillingHelper | 处理渐变填充，支持线性、辐射、位图着色 |
| setColorFilter() | OSColorHelper | 处理颜色过滤和混合效果 |
| setXfermode() | OSColorHelper | 处理图像合成模式 |

**应用场景**：
- `OSFillingHelper` 使用 Shader 实现背景渐变效果
- `OSColorHelper` 使用 ColorFilter 实现状态切换时的颜色变化
- 通过 XML 配置统一管理颜色和样式

### 2.2 文字处理类
Paint里有大量方法来设置文字的绘制属性，事实上文字在Android底层是被当做图片来处理的。

+ setTextSize(float textSize)：设置文字大小
+ setTypeface(Typeface typeface)：设置文字字体
+ setFakeBoldText(boolean fakeBoldText)：是否使用伪粗体（并不是提到size，而是在运行时描粗的）
+ setStrikeThruText(boolean strikeThruText)：是否添加删除线
+ setUnderlineText(boolean underlineText)：是否添加下划线
+ setTextSkewX(float skewX)：设置文字倾斜度
+ setTextScaleX(float scaleX)：设置文字横向缩放
+ setLetterSpacing(float letterSpacing)：设置文字间距
+ setFontFeatureSettings(String settings)：使用CSS的font-feature-settings的方式来设置文字。
+ setTextAlign(Paint.Align align)：设置文字对齐方式
+ setTextLocale(Locale locale)：设置文字Local
+ setHinting(int mode)：设置字体Hinting（微调），过向字体中加入 hinting 信息，让矢量字体在尺寸过小的时候得到针对性的修正，从而提高显示效果。
+ setSubpixelText(boolean subpixelText)：设置次像素级抗锯齿，根据程序所运行的设备的屏幕类型，来进行针对性的次像素级的抗锯齿计算，从而达到更好的抗锯齿效果。

### 2.3 特殊效果类
#### setAntiAlias (boolean aa)
设置抗锯齿，默认关闭，用来是图像的绘制更加圆润。我们还可以在初始化的时候设置Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);。

#### setStyle(Paint.Style style)
设置填充风格，

+ FILL 模式，填充
+ STROKE 模式，画线
+ FILL_AND_STROKE 模式，填充 + 画线

如果是划线模式，我们针对线条还可以有多种设置。

**setStrokeWidth(float width)** - 设置线条粗细

**setStrokeCap(Paint.Cap cap)** - 设置线头的形状，默认为 BUTT

+ UTT 平头
+ ROUND 圆头
+ SQUARE 方头

**setStrokeJoin(Paint.Join join)** - 设置拐角的形状。默认为 MITER

+ MITER 尖角
+ BEVEL 平角
+ ROUND 圆角

**setStrokeMiter(float miter)**- 设置 MITER 型拐角的延长线的最大值

#### setDither(boolean dither)
设置图像的抖动。

<!-- 这是一张图片，ocr 内容为： -->
![](https://cdn.nlark.com/yuque/0/2026/png/49202864/1770621662781-aca3fb33-66d6-4c6c-b787-5d1d0c08b84e.png)

> 抖动是指把图像从较高色彩深度（即可用的颜色数）向较低色彩深度的区域绘制时，在图像中有意地插入噪点，通过有规律地扰乱图像来让图像对于肉眼更加真实的做法。
>

当然这个效果旨在低位色的时候比较有用，例如，ARGB_4444 或者 RGB_565，不过现在Android默认的色彩深度都是32位的ARGB_8888，这个方法的效果没有那么明显。

#### setFilterBitmap(boolean filter)
设置是否使用双线性过滤来绘制 Bitmap。

<!-- 这是一张图片，ocr 内容为： -->
![](https://cdn.nlark.com/yuque/0/2026/png/49202864/1770621704295-0fe95044-350d-4b76-945e-f95201df0afa.png)

图像在放大绘制的时候，默认使用的是最近邻插值过滤，这种算法简单，但会出现马赛克现象；而如果开启了双线性过滤，就可以让结果图像显得更加平滑。

#### setPathEffect(PathEffect effect)
设置图形的轮廓效果。Android有六种PathEffect：

+ CornerPathEffect：将拐角绘制成圆角
+ DiscretePathEffect：将线条进行随机偏离
+ DashPathEffect：绘制虚线
+ PathDashPathEffect：使用指定的Path来绘制虚线
+ SumPathEffect：组合两个PathEffect，叠加应用。
+ ComposePathEffect：组合两个PathEffect，叠加应用。

**CornerPathEffect(float radius)**

+ float radius圆角半径

**DiscretePathEffect(float segmentLength, float deviation)**

+ float segmentLength：用来拼接每个线段的长度，
+ float deviation：偏离量

**DashPathEffect(float[] intervals, float phase)**

+ float[] intervals：指定了虚线的格式，数组中元素必须为偶数（最少是 2 个），按照「画线长度、空白长度、画线长度、空白长度」……的顺序排列
+ float phase：虚线的偏移量

**PathDashPathEffect(Path shape, float advance, float phase, PathDashPathEffect.Style style)**

+ Path shape：用来绘制的Path
+ float advance：两个相邻Path段起点间的间隔
+ float phase：虚线的偏移量
+ PathDashPathEffect.Style style：指定拐弯改变的时候 shape 的转换方式：TRANSLATE：位移、ROTATE：旋转、MORPH：变体

**SumPathEffect(PathEffect first, PathEffect second)**

+ PathEffect first：同时应用的PathEffect
+ PathEffect second：同时应用的PathEffect

**ComposePathEffect(PathEffect outerpe, PathEffect innerpe)**

+ PathEffect outerpe：后应用的PathEffect
+ PathEffect innerpe：先应用用的PathEffect

举例

<!-- 这是一张图片，ocr 内容为： -->
![](https://cdn.nlark.com/yuque/0/2026/png/49202864/1770621760013-8fd5e228-c46d-4849-b7d6-4f44e6fa5b5d.png)

```java
//图形轮廓效果
//绘制圆角
PathEffect cornerPathEffect = new CornerPathEffect(20);
paint1.setStyle(Paint.Style.STROKE);
paint1.setStrokeWidth(5);
paint1.setPathEffect(cornerPathEffect);

//绘制尖角
PathEffect discretePathEffect = new DiscretePathEffect(20, 5);
paint2.setStyle(Paint.Style.STROKE);
paint2.setStrokeWidth(5);
paint2.setPathEffect(discretePathEffect);

//绘制虚线
PathEffect dashPathEffect = new DashPathEffect(new float[]{20,10, 5, 10}, 0);
paint3.setStyle(Paint.Style.STROKE);
paint3.setStrokeWidth(5);
paint3.setPathEffect(dashPathEffect);

//使用path来绘制虚线
Path path = new Path();//画一个三角来填充虚线
path.lineTo(40, 40);
path.lineTo(0, 40);
path.close();
PathEffect pathDashPathEffect = new PathDashPathEffect(path, 40, 0, PathDashPathEffect.Style.TRANSLATE);
paint4.setStyle(Paint.Style.STROKE);
paint4.setStrokeWidth(5);
paint4.setPathEffect(pathDashPathEffect);
```

#### setShadowLayer(float radius, float dx, float dy, int shadowColor)
设置阴影图层，处于目标下层图层。

+ float radius：阴影半径
+ float dx：阴影偏移量
+ float dy：阴影偏移量
+ int shadowColor：阴影颜色

举例

<!-- 这是一张图片，ocr 内容为： -->
![](https://cdn.nlark.com/yuque/0/2026/png/49202864/1770621838943-a036ab86-d0c0-4e9a-aaa7-4d07abe3bcc6.png)

```java
paint1.setTextSize(200);
paint1.setShadowLayer(10, 0, 0, Color.RED);
canvas.drawText("Android", 80, 300 ,paint1);
```

> 注：在硬件加速开启的情况下， setShadowLayer() 只支持文字的绘制，文字之外的绘制必须关闭硬件加速才能正常绘制阴影。如果 shadowColor 是半透明的，阴影的透明度就使用 shadowColor 自己  
的透明度；而如果  shadowColor 是不透明的，阴影的透明度就使用 paint 的透明度。
>
> **深入理解：RenderNode 硬件加速方案**
>
> CommonUI 通过 `RenderNode` 实现了硬件加速的阴影渲染，解决了 `setShadowLayer()` 在图形绘制上的限制。具体实现参见 [CommonUI核心绘制架构分析](./CommonUI核心绘制架构分析.md#四、底层绘制机制详解) 章节：
> - **4.1 硬件加速与 RenderNode**：了解 RenderNode 如何通过离屏录制实现高性能阴影
> - **4.3 阴影效果实现**：对比 Paint.setShadowLayer() 和 RenderNode + clipOutPath 两种方案
> - **4.2 外形裁剪的两种实现**：了解 Outline vs Canvas.clipPath 的选择依据
>

#### setMaskFilter(MaskFilter maskfilter)
设置图层遮罩层，处于目标上层图层。

MaskFilter有两个子类：

+ BlurMaskFilter：模糊效果
+ BlurMaskFilter：浮雕效果

举例

模糊效果

+ BlurMaskFilter.Blur.NORMAL
+ BlurMaskFilter.Blur.SOLD
+ BlurMaskFilter.Blur.INNER
+ BlurMaskFilter.Blur.OUTTER

分别为：

<!-- 这是一张图片，ocr 内容为： -->
![](https://cdn.nlark.com/yuque/0/2026/png/49202864/1770621898223-a8561178-d7b3-49b5-88c5-39118863b0f2.png)<!-- 这是一张图片，ocr 内容为： -->
![](https://cdn.nlark.com/yuque/0/2026/png/49202864/1770621918084-b70b5324-3ba0-4e9a-bf58-f51aea5149a7.png)<!-- 这是一张图片，ocr 内容为： -->
![](https://cdn.nlark.com/yuque/0/2026/png/49202864/1770621944088-f461137f-5d4a-44c7-91e2-bb50b8812eca.png)

<!-- 这是一张图片，ocr 内容为： -->
![](https://cdn.nlark.com/yuque/0/2026/png/49202864/1770621970255-c2335de2-0937-4def-81ba-8f3385e506e9.png)

```java
//设置遮罩图层,处于目标上层图层
//关闭硬件加速
setLayerType(View.LAYER_TYPE_SOFTWARE, null);
MaskFilter blurMaskFilter = new BlurMaskFilter(200, BlurMaskFilter.Blur.NORMAL);
paint2.setMaskFilter(blurMaskFilter);

canvas.drawBitmap(bitmapTimo, null, rect1, paint1);
canvas.drawBitmap(bitmapTimo, null, rect2, paint2);
```

> 注：在硬件加速开启的情况下， setMaskFilter(MaskFilter maskfilter)只支持文字的绘制，文字之外的绘制必须关闭硬件加速才能正常绘制阴影。关闭硬件加速可以调用  
View.setLayerType(View.LAYER_TYPE_SOFTWARE, null)或者在Activity标签里设置android:hardwareAccelerated="false"。
>

## 三 Canvas
> Canvas实现了Android 2D图形的绘制，底层基于Skia实现。
>

### 3.1 界面绘制
Canvas提供了丰富的对象绘制方法，一般都以drawXXX()打头，绘制的对象包括：

+ 弧线（Arcs）
+ 颜色（Argb、Color）
+ 位图（Bitmap）
+ 圆（Circle）
+ 点（Point）
+ 线（Line）
+ 矩形（Rect）
+ 图片（Picture）
+ 圆角矩形（RoundRect）
+ 文本（Text）
+ 顶点（Vertices）
+ 路径（Path）

这里的方法大都很简单，我们来描述其中比较复杂的方法。

**弧线**

```java
public void drawArc(float left, float top, float right, float bottom, float startAngle,
        float sweepAngle, boolean useCenter, @NonNull Paint paint) {
    native_drawArc(mNativeCanvasWrapper, left, top, right, bottom, startAngle, sweepAngle,
            useCenter, paint.getNativeInstance());
}
```

+ float left, float top, float right, float bottom：左、上、右、下的坐标。
+ float startAngle：弧形起始角度，Android坐标系x轴正右的方向是0度的位置，顺时针为正角度，逆时针为负角度。
+ float sweepAngle：弧形划过的角度。
+ boolean useCenter：是否连接到圆心。如果不连接到圆心就是弧形，如果连接到圆心，就是扇形。

例如

<!-- 这是一张图片，ocr 内容为： -->
![](https://cdn.nlark.com/yuque/0/2026/png/49202864/1770622036236-281656cd-ea28-4266-89a3-d63163938c91.png)

```java
paint.setStyle(Paint.Style.FILL);//填充模式
canvas.drawArc(200, 100, 800, 500, -110, 100, true, paint);
canvas.drawArc(200, 100, 800, 500, 20, 140, false, paint);
paint.setStyle(Paint.Style.STROKE);//画线模式
paint.setStrokeWidth(5);
canvas.drawArc(200, 100, 800, 500, 180, 60, false, paint);
```

**位图**

+ **public void drawBitmap(@NonNull Bitmap bitmap, float left, float top, @Nullable Paint paint) - 绘制位图**
+ **public void drawBitmapMesh(@NonNull Bitmap bitmap, int meshWidth, int meshHeight,  
****       @NonNull float[] verts, int vertOffset, @Nullable int[] colors, int colorOffset,  
****       @Nullable Paint paint) - 绘制拉伸位图**

第一个方法很简单，就是在指定的坐标处开始绘制位图。我们着重来看看第二个方法，这个方法不是很常用（可能是计算比较复杂的锅😓），但这并不影响它强大的功能。

drawBitmapMesh()方法将位图分为若干网格，然后对每个网格进行扭曲处理。我们先来看看这个方法的参数：

+ @NonNull Bitmap bitmap：源位图
+ int meshWidth：横向上将源位图划分成多少格
+ int meshHeight：纵向上将源位图划分成多少格
+ @NonNull float[] verts：网格顶点坐标数组，记录扭曲后图片各顶点的坐标，数组大小为 (meshWidth+1) * (meshHeight+1) * 2 + vertOffset
+ int vertOffset：记录verts数组从第几个数组元素开始扭曲
+ @Nullable int[] colors：设置网格顶点的颜色，该颜色会和位图对应像素的颜色叠加，数组大小为 (meshWidth+1) * (meshHeight+1) + colorOffset
+ colorOffset：记录colors从几个数组元素开始取色
+ @Nullable Paint paint：画笔

我们来用drawBitmapMesh()方法实现一个水面涟漪效果。

举例

<!-- 这是一张图片，ocr 内容为： -->
![](https://cdn.nlark.com/yuque/0/2026/gif/49202864/1770622092349-b23c80e9-3f86-4d2b-a8ae-e50246c86388.gif)

```kotlin
/**
 * 利用Canvas.drawBitmapMeshC()方法对图像做扭曲处理，模拟水波效果。
 */
class RippleLayout @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : FrameLayout(context, attrs, defStyleAttr) {

    /**
     * 图片横向、纵向的格树
     */
    private val MESH_WIDTH = 20

    /**
     * 图片纵向的格树
     */
    private val MESH_HEIGHT = 20

    /**
     * 图片顶点数
     */
    private val VERTS_COUNT = (MESH_WIDTH + 1) * (MESH_HEIGHT + 1)

    /**
     * 原坐标数组
     */
    private val originVerts = FloatArray(VERTS_COUNT * 2)

    /**
     * 转换后的坐标数组
     */
    private val targetVerts = FloatArray(VERTS_COUNT * 2)

    /**
     * 当前空间的图像
     */
    private var bitmap: Bitmap? = null

    /**
     * 水波宽度的一半
     */
    private var rippleWidth = 100f

    /**
     * 水波半径
     */
    private var rippleRadius = 15f

    /**
     * 水波扩展的速度
     */
    private var rippleSpeed = 15f

    /**
     * 水波动画是否在进行中
     */
    private var isRippling = false

    override fun dispatchDraw(canvas: Canvas) {
        if (isRippling && bitmap != null) {
            canvas.drawBitmapMesh(bitmap!!, MESH_WIDTH, MESH_HEIGHT, targetVerts, 0, null, 0, null)
        } else {
            super.dispatchDraw(canvas)
        }
    }

    override fun dispatchTouchEvent(ev: MotionEvent): Boolean {
        when (ev.action) {
            MotionEvent.ACTION_DOWN -> showRipple(ev.x, ev.y)
        }
        return super.dispatchTouchEvent(ev)
    }

    /**
     * 显示水波动画
     *
     * @param originX 原点 x 坐标
     * @param originY 原点 y 坐标
     */
    fun showRipple(originX: Float, originY: Float) {
        if (isRippling) {
            return
        }
        initData()
        if (bitmap == null) {
            return
        }
        isRippling = true
        //循环次数，通过控件对角线距离计算，确保水波纹完全消失
        val viewLength = getLength(bitmap!!.width.toFloat(), bitmap!!.height.toFloat()).toInt()
        val count = ((viewLength + rippleWidth) / rippleSpeed).toInt()
        Observable.interval(0, 10, TimeUnit.MILLISECONDS)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .take((count + 1).toLong())
                .subscribe { aLong ->
                    rippleRadius = aLong * rippleSpeed
                    warp(originX, originY)
                    if (aLong == count.toLong()) {
                        isRippling = false
                    }
                }
    }

    /**
     * 初始化 Bitmap 及对应数组
     */
    private fun initData() {
        bitmap = getCacheBitmapFromView(this)
        if (bitmap == null) {
            return
        }
        val bitmapWidth = bitmap!!.width.toFloat()
        val bitmapHeight = bitmap!!.height.toFloat()
        var index = 0
        for (height in 0..MESH_HEIGHT) {
            val y = bitmapHeight * height / MESH_HEIGHT
            for (width in 0..MESH_WIDTH) {
                val x = bitmapWidth * width / MESH_WIDTH
                originVerts[index * 2] = x
                targetVerts[index * 2] = x
                originVerts[index * 2 + 1] = y
                targetVerts[index * 2 + 1] = y
                index++
            }
        }
    }

    /**
     * 图片转换
     *
     * @param originX 原点 x 坐标
     * @param originY 原点 y 坐标
     */
    private fun warp(originX: Float, originY: Float) {
        for (i in 0 until VERTS_COUNT * 2 step 2) {
            val staticX = originVerts[i]
            val staticY = originVerts[i + 1]
            val length = getLength(staticX - originX, staticY - originY)
            if (length > rippleRadius - rippleWidth && length < rippleRadius + rippleWidth) {
                val point = getRipplePoint(originX, originY, staticX, staticY)
                targetVerts[i] = point.x
                targetVerts[i + 1] = point.y
            } else {
                //复原
                targetVerts[i] = originVerts[i]
                targetVerts[i + 1] = originVerts[i + 1]
            }
        }
        invalidate()
    }

    /**
     * 获取水波的偏移坐标
     *
     * @param originX 原点 x 坐标
     * @param originY 原点 y 坐标
     * @param staticX 待偏移顶点的原 x 坐标
     * @param staticY 待偏移顶点的原 y 坐标
     * @return 偏移后坐标
     */
    private fun getRipplePoint(originX: Float, originY: Float, staticX: Float, staticY: Float): PointF {
        val length = getLength(staticX - originX, staticY - originY)
        //偏移点与原点间的角度
        val angle = Math.atan(Math.abs((staticY - originY) / (staticX - originX))).toFloat()
        //计算偏移距离
        val rate = (length - rippleRadius) / rippleWidth
        val offset = Math.cos(rate.toDouble()).toFloat() * 10f
        val offsetX = offset * Math.cos(angle.toDouble()).toFloat()
        val offsetY = offset * Math.sin(angle.toDouble()).toFloat()
        //计算偏移后的坐标
        val targetX: Float
        val targetY: Float
        if (length < rippleRadius + rippleWidth && length > rippleRadius) {
            //波峰外的偏移坐标
            targetX = if (staticX > originX) staticX + offsetX else staticX - offsetX
            targetY = if (staticY > originY) staticY + offsetY else staticY - offsetY
        } else {
            //波峰内的偏移坐标
            targetX = if (staticX > originY) staticX - offsetX else staticX + offsetX
            targetY = if (staticY > originY) staticY - offsetY else staticY + offsetY
        }
        return PointF(targetX, targetY)
    }

    /**
     * 根据宽高，获取对角线距离
     *
     * @param width  宽
     * @param height 高
     * @return 距离
     */
    private fun getLength(width: Float, height: Float): Float {
        return Math.sqrt((width * width + height * height).toDouble()).toFloat()
    }

    /**
     * 获取 View 的缓存视图
     *
     * @param view 对应的View
     * @return 对应View的缓存视图
     */
    private fun getCacheBitmapFromView(view: View): Bitmap? {
        view.isDrawingCacheEnabled = true
        view.buildDrawingCache(true)
        val drawingCache = view.drawingCache
        val bitmap: Bitmap?
        if (drawingCache != null) {
            bitmap = Bitmap.createBitmap(drawingCache)
            view.isDrawingCacheEnabled = false
        } else {
            bitmap = null
        }
        return bitmap
    }
}
```

**路径**

```java
public void drawPath(@NonNull Path path, @NonNull Paint paint) {
    if (path.isSimplePath && path.rects != null) {
        native_drawRegion(mNativeCanvasWrapper, path.rects.mNativeRegion, paint.getNativeInstance());
    } else {
        native_drawPath(mNativeCanvasWrapper, path.readOnlyNI(), paint.getNativeInstance());
    }
}
```

drawPath()可以绘制自定义图形，图形的路径用Path对象来描述。

Path对象可以描述很多图形，具体说来：

+ 直线
+ 二次曲线
+ 三次曲线
+ 圆
+ 椭圆
+ 弧形
+ 矩形
+ 圆角矩形

### 3.2 范围裁切
Canvas里的范围裁切主要有两类方法：

+ clipReact()：按路径裁切
+ clipPath()：按坐标裁切

举例

clipReact

<!-- 这是一张图片，ocr 内容为： -->
![](https://cdn.nlark.com/yuque/0/2026/png/49202864/1770622171627-f4588e61-80d6-400b-b874-dd2a292e3dfb.png)

clipPath

<!-- 这是一张图片，ocr 内容为： -->
![](https://cdn.nlark.com/yuque/0/2026/png/49202864/1770622189272-8ef52afa-8951-4a6a-877c-eb6519b87c21.png)

```java
//范围裁切
canvas.save();//保存画布
canvas.clipRect(200, 200, 900, 900);
canvas.drawBitmap(bitmapTimo, 100, 100, paint1);
canvas.restore();//恢复画布

canvas.save();//保存画布
path.addCircle(500, 500, 300, Path.Direction.CW);
canvas.clipPath(path);
canvas.drawBitmap(bitmapTimo, 100, 100, paint1);
canvas.restore();//恢复画布
```

### 3.3 几何变换
关于几何变换有三种实现方式：

+ Canvas：常规几何变换
+ Matrix：自定义几何变换
+ Camera：三维变换

#### Canvas常规几何变换
Canvas还提供了对象的位置变换的方法，其中包括：

+ translate(float dx, float dy)：平移
+ rotate(float degrees)：旋转，可以设置旋转圆点，默认在原点位置。
+ scale(float sx, float sy)：缩放
+ skew(float sx, float sy)：扭曲

举例

<!-- 这是一张图片，ocr 内容为： -->
![](https://cdn.nlark.com/yuque/0/2026/png/49202864/1770622270524-ff794526-f317-48ad-bcfd-dd675e1d5592.png)

```java
canvas.save();//保存画布
canvas.skew(0, 0.5f);
canvas.drawBitmap(bitmapTimo, null, rect1, paint1);
canvas.restore();//恢复画布

canvas.save();//保存画布
canvas.rotate(45, 750, 750);
canvas.drawBitmap(bitmapTimo, null, rect2, paint1);
canvas.restore();//恢复画布
```

> 注：1 为了不影响其他绘制操作，在进行变换之前需要调用canvas.save()保存画布，变换完成以后再调用canvas.restore()来恢复画布。  
2 Canvas几何变换的顺序是相反的，例如我们在代码写了：canvas.skew(0, 0.5f); canvas.rotate(45, 750, 750); 它的实际调用顺序是canvas.rotate(45, 750, 750); -> canvas.skew(0, 0.5f)
>

#### Matrix自定义几何变换
Matrix也实现了Canvas里的四种常规变换，它的实现流程如下：

1. 创建 Matrix 对象；
2. 调用 Matrix 的 pre/postTranslate/Rotate/Scale/Skew() 方法来设置几何变换；
3. 使用 Canvas.setMatrix(matrix) 或 Canvas.concat(matrix) 来把几何变换应用到 Canvas。

> Canvas.concat(matrix)：用 Canvas 当前的变换矩阵和 Matrix 相乘，即基于 Canvas 当前的变换，叠加上 Matrix 中的变换。
>

举例

<!-- 这是一张图片，ocr 内容为： -->
![](https://cdn.nlark.com/yuque/0/2026/png/49202864/1770622316264-df4e2f77-b07b-40d0-a9c3-a2991fe95feb.png)

```java
//Matrix几何变换
canvas.save();//保存画布
matrix.preSkew(0, 0.5f);
canvas.concat(matrix);
canvas.drawBitmap(bitmapTimo, null, rect1, paint1);
canvas.restore();//恢复画布

canvas.save();//保存画布
matrix.reset();
matrix.preRotate(45, 750, 750);
canvas.concat(matrix);
canvas.drawBitmap(bitmapTimo, null, rect2, paint1);
canvas.restore();//恢复画布
```

Matrix除了四种基本的几何变换，还可以自定义几何变换。

+ setPolyToPoly(float[] src, int srcIndex, float[] dst, int dstIndex, int pointCount)
+ setRectToRect(RectF src, RectF dst, ScaleToFit stf)

这两个方法都是通过多点的映射的方式来直接设置变换，把指定的点移动到给出的位置，从而发生形变。

举例

```java
//Matrix几何变换
canvas.save();//保存画布
matrix.setPolyToPoly(src, 0, dst, 0, 2);
canvas.concat(matrix);
canvas.drawBitmap(bitmapTimo, 0, 0, paint1);
canvas.restore();//恢复画布
```

#### Camera三维变换
在讲解Camera的三维变换之前，我们需要先理解Camera的坐标系系统。

我们前面说过，Canvas使用的是二维坐标系。

<!-- 这是一张图片，ocr 内容为： -->
![](https://cdn.nlark.com/yuque/0/2026/png/49202864/1770622403622-a9ad96e4-34b2-4ae3-b345-556864613e53.png)

而Camera使用的是三维坐标系，这里偷个懒😊，借用凯哥的图来描述一下。

<!-- 这是一张图片，ocr 内容为： -->
![](https://cdn.nlark.com/yuque/0/2026/gif/49202864/1770622420062-29587baa-44ab-4fe9-811a-c7fd4e17fd14.gif)

关于Camera坐标系：

+ 首先你要注意x、y、z轴的方向，z轴朝外是负轴。
+ 在z的负轴上有个虚拟相机（就是图中的哪个黄点），它就是用来做投影的，setLocation(float x, float y, float z)方法移动的也就是它的位置。
+ x、y、z轴旋转的方向也在上图中标出来了。

比如我们在Camera坐标系里做个X轴方向的旋转

<!-- 这是一张图片，ocr 内容为： -->
![](https://cdn.nlark.com/yuque/0/2026/gif/49202864/1770622435847-9390deef-7f8f-4e9d-bebb-ec8de0ac52f0.gif)

Camera的三维变换包括：旋转、平移与移动相机。

**旋转**

+ rotateX(deg)
+ rotateY(deg)
+ rotateZ(deg)
+ rotate(x, y, z)

**平移**

+ translate(float x, float y, float z)

**移动相机**

+ setLocation(float x, float y, float z)

举例



**旋转**

<!-- 这是一张图片，ocr 内容为： -->
![](https://cdn.nlark.com/yuque/0/2026/png/49202864/1770622466172-9b1e888c-63f7-45de-839b-6826487b07c4.png)****

```java
//Camera三维变换
canvas.save();//保存画布

camera.save();//保存camera
camera.rotateX(45);
canvas.translate(500, 750);//camera也是默认在原点(0, 0)位置，所以我们要把画布平移到图片中心(500, 750)
camera.applyToCanvas(canvas);
canvas.translate(-500, -750);//翻转完图片，再将画布从图片中心(500, 750)平移到原点(0, 0)
camera.restore();//恢复camera

canvas.drawBitmap(bitmapTimo, null, rect, paint1);
canvas.restore();//恢复画布
```

**平移**

<!-- 这是一张图片，ocr 内容为： -->
![](https://cdn.nlark.com/yuque/0/2026/png/49202864/1770623044895-8dbf89a6-e3f9-41ac-a470-2cd406f632f7.png)

```java
//Camera三维变换
canvas.save();//保存画布

camera.save();//保存camera
camera.translate(500, 500, 500);
canvas.translate(500, 750);//camera也是默认在原点(0, 0)位置，所以我们要把画布平移到图片中心(500, 750)
camera.applyToCanvas(canvas);
canvas.translate(-500, -750);//翻转完图片，再将画布从图片中心(500, 750)平移到原点(0, 0)
camera.restore();//恢复camera

canvas.drawBitmap(bitmapTimo, null, rect, paint1);
canvas.restore();//恢复画布
```

**移动相机**

```java
//Camera三维变换
canvas.save();//保存画布

camera.save();//保存camera
camera.setLocation(0, 0, - 1000);//相机往前移动，图像变小
canvas.translate(500, 750);//camera也是默认在原点(0, 0)位置，所以我们要把画布平移到图片中心(500, 750)
camera.applyToCanvas(canvas);
canvas.translate(-500, -750);//翻转完图片，再将画布从图片中心(500, 750)平移到原点(0, 0)
camera.restore();//恢复camera

canvas.drawBitmap(bitmapTimo, null, rect, paint1);
canvas.restore();//恢复画布
```

**commonui 的 Canvas 变换对应**：

| Android 原生 | commonui 应用 | 说明 |
|-------------|--------------|------|
| translate() | OSAnimation | 动画中的平移效果 |
| rotate() | OSAnimation | 动画中的旋转效果 |
| scale() | OSAnimation | 动画中的缩放效果 |
| skew() | OSAnimation | 动画中的扭曲效果 |
| Matrix | OSAnimation | 复杂的自定义变换 |

**性能优化关键**：
- commonui 通过 Canvas 变换实现动效，避免触发 requestLayout()
- 例如 RecyclerView 动画：从 19 次布局降低到 1 次布局 + 19 次绘制
- 这正是 04 交互篇中提到的核心优化策略

**应用场景**：
- `OSAnimationHelper` 使用 Canvas 变换实现状态动画
- `OSLayoutEdgeHelper` 使用 Canvas 变换实现边缘回弹效果
- 所有动画都不改变 View 的实际布局属性，只改变绘制时的显示效果

## 四 Path
> Path描述了绘制路径，用它可以完成很多复杂的图形绘制。
>

我们再来看看Path里的方法。

### 4.1 添加图形
例如：addCircle(float x, float y, float radius, Direction dir)

```java
public void addCircle(float x, float y, float radius, Direction dir) {
    isSimplePath = false;
    native_addCircle(mNativePath, x, y, radius, dir.nativeInt);
}
```

该方法的参数含义：

+ float x：圆心x轴坐标
+ float y：圆心y轴坐标
+ float radius：圆半径
+ Direction dir：画圆的路径的方向，顺时针Direction.CN，逆时针Direction.CCN，它们在填充图形（Paint.Style 为 FILL 或  FILL_AND_STROKE）且图形出现相交的时候  
用来判断填充范围。

其他的方法都是这个方法类似。

### 4.2 画线（直线或者曲线）
**直线**

```java
//从当前位置，向目标位置画一条直线，该方法使用相对于原点的绝对坐标
public void lineTo(float x, float y) {
    isSimplePath = false;
    native_lineTo(mNativePath, x, y);
}

//从当前位置，向目标位置画一条直线，该方法使用相对于当前位置的相对坐标
public void rLineTo(float dx, float dy) {
    isSimplePath = false;
    native_rLineTo(mNativePath, dx, dy);
}
```

> 当前位置：当前位置指的是最后一次盗用Path的方法的终点位置，初始原点为(0, 0)
>

这里说到当前位置，我们再提一个方法Path.moveTo(float x, float y)，它可以移动当前位置到一个新的位置。

举例

<!-- 这是一张图片，ocr 内容为： -->
![](https://cdn.nlark.com/yuque/0/2026/png/49202864/1770624465206-292caa36-8d9a-4a12-98ab-8a64af02369c.png)

```java
paint.setStyle(Paint.Style.STROKE);
paint.setStrokeWidth(5);
path.lineTo(300, 400);// 由当前位置 (0, 0) 向 (300, 400) 画一条直线
path.rLineTo(400, 0);// 由当前位置 (300, 400) 向正右方400像素的位置画一条直线
canvas.drawPath(path, paint);
```

**贝塞尔曲线**

> 贝塞尔曲线：贝塞尔曲线是几何上的一种曲线。它通过起点、控制点和终点来描述一条曲线，主要用于计算机图形学。简单来说，贝塞尔曲线就是将任意一条曲线转换为精确的数学公式。
>

在贝塞尔曲线中，有两类点：

+ 数据点：一般指一条路径的起点与终点。
+ 控制点：控制点决定了路径的弯曲轨迹，根据控制点的个数，贝塞尔曲线分为：一阶贝塞尔曲线（0个控制点），二阶贝塞尔曲线（1个控制点），三阶贝塞尔曲线（2个控制点）等。

**一阶贝塞尔曲线**

<!-- 这是一张图片，ocr 内容为： -->
![](./images/bezier_cure_1_formula.svg)<!-- 这是一张图片，ocr 内容为： -->
![](https://cdn.nlark.com/yuque/0/2026/gif/49202864/1770624506886-d1150f52-a124-4197-802e-98086cf5f5d1.gif)

B(t)为时间为t时的坐标，P0为起点，P1为终点。

**二阶贝塞尔曲线**

<!-- 这是一张图片，ocr 内容为： -->
![](./images/bezier_cure_2_formula.svg)<!-- 这是一张图片，ocr 内容为： -->
![](https://cdn.nlark.com/yuque/0/2026/gif/49202864/1770624511156-fb5f4836-a3f4-45f9-a4ff-acb315364a7b.gif)

**三阶贝塞尔曲线**

<!-- 这是一张图片，ocr 内容为： -->
![](./images/bezier_cure_3_formula.svg)<!-- 这是一张图片，ocr 内容为： -->
![](https://cdn.nlark.com/yuque/0/2026/gif/49202864/1770624515150-9510c8ee-7c6f-49d6-bd71-6a0a7110b2cd.gif)

贝塞尔曲线的模拟可以使用[bezier-curve](http://myst729.github.io/bezier-curve/)

我们再来看看Path类提供的关于贝塞尔曲线的方法。

```java

//二阶贝塞尔曲线，绝对坐标，(x1, y1)表示控制点，(x2, y2)表示终点
public void quadTo(float x1, float y1, float x2, float y2) {
    isSimplePath = false;
    native_quadTo(mNativePath, x1, y1, x2, y2);
}

//二阶贝塞尔曲线，相对坐标
public void rQuadTo(float dx1, float dy1, float dx2, float dy2) {
    isSimplePath = false;
    native_rQuadTo(mNativePath, dx1, dy1, dx2, dy2);
}

//三阶贝塞尔曲线，绝对坐标，(x1, y1)、(x2, y2)表示控制点，(x3, y3)表示终点
public void cubicTo(float x1, float y1, float x2, float y2,
                    float x3, float y3) {
    isSimplePath = false;
    native_cubicTo(mNativePath, x1, y1, x2, y2, x3, y3);
}

//三阶贝塞尔曲线，相对坐标
public void rCubicTo(float x1, float y1, float x2, float y2,
                     float x3, float y3) {
    isSimplePath = false;
    native_rCubicTo(mNativePath, x1, y1, x2, y2, x3, y3);
}
```

我们来用贝塞尔曲线实现一个杯中倒水效果。

举例

<!-- 这是一张图片，ocr 内容为： -->
![](https://cdn.nlark.com/yuque/0/2026/gif/49202864/1770624553495-157c946e-c702-4ded-ab5b-7943ae904eb3.gif)

```kotlin
/**
 * 控制点的X坐标不断左右移动，形成波浪效果。
 */
class WaveView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    companion object {
        private const val TAG = "WaveView"
        /**
         * 波浪从屏幕外开始，在屏幕外结束，这样效果更真实
         */
        private const val EXTRA_DISTANCE = 200f
    }

    private val path = Path()
    private val paint = Paint()

    /**
     * 控件宽高
     */
    private var width = 0
    private var height = 0

    /**
     * 控制点坐标
     */
    private var controlX = 0f
    private var controlY = 0f

    /**
     * 波浪峰值
     */
    private var waveY = 0f

    /**
     * 是否移动控制点
     */
    private var moveControl = true

    init {
        initPaint()
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        width = w
        height = h
        controlY = (height - height / 8).toFloat()
        waveY = (height - height / 32).toFloat()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        //波浪从屏幕外开始，效果更真实
        path.moveTo(-EXTRA_DISTANCE, waveY)
        //二阶贝塞尔曲线
        path.quadTo(controlX, controlY, width + EXTRA_DISTANCE, waveY)
        //闭合曲线
        path.lineTo(width.toFloat(), height.toFloat())
        path.lineTo(0f, height.toFloat())
        path.close()
        canvas.drawPath(path, paint)

        //mControlX坐标在 -EXTRA_DISTANCE ~ width + EXTRA_DISTANCE 范围内，先自增再自减，左右移动
        //形成波浪效果
        if (controlX <= -EXTRA_DISTANCE) {
            moveControl = true
        } else if (controlX >= width + EXTRA_DISTANCE) {
            moveControl = false
        }
        controlX = if (moveControl) controlX + 20 else controlX - 20

        //水面不断上升
        if (controlY >= 0) {
            controlY -= 2f
            waveY -= 2f
        }

        Log.d(TAG, "controlX: $controlX controlY: $controlY waveY: $waveY")

        path.reset()
        invalidate()
    }

    private fun initPaint() {
        paint.setFlags(Paint.ANTI_ALIAS_FLAG or Paint.DITHER_FLAG)
        paint.color = Color.parseColor("#4CAF50")
    }
}
```

**弧线**

```java

//画弧线
public void arcTo(float left, float top, float right, float bottom, float startAngle,
        float sweepAngle, boolean forceMoveTo) {
    isSimplePath = false;
    native_arcTo(mNativePath, left, top, right, bottom, startAngle, sweepAngle, forceMoveTo);
}
```

我们来看看这个方法的参数：

+ float left, float top, float right, float bottom：左、上、右、下的坐标。
+ float startAngle：弧形起始角度，Android坐标系x轴正右的方向是0度的位置，顺时针为正角度，逆时针为负角度。
+ float sweepAngle：弧形划过的角度。
+ boolean forceMoveTo)：是否留下移动的痕迹file

> 注：可以发现，这个方法与同样用来画弧线的方法Canvas.drawArc()少了个boolean useCenter参数，这是因为arcTo()方法只用来画弧线。
>

### 4.3 辅助设置和计算
**public void setFillType(FillType ft) - 设置填充方式**

方法用来设置填充方式，填充的方式有四种：

+ WINDING：non-zero winding rule，非零环绕数原则，
+ EVEN_ODD：even-odd rule，奇偶原则
+ INVERSE_WINDING：WINDING的反转
+ INVERSE_EVEN_ODD：EVEN_ODD的反转

> WINDING：non-zero winding rule，非零环绕数原则，该原则基于所有图形的绘制都有绘制方向（前面提到的Direction描述的顺时针与逆向时针），对于平面上的任意一点，向任意方向射出一条射线，射线遇到每个顺时针的交点则加1，遇到逆时针的交点则减1，最后的结果如果不为0，则认为该点在图形内部，染色。如果结果为0，则认为该点在图形外部，不染色。
>
> <!-- 这是一张图片，ocr 内容为： -->
![](https://cdn.nlark.com/yuque/0/2026/jpeg/49202864/1770624607248-afa15806-aebc-4f49-94ba-12204b3b8281.jpeg)
>

> EVEN_ODD：even-odd rule，奇偶原则，对于平面上的任意一点，向任意方向射出一条射线，这条射线与图形相交（不是相切）的次数为奇数则说明这个点在图形内部，则进行染色。若为偶数则认为在图形外部，不进行染色。这是一种交叉染色的情况。
>

<!-- 这是一张图片，ocr 内容为： -->
![](https://cdn.nlark.com/yuque/0/2026/jpeg/49202864/1770624611170-13c3f735-face-4ab9-916a-eb94719dbfbd.jpeg)

---

## 五、总结与进阶

### 5.1 绘制机制总结

**Android View 绘制核心要素**：

| 要素 | 作用 | 关键方法 |
|------|------|---------|
| **Canvas** | 绘制表面，提供各种绘制方法 | drawXXX()、clipXXX()、save/restore |
| **Paint** | 画笔，控制绘制效果 | setColor()、setShader()、setStyle() |
| **Path** | 路径描述，定义复杂图形 | addXXX()、lineTo()、quadTo()、cubicTo() |

**绘制流程关键点**：
1. **理解绘制顺序**：背景 → 内容 → 子View → 前景
2. **掌握画布状态**：save() 和 restoreToCount() 的配对使用
3. **熟练使用 Paint**：颜色、渐变、特效、样式
4. **精通 Path 操作**：图形描述、贝塞尔曲线、辅助计算

### 5.2 commonui 绘制架构映射

**commonui 如何扩展 Android 绘制系统**：

```
┌─────────────────────────────────────────┐
│         commonui 分层渲染架构               │
├─────────────────────────────────────────┤
│  Layer 1: 阴影 (OsShadowHelper)         │ → setShadowLayer()
│  Layer 2: 形状 (OSShapeHelper)         │ → drawPath()
│  Layer 3: 边框 (OSBorderHelper)        │ → setStyle(STROKE)
│  Layer 4: 填充 (OSFillingHelper)       │ → setShader()
│  Layer 5: 内容 (onDraw)                 │ → 自定义绘制
│  Layer 6: 前景 (onDrawForeground)     │ → 装饰效果
└─────────────────────────────────────────┘
```

**核心设计理念**：
- **原子化**：每个 Helper 职责单一，易于组合和扩展
- **状态驱动**：通过 OSViewStateHelper 实现样式自动切换
- **配置化**：通过 XML Style 集中管理视觉属性
- **性能优化**：Canvas 变换代替属性修改，避免布局开销

### 5.3 学习路径建议

**【总体架构理解】- 把握绘制系统的整体设计**

1. **Android 绘制机制宏观视角**
   - View 绘制流程：drawBackground() → onDraw() → dispatchDraw() → onDrawForeground()
   - 三大核心要素关系：Canvas（绘制表面）+ Paint（画笔）+ Path（路径描述）
   - 绘制时机与状态管理：理解何时触发绘制、如何优化绘制性能

2. **commonui 分层渲染架构**
   - AtomicLevelHelper 的设计理念：为什么需要模块化的渲染系统
   - 六层渲染顺序：阴影 → 形状 → 边框 → 填充 → 内容 → 前景
   - Helper 协作机制：如何通过 OSViewStateHelper 实现状态驱动的样式切换
   - 与 Android 原生的对应关系：了解 commonui 如何扩展原生绘制能力

**【核心技术模块】- 掌握关键组件的实现原理**

1. **Canvas 绘制操作**
   - 基础绘制方法：drawCircle()、drawRect()、drawPath()、drawText()
   - 范围裁切：clipRect()、clipPath() 的使用场景
   - 几何变换：translate()、rotate()、scale()、skew() 及其 save/restore 配对
   - 硬件加速与软件绘制：理解 setLayerType() 的影响

2. **Paint 画笔配置**
   - 颜色处理：setColor()、setShader()、setColorFilter()、setXfermode()
   - 样式控制：setStyle()（FILL/STROKE）、setStrokeWidth()、setStrokeCap()
   - 特殊效果：setShadowLayer()、setMaskFilter()、setPathEffect()
   - 文字处理：setTextSize()、setTypeface()、setFontFeatureSettings()

3. **Path 路径描述**
   - 图形添加：addCircle()、addRect()、addRoundRect()
   - 线条绘制：lineTo()、moveTo() 及其相对坐标版本
   - 贝塞尔曲线：quadTo()（二阶）、cubicTo()（三阶）的理解与应用
   - 填充规则：WINDING vs EVEN_ODD 的区别

**【具体实践细节】- 深入技术实现与优化策略**

1. **渐变与色彩高级应用**
   - LinearGradient、RadialGradient、SweepGradient 的使用场景
   - ComposeShader 组合着色器实现复杂效果
   - ColorMatrixColorFilter 颜色矩阵变换原理
   - PorterDuff.Mode 混合模式的深入理解

2. **性能优化实战**
   - Canvas 变换 vs 属性修改的性能对比（从 19 次布局到 1 次布局）
   - 避免过度绘制：使用工具检测与优化策略
   - Matrix 自定义变换的高效应用
   - Camera 三维变换的实现与性能考量

3. **综合实践与项目应用**
   - 实现 iOS 风格控件的视觉细节
   - 自定义 Drawable 的设计与实现
   - 与动画系统集成：OSAnimationHelper 的应用
   - 边缘效果实现：OSLayoutEdgeHelper 的 Canvas 变换技巧

### 5.4 实践建议

**【第一步】理解绘制流程（对应本文档第一章）**
1. 先理解 View 的绘制顺序：背景 → 内容 → 子View → 前景
2. 掌握自定义 View 的绘制时机：super.onDraw() 前后的区别
3. 研究 commonui 的分层渲染设计，理解如何扩展原生绘制流程
4. **实践目标**：能够选择合适的绘制方法实现自定义控件

**【第二步】掌握绘制工具（对应本文档第二、三、四章）**
1. **Paint 配置**
   - 练习基本配置：颜色、样式、线宽
   - 尝试渐变效果：LinearGradient、RadialGradient
   - 实现特殊效果：阴影、模糊、虚线
2. **Canvas 绘制**
   - 练习基础绘制：点、线、矩形、圆、弧线
   - 理解坐标系统和几何变换
   - 掌握 save/restore 配对使用
3. **Path 路径**
   - 绘制简单图形：直线、矩形、圆角矩形
   - 学习贝塞尔曲线：二阶和三阶曲线的应用
   - 理解填充规则：WINDING vs EVEN_ODD

**【第三步】综合实践与优化**
1. 模仿实现本文档的三个综合实例：
   - LabelImageView：理解绘制顺序
   - RippleLayout：理解 drawBitmapMesh
   - WaveView：理解贝塞尔曲线
2. 结合 commonui 源码，研究分层渲染的实现细节
3. 尝试自定义 iOS 风格控件，应用所学知识
4. 关注性能优化：Canvas 变换 vs 布局更新

**常见问题排查**：
- **绘制不显示**：检查 Paint 颜色、Canvas 坐标、save/restore 配对
- **性能卡顿**：避免过度绘制、使用硬件加速、减少布局次数
- **样式不生效**：确认状态切换、检查 XML 配置、查看 Helper 执行顺序

---

**延伸阅读**：
- [04Android界面开发：View自定义实践交互篇](04Android界面开发：View自定义实践交互篇.md) - 学习动效与状态管理
- [CommonUI绘制与动效参考指南.md](CommonUI绘制与动效参考指南.md) - 系统化的学习指南
- [Android官方文档 - Graphics](https://developer.android.com/guide/topics/graphics) - 官方最新文档

