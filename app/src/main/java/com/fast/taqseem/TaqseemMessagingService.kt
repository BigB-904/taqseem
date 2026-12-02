package com.fast.taqseem

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

class TaqseemMessagingService : FirebaseMessagingService() {

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        saveFcmToken(applicationContext, token)
    }

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)
        var app = applicationContext
        syncHandler.post {
            syncNow(app)
        }

        var prefs = getSharedPreferences("taqseem", MODE_PRIVATE)
        if (!prefs.getBoolean("loggedIn", false) || !prefs.getBoolean("notificationsOn", true)) {
            return
        }

        var type = message.data["type"].toString()
        var text = message.data["text"].toString()
        var title = ""
        var body = ""
        if (type == "urgent") {
            title = getString(R.string.notif_urgent_title)
            var members = message.data["members"].toString().toIntOrNull()
            if (members == null) {
                members = 0
            }
            body = getString(R.string.notif_urgent_text, message.data["name"].toString(), members, message.data["by"].toString(), message.data["area"].toString())
        } else if (type == "duplicate") {
            title = getString(R.string.notif_dup_title)
            var parts = text.split("|")
            if (parts.size == 3) {
                body = getString(R.string.notif_dup_text, parts[0], showToken(parts[1].toInt()), showToken(parts[2].toInt()))
            }
        } else if (type == "announcement") {
            title = getString(R.string.ann_from, message.data["by"].toString())
            body = text
        } else {
            return
        }

        var manager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= 26) {
            var channel = NotificationChannel("taqseem", getString(R.string.channel_name), NotificationManager.IMPORTANCE_HIGH)
            manager.createNotificationChannel(channel)
        }

        var intent = Intent(this, NotificationsActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
        var pendingIntent = PendingIntent.getActivity(this, 0, intent, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)

        var builder = NotificationCompat.Builder(this, "taqseem")
        builder.setSmallIcon(R.drawable.ic_logo)
        builder.setContentTitle(title)
        builder.setContentText(body)
        builder.setStyle(NotificationCompat.BigTextStyle().bigText(body))
        builder.setAutoCancel(true)
        builder.setPriority(NotificationCompat.PRIORITY_HIGH)
        builder.setContentIntent(pendingIntent)
        manager.notify(System.currentTimeMillis().toInt(), builder.build())
    }
}
