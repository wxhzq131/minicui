package com.nexa.minicui.core

import android.content.Context
import android.util.AttributeSet
import java.lang.ref.WeakReference

abstract class OSBaseHelper(helper: AtomicLevelHelper) {
    protected val mHelperContext = WeakReference(helper)

    abstract fun initAttr(context: Context, attrs: AttributeSet?, defStyle: Int)

    protected fun getTarget(): OSTarget? = mHelperContext.get()?.target?.get()
}