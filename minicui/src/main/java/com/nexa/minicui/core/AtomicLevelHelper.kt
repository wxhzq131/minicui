package com.nexa.minicui.core

import android.content.Context
import android.util.AttributeSet
import com.nexa.minicui.core.color.OSColorHelper
import com.nexa.minicui.core.viewstate.OSViewStateHelper
import com.nexa.minicui.core.textview.OSTextViewHelper
import java.lang.ref.WeakReference

class AtomicLevelHelper(target: OSTarget) {

    /**
     * @description:
     * 当widget初始化private val mAtomicLevelHelper: AtomicLevelHelper = AtomicLevelHelper(this)
     * 通过传入widget自身，达到使用原子能力层的隔离
     * 这里通过弱引用，能让GC回收
     * @author hf.Zeng
     * @date 2026/1/30
    */
    internal val target = WeakReference(target)

    /**
     * @description: 收集的所有helper
     * @author hf.Zeng
     * @date 2026/1/30
    */
    private val helperList = mutableListOf<OSBaseHelper>()

    fun initAllHelpersAttr(context: Context, attr: AttributeSet?, defStyle: Int) {
        OSViewStateHelper(this, target).apply {
            initAttr(context, attr, defStyle)
            helperList.add(this)
        }
        OSColorHelper(this, target).apply {
            initAttr(context, attr, defStyle)
            helperList.add(this)
        }
        OSTextViewHelper(this, target).apply {
            initAttr(context, attr, defStyle)
            helperList.add(this)
        }
    }

    fun getAllHelpers() = helperList


    fun<T : OSBaseHelper> getHelper(type: Int): T? {
        return helperList.find {
            it.getHelperType() == type
        } as T?
    }

    fun drawableStateChanged(drawableState: IntArray) {
        getHelper<OSViewStateHelper>(HELPER_TYPE_VIEW_STATE)?.drawableStateChanged(drawableState)
    }







    companion object {
        private const val TAG = "AtomicLevelHelper"
        /**
         * @description: 在这里将helper的类型做一个数字索引
         * @author hf.Zeng
         * @date 2026/1/30
        */
        const val HELPER_TYPE_VIEW_STATE = 1
        const val HELPER_TYPE_COLOR = 2
        const val HELPER_TYPE_TEXT = 8
    }

}