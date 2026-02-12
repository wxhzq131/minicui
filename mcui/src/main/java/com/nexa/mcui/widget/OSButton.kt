package com.nexa.mcui.widget

import android.content.Context
import android.text.TextUtils
import android.util.AttributeSet
import android.util.Log
import android.view.MotionEvent
import android.widget.Toast
import androidx.appcompat.widget.AppCompatButton
import com.nexa.mcui.core.AtomicLevelHelper
import com.nexa.mcui.core.OSTarget

class OSButton : AppCompatButton, OSTarget {

    @JvmOverloads
    constructor(
        context: Context,
        attrs: AttributeSet?,
        defStyle: Int = 0
    ) : super(context, attrs, defStyle) {
        setIsClickable()
        initAttrs(context, attrs, defStyle)
    }

    private val mAtomicLevelHelper = AtomicLevelHelper(this)

    private fun initAttrs(context: Context, attrs: AttributeSet?, defStyle: Int) {
        mAtomicLevelHelper.initAttrs(context, attrs, defStyle)
    }

    private fun setIsClickable(isSet: Boolean = true) {
        isClickable = isSet
    }

    override fun getTargetAtomicLevelHelper(): AtomicLevelHelper? {
        return mAtomicLevelHelper
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        return mAtomicLevelHelper.onTouchEvent(
            event,
            { handleTouchEvent(event) },
            AtomicLevelHelper.Companion.MODE_ONLY_ONESELF
        )
    }

    private fun handleTouchEvent(event: MotionEvent): Boolean{
//        if (truncationResult?.needsTruncation == true && moreButton?.onTouchEvent(event) == true) {
//            return true
//        }
//        if (event.action == MotionEvent.ACTION_UP && mShowDisableToast && !isEnabled && !TextUtils.isEmpty(mDisableToastContent)) {
//            // 处理点击事件
//            Toast.makeText(context, mDisableToastContent, Toast.LENGTH_SHORT).show()
//        }
//        if (event.action == MotionEvent.ACTION_UP) {
//            if (!isEnabled) {
//                mDisableClickListener?.onViewDisableClickListener(this)
//            }
//        }
        return super.onTouchEvent(event)
    }

    override fun drawableStateChanged() {
        logDebug("drawableStateChanged, pressed=$isPressed, drawableState=$drawableState")
        super.drawableStateChanged()
    }

    companion object {
        private const val TAG = "OSButton"
        private fun logDebug(msg: String) {
            Log.d(TAG, msg)
        }
    }

}