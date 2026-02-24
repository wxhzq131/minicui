package com.nexa.demoapp.playground.osShaperHelperDemo

import android.graphics.Color
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.SeekBar
import androidx.appcompat.app.AppCompatActivity
import com.nexa.demoapp.app.databinding.ActivityShapeBorderDemoBinding

/**
 * ShapeBorderDemoActivity - Path 使用演示
 *
 * 功能：
 * 1. 切换不同形状（矩形、椭圆、圆角矩形、自定义圆角）
 * 2. 调整圆角半径
 * 3. 调整边框宽度和颜色
 * 4. 实时预览效果
 *
 * 使用方式：
 * 1. 创建 layout 文件 activity_shape_border_demo.xml
 * 2. 在 AndroidManifest.xml 中注册此 Activity
 * 3. 启动 Activity 进行测试
 */
class ShapeBorderDemoActivity : AppCompatActivity() {

    private lateinit var binding: ActivityShapeBorderDemoBinding

    // 形状选项列表
    private val shapeOptions = arrayOf(
        "矩形",
        "椭圆",
        "圆角矩形",
        "自定义圆角"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityShapeBorderDemoBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupShapeSelector()
        setupRadiusSeekBar()
        setupBorderWidthSeekBar()
        setupColorButtons()
    }

    /**
     * 设置形状选择器
     */
    private fun setupShapeSelector() {
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, shapeOptions)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerShape.adapter = adapter

        binding.spinnerShape.onItemSelectedListener = object : android.widget.AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: android.widget.AdapterView<*>?,
                view: android.view.View?,
                position: Int,
                id: Long
            ) {
                val shapeType = when (position) {
                    0 -> OSShapeHelper.ShapeType.RECTANGLE
                    1 -> OSShapeHelper.ShapeType.OVAL
                    2 -> OSShapeHelper.ShapeType.ROUND_RECT
                    3 -> OSShapeHelper.ShapeType.CUSTOM
                    else -> OSShapeHelper.ShapeType.RECTANGLE
                }

                binding.demoView.setShapeType(shapeType)
                updateInfoText()
            }

            override fun onNothingSelected(parent: android.widget.AdapterView<*>?) {}
        }
    }

    /**
     * 设置圆角半径滑块
     */
    private fun setupRadiusSeekBar() {
        binding.seekBarRadius.max = 100
        binding.seekBarRadius.progress = 20

        binding.seekBarRadius.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                val radius = progress.toFloat()
                binding.demoView.setCornerRadius(radius)

                // 同时更新自定义圆角（保持四个角一致）
                binding.demoView.setCustomCorners(radius, radius, radius, radius)

                binding.textRadius.text = "圆角半径: ${progress}px"
                updateInfoText()
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })
    }

    /**
     * 设置边框宽度滑块
     */
    private fun setupBorderWidthSeekBar() {
        binding.seekBarBorderWidth.max = 50
        binding.seekBarBorderWidth.progress = 8

        binding.seekBarBorderWidth.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                binding.demoView.setBorderWidth(progress.toFloat())
                binding.textBorderWidth.text = "边框宽度: ${progress}px"
                updateInfoText()
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })
    }

    /**
     * 设置颜色按钮
     */
    private fun setupColorButtons() {
        binding.buttonRed.setOnClickListener {
            binding.demoView.setBorderColor(Color.RED)
            updateInfoText()
        }

        binding.buttonGreen.setOnClickListener {
            binding.demoView.setBorderColor(Color.GREEN)
            updateInfoText()
        }

        binding.buttonBlue.setOnClickListener {
            binding.demoView.setBorderColor(Color.BLUE)
            updateInfoText()
        }

        binding.buttonBlack.setOnClickListener {
            binding.demoView.setBorderColor(Color.BLACK)
            updateInfoText()
        }
    }

    /**
     * 更新信息显示
     */
    private fun updateInfoText() {
        binding.textInfo.text = binding.demoView.getConfigDescription()
    }
}
