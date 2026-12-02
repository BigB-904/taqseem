package com.fast.taqseem

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class TokenIssuedActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_token_issued)

        var close = findViewById<ImageView>(R.id.close)
        var token = findViewById<TextView>(R.id.token)
        var name = findViewById<TextView>(R.id.name)
        var info = findViewById<TextView>(R.id.info)
        var urgencyTag = findViewById<TextView>(R.id.urgencyTag)
        var driveNameText = findViewById<TextView>(R.id.driveNameText)
        var nextBtn = findViewById<TextView>(R.id.nextBtn)
        var viewBtn = findViewById<TextView>(R.id.viewBtn)

        var uid = intent.getStringExtra("uid")
        var newToken = intent.getStringExtra("token")
        var newName = intent.getStringExtra("name")
        var cnic = intent.getStringExtra("cnic")
        var area = intent.getStringExtra("area")
        var urgency = intent.getStringExtra("urgency")
        var members = intent.getIntExtra("members", 1)

        var prefs = getSharedPreferences("taqseem", MODE_PRIVATE)
        driveNameText.text = prefs.getString("driveName", "")
        token.text = newToken
        name.text = newName
        info.text = getString(R.string.area_members, area, members)

        if (urgency == "critical") {
            urgencyTag.text = getString(R.string.critical)
            urgencyTag.setTextColor(getColor(R.color.red))
            urgencyTag.backgroundTintList = getColorStateList(R.color.red_soft)
        } else if (urgency == "high") {
            urgencyTag.text = getString(R.string.high)
            urgencyTag.setTextColor(getColor(R.color.orange))
            urgencyTag.backgroundTintList = getColorStateList(R.color.orange_soft)
        } else {
            urgencyTag.visibility = View.GONE
        }

        nextBtn.setOnClickListener {
            var intent = Intent(this, RegisterFamilyActivity::class.java)
            startActivity(intent)
            finish()
        }

        viewBtn.setOnClickListener {
            var intent = Intent(this, FamilyDetailActivity::class.java)
            intent.putExtra("uid", uid)
            intent.putExtra("token", newToken)
            intent.putExtra("name", newName)
            intent.putExtra("cnic", cnic)
            intent.putExtra("area", area)
            intent.putExtra("urgency", urgency)
            intent.putExtra("members", members)
            intent.putExtra("isNew", true)
            startActivity(intent)
            finish()
        }

        close.setOnClickListener {
            finish()
        }
    }
}
