package com.nexa.minicui.core

import android.content.Context
import android.graphics.Canvas
import android.util.AttributeSet
import android.util.Log
import android.widget.TextView

/**
 * 文本处理 Helper
 * 负责根据状态切换文本颜色
 */
class OSTextHelper(helper: AtomicLevelHelper) : OSBaseHelper(helper) {

    private var textColorArrayRes: Int? = INVALID_ATTR_ID
    private var textColorAlphaArrayRes: Int? = INVALID_ATTR_ID

    override fun initAttr(context: Context, attrs: AttributeSet?, defStyle: Int) {
        // 在实际项目中，这里应该从 XML 读取 os_text_color_style
        // 简化版：通过 setTextColorStyle 方法设置
    }

    /**
     * 设置文本颜色样式
     * @param colorArrayRes 颜色数组资源 ID
     * @param alphaArrayRes 透明度数组资源 ID
     */
    fun setTextColorStyle(colorArrayRes: Int, alphaArrayRes: Int) {
        this.textColorArrayRes = colorArrayRes
        this.textColorAlphaArrayRes = alphaArrayRes

        Log.d(TAG, "setTextColorStyle: colorArray=$colorArrayRes, alphaArray=$alphaArrayRes")

        // 立即应用当前状态的颜色
        val viewStateIndex = getTextViewStateIndex()
        setTextColorWithState(colorArrayRes, viewStateIndex)
    }

    override fun onStateChange(state: Int, inOrOutStatus: Int) {
        if (inOrOutStatus == 1) {
            // 状态进入时，应用新颜色
            setTextColorWithState(textColorArrayRes, state)
        }
    }

    /**
     * 根据状态设置文本颜色
     * @param colorID 颜色数组资源 ID
     * @param viewStateIndex 状态索引 (0-13)
     */
    private fun setTextColorWithState(colorID: Int?, viewStateIndex: Int) {
        if (colorID == null || colorID == INVALID_ATTR_ID) {
            Log.d(TAG, "setTextColorWithState: colorID is invalid")
            return
        }

        val color = getColorHelper()?.getColor(
            colorID,
            textColorAlphaArrayRes,
            viewStateIndex
        )

        (getTarget() as? TextView)?.let { textView ->
            color?.takeIf { it != OSColorHelper.INVALID_COLOR }?.let {
                Log.d(TAG, "setTextColor: state=$viewStateIndex, color=#${Integer.toHexString(it)}")
                textView.setTextColor(it)
                // 强制刷新 paint.color（setTextColor 有时候不会立即更新）
                textView.paint.color = it
            }
        }
    }

    /**
     * 获取当前视图状态索引
     */
    private fun getTextViewStateIndex(): Int {
        return mHelperContext.get()?.getHelper<OSViewStateHelper>(
            AtomicLevelHelper.HELPER_TYPE_VIEW_STATE
        )?.getViewStateIndex(HELPER_TYPE_TEXT) ?: OSViewStateHelper.INDEX_NORMAL
    }

    /**
     * 获取颜色 Helper
     */
    private fun getColorHelper(): OSColorHelper? {
        return mHelperContext.get()?.getHelper<OSColorHelper>(
            AtomicLevelHelper.HELPER_TYPE_COLOR
        )
    }

    override fun applyTheme() {
        // 主题切换时，重新应用颜色
        textColorArrayRes?.let {
            val viewStateIndex = getTextViewStateIndex()
            setTextColorWithState(it, viewStateIndex)
        }
    }

    companion object {
        const val HELPER_TYPE_TEXT = 2
        const val TAG = "OSTextHelper"
        const val INVALID_ATTR_ID = -1
    }
}
