package com.fast.taqseem

import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.android.volley.Request
import com.android.volley.Response
import com.android.volley.toolbox.StringRequest
import org.json.JSONObject

class ForgotPasswordActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_forgot_password)

        var back = findViewById<ImageView>(R.id.back)
        var email = findViewById<EditText>(R.id.email)
        var emailError = findViewById<TextView>(R.id.emailError)
        var sendBtn = findViewById<TextView>(R.id.sendBtn)
        var sentBox = findViewById<LinearLayout>(R.id.sentBox)
        var backToLogin = findViewById<TextView>(R.id.backToLogin)

        var prefs = getSharedPreferences("taqseem", MODE_PRIVATE)
        email.setText(prefs.getString("email", ""))

        sendBtn.setOnClickListener {
            var emailText = email.text.toString().trim()
            if (emailText.contains("@") && emailText.contains(".")) {
                emailError.visibility = View.GONE
                sentBox.visibility = View.GONE
                sendBtn.isEnabled = false
                sendBtn.text = getString(R.string.please_wait)

                var request = object : StringRequest(
                    Request.Method.POST,
                    serverUrl(this, "forgot_password.php"),
                    Response.Listener { response ->
                        sendBtn.isEnabled = true
                        sendBtn.text = getString(R.string.send_reset_link)
                        try {
                            var obj = JSONObject(response)
                            if (obj.getInt("status") == 1) {
                                sentBox.visibility = View.VISIBLE
                            } else {
                                Toast.makeText(this, getString(R.string.error_mail), Toast.LENGTH_LONG).show()
                            }
                        } catch (e: Exception) {
                            Toast.makeText(this, getString(R.string.error_server), Toast.LENGTH_LONG).show()
                        }
                    },
                    Response.ErrorListener { error ->
                        sendBtn.isEnabled = true
                        sendBtn.text = getString(R.string.send_reset_link)
                        Toast.makeText(this, getString(R.string.error_server), Toast.LENGTH_LONG).show()
                    }
                ) {
                    override fun getParams(): MutableMap<String, String> {
                        var params = HashMap<String, String>()
                        params["email"] = emailText
                        return params
                    }
                }
                sendRequest(this, request)
            } else {
                emailError.visibility = View.VISIBLE
                sentBox.visibility = View.GONE
            }
        }

        back.setOnClickListener {
            finish()
        }

        backToLogin.setOnClickListener {
            finish()
        }
    }
}
