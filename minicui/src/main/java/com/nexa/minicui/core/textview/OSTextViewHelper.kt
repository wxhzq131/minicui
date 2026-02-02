package com.nexa.minicui.core.textview

import android.content.Context
import android.util.AttributeSet
import com.nexa.minicui.R
import com.nexa.minicui.core.AtomicLevelHelper
import com.nexa.minicui.core.AtomicLevelHelper.Companion.HELPER_TYPE_TEXT
import com.nexa.minicui.core.OSBaseHelper
import com.nexa.minicui.core.OSTarget
import com.nexa.minicui.core.color.OSColorHelper.Companion.INVALID_ATTR_ID
import com.nexa.minicui.core.viewstate.OSViewStateHelper
import com.nexa.minicui.core.viewstate.ViewStateBinaryMap
import java.lang.ref.WeakReference

class OSTextViewHelper(atomicLevelHelper: AtomicLevelHelper, target: WeakReference<OSTarget>): OSBaseHelper(atomicLevelHelper) {

    var viewContext: Context? = null

    override fun initAttr(context: Context, attr: AttributeSet?, defStyle: Int) {
//        atomicHelperContext.get()?.target?.get().setTextColor
    }


    override fun getHelperType(): Int {
        return HELPER_TYPE_TEXT
    }

    override fun drawableStateChanged(drawableState: IntArray) {
        TODO("Not yet implemented")
    }

    override fun onStateChange(weight: Int, inOrOutState: Int) {
        TODO("Not yet implemented")
    }

    private fun setTextSizeWithState() {}
}