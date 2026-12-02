package com.fast.taqseem

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class HandoverSavedActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_handover_saved)

        var close = findViewById<ImageView>(R.id.close)
        var subtitle = findViewById<TextView>(R.id.subtitle)
        var nextFamilyBtn = findViewById<TextView>(R.id.nextFamilyBtn)
        var doneBtn = findViewById<TextView>(R.id.doneBtn)

        var givenList = findViewById<RecyclerView>(R.id.givenList)
        var photoTime = findViewById<TextView>(R.id.photoTime)

        var token = intent.getStringExtra("token")
        var name = intent.getStringExtra("name")
        subtitle.text = getString(R.string.token_and_name, token, name)

        var prefs = getSharedPreferences("taqseem", MODE_PRIVATE)
        var db = MyDBHelper(this)
        var uid = intent.getStringExtra("uid").toString()
        var given = db.getHandoverItems(uid)
        var items = db.getItems(prefs.getInt("driveId", 0))
        var handover = db.getHandover(uid)
        db.close()

        if (handover != null) {
            photoTime.text = showClock(this, handover.createdAt)
        }
        givenList.layoutManager = LinearLayoutManager(this)
        givenList.adapter = GivenItemAdapter(given, items, this)

        nextFamilyBtn.setOnClickListener {
            var intent = Intent(this, HandoutActivity::class.java)
            openTab(this, intent)
        }

        doneBtn.setOnClickListener {
            goHome(this)
            finish()
        }

        close.setOnClickListener {
            goHome(this)
            finish()
        }
    }
}
