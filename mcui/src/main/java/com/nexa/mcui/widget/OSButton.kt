package com.nexa.mcui.widget

import android.content.Context
import android.text.TextUtils
import android.util.AttributeSet
import android.util.Log
import android.view.MotionEvent
import android.view.View
import android.widget.Toast
import androidx.appcompat.widget.AppCompatButton
import com.nexa.mcui.core.AtomicLevelHelper
import com.nexa.mcui.core.AtomicLevelHelper.Companion.MODE_ONLY_ONESELF
import com.nexa.mcui.core.OSTarget

class OSButton : AppCompatButton, OSTarget {

    private val mShowDisableToast = true
    private val mDisableToastContent = "功能还未开放"
    private var mDisableClickListener:IViewDisableClickListener? = null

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
        val eventResult = mAtomicLevelHelper.onTouchEvent(
            event,
            { handleTouchEvent(event) },
            MODE_ONLY_ONESELF
        )
        return eventResult
    }

    /**
     * @description: 将handleTouchEvent传到[com.nexa.mcui.core.viewstate.OSViewStateHelper.onTouchEvent]处理
     *
     * @param event MotionEvent
     * @return: Boolean
     * @author
     * @date: 2026/2/13
     */
    private fun handleTouchEvent(event: MotionEvent): Boolean{
        // mShowDisableToast为true和mDisableToastContent长度非空
        if (event.action == MotionEvent.ACTION_UP && mShowDisableToast && !isEnabled && !TextUtils.isEmpty(mDisableToastContent)) {
            // 处理点击事件
            Toast.makeText(context, mDisableToastContent, Toast.LENGTH_SHORT).show()
        }
        // 通过Activity传来的监听方法
        if (event.action == MotionEvent.ACTION_UP) {
            if (!isEnabled) {
                mDisableClickListener?.onViewDisableClickListener(this)
            }
        }
        return super.onTouchEvent(event)
    }
    fun setOnViewDisableClickListener(clickListener: IViewDisableClickListener) {
        mDisableClickListener = clickListener
    }


    override fun drawableStateChanged() {
        mAtomicLevelHelper?.drawableStateChanged(drawableState)
        super.drawableStateChanged()
    }

    companion object {
        private const val TAG = "OSButton"
        private fun logDebug(msg: String) {
            Log.d(TAG, msg)
        }

        fun interface IViewDisableClickListener {
            /**
             * disable状态下点击回调
             */
            fun onViewDisableClickListener(view: View)
        }
    }

}