package com.nexa.minicui.core

import android.content.Context
import android.util.AttributeSet
import com.nexa.minicui.core.text.OSTextViewHelper
import java.lang.ref.WeakReference

class AtomicLevelHelper(target: OSTarget) {
    internal val target = WeakReference(target)

    private val helperList = mutableListOf<OSBaseHelper>()

    fun initAttr(context: Context, attrs: AttributeSet?, defStyle: Int) {
        OSTextViewHelper(this).apply {
            initAttr(context, attrs, defStyle)
            helperList.add(this)
        }
    }
}