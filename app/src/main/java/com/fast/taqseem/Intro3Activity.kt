package com.fast.taqseem

import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class Intro3Activity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_intro3)

        var nextBtn = findViewById<TextView>(R.id.nextBtn)

        nextBtn.setOnClickListener {
            var prefs = getSharedPreferences("taqseem", MODE_PRIVATE)
            var editor = prefs.edit()
            editor.putBoolean("seenIntro", true)
            editor.commit()

            var intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
        }
    }
}
