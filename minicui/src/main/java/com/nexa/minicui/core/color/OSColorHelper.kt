package com.nexa.minicui.core.color

import android.content.Context
import android.graphics.Canvas
import android.util.AttributeSet
import android.view.View
import androidx.core.content.ContextCompat
import com.nexa.minicui.R
import com.nexa.minicui.core.AtomicLevelHelper
import com.nexa.minicui.core.HelperTypes.HELPER_TYPE_COLOR
import com.nexa.minicui.core.OSBaseHelper
import com.nexa.minicui.utils.ResourcesUtils

class OSColorHelper(helper: AtomicLevelHelper) : OSBaseHelper(helper) {
    override fun initAttr(context: Context, attrs: AttributeSet?, defStyle: Int) {
        loadColorConfig(context)
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {

    }

    override fun applyTheme() {

    }

    override fun draw(canvas: Canvas) {

    }

    override fun onStateChange(state: Int, inOrOutStatus: Int) {

    }

    override fun getHelperType(): Int {
        return HELPER_TYPE_COLOR
    }

    fun getColor(colorSchemeID: Int?, alphaSchemeID: Int?, viewStateIndex: Int): Int {

        val context = when (val target = getTarget()) {
            is View -> target.context
            else -> null
        }

        // 如果没有设置颜色，返回黑色（默认文本颜色）
        if (colorSchemeID == INVALID_ATTR_ID || colorSchemeID == null) {
            val stateAlphaMap = SCHEMEID_ALPHARESIDARRAY_MAP[alphaSchemeID]
            val defaultAlpha = (stateAlphaMap?.get(0) ?: 100)
            val alpha = stateAlphaMap?.get(viewStateIndex)?.let { getAlphaFromAlphaId(context, it) } ?: defaultAlpha
            // 黑色：0xFF000000，或者使用 Color.BLACK
            return (alpha shl 24) or 0x000000
        }



        // 使用 colorSchemeID (array资源ID) 作为 key 获取对应的状态-颜色映射
        val stateColorMap = SCHEMEID_COLORRESIDARRAY_MAP[colorSchemeID]
        val defaultColor = stateColorMap?.get(0)?.let { getColorFromResId(context, it) } ?: 0xFF000000.toInt()
        val color = stateColorMap?.get(viewStateIndex)?.let { getColorFromResId(context, it) } ?: defaultColor

        val stateAlphaMap = SCHEMEID_ALPHARESIDARRAY_MAP[alphaSchemeID]
        val defaultAlpha = (stateAlphaMap?.get(0) ?: 100)
        val alpha = stateAlphaMap?.get(viewStateIndex)?.let { getAlphaFromAlphaId(context, it)}?: defaultAlpha

        val rgbaColor = (alpha shl 24) or (color and 0x00FFFFFF)

        return rgbaColor
    }

    private fun getColorFromResId( context: Context?,colorResId: Int):Int {
        return context?.let {
            if (colorResId != INVALID_COLOR_RES_ID) ContextCompat.getColor(it, colorResId) else INVALID_COLOR
        } ?: INVALID_COLOR
    }

    private fun getAlphaFromAlphaId(context: Context?, alphaResID: Int): Int {
        return context?.let {
            if (alphaResID != INVALID_COLOR_RES_ID) {
                try {
                    // 获取 integer 资源的值（0-100）
                    it.resources.getInteger(alphaResID)
                } catch (e: Exception) {
                    e.printStackTrace()
                    100  // 默认完全不透明
                }
            } else {
                100  // 默认完全不透明
            }
        } ?: 100  // 默认完全不透明
    }



    companion object {

        const val INVALID_COLOR = -999
        const val INVALID_COLOR_RES_ID = 0
        const val INVALID_ATTR_ID = -1

        /**
         * @description:xml中通过style或者app:core_style_xxx,代码中拿到schemeID后，能通过SCHEMEID_COLORRESIDARRAY_MAP拿到资源ID数组
         * 再根据状态索引对应下标，将对应元素的资源ID转换为资源值
         *
         *
         * COLOR_RES_ID_ARRAY:[core_scheme_text_color_brand的资源id, core_scheme_text_color_normal的资源id]
         * 转换后
         * SCHEMEID_COLORRESIDARRAY_MAP：{
         *      core_scheme_text_color_brand的资源id: {
         *          0:colorResID,
         *          1:colorResID,
         *          ...
         *          16:colorResID
         *      },
         *      core_scheme_text_color_normal的资源id: {
         *          0:colorResID,
         *          1:colorResID,
         *          ...
         *          16:colorResID
         *      }
         *      ...
         * }
         *
         * @author nexa1
         * @date 2026/2/5
        */
        val SCHEMEID_COLORRESIDARRAY_MAP = LinkedHashMap<Int, Map<Int,Int>>()
        val SCHEMEID_ALPHARESIDARRAY_MAP = LinkedHashMap<Int, Map<Int,Int>>()

        private val COLOR_RES_ID_ARRAY: MutableList<Int> = mutableListOf(
            R.array.core_scheme_text_color_brand,
            R.array.core_scheme_text_color_normal,
        )

        private val ARRAY_RES_ID_ARRAY: MutableList<Int> = mutableListOf(
            R.array.core_scheme_text_alpha_brand,
            R.array.core_scheme_text_alpha_normal,
        )

        fun loadColorConfig(context: Context) {
            SCHEMEID_COLORRESIDARRAY_MAP.takeIf { it.isEmpty() }?.apply {
                COLOR_RES_ID_ARRAY.forEach { resId ->
                    this[resId] = ResourcesUtils.loadColorResIDArrayToMap(context, resId, LinkedHashMap())
                }
            }
            SCHEMEID_ALPHARESIDARRAY_MAP.takeIf { it.isEmpty() }?.apply {
                ARRAY_RES_ID_ARRAY.forEach { resId ->
                    this[resId] = ResourcesUtils.loadColorResIDArrayToMap(context, resId, LinkedHashMap())
                }
            }
        }
    }
}