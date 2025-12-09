package com.example.filemanager.repository

import java.io.File

object ShellUtils {
    fun runSuCommand(cmd: String): Boolean {
        return try {
            val process = Runtime.getRuntime().exec(arrayOf("su", "-c", cmd))
            val exit = process.waitFor()
            exit == 0
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
}

class FileRepository {
    /**
     * Attempt to rename a file at 'oldPath' to 'newPath'.
     * If useRoot==true and the plain Java rename fails, attempt a su-based mv command.
     */
    fun renameFile(oldPath: String, newPath: String, useRoot: Boolean): Boolean {
        try {
            val oldFile = File(oldPath)
            if (!oldFile.exists()) return false
            val newFile = File(newPath)
            // Try Java rename first
            val ok = oldFile.renameTo(newFile)
            if (ok) return true
            if (useRoot) {
                // Attempt to run su -c mv 'old' 'new'
                val cmd = "mv \"" + oldFile.absolutePath + "\" \"" + newFile.absolutePath + "\""
                return ShellUtils.runSuCommand(cmd)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return false
    }
}
