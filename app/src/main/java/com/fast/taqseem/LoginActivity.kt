package com.fast.taqseem

import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.text.method.PasswordTransformationMethod
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.content.ContextCompat
import androidx.core.os.LocaleListCompat
import com.android.volley.Request
import com.android.volley.Response
import com.android.volley.toolbox.StringRequest
import org.json.JSONObject

class LoginActivity : AppCompatActivity() {

    var permissionLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted: Boolean ->
        if (!isGranted) {
            Toast.makeText(this, getString(R.string.local_network_needed), Toast.LENGTH_LONG).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        if (Build.VERSION.SDK_INT >= 37) {
            if (ContextCompat.checkSelfPermission(this, android.Manifest.permission.ACCESS_LOCAL_NETWORK) != PackageManager.PERMISSION_GRANTED) {
                permissionLauncher.launch(android.Manifest.permission.ACCESS_LOCAL_NETWORK)
            }
        }

        var prefs = getSharedPreferences("taqseem", MODE_PRIVATE)
        var lang = getString(R.string.current_lang)

        var langEn = findViewById<TextView>(R.id.langEn)
        var langUr = findViewById<TextView>(R.id.langUr)
        var email = findViewById<EditText>(R.id.email)
        var password = findViewById<EditText>(R.id.password)
        var eye = findViewById<ImageView>(R.id.eye)
        var emailError = findViewById<TextView>(R.id.emailError)
        var passwordError = findViewById<TextView>(R.id.passwordError)
        var loginBtn = findViewById<TextView>(R.id.loginBtn)
        var forgotPassword = findViewById<TextView>(R.id.forgotPassword)
        var createAccount = findViewById<TextView>(R.id.createAccount)

        if (lang == "ur") {
            langEn.setBackgroundResource(0)
            langEn.setTextColor(getColor(R.color.text_muted))
            langUr.setBackgroundResource(R.drawable.bg_pill)
            langUr.setTextColor(getColor(R.color.text_dark))
        }

        langEn.setOnClickListener {
            if (lang != "en") {
                AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags("en"))
            }
        }

        langUr.setOnClickListener {
            if (lang != "ur") {
                AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags("ur"))
            }
        }

        var showPassword = false
        eye.setOnClickListener {
            if (showPassword) {
                password.transformationMethod = PasswordTransformationMethod.getInstance()
                eye.setImageResource(R.drawable.ic_eye_off)
                showPassword = false
            } else {
                password.transformationMethod = null
                eye.setImageResource(R.drawable.ic_eye)
                showPassword = true
            }
            password.setSelection(password.text.length)
        }

        loginBtn.setOnClickListener {
            var emailText = email.text.toString().trim()
            var passwordText = password.text.toString()
            var ok = true

            if (emailText.isEmpty() || !emailText.contains("@") || !emailText.contains(".")) {
                emailError.visibility = View.VISIBLE
                ok = false
            } else {
                emailError.visibility = View.GONE
            }

            if (passwordText.isEmpty()) {
                passwordError.text = getString(R.string.error_password_empty)
                passwordError.visibility = View.VISIBLE
                ok = false
            } else {
                passwordError.visibility = View.GONE
            }

            if (ok) {
                loginBtn.isEnabled = false
                loginBtn.text = getString(R.string.please_wait)

                var request = object : StringRequest(
                    Request.Method.POST,
                    serverUrl(this, "login.php"),
                    Response.Listener { response ->
                        loginBtn.isEnabled = true
                        loginBtn.text = getString(R.string.log_in)
                        try {
                            var obj = JSONObject(response)
                            if (obj.getInt("status") == 1) {
                                var role = obj.getString("role")
                                var editor = prefs.edit()
                                editor.putInt("userId", obj.getInt("id"))
                                editor.putString("name", obj.getString("name"))
                                editor.putString("email", obj.getString("email"))
                                editor.putString("role", role)
                                editor.putBoolean("driveJoined", false)
                                editor.commit()

                                if (role == "volunteer") {
                                    var driveCode = obj.getString("drive_code")
                                    if (driveCode.isNotEmpty()) {
                                        loginBtn.isEnabled = false
                                        loginBtn.text = getString(R.string.please_wait)
                                        restoreDrive(driveCode, loginBtn)
                                    } else {
                                        var intent = Intent(this, JoinDriveActivity::class.java)
                                        startActivity(intent)
                                    }
                                } else {
                                    editor.putBoolean("loggedIn", true)
                                    editor.commit()

                                    var intent = Intent(this, MyDrivesActivity::class.java)
                                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                                    startActivity(intent)
                                }
                            } else {
                                passwordError.text = getString(R.string.error_login)
                                passwordError.visibility = View.VISIBLE
                            }
                        } catch (e: Exception) {
                            Toast.makeText(this, getString(R.string.error_server), Toast.LENGTH_LONG).show()
                        }
                    },
                    Response.ErrorListener { error ->
                        loginBtn.isEnabled = true
                        loginBtn.text = getString(R.string.log_in)
                        Toast.makeText(this, getString(R.string.error_server), Toast.LENGTH_LONG).show()
                    }
                ) {
                    override fun getParams(): MutableMap<String, String> {
                        var params = HashMap<String, String>()
                        params["email"] = emailText
                        params["password"] = passwordText
                        return params
                    }
                }
                sendRequest(this, request)
            }
        }

        forgotPassword.setOnClickListener {
            var intent = Intent(this, ForgotPasswordActivity::class.java)
            startActivity(intent)
        }

        createAccount.setOnClickListener {
            var intent = Intent(this, SignupActivity::class.java)
            startActivity(intent)
        }
    }

    fun restoreDrive(code: String, loginBtn: TextView) {
        var prefs = getSharedPreferences("taqseem", MODE_PRIVATE)
        var request = object : StringRequest(
            Request.Method.POST,
            serverUrl(this, "join_drive.php"),
            Response.Listener { response ->
                loginBtn.isEnabled = true
                loginBtn.text = getString(R.string.log_in)
                var joined = false
                try {
                    var obj = JSONObject(response)
                    if (obj.getInt("status") == 1) {
                        var db = MyDBHelper(this)
                        var drive = saveDriveJson(db, obj)
                        db.close()

                        var editor = prefs.edit()
                        editor.putInt("driveId", drive.id)
                        editor.putString("driveCode", drive.code)
                        editor.putString("driveName", drive.name)
                        editor.putBoolean("driveJoined", true)
                        editor.putBoolean("loggedIn", true)
                        editor.commit()
                        joined = true

                        var intent = Intent(this, VolunteerHomeActivity::class.java)
                        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                        startActivity(intent)
                    }
                } catch (e: Exception) {
                }
                if (!joined) {
                    var intent = Intent(this, JoinDriveActivity::class.java)
                    startActivity(intent)
                }
            },
            Response.ErrorListener { error ->
                loginBtn.isEnabled = true
                loginBtn.text = getString(R.string.log_in)
                var intent = Intent(this, JoinDriveActivity::class.java)
                startActivity(intent)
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
