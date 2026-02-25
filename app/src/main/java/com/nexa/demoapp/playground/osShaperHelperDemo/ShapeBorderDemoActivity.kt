package com.nexa.demoapp.playground.osShaperHelperDemo

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.nexa.demoapp.app.databinding.ActivityShapeBorderDemoBinding

/**
 * ShapeBorderDemoActivity - Path 使用演示
 *
 * 功能：
 * 1. 展示固定形状（圆角矩形）和边框
 * 2. 演示 OSShapeHelper 和 OSBorderHelper 的协作
 *
 * 使用方式：
 * 1. 创建 layout 文件 activity_shape_border_demo.xml
 * 2. 在 AndroidManifest.xml 中注册此 Activity
 * 3. 启动 Activity 进行测试
 */
class ShapeBorderDemoActivity : AppCompatActivity() {

    private lateinit var binding: ActivityShapeBorderDemoBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityShapeBorderDemoBinding.inflate(layoutInflater)
        setContentView(binding.root)
    }
}
