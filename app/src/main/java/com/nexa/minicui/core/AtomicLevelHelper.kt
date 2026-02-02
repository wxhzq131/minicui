package com.nexa.minicui.core

import android.content.Context
import android.graphics.Canvas
import android.util.AttributeSet
import android.view.MotionEvent
import java.lang.ref.WeakReference

/**
 * Helper 协调器，管理所有 Helper 的生命周期
 * 负责初始化、状态变化通知、主题切换等
 */
class AtomicLevelHelper(target: OSTarget) {
    val target = WeakReference(target)
    private val helperList = mutableListOf<OSBaseHelper>()

    /**
     * 初始化所有 Helper
     * 注意：Helper 的添加顺序很重要！
     */
    fun initAttr(context: Context, attrs: AttributeSet?, defStyle: Int) {
        // 1. OSViewStateHelper 必须第一个添加（状态管理）
        OSViewStateHelper(this).apply {
            initAttr(context, attrs, defStyle)
            helperList.add(this)
        }

        // 2. OSColorHelper 必须第二个添加（颜色处理）
        OSColorHelper(this).apply {
            initAttr(context, attrs, defStyle)
            helperList.add(this)
        }

        // 3. OSTextHelper 必须最后添加（文本处理）
        OSTextHelper(this).apply {
            initAttr(context, attrs, defStyle)
            helperList.add(this)
        }
    }

    /**
     * 状态变化通知
     * 当 View 的 drawableState 改变时调用
     */
    fun drawableStateChanged(drawableState: IntArray) {
        // 通知 OSViewStateHelper 更新状态
        helperList
            .filterIsInstance<OSViewStateHelper>()
            .firstOrNull()
            ?.updateViewState()

        // 从 OSViewStateHelper 获取当前状态索引
        val stateIndex = helperList
            .filterIsInstance<OSViewStateHelper>()
            .firstOrNull()
            ?.getViewStateIndex(HELPER_TYPE_TEXT)
            ?: OSViewStateHelper.INDEX_NORMAL

        // 通知所有 Helper 状态已改变
        helperList.forEach {
            it.onStateChange(stateIndex, 1)
        }
    }

    /**
     * 绘制通知
     */
    fun draw(canvas: Canvas) {
        helperList.forEach { it.draw(canvas) }
    }

    /**
     * 主题切换通知
     */
    fun applyTheme() {
        helperList.forEach { it.applyTheme() }
    }

    /**
     * 尺寸变化通知
     */
    fun onSizeChange(w: Int = 0, h: Int = 0, oldw: Int = 0, oldh: Int = 0) {
        helperList.forEach {
            it.onSizeChanged(w, h, oldw, oldh)
        }
    }

    /**
     * 获取指定类型的 Helper
     */
    fun <T : OSBaseHelper> getHelper(type: Int): T? {
        return helperList.find {
            when (type) {
                HELPER_TYPE_VIEW_STATE -> it is OSViewStateHelper
                HELPER_TYPE_COLOR -> it is OSColorHelper
                HELPER_TYPE_TEXT -> it is OSTextHelper
                else -> false
            }
        } as? T
    }

    companion object {
        const val HELPER_TYPE_VIEW_STATE = 0
        const val HELPER_TYPE_COLOR = 1
        const val HELPER_TYPE_TEXT = 2
    }
}
