package com.nexa.demoapp.widgetdemo

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.nexa.demoapp.app.databinding.ActivityDemoOsLinearLayoutBinding

class DemoOSLinearLayoutActivity: AppCompatActivity() {

    private val binding by lazy { ActivityDemoOsLinearLayoutBinding.inflate(layoutInflater) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)
    }
}