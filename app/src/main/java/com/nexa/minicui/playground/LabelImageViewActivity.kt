package com.nexa.minicui.playground

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.nexa.minicui.app.databinding.ActivityLabelImageViewBinding

class LabelImageViewActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val binding = ActivityLabelImageViewBinding.inflate(layoutInflater)
        setContentView(binding.activityCustomDrawDemo)
    }
}