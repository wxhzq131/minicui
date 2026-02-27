package com.nexa.demoapp.playground.shapedemo

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.nexa.demoapp.app.databinding.ActivityShapeDemoBinding

class DemoShapeActivity: AppCompatActivity() {

    private val binding by lazy { ActivityShapeDemoBinding.inflate(layoutInflater) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)
    }
}