package com.fast.taqseem

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class DriveReadyActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_drive_ready)

        var close = findViewById<ImageView>(R.id.close)
        var codeText = findViewById<TextView>(R.id.codeText)
        var driveNameText = findViewById<TextView>(R.id.driveNameText)
        var copyBtn = findViewById<LinearLayout>(R.id.copyBtn)
        var shareBtn = findViewById<LinearLayout>(R.id.shareBtn)
        var dashboardBtn = findViewById<TextView>(R.id.dashboardBtn)

        var prefs = getSharedPreferences("taqseem", MODE_PRIVATE)
        var code = intent.getStringExtra("code")
        var name = intent.getStringExtra("name")
        if (code == null) {
            code = prefs.getString("driveCode", "").toString()
        }
        if (name == null) {
            name = prefs.getString("driveName", "").toString()
        }

        var shownCode = showCode(code)
        codeText.text = shownCode
        driveNameText.text = name

        copyBtn.setOnClickListener {
            var clipboard = getSystemService(CLIPBOARD_SERVICE) as ClipboardManager
            clipboard.setPrimaryClip(ClipData.newPlainText("code", shownCode))
            Toast.makeText(this, getString(R.string.code_copied), Toast.LENGTH_SHORT).show()
        }

        shareBtn.setOnClickListener {
            var intent = Intent(Intent.ACTION_SEND)
            intent.setType("text/plain")
            intent.putExtra(Intent.EXTRA_TEXT, getString(R.string.share_drive_code, shownCode))
            startActivity(intent)
        }

        dashboardBtn.setOnClickListener {
            var intent = Intent(this, DashboardActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            startActivity(intent)
            finish()
        }

        close.setOnClickListener {
            finish()
        }
    }
}
