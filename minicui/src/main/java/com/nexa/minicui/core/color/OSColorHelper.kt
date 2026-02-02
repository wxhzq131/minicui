package com.nexa.minicui.core.color

import android.content.Context
import android.util.AttributeSet
import androidx.core.content.ContextCompat
import com.nexa.minicui.core.AtomicLevelHelper
import com.nexa.minicui.core.AtomicLevelHelper.Companion.HELPER_TYPE_COLOR
import com.nexa.minicui.core.OSBaseHelper
import com.nexa.minicui.core.OSTarget
import com.nexa.minicui.utils.ColorUtils
import com.nexa.minicui.utils.ResourceUtils
import java.lang.ref.WeakReference

class OSColorHelper(atomicLevelHelper: AtomicLevelHelper, target: WeakReference<OSTarget>): OSBaseHelper(atomicLevelHelper) {

    var viewContext: Context? = null

    companion object {
        const val INVALID_COLOR = -999
        const val INVALID_COLOR_RES_ID = 0
        const val INVALID_ATTR_ID = -1
    }

    private val COLOR_CONFIG_MAP = LinkedHashMap<Int, Map<Int, Int>>()
    private val ALPHA_CONFIG_MAP = LinkedHashMap<Int, Map<Int, Int>>()

    override fun initAttr(
        context: Context,
        attr: AttributeSet?,
        defStyle: Int
    ) {
        viewContext = context
    }


    override fun getHelperType(): Int {
        return HELPER_TYPE_COLOR
    }

    override fun drawableStateChanged(drawableState: IntArray) {
        TODO("Not yet implemented")
    }

    override fun onStateChange(weight: Int, inOrOutState: Int) {
        TODO("Not yet implemented")
    }

    /**
     * 根据状态获取颜色 - 支持16种状态（索引0-15）
     *
     * @param colorAttrId 颜色数组资源ID (必须包含16个元素)
     * @param alphaAttrId 透明度数组资源ID (必须包含16个元素)
     * @param viewStateIndex 状态索引 (0-15，对应 MyViewStateHelper 的常量)
     * @return ARGB颜色值
     */
    fun getColor(colorAttrId: Int?, alphaAttrId: Int?, viewStateIndex: Int): Int {
        if (colorAttrId == INVALID_ATTR_ID) return INVALID_COLOR

        // 加载颜色资源ID数组
        var colorsResIDArray = COLOR_CONFIG_MAP[colorAttrId]
        if (colorsResIDArray == null && colorAttrId != null) {
            colorsResIDArray = ColorUtils.loadColorResIDArrayToMap(viewContext as Context, colorAttrId, LinkedHashMap())
        }

        // 加载透明度数组
        var alphas = ALPHA_CONFIG_MAP[alphaAttrId]
        if (alphas == null && alphaAttrId != null) {
            alphas = ResourceUtils.loadIntegerArrayToMap(viewContext as Context, alphaAttrId, LinkedHashMap())
        }

        // 获取默认值（索引0 = normal状态）
        val defaultAlpha = (alphas?.get(0) ?: 100)
        val defaultColor = getResIDColor(viewContext as Context, colorsResIDArray?.get(0) ?: INVALID_COLOR_RES_ID)

        // 关键：边界检查，确保索引在0-15范围内
        val safeIndex = viewStateIndex.coerceIn(0, 15)

        // 获取当前状态的值
        val alpha = (alphas?.get(safeIndex) ?: defaultAlpha).coerceIn(0, 100) * 255 / 100
        val color = colorsResIDArray?.get(safeIndex)?.let {
            getResIDColor(viewContext as Context, it)
        } ?: defaultColor

        // 合并为ARGB
        var rgbaColor = INVALID_COLOR
        if (color != INVALID_COLOR) {
            rgbaColor = (alpha shl 24) or (color and 0x00FFFFFF)
        }
        return rgbaColor
    }

    private fun getResIDColor(context: Context?, colorResId: Int): Int {
        return context?.let {
            if (colorResId != INVALID_COLOR_RES_ID) {
                ContextCompat.getColor(it, colorResId)
            } else {
                INVALID_COLOR
            }
        } ?: INVALID_COLOR
    }

    fun loadColorConfig(context: Context) {}

}