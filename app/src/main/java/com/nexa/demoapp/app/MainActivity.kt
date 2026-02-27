package com.nexa.demoapp.app

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.nexa.demoapp.app.databinding.ActivityMainBinding
import com.nexa.demoapp.playground.shapedemo.DemoShapeActivity
import com.nexa.demoapp.widgetdemo.DemoOSButtonActivity
import com.nexa.demoapp.widgetdemo.DemoOSLinearLayoutActivity
import com.nexa.demoapp.widgetdemo.DemoOSTextViewActivity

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
        mainBinding.btToOsBtn.setOnClickListener {
            goto(this, DemoOSButtonActivity::class.java)
        }
        mainBinding.btToOsTextView.setOnClickListener {
            goto(this, DemoOSTextViewActivity::class.java)
        }
        mainBinding.btToOsLinearLayout.setOnClickListener { v ->
            goto(this, DemoOSLinearLayoutActivity::class.java)
        }
        mainBinding.btToShapeDemo.setOnClickListener { v ->
            goto(this, DemoShapeActivity::class.java)
        }
    }
    private fun goto(packageContext: Context, cls: Class<*>) {
        val intent = Intent(packageContext, cls)
        startActivity(intent)
    }
}