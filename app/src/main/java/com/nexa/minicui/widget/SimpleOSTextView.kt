package com.nexa.minicui.widget

import android.content.Context
import android.graphics.Canvas
import android.util.AttributeSet
import android.util.Log
import androidx.appcompat.widget.AppCompatTextView
import com.nexa.minicui.app.R
import com.nexa.minicui.core.*

/**
 * 简化版 OSTextView
 * 支持点击改变文本颜色
 */
class SimpleOSTextView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyle: Int = 0
) : AppCompatTextView(context, attrs, defStyle), OSTarget, IOSTheme {

    private val mHelper: AtomicLevelHelper = AtomicLevelHelper(this)

    init {
        // 初始化所有 Helper
        mHelper.initAttr(context, attrs, defStyle)

        // 设置文本颜色样式
        post {
            val textHelper = mHelper.getHelper<OSTextHelper>(
                AtomicLevelHelper.HELPER_TYPE_TEXT
            )
            textHelper?.setTextColorStyle(
                R.array.core_color_foreground,
                R.array.core_color_common_alpha_1
            )

            Log.d(TAG, "SimpleOSTextView initialized")
        }
    }

    override fun drawableStateChanged() {
        super.drawableStateChanged()
        Log.d(TAG, "drawableStateChanged: isActivated=$isActivated")
        // 通知 Helper 状态已改变
        mHelper.drawableStateChanged(drawableState)
    }

    override fun draw(canvas: Canvas) {
        super.draw(canvas)
        // 通知 Helper 绘制
        mHelper.draw(canvas)
    }

    override fun applyOSTheme() {
        // 主题切换通知
        mHelper.applyTheme()
    }

    override fun getTargetAtomicLevelHelper(): AtomicLevelHelper? = mHelper

    companion object {
        private const val TAG = "SimpleOSTextView"
    }
}
