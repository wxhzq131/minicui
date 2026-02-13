package com.nexa.demoapp.app

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.nexa.demoapp.app.databinding.ActivityDemoOsButtonBinding
import com.nexa.mcui.widget.OSButton

class DemoOSButtonActivity: AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val binding = ActivityDemoOsButtonBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // 正常点击事件（注意：由于 OSButton 默认 isEnabled = false，这个不会触发）
        binding.osBtn.setOnClickListener {
            Toast.makeText(this, "正常点击", Toast.LENGTH_SHORT).show()
        }

        // 禁用状态点击监听器
//        binding.osBtn.setOnViewDisableClickListener { view ->
//             Toast.makeText(this@DemoOSButtonActivity, "该功能即将开放，敬请期待！", Toast.LENGTH_LONG).show()
//        }
    }
    companion object {
        private val TAG = "DemoOSButtonActivity"
    }
}