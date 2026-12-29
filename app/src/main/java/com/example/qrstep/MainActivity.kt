package com.example.qrstep

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.journeyapps.barcodescanner.ScanContract
import com.journeyapps.barcodescanner.ScanOptions

class MainActivity : AppCompatActivity() {

    private val scanner = registerForActivityResult(ScanContract()) { result ->
        result.contents?.let { showInfo(it) }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(48, 48, 48, 48)
        }
        layout.addView(TextView(this).apply {
            text = "Step 1: QR code scan কৰক\n\nStep 2: তথ্য চাই ACCESS টিপক\n\nStep 3: Quick Share বা Browser বাছক"
            textSize = 20f
            setPadding(0, 0, 0, 64)
        })
        layout.addView(Button(this).apply {
            text = "Scan QR code"
            setOnClickListener { startScan() }
        })
        setContentView(layout)
    }

    private fun startScan() {
        scanner.launch(ScanOptions().apply {
            setDesiredBarcodeFormats(ScanOptions.QR_CODE)
            setPrompt("QR code টো ফ্ৰেমৰ ভিতৰত ৰাখক")
            setBeepEnabled(false)
            setOrientationLocked(false)
        })
    }

    private fun showInfo(content: String) {
        val uri = Uri.parse(content)
        val isLink = uri.scheme?.lowercase() in listOf("http", "https")
        AlertDialog.Builder(this)
            .setTitle("QR code information")
            .setMessage(if (isLink) "URL: $content" else content)
            .setNegativeButton("CANCEL", null)
            .setPositiveButton(if (isLink) "ACCESS" else "COPY") { _, _ ->
                if (isLink) open(uri) else copy(content)
            }
            .show()
    }

    private fun open(uri: Uri) {
        try {
            startActivity(Intent.createChooser(Intent(Intent.ACTION_VIEW, uri), "Open with"))
        } catch (e: Exception) {
            Toast.makeText(this, "এই link খুলিব পৰা app নাই", Toast.LENGTH_LONG).show()
        }
    }

    private fun copy(text: String) {
        getSystemService(ClipboardManager::class.java)
            .setPrimaryClip(ClipData.newPlainText("QR", text))
        Toast.makeText(this, "Copy হ'ল", Toast.LENGTH_SHORT).show()
    }
}
