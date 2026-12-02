package com.fast.taqseem

import android.content.Context
import com.android.volley.DefaultRetryPolicy
import com.android.volley.RequestQueue
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley

var queue: RequestQueue? = null

fun serverUrl(c: Context, page: String): String {
    return "http://" + c.getString(R.string.server_ip) + "/taqseem/" + page
}

fun sendRequest(c: Context, request: StringRequest) {
    if (queue == null) {
        queue = Volley.newRequestQueue(c.applicationContext)
    }
    request.setRetryPolicy(DefaultRetryPolicy(15000, 0, 1f))
    queue!!.add(request)
}
