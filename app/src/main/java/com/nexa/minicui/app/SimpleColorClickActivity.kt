package com.nexa.minicui.app

import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import com.nexa.minicui.widget.SimpleOSTextView

/**
 * 最简单的点击变色示例
 *
 * 核心逻辑：只有 1 行代码
 * tv.isActivated = !tv.isActivated
 */
class SimpleColorClickActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_simple_color_click)

        val tvClickMe = findViewById<SimpleOSTextView>(R.id.tv_click_me)

        // ========== 核心代码开始 ==========
        tvClickMe.setOnClickListener {
            Log.d("ColorDemo", "点击前: isActivated=${it.isActivated}")

            // 切换激活状态
            // isActivated = false → normal 状态 → 使用数组索引 0 的颜色 (黑色)
            // isActivated = true  → active 状态 → 使用数组索引 5 的颜色 (蓝色)
            it.isActivated = !it.isActivated

            Log.d("ColorDemo", "点击后: isActivated=${it.isActivated}")
        }
        // ========== 核心代码结束 ==========

        Log.d("SimpleColorClickActivity", "Activity created")
    }
}
