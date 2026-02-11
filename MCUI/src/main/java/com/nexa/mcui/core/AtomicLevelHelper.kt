package com.nexa.mcui.core

import android.content.Context
import android.util.AttributeSet
import java.lang.ref.WeakReference

class AtomicLevelHelper(target: OSTarget) {
    internal val target = WeakReference(target)

    private val helperList = mutableListOf<OSBaseHelper>()

    fun initAttrs(context: Context, attrs: AttributeSet?, defStyle: Int) {

    }
}