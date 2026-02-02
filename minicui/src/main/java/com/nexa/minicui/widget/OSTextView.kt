package com.nexa.minicui.widget

import android.content.Context
import android.util.AttributeSet
import android.util.Log
import androidx.appcompat.widget.AppCompatTextView
import com.nexa.minicui.core.AtomicLevelHelper
import com.nexa.minicui.core.OSTarget

class OSTextView: AppCompatTextView, OSTarget {
    private val tvAtomicLevelHelper: AtomicLevelHelper = AtomicLevelHelper(this)

    constructor(context: Context)  :  this(context, null)
    constructor(context: Context, attrs: AttributeSet?) :  this(context, attrs, 0)
    constructor(context: Context, attrs: AttributeSet?, defStyle: Int) : super(context, attrs, defStyle) {
        tvAtomicLevelHelper.initAllHelpersAttr(context, attrs, defStyle)
    }



    override fun getTargetAtomicLevelHelper(): AtomicLevelHelper? {
        TODO("Not yet implemented")
    }

    override fun drawableStateChanged() {
        super.drawableStateChanged()
        // 尝试立即执行 drawableStateChanged
        // ↓
        // 如果 mAtomicLevelHelper 为 null？
        // ↓ YES
        // 延迟到下一个消息循环执行（post）
        // ↓ NO
        // 立即执行，不执行 post 部分
        tvAtomicLevelHelper?.drawableStateChanged(drawableState) ?: post {
            tvAtomicLevelHelper?.drawableStateChanged(drawableState)
        }

    }

    fun initTextViewAttrs(attrs: AttributeSet?) {
        TODO("Not yet implemented")
    }

    override fun setTextColor(color: Int) {
        super.setTextColor(color)
    }

    companion object {
        private const val TAG = "OSTextView"
    }


}