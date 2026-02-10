package com.nexa.minicui.core

import android.content.Context
import android.util.AttributeSet
import com.nexa.minicui.core.HelperTypes.HELPER_TYPE_VIEW_STATE
import com.nexa.minicui.core.color.OSColorHelper
import com.nexa.minicui.core.text.OSTextHelper
import com.nexa.minicui.core.viewstate.OSViewStateHelper
import java.lang.ref.WeakReference

class AtomicLevelHelper(target: OSTarget) {
    internal val target = WeakReference(target)

    private val helperList = mutableListOf<OSBaseHelper>()

    fun initAttr(context: Context, attrs: AttributeSet?, defStyle: Int) {
        OSViewStateHelper(this, target).apply {
            initAttr(context, attrs, defStyle)
            helperList.add(this)
        }
        OSColorHelper(this).apply {
            initAttr(context, attrs, defStyle)
            helperList.add(this)
        }
        OSTextHelper(this).apply {
            initAttr(context, attrs, defStyle)
            helperList.add(this)
        }
    }

    fun getAllHelpers() = helperList

    fun <T : OSBaseHelper> getHelper(type: Int): T? {
        return helperList.find {
            it.getHelperType() == type
        } as? T
    }

    fun drawableStateChanged(drawableState: IntArray) {
        getHelper<OSViewStateHelper>(HELPER_TYPE_VIEW_STATE)?.drawableStateChanged(
            drawableState
        )
    }


}