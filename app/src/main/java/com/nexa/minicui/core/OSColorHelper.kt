package com.nexa.minicui.core

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.util.AttributeSet
import android.util.Log
import android.view.View

/**
 * 颜色处理 Helper
 * 负责从颜色数组中读取指定状态的颜色
 */
class OSColorHelper(helper: AtomicLevelHelper) : OSBaseHelper(helper) {

    // 颜色缓存：key = "${colorArrayId}_${alphaArrayId}_$stateIndex"
    private val colorCache = mutableMapOf<String, Int>()

    override fun initAttr(context: Context, attrs: AttributeSet?, defStyle: Int) {
        // 初始化时不需要特殊处理
    }

    /**
     * 获取指定状态的颜色
     * @param colorArrayId 颜色数组资源 ID
     * @param alphaArrayId 透明度数组资源 ID (可选)
     * @param stateIndex 状态索引 (0-13)
     * @return 颜色值 (ARGB)
     */
    fun getColor(colorArrayId: Int?, alphaArrayId: Int?, stateIndex: Int): Int {
        if (colorArrayId == null || colorArrayId == INVALID_ATTR_ID) {
            return INVALID_COLOR
        }

        // 检查缓存
        val cacheKey = "${colorArrayId}_${alphaArrayId}_$stateIndex"
        colorCache[cacheKey]?.let { return it }

        (getTarget() as? View)?.let { view ->
            try {
                // 1. 获取颜色数组
                val colorArray = view.resources.obtainTypedArray(colorArrayId)
                val color = if (stateIndex < colorArray.length()) {
                    colorArray.getColor(stateIndex, Color.BLACK)
                } else {
                    colorArray.getColor(0, Color.BLACK)
                }
                colorArray.recycle()

                // 2. 获取 alpha 值
                val alpha = if (alphaArrayId != null && alphaArrayId != INVALID_ATTR_ID) {
                    val alphaArray = view.resources.obtainTypedArray(alphaArrayId)
                    val alphaValue = if (stateIndex < alphaArray.length()) {
                        alphaArray.getInt(stateIndex, 100)
                    } else {
                        alphaArray.getInt(0, 100)
                    }
                    alphaArray.recycle()
                    alphaValue
                } else {
                    100
                }

                // 3. 应用 alpha
                val resultColor = if (alpha != 100) {
                    val alphaRatio = alpha / 100f
                    val red = Color.red(color)
                    val green = Color.green(color)
                    val blue = Color.blue(color)
                    Color.argb((255 * alphaRatio).toInt(), red, green, blue)
                } else {
                    color
                }

                // 4. 缓存结果
                colorCache[cacheKey] = resultColor
                Log.d(TAG, "getColor: state=$stateIndex, color=#${Integer.toHexString(resultColor)}")
                return resultColor

            } catch (e: Exception) {
                Log.e(TAG, "Failed to load color: $e")
            }
        }

        return INVALID_COLOR
    }

    override fun applyTheme() {
        // 主题切换时清除缓存
        colorCache.clear()
        Log.d(TAG, "applyTheme: cache cleared")
    }

    companion object {
        const val HELPER_TYPE_COLOR = 1
        const val INVALID_ATTR_ID = -1
        const val INVALID_COLOR = 0
        const val TAG = "OSColorHelper"
    }
}
