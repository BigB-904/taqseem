package com.fast.taqseem

import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doAfterTextChanged
import com.android.volley.Request
import com.android.volley.Response
import com.android.volley.toolbox.StringRequest
import org.json.JSONObject

class AnnouncementActivity : AppCompatActivity() {

    var toAll = true
    var allCount = 0
    var pendingCount = 0
    lateinit var recipientsText: TextView
    lateinit var sendText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_announcement)

        var close = findViewById<ImageView>(R.id.close)
        var recipients = findViewById<LinearLayout>(R.id.recipients)
        var message = findViewById<EditText>(R.id.message)
        var charCount = findViewById<TextView>(R.id.charCount)
        var messageError = findViewById<TextView>(R.id.messageError)
        var previewText = findViewById<TextView>(R.id.previewText)
        var previewTitle = findViewById<TextView>(R.id.previewTitle)
        var annDriveName = findViewById<TextView>(R.id.annDriveName)
        var sendBtn = findViewById<LinearLayout>(R.id.sendBtn)
        recipientsText = findViewById(R.id.recipientsText)
        sendText = findViewById(R.id.sendText)

        var prefs = getSharedPreferences("taqseem", MODE_PRIVATE)
        var driveId = prefs.getInt("driveId", 0)
        var driveName = prefs.getString("driveName", "").toString()
        annDriveName.text = driveName
        previewTitle.text = getString(R.string.announcement_for, driveName)

        var db = MyDBHelper(this)
        for (member in db.getMembers(driveId)) {
            if (!member.coordinator) {
                allCount = allCount + 1
                if (member.notUploaded > 0) {
                    pendingCount = pendingCount + 1
                }
            }
        }
        db.close()
        showRecipients()

        var quick = arrayOf(
            findViewById<TextView>(R.id.quick1),
            findViewById<TextView>(R.id.quick2),
            findViewById<TextView>(R.id.quick3),
            findViewById<TextView>(R.id.quick4)
        )
        var quickTexts = arrayOf(
            getString(R.string.quick1_text),
            getString(R.string.quick2_text),
            getString(R.string.quick3_text),
            getString(R.string.quick4_text)
        )

        charCount.text = getString(R.string.char_count, 0)

        message.doAfterTextChanged {
            var text = message.text.toString()
            charCount.text = getString(R.string.char_count, text.length)
            if (text.trim().isEmpty()) {
                previewText.text = getString(R.string.message_hint)
            } else {
                previewText.text = text
                messageError.visibility = View.GONE
            }
        }

        for (i in 0..3) {
            quick[i].setOnClickListener {
                message.setText(quickTexts[i])
                message.setSelection(message.text.length)
            }
        }

        recipients.setOnClickListener {
            toAll = !toAll
            showRecipients()
        }

        sendBtn.setOnClickListener {
            var text = message.text.toString().trim()
            var count = pendingCount
            if (toAll) {
                count = allCount
            }

            if (text.isEmpty()) {
                messageError.visibility = View.VISIBLE
            } else if (count == 0) {
                Toast.makeText(this, getString(R.string.no_recipients), Toast.LENGTH_LONG).show()
            } else {
                sendBtn.isEnabled = false
                sendText.text = getString(R.string.please_wait)

                var request = object : StringRequest(
                    Request.Method.POST,
                    serverUrl(this, "send_announcement.php"),
                    Response.Listener { response ->
                        sendBtn.isEnabled = true
                        showRecipients()
                        try {
                            var obj = JSONObject(response)
                            if (obj.getInt("status") == 1) {
                                Toast.makeText(this, getString(R.string.sent_count, obj.getInt("sent")), Toast.LENGTH_SHORT).show()
                                syncNow(this)
                                finish()
                            } else {
                                Toast.makeText(this, getString(R.string.error_server), Toast.LENGTH_LONG).show()
                            }
                        } catch (e: Exception) {
                            Toast.makeText(this, getString(R.string.error_server), Toast.LENGTH_LONG).show()
                        }
                    },
                    Response.ErrorListener { error ->
                        sendBtn.isEnabled = true
                        showRecipients()
                        Toast.makeText(this, getString(R.string.error_server), Toast.LENGTH_LONG).show()
                    }
                ) {
                    override fun getParams(): MutableMap<String, String> {
                        var params = HashMap<String, String>()
                        params["drive_id"] = driveId.toString()
                        params["user_id"] = prefs.getInt("userId", 0).toString()
                        params["text"] = text
                        if (toAll) {
                            params["to"] = "all"
                        } else {
                            params["to"] = "pending"
                        }
                        return params
                    }
                }
                sendRequest(this, request)
            }
        }

        close.setOnClickListener {
            finish()
        }
    }

    fun showRecipients() {
        var count = pendingCount
        if (toAll) {
            recipientsText.text = getString(R.string.to_all_n, allCount)
            count = allCount
        } else {
            recipientsText.text = getString(R.string.to_pending_n, pendingCount)
        }
        if (count == 1) {
            sendText.text = getString(R.string.send_to_one)
        } else {
            sendText.text = getString(R.string.send_to_n, count)
        }
    }
}
