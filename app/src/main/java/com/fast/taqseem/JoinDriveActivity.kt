package com.fast.taqseem

import android.content.Intent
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

class JoinDriveActivity : AppCompatActivity() {

    lateinit var db: MyDBHelper
    lateinit var boxes: Array<EditText>
    lateinit var codeError: TextView
    lateinit var driveFound: TextView
    lateinit var driveCard: LinearLayout
    lateinit var cardName: TextView
    lateinit var cardPlace: TextView
    lateinit var cardCoordinator: TextView
    lateinit var cardVolunteers: TextView
    lateinit var cardItems: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_join_drive)

        db = MyDBHelper(this)

        var back = findViewById<ImageView>(R.id.back)
        var joinBtn = findViewById<TextView>(R.id.joinBtn)
        codeError = findViewById(R.id.codeError)
        driveFound = findViewById(R.id.driveFound)
        driveCard = findViewById(R.id.driveCard)
        cardName = findViewById(R.id.cardName)
        cardPlace = findViewById(R.id.cardPlace)
        cardCoordinator = findViewById(R.id.cardCoordinator)
        cardVolunteers = findViewById(R.id.cardVolunteers)
        cardItems = findViewById(R.id.cardItems)

        boxes = arrayOf(
            findViewById<EditText>(R.id.code1),
            findViewById<EditText>(R.id.code2),
            findViewById<EditText>(R.id.code3),
            findViewById<EditText>(R.id.code4),
            findViewById<EditText>(R.id.code5),
            findViewById<EditText>(R.id.code6)
        )

        for (i in 0..5) {
            boxes[i].doAfterTextChanged {
                if (boxes[i].text.length == 1 && i < 5) {
                    boxes[i + 1].requestFocus()
                }

                var code = getCode()
                driveFound.visibility = View.GONE
                driveCard.visibility = View.GONE
                if (code.length == 6) {
                    codeError.visibility = View.GONE
                    findDrive(code)
                }
            }
        }

        joinBtn.setOnClickListener {
            var code = getCode()
            if (code.length < 6) {
                codeError.text = getString(R.string.error_code)
                codeError.visibility = View.VISIBLE
            } else {
                joinBtn.isEnabled = false
                joinBtn.text = getString(R.string.please_wait)

                var prefs = getSharedPreferences("taqseem", MODE_PRIVATE)
                var request = object : StringRequest(
                    Request.Method.POST,
                    serverUrl(this, "join_drive.php"),
                    Response.Listener { response ->
                        joinBtn.isEnabled = true
                        joinBtn.text = getString(R.string.join_this_drive)
                        try {
                            var obj = JSONObject(response)
                            if (obj.getInt("status") == 1) {
                                var drive = saveDriveJson(db, obj)
                                var editor = prefs.edit()
                                editor.putInt("driveId", drive.id)
                                editor.putString("driveCode", drive.code)
                                editor.putString("driveName", drive.name)
                                editor.putBoolean("driveJoined", true)
                                editor.putBoolean("loggedIn", true)
                                editor.commit()

                                var intent = Intent(this, VolunteerHomeActivity::class.java)
                                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                                startActivity(intent)
                            } else {
                                codeError.text = getString(R.string.error_no_drive)
                                codeError.visibility = View.VISIBLE
                            }
                        } catch (e: Exception) {
                            Toast.makeText(this, getString(R.string.error_server), Toast.LENGTH_LONG).show()
                        }
                    },
                    Response.ErrorListener { error ->
                        joinBtn.isEnabled = true
                        joinBtn.text = getString(R.string.join_this_drive)
                        Toast.makeText(this, getString(R.string.error_server), Toast.LENGTH_LONG).show()
                    }
                ) {
                    override fun getParams(): MutableMap<String, String> {
                        var params = HashMap<String, String>()
                        params["user_id"] = prefs.getInt("userId", 0).toString()
                        params["code"] = code
                        return params
                    }
                }
                sendRequest(this, request)
            }
        }

        back.setOnClickListener {
            finish()
        }
    }

    override fun onDestroy() {
        db.close()
        super.onDestroy()
    }

    fun getCode(): String {
        var code = ""
        for (box in boxes) {
            code = code + box.text.toString().trim()
        }
        return code.uppercase()
    }

    fun findDrive(code: String) {
        var request = object : StringRequest(
            Request.Method.POST,
            serverUrl(this, "get_drive.php"),
            Response.Listener { response ->
                if (code == getCode()) {
                    try {
                        var obj = JSONObject(response)
                        if (obj.getInt("status") == 1) {
                            cardName.text = obj.getString("name")
                            cardPlace.text = getString(R.string.place_dates, obj.getString("area"), showShortDate(this, obj.getString("starts")), showShortDate(this, obj.getString("ends")))
                            cardCoordinator.text = obj.getString("coordinator_name")
                            cardVolunteers.text = getString(R.string.joined_count, obj.getInt("volunteers"))

                            var names = ""
                            var items = obj.getJSONArray("items")
                            for (i in 0 until items.length()) {
                                if (i > 0) {
                                    names = names + getString(R.string.list_separator)
                                }
                                names = names + itemName(this, items.getJSONObject(i).getString("name"))
                            }
                            cardItems.text = names

                            driveFound.visibility = View.VISIBLE
                            driveCard.visibility = View.VISIBLE
                        } else {
                            codeError.text = getString(R.string.error_no_drive)
                            codeError.visibility = View.VISIBLE
                        }
                    } catch (e: Exception) {
                        Toast.makeText(this, getString(R.string.error_server), Toast.LENGTH_LONG).show()
                    }
                }
            },
            Response.ErrorListener { error ->
                if (code == getCode()) {
                    Toast.makeText(this, getString(R.string.error_server), Toast.LENGTH_LONG).show()
                }
            }
        ) {
            override fun getParams(): MutableMap<String, String> {
                var params = HashMap<String, String>()
                params["code"] = code
                return params
            }
        }
        sendRequest(this, request)
    }
}
