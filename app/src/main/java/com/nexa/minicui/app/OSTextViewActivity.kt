package com.nexa.minicui.app

import android.annotation.SuppressLint
import android.os.Bundle
import android.util.Log
import android.view.MotionEvent
import androidx.appcompat.app.AppCompatActivity
import com.nexa.minicui.app.databinding.ActivityOsTextViewBinding
import com.nexa.minicui.widget.OSTextView

/**
 * 最简单的点击变色示例
 *
 * 核心逻辑：只有 1 行代码
 * tv.isActivated = !tv.isActivated
 */
class OSTextViewActivity : AppCompatActivity() {

    @SuppressLint("ClickableViewAccessibility")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val viewBinding = ActivityOsTextViewBinding.inflate(layoutInflater)
        setContentView(viewBinding.activityOsTextView)

        viewBinding.tv1.setOnClickListener { v ->
            v.isEnabled = false
        }
        viewBinding.tv1Reset.setOnClickListener { v ->
            viewBinding.tv1.isEnabled = true
        }
        viewBinding.tv2.setOnClickListener { v ->
            v.isActivated = !v.isActivated
        }

        // ========== 核心代码结束 ==========

        Log.d("SimpleColorClickActivity", "Activity created")
    }
}
