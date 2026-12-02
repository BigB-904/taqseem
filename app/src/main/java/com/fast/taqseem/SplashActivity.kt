package com.fast.taqseem

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity

class SplashActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        Handler(Looper.getMainLooper()).postDelayed({
            if (!isFinishing) {
                var prefs = getSharedPreferences("taqseem", MODE_PRIVATE)
                var seenIntro = prefs.getBoolean("seenIntro", false)
                var loggedIn = prefs.getBoolean("loggedIn", false)
                var role = prefs.getString("role", "volunteer")
                var driveJoined = prefs.getBoolean("driveJoined", false)

                var intent = Intent(this, LanguageActivity::class.java)
                if (loggedIn && role == "coordinator") {
                    intent = Intent(this, MyDrivesActivity::class.java)
                } else if (loggedIn && driveJoined) {
                    intent = Intent(this, VolunteerHomeActivity::class.java)
                } else if (loggedIn) {
                    intent = Intent(this, JoinDriveActivity::class.java)
                } else if (seenIntro) {
                    intent = Intent(this, LoginActivity::class.java)
                }
                startActivity(intent)
                finish()
            }
        }, 2000)
    }
}
