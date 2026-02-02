package com.nexa.minicui.core

import android.content.Context
import android.util.AttributeSet
import java.lang.ref.WeakReference

abstract class OSBaseHelper(atomicLevelHelper: AtomicLevelHelper) {

    protected val atomicHelperContext = WeakReference(atomicLevelHelper)

    protected fun getTarget(): OSTarget? = atomicHelperContext.get()?.target?.get()

    abstract fun initAttr(context: Context, attr: AttributeSet?, defStyle: Int)

    abstract fun getHelperType(): Int

    abstract fun drawableStateChanged(drawableState: IntArray)
    abstract fun onStateChange(weight: Int, inOrOutState: Int)
}