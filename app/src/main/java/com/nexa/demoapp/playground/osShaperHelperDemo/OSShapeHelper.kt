package com.nexa.demoapp.playground.osShaperHelperDemo

import android.graphics.Path
import android.graphics.RectF

/**
 * OSShapeHelper - 形状路径生成器
 *
 * 核心职责：
 * 1. 根据形状类型生成 Path
 * 2. 对外提供 getShapePath() 方法供其他 Helper 使用
 * 3. 展示 Path 类的核心方法使用
 *
 * 使用场景：
 * - 生成矩形、椭圆、圆角矩形等形状的 Path
 * - Path 可以传递给其他 Helper（如 OSBorderHelper）进行绘制
 */
class OSShapeHelper {

    // ==================== 形状类型定义 ====================
    enum class ShapeType {
        RECTANGLE,      // 矩形
        OVAL,           // 椭圆
        ROUND_RECT,     // 圆角矩形（统一半径）
        CUSTOM          // 自定义圆角（四角独立）
    }

    // ==================== 私有属性 ====================
    private var shapeType: ShapeType = ShapeType.RECTANGLE

    // 圆角参数（用于 ROUND_RECT）
    private var cornerRadius: Float = 0f

    // 自定义圆角参数（用于 CUSTOM）
    private var topLeft: Float = 0f
    private var topRight: Float = 0f
    private var bottomLeft: Float = 0f
    private var bottomRight: Float = 0f

    // 可复用的 Path 对象（关键优化：避免重复创建）
    private val path = Path()

    // 缓存的边界矩形
    private val bounds = RectF()

    // ==================== 公开方法 ====================

    /**
     * 设置形状类型
     */
    fun setShapeType(type: ShapeType) {
        this.shapeType = type
    }

    /**
     * 设置统一圆角半径
     * 用于 ROUND_RECT 类型
     */
    fun setCornerRadius(radius: Float) {
        this.cornerRadius = radius
    }

    /**
     * 设置自定义圆角（每个角独立）
     * 用于 CUSTOM 类型
     */
    fun setCustomCorners(
        topLeft: Float,
        topRight: Float,
        bottomLeft: Float,
        bottomRight: Float
    ) {
        this.topLeft = topLeft
        this.topRight = topRight
        this.bottomLeft = bottomLeft
        this.bottomRight = bottomRight
    }

    /**
     * 更新路径 - 核心方法
     *
     * 展示 Path 的核心使用：
     * 1. Path.reset() - 清空路径内容（复用对象）
     * 2. Path.addRect() - 添加矩形路径
     * 3. Path.addOval() - 添加椭圆路径
     * 4. Path.addRoundRect() - 添加圆角矩形路径（两个重载）
     *
     * @param width 视图宽度
     * @param height 视图高度
     */
    fun updatePath(width: Int, height: Int) {
        // 步骤1：更新边界矩形
        bounds.set(0f, 0f, width.toFloat(), height.toFloat())

        // 步骤2：清空现有路径
        // 关键优化：复用 Path 对象而非重新创建
        // reset() 会清空路径内容，但不会释放内存
        path.reset()

        // 步骤3：根据形状类型添加路径
        when (shapeType) {
            ShapeType.RECTANGLE -> {
                // 方法1：添加矩形路径
                // 参数：
                // - rect: RectF - 矩形的边界
                // - dir: Direction - 路径构建方向（CW=顺时针, CCW=逆时针）
                path.addRect(bounds, Path.Direction.CW)
            }
            ShapeType.OVAL -> {
                // 方法2：添加椭圆路径
                // 参数：
                // - oval: RectF - 椭圆的外接矩形
                // - dir: Direction - 路径构建方向
                // 注意：当 bounds 为正方形时，生成的是圆形
                path.addOval(bounds, Path.Direction.CW)
            }
            ShapeType.ROUND_RECT -> {
                // 方法3：添加圆角矩形（重载1 - 统一圆角）
                // 参数：
                // - rect: RectF - 矩形边界
                // - rx: Float - x 轴方向的圆角半径
                // - ry: Float - y 轴方向的圆角半径
                // - dir: Direction - 路径构建方向
                path.addRoundRect(bounds, cornerRadius, cornerRadius, Path.Direction.CW)
            }
            ShapeType.CUSTOM -> {
                // 方法4：添加圆角矩形（重载2 - 独立圆角）
                // 参数：
                // - rect: RectF - 矩形边界
                // - radii: FloatArray - 8 个浮点数，每个角的 x 和 y 半径
                // - dir: Direction - 路径构建方向
                //
                // radii 数组结构（共8个元素）：
                // [0] 左上角-x, [1] 左上角-y
                // [2] 右上角-x, [3] 右上角-y
                // [4] 右下角-x, [5] 右下角-y
                // [6] 左下角-x, [7] 左下角-y
                //
                // 角顺序（顺时针）：
                // 左上 → 右上 → 右下 → 左下
                path.addRoundRect(
                    bounds,
                    floatArrayOf(
                        topLeft, topLeft,         // [0,1] 左上角 (x, y)
                        topRight, topRight,       // [2,3] 右上角 (x, y)
                        bottomRight, bottomRight, // [4,5] 右下角 (x, y)
                        bottomLeft, bottomLeft    // [6,7] 左下角 (x, y)
                    ),
                    Path.Direction.CW
                )
            }
        }
    }

    /**
     * 对外提供 Path 接口
     *
     * 这是 OSBorderHelper 等其他 Helper 获取形状路径的入口
     * 注意：返回的是内部 Path 对象的引用，调用方不应修改它
     */
    fun getShapePath(): Path {
        return path
    }

    /**
     * 获取当前形状描述（用于调试和显示）
     */
    fun getShapeDescription(): String {
        return when (shapeType) {
            ShapeType.RECTANGLE -> "矩形"
            ShapeType.OVAL -> "椭圆"
            ShapeType.ROUND_RECT -> "圆角矩形(半径=${cornerRadius.toInt()}px)"
            ShapeType.CUSTOM -> "自定义圆角(左上=${topLeft.toInt()}, 右上=${topRight.toInt()}, 左下=${bottomLeft.toInt()}, 右下=${bottomRight.toInt()})"
        }
    }
}
