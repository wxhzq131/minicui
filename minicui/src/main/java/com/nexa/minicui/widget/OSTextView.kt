package com.nexa.minicui.widget

import android.content.Context
import android.util.AttributeSet
import androidx.appcompat.widget.AppCompatTextView
import com.nexa.minicui.R
import com.nexa.minicui.core.AtomicLevelHelper
import com.nexa.minicui.core.IOSTheme
import com.nexa.minicui.core.OSTarget

class OSTextView: AppCompatTextView, IOSTheme, OSTarget  {

    private val mAtomicLevelHelper: AtomicLevelHelper = AtomicLevelHelper(this)

    constructor(context: Context)  :  this(context, null)
    constructor(context: Context, attrs: AttributeSet?) :  this(context, attrs, 0)
    constructor(context: Context, attrs: AttributeSet?, defStyle: Int) : super(context, attrs, defStyle) {
        mAtomicLevelHelper.initAttr(context,attrs,defStyle)
    }

    override fun applyOSTheme() {
        TODO("Not yet implemented")
    }

    override fun getTargetAtomicLevelHelper(): AtomicLevelHelper? {
        TODO("Not yet implemented")
    }

    override fun drawableStateChanged() {
        super.drawableStateChanged()
        mAtomicLevelHelper?.drawableStateChanged(drawableState) ?: post {
            mAtomicLevelHelper?.drawableStateChanged(drawableState)
        }
    }
}