package com.fast.taqseem

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity

fun goHome(activity: AppCompatActivity) {
    var prefs = activity.getSharedPreferences("taqseem", AppCompatActivity.MODE_PRIVATE)
    if (prefs.getString("role", "volunteer") == "coordinator") {
        var drives = Intent(activity, MyDrivesActivity::class.java)
        drives.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        activity.startActivity(drives)

        var dashboard = Intent(activity, DashboardActivity::class.java)
        dashboard.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        activity.startActivity(dashboard)
    } else {
        var home = Intent(activity, VolunteerHomeActivity::class.java)
        home.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        activity.startActivity(home)
    }
}

fun openTab(activity: AppCompatActivity, intent: Intent) {
    goHome(activity)
    activity.startActivity(intent)
    activity.finish()
}
