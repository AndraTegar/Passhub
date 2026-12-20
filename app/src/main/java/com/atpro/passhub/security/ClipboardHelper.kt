package com.atpro.passhub.security

import android.content.ClipData
import android.content.ClipDescription
import android.content.ClipboardManager
import android.content.Context
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.PersistableBundle
import android.widget.Toast

object ClipboardHelper {
    private const val AUTO_CLEAR_DELAY_MS = 30_000L
    private val handler = Handler(Looper.getMainLooper())
    private var clearRunnable: Runnable? = null

    fun copyPassword(context: Context, password: String) {
        val appContext = context.applicationContext
        val clipboard = appContext.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager

        val clip = ClipData.newPlainText("Password", password).apply {
            // Menandai data sensitif agar disembunyikan
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                description.extras = PersistableBundle().apply {
                    putBoolean(ClipDescription.EXTRA_IS_SENSITIVE, true)
                }
            }
        }
        clipboard.setPrimaryClip(clip)
        // Cek status switch "Auto-clear clipboard"
        val prefs = appContext.getSharedPreferences("passhub_settings", Context.MODE_PRIVATE)
        val isAutoClearEnabled = prefs.getBoolean("auto_clear_clipboard", true)

        // Batalkan timer sebelumnya jika pengguna menyalin password lain dengan cepat
        clearRunnable?.let { handler.removeCallbacks(it) }

        if (isAutoClearEnabled) {
            Toast.makeText(
                context,
                "Password copied (automatically cleared in 30 seconds)",
                Toast.LENGTH_SHORT
            ).show()

            clearRunnable = Runnable {
                clearIfMatches(clipboard, password)
            }
            handler.postDelayed(clearRunnable!!, AUTO_CLEAR_DELAY_MS)
        } else {
            Toast.makeText(context, "Password copied", Toast.LENGTH_SHORT).show()
        }
    }

    private fun clearIfMatches(clipboard: ClipboardManager, expectedPassword: String) {
        val currentText = clipboard.primaryClip
            ?.takeIf { it.itemCount > 0 }
            ?.getItemAt(0)
            ?.text
            ?.toString()

        // Hanya hapus jika isi clipboard masih berupa password yang tadi disalin
        if (currentText == expectedPassword) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                clipboard.clearPrimaryClip()
            } else {
                clipboard.setPrimaryClip(ClipData.newPlainText("", ""))
            }
        }
    }
}
