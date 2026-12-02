package com.fast.taqseem

import android.content.Context
import com.android.volley.Request
import com.android.volley.Response
import com.android.volley.toolbox.StringRequest
import com.google.firebase.messaging.FirebaseMessaging

fun uploadFcmToken(c: Context) {
    var app = c.applicationContext
    FirebaseMessaging.getInstance().token.addOnSuccessListener { token ->
        saveFcmToken(app, token)
    }
}

fun saveFcmToken(c: Context, token: String) {
    var prefs = c.getSharedPreferences("taqseem", Context.MODE_PRIVATE)
    var userId = prefs.getInt("userId", 0)
    if (!prefs.getBoolean("loggedIn", false) || userId == 0) {
        return
    }

    var request = object : StringRequest(
        Request.Method.POST,
        serverUrl(c, "save_token.php"),
        Response.Listener { response ->
        },
        Response.ErrorListener { error ->
        }
    ) {
        override fun getParams(): MutableMap<String, String> {
            var params = HashMap<String, String>()
            params["user_id"] = userId.toString()
            params["token"] = token
            return params
        }
    }
    sendRequest(c, request)
}
