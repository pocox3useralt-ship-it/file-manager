package com.example.filemanager.utils

import android.content.Context
import android.database.Cursor
import android.net.Uri
import android.provider.MediaStore
import android.provider.OpenableColumns
import java.io.File
import java.util.*

object FileUtils {

    // Common extensions to check against when reversing
    private val commonExtensions = setOf("jpg", "jpeg", "png", "gif", "mp4", "apk", "txt", "pdf", "doc", "docx")

    /**
     * Suggest a reverse-rename candidate for a given file path.
     *
     * Strategy used (best-effort heuristic):
     * 1. Parse filename and extension: name.ext (if no ext, return null)
     * 2. If name reversed equals a common extension (e.g. "gepj" reversed -> "jpeg"),
     *    propose new name: <originalName>.<reversedName> or swap appropriately.
     * 3. If ext reversed equals a common extension, propose swapping extensions (e.g. base reversed -> ext).
     * 4. If both sides yield sensible extension/name, propose candidate by reversing base and ext where appropriate.
     *
     * This is a heuristic — it guesses the "last rename" based on textual reversal patterns.
     */
    fun suggestReverseRename(path: String): String? {
        try {
            val f = File(path)
            val filename = f.name
            val dot = filename.lastIndexOf('.')
            if (dot <= 0) return null
            val base = filename.substring(0, dot)
            val ext = filename.substring(dot + 1)
            val baseReversed = base.reversed().lowercase(Locale.getDefault())
            val extReversed = ext.reversed().lowercase(Locale.getDefault())

            // Case A: base reversed is a common extension (user reversed extension into name)
            if (commonExtensions.contains(baseReversed)) {
                // propose: originalBase.originalExt -> we will set base to something like base?fallback to 'file'
                // since we don't know original base, try using 'restored' + '.' + baseReversed
                val candidateName = "restored.$baseReversed"
                return File(f.parent ?: ".", candidateName).absolutePath
            }

            // Case B: ext reversed is a common extension (user reversed ext into name)
            if (commonExtensions.contains(extReversed)) {
                val candidateName = "$base.$extReversed"
                return File(f.parent ?: ".", candidateName).absolutePath
            }

            // Case C: both base and ext reversed are useful (swap)
            if (commonExtensions.contains(baseReversed) && commonExtensions.contains(extReversed)) {
                val candidateName = "$extReversed.$baseReversed"
                return File(f.parent ?: ".", candidateName).absolutePath
            }

            // No good candidate
            return null
        } catch (e: Exception) {
            e.printStackTrace()
            return null
        }
    }

    /**
     * Try to resolve a filesystem path from a Uri (best-effort). This works for primary external storage URIs.
     * For SAF URIs, this may not return a filesystem path.
     */
    fun getPathFromUri(context: Context, uri: Uri): String? {
        // Try DocumentProviders and MediaStore common cases
        try {
            val scheme = uri.scheme
            if (scheme == null) return null
            if (scheme.equals("content", true)) {
                // Try OpenableColumns as fallback for display name
                context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                    val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (cursor.moveToFirst() && nameIndex >= 0) {
                        val name = cursor.getString(nameIndex)
                        // Common case: Downloads or Documents; cannot resolve to absolute path reliably
                        // We'll return name so user can still see the filename; actual rename on file path requires real path.
                        return "\${context.cacheDir}/\$name"
                    }
                }
            } else if (scheme.equals("file", true)) {
                return uri.path
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return null
    }
}
