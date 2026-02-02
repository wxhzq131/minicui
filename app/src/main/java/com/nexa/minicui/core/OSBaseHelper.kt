package com.nexa.minicui.core

import android.content.Context
import android.graphics.Canvas
import android.util.AttributeSet
import java.lang.ref.WeakReference

/**
 * Helper 基类，所有 Helper 都需要继承此类
 */
abstract class OSBaseHelper(helper: AtomicLevelHelper) {
    protected val mHelperContext: WeakReference<AtomicLevelHelper> = WeakReference(helper)

    abstract fun initAttr(context: Context, attrs: AttributeSet?, defStyle: Int)

    open fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {}

    open fun draw(canvas: Canvas) {}

    open fun applyTheme() {}

    open fun onStateChange(state: Int, inOrOutStatus: Int) {}

    open fun updateAttr(context: Context, newStyleId: Int) {}

    /**
     * 获取目标 View
     */
    protected fun getTarget(): Any? = mHelperContext.get()?.target?.get()
}
