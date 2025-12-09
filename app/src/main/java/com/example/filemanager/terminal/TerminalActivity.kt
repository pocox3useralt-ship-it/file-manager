package com.example.filemanager.terminal

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.filemanager.R
import java.io.BufferedReader
import java.io.InputStreamReader

class TerminalActivity : AppCompatActivity() {

    private val allowlist = listOf("ls", "pwd", "whoami")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_terminal)

        val input: EditText = findViewById(R.id.cmdInput)
        val output: TextView = findViewById(R.id.cmdOutput)
        val runBtn: Button = findViewById(R.id.runBtn)

        runBtn.setOnClickListener {
            val prefs = getSharedPreferences("settings", MODE_PRIVATE)
            if (prefs.getBoolean("safe_mode", true)) {
                Toast.makeText(this, "Safe Mode ON: terminal disabled", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val cmd = input.text.toString().trim()
            if (!allowlist.contains(cmd)) {
                output.text = "Command not allowed."
                return@setOnClickListener
            }
            try {
                val p = Runtime.getRuntime().exec(cmd)
                val br = BufferedReader(InputStreamReader(p.inputStream))
                val result = br.readText()
                output.text = result
            } catch (e: Exception) {
                output.text = e.toString()
            }
        }
    }
}
