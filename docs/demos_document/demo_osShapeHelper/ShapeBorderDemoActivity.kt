package com.demo.path

import android.graphics.Color
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.SeekBar
import androidx.appcompat.app.AppCompatActivity
import kotlinx.android.synthetic.main.activity_shape_border_demo.*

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

    // 形状选项列表
    private val shapeOptions = arrayOf(
        "矩形",
        "椭圆",
        "圆角矩形",
        "自定义圆角"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_shape_border_demo)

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
        spinnerShape.adapter = adapter

        spinnerShape.onItemSelectedListener = object : android.widget.AdapterView.OnItemSelectedListener {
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

                demoView.setShapeType(shapeType)
                updateInfoText()
            }

            override fun onNothingSelected(parent: android.widget.AdapterView<*>?) {}
        }
    }

    /**
     * 设置圆角半径滑块
     */
    private fun setupRadiusSeekBar() {
        seekBarRadius.max = 100
        seekBarRadius.progress = 20

        seekBarRadius.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                val radius = progress.toFloat()
                demoView.setCornerRadius(radius)

                // 同时更新自定义圆角（保持四个角一致）
                demoView.setCustomCorners(radius, radius, radius, radius)

                textRadius.text = "圆角半径: ${progress}px"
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
        seekBarBorderWidth.max = 50
        seekBarBorderWidth.progress = 8

        seekBarBorderWidth.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                demoView.setBorderWidth(progress.toFloat())
                textBorderWidth.text = "边框宽度: ${progress}px"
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
        buttonRed.setOnClickListener {
            demoView.setBorderColor(Color.RED)
            updateInfoText()
        }

        buttonGreen.setOnClickListener {
            demoView.setBorderColor(Color.GREEN)
            updateInfoText()
        }

        buttonBlue.setOnClickListener {
            demoView.setBorderColor(Color.BLUE)
            updateInfoText()
        }

        buttonBlack.setOnClickListener {
            demoView.setBorderColor(Color.BLACK)
            updateInfoText()
        }
    }

    /**
     * 更新信息显示
     */
    private fun updateInfoText() {
        textInfo.text = demoView.getConfigDescription()
    }
}
