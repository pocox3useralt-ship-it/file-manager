package com.example.filemanager

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.OpenableColumns
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.example.filemanager.repository.FileRepository
import com.example.filemanager.utils.FileUtils
import java.io.File

class MainActivity : AppCompatActivity() {

    private lateinit var pathInput: EditText
    private lateinit var pickButton: Button
    private lateinit var suggestButton: Button
    private lateinit var renameButton: Button
    private lateinit var renameRootButton: Button
    private lateinit var suggestionView: TextView
    private val repo = FileRepository()

    private val pickFileLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val uri: Uri? = result.data?.data
            uri?.let {
                val path = FileUtils.getPathFromUri(this, it)
                if (path != null) {
                    pathInput.setText(path)
                } else {
                    // fallback: use display name
                    val name = queryName(it)
                    Toast.makeText(this, "Picked: $name (path not resolved)", Toast.LENGTH_SHORT).show()
                    pathInput.setText(name)
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        pathInput = findViewById(R.id.pathInput)
        pickButton = findViewById(R.id.pickButton)
        suggestButton = findViewById(R.id.suggestButton)
        renameButton = findViewById(R.id.renameButton)
        renameRootButton = findViewById(R.id.renameRootButton)
        suggestionView = findViewById(R.id.suggestionView)

        pickButton.setOnClickListener {
            pickFile()
        }

        suggestButton.setOnClickListener {
            val path = pathInput.text.toString().trim()
            if (path.isEmpty()) {
                Toast.makeText(this, "Enter or pick a file path", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val candidate = FileUtils.suggestReverseRename(path)
            if (candidate == null) {
                suggestionView.text = "No reverse-rename candidate detected for this filename."
            } else {
                suggestionView.text = "Suggested: $candidate"
            }
        }

        renameButton.setOnClickListener {
            performRename(useRoot = false)
        }

        findViewById<android.widget.Button>(R.id.settingsBtn).setOnClickListener {
    startActivity(android.content.Intent(this, com.example.filemanager.settings.SettingsActivity::class.java))
}
findViewById<android.widget.Button>(R.id.terminalBtn).setOnClickListener {
    startActivity(android.content.Intent(this, com.example.filemanager.terminal.TerminalActivity::class.java))
}
renameRootButton.setOnClickListener {

            val prefs = getSharedPreferences("settings", MODE_PRIVATE)
if (prefs.getBoolean("safe_mode", true)) {
    Toast.makeText(this, "Safe Mode ON: root rename disabled", Toast.LENGTH_SHORT).show()
} else {
    performRename(useRoot = true)
}

        }

        // Request storage permission on startup if needed (minSdk 23)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE, Manifest.permission.WRITE_EXTERNAL_STORAGE), 101)
            }
        }
    }

    private fun performRename(useRoot: Boolean) {
        val path = pathInput.text.toString().trim()
        if (path.isEmpty()) {
            Toast.makeText(this, "Enter or pick a file path", Toast.LENGTH_SHORT).show()
            return
        }
        val candidate = FileUtils.suggestReverseRename(path)
        if (candidate == null) {
            Toast.makeText(this, "No candidate to rename to", Toast.LENGTH_SHORT).show()
            return
        }
        val success = repo.renameFile(path, candidate, useRoot)
        if (success) {
            Toast.makeText(this, "Rename successful to: $candidate", Toast.LENGTH_LONG).show()
            suggestionView.text = "Renamed to: $candidate"
        } else {
            Toast.makeText(this, "Rename failed. Try root or check permissions.", Toast.LENGTH_LONG).show()
        }
    }

    private fun pickFile() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "*/*"
        }
        pickFileLauncher.launch(intent)
    }

    private fun queryName(uri: Uri): String? {
        contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (cursor.moveToFirst() && nameIndex >= 0) {
                return cursor.getString(nameIndex)
            }
        }
        return null
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 101) {
            // ignore; user can still use pickFile which grants URI access via SAF
        }
    }
}
