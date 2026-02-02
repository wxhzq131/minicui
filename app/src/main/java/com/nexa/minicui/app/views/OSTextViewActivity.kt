package com.nexa.minicui.app.views

import android.os.Bundle
import android.util.Log
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.nexa.minicui.app.databinding.ActivityOstextviewBinding

class OSTextViewActivity : AppCompatActivity() {
    private val TAG = "OSTextViewActivity"
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val viewBinding = ActivityOstextviewBinding.inflate(layoutInflater)
        setContentView(viewBinding.root)

        viewBinding.touchText.setOnClickListener {
            Log.d(TAG, "触发isActivate状态改变,oldValue is " + it.isActivated)
            it.isActivated = !it.isActivated
            Log.d(TAG, "触发isActivate状态改变,newValue is " + it.isActivated)
            if (it is TextView) {
                it.text = "点击改变颜色,触发isActivate，当前value：" + it.isActivated
            }
        }

    }
}