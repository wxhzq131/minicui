package com.nexa.minicui.app

import android.os.Bundle
import android.util.Log
import android.view.MotionEvent
import androidx.appcompat.app.AppCompatActivity
import com.nexa.minicui.app.databinding.ActivityMainBinding
import com.nexa.minicui.app.databinding.ActivityOsTextViewBinding
import com.nexa.minicui.widget.OSTextView

/**
 * 最简单的点击变色示例
 *
 * 核心逻辑：只有 1 行代码
 * tv.isActivated = !tv.isActivated
 */
class OSTextViewActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val viewBinding = ActivityOsTextViewBinding.inflate(layoutInflater)
        setContentView(viewBinding.activityOsTextView)

        val tvClickMe = findViewById<OSTextView>(R.id.tv_click_me)

        // ========== 核心代码开始 ==========
        tvClickMe.setOnClickListener {
            Log.d("ColorDemo", "点击前: isActivated=${it.isActivated}")

            // 切换激活状态
            // isActivated = false → normal 状态 → 使用数组索引 0 的颜色 (黑色)
            // isActivated = true  → active 状态 → 使用数组索引 5 的颜色 (蓝色)
            it.isActivated = !it.isActivated

            Log.d("ColorDemo", "点击后: isActivated=${it.isActivated}")
        }

        viewBinding.tv2.setOnTouchListener { v, event ->
            when(event.action) {
                MotionEvent.ACTION_DOWN -> v.isActivated = true
                MotionEvent.ACTION_UP -> v.isActivated = false
            }
            false
        }
        // ========== 核心代码结束 ==========

        Log.d("SimpleColorClickActivity", "Activity created")
    }
}
