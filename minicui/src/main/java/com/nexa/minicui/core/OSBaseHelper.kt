package com.nexa.minicui.core

import android.content.Context
import android.graphics.Canvas
import android.util.AttributeSet
import com.nexa.minicui.core.AtomicLevelHelper
import java.lang.ref.WeakReference

abstract class OSBaseHelper(helper: AtomicLevelHelper) {

    protected val mHelperContext = WeakReference(helper)


    abstract fun initAttr(context: Context, attrs: AttributeSet?, defStyle: Int)

    open fun updateAttr(context: Context, newStyleId: Int) {}

    abstract fun onSizeChanged(w: Int = 0, h: Int = 0, oldw: Int = 0, oldh: Int = 0)

    abstract fun applyTheme()

    abstract fun draw(canvas: Canvas)

    abstract fun onStateChange(state: Int,inOrOutStatus: Int)

    protected fun getTarget(): OSTarget? = mHelperContext.get()?.target?.get()

//    fun getHelperType() = mHelperType
    abstract fun getHelperType() :Int

    open fun onScrollChanged(horiz: Int, vert: Int, oldHoriz: Int, oldVert: Int) {}
}