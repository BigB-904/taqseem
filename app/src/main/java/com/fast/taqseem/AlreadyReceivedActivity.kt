package com.fast.taqseem

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class AlreadyReceivedActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_already_received)

        var dim = findViewById<View>(R.id.dim)
        var body = findViewById<TextView>(R.id.body)
        var recordTitle = findViewById<TextView>(R.id.recordTitle)
        var recordWhen = findViewById<TextView>(R.id.recordWhen)
        var reasonBox = findViewById<LinearLayout>(R.id.reasonBox)
        var reason = findViewById<EditText>(R.id.reason)
        var reasonError = findViewById<TextView>(R.id.reasonError)
        var giveAnywayBtn = findViewById<TextView>(R.id.giveAnywayBtn)
        var dontGiveBtn = findViewById<TextView>(R.id.dontGiveBtn)
        var giveAnywayLink = findViewById<TextView>(R.id.giveAnywayLink)

        var position = intent.getIntExtra("position", -1)
        var itemId = intent.getIntExtra("itemId", 0)
        var familyUid = intent.getStringExtra("familyUid").toString()
        var token = intent.getStringExtra("token")
        var name = intent.getStringExtra("name")

        var prefs = getSharedPreferences("taqseem", MODE_PRIVATE)
        var db = MyDBHelper(this)
        var itemText = ""
        for (item in db.getItems(prefs.getInt("driveId", 0))) {
            if (item.id == itemId) {
                itemText = itemName(this, item.name)
            }
        }
        var record = db.lastItemRecord(familyUid, itemId)
        var qty = 0
        if (record != null) {
            for (given in db.getHandoverItems(record.uid)) {
                if (given.itemId == itemId) {
                    qty = given.qty
                }
            }
        }
        db.close()

        if (record != null) {
            body.text = getString(R.string.received_body, name, token, itemText, showTime(this, record.createdAt), record.givenByName)
            recordTitle.text = getString(R.string.item_times, itemText, qty)
            recordWhen.text = getString(R.string.record_when, showTime(this, record.createdAt), record.givenByName)
        }

        dontGiveBtn.setOnClickListener {
            setResult(RESULT_CANCELED)
            finish()
        }

        giveAnywayLink.setOnClickListener {
            reasonBox.visibility = View.VISIBLE
            giveAnywayLink.visibility = View.GONE
            reason.requestFocus()
        }

        giveAnywayBtn.setOnClickListener {
            var text = reason.text.toString().trim()
            if (text.isEmpty()) {
                reasonError.visibility = View.VISIBLE
            } else {
                var intent = Intent()
                intent.putExtra("position", position)
                intent.putExtra("reason", text)
                setResult(RESULT_OK, intent)
                finish()
            }
        }

        dim.setOnClickListener {
            setResult(RESULT_CANCELED)
            finish()
        }
    }
}
