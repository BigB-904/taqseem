package com.fast.taqseem

import android.content.Context
import android.widget.TextView
import org.json.JSONObject

data class Drive(
    var id: Int = 0,
    var code: String = "",
    var name: String = "",
    var area: String = "",
    var starts: String = "",
    var ends: String = "",
    var organisation: String = "",
    var notes: String = "",
    var coordinatorId: Int = 0,
    var coordinatorName: String = "",
    var families: Int = 0,
    var served: Int = 0,
    var volunteers: Int = 0,
    var names: String = "",
    var tokenStart: Int = 0,
    var tokenEnd: Int = 0
)

fun showCode(code: String): String {
    if (code.length == 6) {
        return code.substring(0, 3) + "-" + code.substring(3)
    }
    return code
}

fun initials(name: String): String {
    var words = name.trim().split(" ")
    var text = ""
    for (word in words) {
        if (word.isNotEmpty() && text.length < 2) {
            text = text + word.substring(0, 1)
        }
    }
    return text.uppercase()
}

fun saveDriveJson(db: MyDBHelper, obj: JSONObject): Drive {
    var drive = Drive()
    drive.id = obj.getInt("id")
    drive.code = obj.getString("code")
    drive.name = obj.getString("name")
    drive.area = obj.getString("area")
    drive.starts = obj.getString("starts")
    drive.ends = obj.getString("ends")
    drive.organisation = obj.getString("organisation")
    drive.notes = obj.getString("notes")
    drive.coordinatorId = obj.getInt("coordinator_id")
    drive.coordinatorName = obj.getString("coordinator_name")
    drive.families = obj.getInt("families")
    drive.served = obj.getInt("served")
    drive.volunteers = obj.getInt("volunteers")
    drive.tokenStart = obj.getInt("token_start")
    drive.tokenEnd = obj.getInt("token_end")

    var names = obj.getJSONArray("names")
    for (i in 0 until names.length()) {
        if (i > 0) {
            drive.names = drive.names + ","
        }
        drive.names = drive.names + names.getString(i)
    }

    var items = ArrayList<Item>()
    var list = obj.getJSONArray("items")
    for (i in 0 until list.length()) {
        var one = list.getJSONObject(i)
        items.add(Item(one.getInt("id"), drive.id, one.getString("name"), one.getInt("per_family"), one.getInt("stock")))
    }

    db.saveDrive(drive)
    db.saveItems(drive.id, items)
    return drive
}

fun showDriveChip(c: Context, chip: TextView, drive: Drive) {
    var state = driveState(drive)
    if (state == "upcoming") {
        chip.text = c.getString(R.string.starts_on, showShortDate(c, drive.starts))
        chip.setTextColor(c.getColor(R.color.blue))
        chip.backgroundTintList = c.getColorStateList(R.color.blue_soft)
    } else if (state == "completed") {
        chip.text = c.getString(R.string.completed)
        chip.setTextColor(c.getColor(R.color.text_gray))
        chip.backgroundTintList = c.getColorStateList(R.color.border)
    } else {
        chip.text = c.getString(R.string.active)
        chip.setTextColor(c.getColor(R.color.success))
        chip.backgroundTintList = c.getColorStateList(R.color.success_soft)
    }
}

fun driveDayText(c: Context, drive: Drive): String {
    var state = driveState(drive)
    if (state == "upcoming") {
        return c.getString(R.string.starts_on, showShortDate(c, drive.starts))
    } else if (state == "completed") {
        return c.getString(R.string.ended_on, showShortDate(c, drive.ends))
    }
    return c.getString(R.string.day_of, daysBetween(drive.starts, today()) + 1, daysBetween(drive.starts, drive.ends) + 1)
}
