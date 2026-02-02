package com.nexa.minicui.widget

import android.content.Context
import android.util.AttributeSet
import androidx.appcompat.widget.AppCompatTextView
import com.nexa.minicui.core.AtomicLevelHelper
import com.nexa.minicui.core.OSTarget

class OSTextView: AppCompatTextView, OSTarget {

    private val mAtomicLevelHelper: AtomicLevelHelper = AtomicLevelHelper(this)

    constructor(context: Context)  :  this(context, null)
    constructor(context: Context, attrs: AttributeSet?) :  this(context, attrs, 0)
    constructor(context: Context, attrs: AttributeSet?, defStyle: Int) : super(context, attrs, defStyle) {
        mAtomicLevelHelper.initAttr(context, attrs, defStyle)
    }

    override fun setTextColor(color: Int) {
        super.setTextColor(color)
    }

    override fun getTargetAtomicLevelHelper(): AtomicLevelHelper? {
        return mAtomicLevelHelper
    }

    companion object {
        private const val TAG = "OSTextView"
    }

    public override fun drawableStateChanged() {
        super.drawableStateChanged() // Android 系统方法
//        mAtomicLevelHelper.drawableStateChanged(drawableState) // ← 通知框架
    }


}