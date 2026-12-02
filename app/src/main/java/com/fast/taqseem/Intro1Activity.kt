package com.fast.taqseem

import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class Intro1Activity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_intro1)

        var skip = findViewById<TextView>(R.id.skip)
        var nextBtn = findViewById<TextView>(R.id.nextBtn)

        skip.setOnClickListener {
            var prefs = getSharedPreferences("taqseem", MODE_PRIVATE)
            var editor = prefs.edit()
            editor.putBoolean("seenIntro", true)
            editor.commit()

            var intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
        }

        nextBtn.setOnClickListener {
            var intent = Intent(this, Intro2Activity::class.java)
            startActivity(intent)
        }
    }
}
