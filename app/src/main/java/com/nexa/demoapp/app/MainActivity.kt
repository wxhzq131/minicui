package com.nexa.demoapp.app

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.nexa.demoapp.app.databinding.ActivityMainBinding
import com.nexa.demoapp.playground.CustomWeightDemoActivity
import com.nexa.demoapp.playground.LabelImageViewActivity
import com.nexa.demoapp.playground.osShaperHelperDemo.ShapeBorderDemoActivity
import com.nexa.demoapp.app.R

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val mainBinding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(mainBinding.main)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        mainBinding.btToCustomDraw.setOnClickListener {
            goto(this, LabelImageViewActivity::class.java)
        }
        mainBinding.btToCustomWeight.setOnClickListener {
            goto(this, CustomWeightDemoActivity::class.java)
        }

        mainBinding.btToOsBtn.setOnClickListener {
            goto(this, DemoOSButtonActivity::class.java)
        }
        mainBinding.btToOsTextView.setOnClickListener {
            goto(this, DemoOSTextViewActivity::class.java)
        }
        mainBinding.btToShapeBorderDemo.setOnClickListener {
            goto(this, ShapeBorderDemoActivity::class.java)
        }
    }
    private fun goto(packageContext: Context, cls: Class<*>) {
        val intent = Intent(packageContext, cls)
        startActivity(intent)
    }
}