package com.fast.taqseem

import android.content.Context
import java.text.SimpleDateFormat
import java.util.Locale

fun dateMillis(date: String): Long {
    try {
        var format = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        var d = format.parse(date)
        if (d != null) {
            return d.time
        }
    } catch (e: Exception) {
    }
    return 0
}

fun showDate(c: Context, date: String): String {
    var millis = dateMillis(date)
    if (millis == 0L) {
        return date
    }
    var format = SimpleDateFormat("d MMM yyyy", c.resources.configuration.locales.get(0))
    return format.format(millis)
}

fun showShortDate(c: Context, date: String): String {
    var millis = dateMillis(date)
    if (millis == 0L) {
        return date
    }
    var format = SimpleDateFormat("d MMM", c.resources.configuration.locales.get(0))
    return format.format(millis)
}

fun today(): String {
    var format = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    return format.format(System.currentTimeMillis())
}

fun daysBetween(from: String, to: String): Int {
    var days = (dateMillis(to) - dateMillis(from)) / 86400000.0
    return Math.round(days).toInt()
}

fun driveState(drive: Drive): String {
    var now = today()
    if (now < drive.starts) {
        return "upcoming"
    } else if (now > drive.ends) {
        return "completed"
    }
    return "active"
}

fun showTime(c: Context, millis: Long): String {
    var format = SimpleDateFormat("d MMM, HH:mm", c.resources.configuration.locales.get(0))
    return format.format(millis)
}

fun showClock(c: Context, millis: Long): String {
    var format = SimpleDateFormat("HH:mm", c.resources.configuration.locales.get(0))
    return format.format(millis)
}

fun dateOf(millis: Long): String {
    var format = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    return format.format(millis)
}
