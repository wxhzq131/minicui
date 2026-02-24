package com.nexa.demoapp.app

import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import com.nexa.demoapp.app.databinding.ActivityDemoOsTextViewBinding

class DemoOSTextViewActivity: AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val binding = ActivityDemoOsTextViewBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.osTextView.setOnClickListener { v ->
//            v.isEnabled = !v.isEnabled
//            Log.d("DemoOSTextViewActivity", v.isActivated.toString())
        }


    }
}