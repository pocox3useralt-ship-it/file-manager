package com.example.filemanager.settings

import android.content.SharedPreferences
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SwitchCompat
import com.example.filemanager.R

class SettingsActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        val prefs = getSharedPreferences("settings", MODE_PRIVATE)
        val safeSwitch: SwitchCompat = findViewById(R.id.safeSwitch)

        safeSwitch.isChecked = prefs.getBoolean("safe_mode", true)
        safeSwitch.setOnCheckedChangeListener { _, isChecked ->
            prefs.edit().putBoolean("safe_mode", isChecked).apply()
        }
    }
}
