package com.fast.taqseem

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Handler
import android.os.Looper
import com.android.volley.Request
import com.android.volley.Response
import com.android.volley.toolbox.StringRequest
import org.json.JSONArray
import org.json.JSONObject

var syncing = false
var online = true
var syncStartedAt = 0L
var newFamilies = 0
var newNames = ""
var wasOffline = false
var uploadedRecords = 0
var uploadedPhotos = 0
var syncHandler = Handler(Looper.getMainLooper())
var syncLoop: Runnable? = null

fun startAutoSync(c: Context) {
    if (syncLoop == null) {
        var app = c.applicationContext
        var loop = object : Runnable {
            override fun run() {
                syncNow(app)
                syncHandler.postDelayed(this, 10000)
            }
        }
        syncLoop = loop
        syncHandler.post(loop)
    }
}

fun syncNow(c: Context) {
    var prefs = c.getSharedPreferences("taqseem", Context.MODE_PRIVATE)
    if (syncing || !prefs.getBoolean("loggedIn", false)) {
        return
    }
    syncing = true
    syncStartedAt = System.currentTimeMillis()
    uploadFamilies(c.applicationContext)
}

fun onWifi(c: Context): Boolean {
    var cm = c.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
    var caps = cm.getNetworkCapabilities(cm.activeNetwork)
    return caps != null && caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)
}

fun photosAllowed(c: Context): Boolean {
    var prefs = c.getSharedPreferences("taqseem", Context.MODE_PRIVATE)
    return prefs.getBoolean("photosOnData", true) || onWifi(c)
}

fun addName(names: String, name: String): String {
    if (name.isEmpty() || names.split(",").contains(name)) {
        return names
    }
    if (names.isEmpty()) {
        return name
    }
    return names + "," + name
}

fun stopSync(reached: Boolean) {
    syncing = false
    online = reached
    if (!reached) {
        wasOffline = true
    }
}

fun finishSync(c: Context) {
    var prefs = c.getSharedPreferences("taqseem", Context.MODE_PRIVATE)
    var editor = prefs.edit()
    editor.putLong("lastSync", System.currentTimeMillis())
    editor.commit()
    if (wasOffline && uploadedRecords > 0) {
        var db = MyDBHelper(c)
        db.addLocalNotice(prefs.getInt("driveId", 0), "sync", uploadedRecords.toString() + "," + uploadedPhotos.toString())
        db.close()
    }
    wasOffline = false
    uploadedRecords = 0
    uploadedPhotos = 0
    stopSync(true)
}

fun uploadFamilies(c: Context) {
    var db = MyDBHelper(c)
    var withPhotos = photosAllowed(c)
    var family = db.getPendingFamily(withPhotos)
    db.close()
    if (family == null) {
        uploadHandovers(c)
        return
    }
    var pending: Family = family

    var request = object : StringRequest(
        Request.Method.POST,
        serverUrl(c, "upload_family.php"),
        Response.Listener { response ->
            try {
                var obj = JSONObject(response)
                var sentPhoto = withPhotos && pending.photoUrl.isEmpty() && pending.photo.isNotEmpty()
                if (obj.getInt("status") == 1 && (!sentPhoto || obj.getString("photo_url").isNotEmpty())) {
                    var db2 = MyDBHelper(c)
                    db2.markFamilySynced(pending.uid, obj.getString("photo_url"))
                    db2.close()
                    if (!pending.uploaded) {
                        uploadedRecords = uploadedRecords + 1
                    }
                    if (sentPhoto) {
                        uploadedPhotos = uploadedPhotos + 1
                    }
                    uploadFamilies(c)
                } else {
                    stopSync(true)
                }
            } catch (e: Exception) {
                stopSync(true)
            }
        },
        Response.ErrorListener { error ->
            stopSync(false)
        }
    ) {
        override fun getParams(): MutableMap<String, String> {
            var params = HashMap<String, String>()
            params["uid"] = pending.uid
            params["drive_id"] = pending.driveId.toString()
            params["token"] = pending.token
            params["name"] = pending.name
            params["cnic"] = pending.cnic
            params["phone"] = pending.phone
            params["area"] = pending.area
            params["members"] = pending.members.toString()
            params["needs"] = pending.needs
            params["urgency"] = pending.urgency
            params["added_by"] = pending.addedBy.toString()
            params["created_at"] = pending.createdAt.toString()
            if (withPhotos && pending.photoUrl.isEmpty()) {
                params["photo"] = pending.photo
            } else {
                params["photo"] = ""
            }
            return params
        }
    }
    sendRequest(c, request)
}

fun downloadFamilies(c: Context) {
    var prefs = c.getSharedPreferences("taqseem", Context.MODE_PRIVATE)
    var driveId = prefs.getInt("driveId", 0)
    if (driveId == 0) {
        finishSync(c)
        return
    }

    var request = object : StringRequest(
        Request.Method.POST,
        serverUrl(c, "get_families.php"),
        Response.Listener { response ->
            try {
                var obj = JSONObject(response)
                var list = obj.getJSONArray("families")
                var families = ArrayList<Family>()
                for (i in 0 until list.length()) {
                    var one = list.getJSONObject(i)
                    var family = Family()
                    family.uid = one.getString("uid")
                    family.driveId = driveId
                    family.token = showToken(one.getInt("token"))
                    family.name = one.getString("name")
                    family.cnic = one.getString("cnic")
                    family.phone = one.getString("phone")
                    family.area = one.getString("area")
                    family.members = one.getInt("members")
                    family.needs = one.getString("needs")
                    family.urgency = one.getString("urgency")
                    family.photoUrl = one.getString("photo")
                    family.addedBy = one.getInt("added_by")
                    family.addedByName = one.getString("added_by_name")
                    family.createdAt = one.getLong("created_at")
                    family.uploaded = true
                    families.add(family)
                }
                var db = MyDBHelper(c)
                newFamilies = 0
                newNames = ""
                var userId = prefs.getInt("userId", 0)
                for (family in families) {
                    if (family.addedBy != userId && db.familySynced(family.uid) == -1) {
                        newFamilies = newFamilies + 1
                        newNames = addName(newNames, family.addedByName)
                    }
                }
                db.saveServerFamilies(driveId, families)
                db.close()
                downloadHandovers(c)
            } catch (e: Exception) {
                stopSync(true)
            }
        },
        Response.ErrorListener { error ->
            stopSync(false)
        }
    ) {
        override fun getParams(): MutableMap<String, String> {
            var db = MyDBHelper(c)
            var pendingCount = db.countPending()
            db.close()
            var params = HashMap<String, String>()
            params["drive_id"] = driveId.toString()
            params["user_id"] = prefs.getInt("userId", 0).toString()
            params["pending"] = pendingCount.toString()
            return params
        }
    }
    sendRequest(c, request)
}

fun uploadHandovers(c: Context) {
    var db = MyDBHelper(c)
    var withPhotos = photosAllowed(c)
    var handover = db.getPendingHandover(withPhotos)
    var items = ArrayList<HandoverItem>()
    if (handover != null) {
        items = db.getHandoverItems(handover.uid)
    }
    db.close()
    if (handover == null) {
        downloadFamilies(c)
        return
    }
    var pending: Handover = handover

    var list = JSONArray()
    for (item in items) {
        var obj = JSONObject()
        obj.put("item_id", item.itemId)
        obj.put("qty", item.qty)
        obj.put("reason", item.reason)
        list.put(obj)
    }

    var request = object : StringRequest(
        Request.Method.POST,
        serverUrl(c, "upload_handover.php"),
        Response.Listener { response ->
            try {
                var obj = JSONObject(response)
                var sentPhoto = withPhotos && pending.photoUrl.isEmpty() && pending.photo.isNotEmpty()
                if (obj.getInt("status") == 1 && (!sentPhoto || obj.getString("photo_url").isNotEmpty())) {
                    var db2 = MyDBHelper(c)
                    db2.markHandoverSynced(pending.uid, obj.getString("photo_url"))
                    db2.close()
                    if (!pending.uploaded) {
                        uploadedRecords = uploadedRecords + 1
                    }
                    if (sentPhoto) {
                        uploadedPhotos = uploadedPhotos + 1
                    }
                    uploadHandovers(c)
                } else {
                    stopSync(true)
                }
            } catch (e: Exception) {
                stopSync(true)
            }
        },
        Response.ErrorListener { error ->
            stopSync(false)
        }
    ) {
        override fun getParams(): MutableMap<String, String> {
            var params = HashMap<String, String>()
            params["uid"] = pending.uid
            params["drive_id"] = pending.driveId.toString()
            params["family_uid"] = pending.familyUid
            params["given_by"] = pending.givenBy.toString()
            params["created_at"] = pending.createdAt.toString()
            params["items"] = list.toString()
            if (withPhotos && pending.photoUrl.isEmpty()) {
                params["photo"] = pending.photo
            } else {
                params["photo"] = ""
            }
            return params
        }
    }
    sendRequest(c, request)
}

fun downloadHandovers(c: Context) {
    var prefs = c.getSharedPreferences("taqseem", Context.MODE_PRIVATE)
    var driveId = prefs.getInt("driveId", 0)

    var request = object : StringRequest(
        Request.Method.POST,
        serverUrl(c, "get_handovers.php"),
        Response.Listener { response ->
            try {
                var obj = JSONObject(response)
                var list = obj.getJSONArray("handovers")
                var handovers = ArrayList<Handover>()
                var items = ArrayList<HandoverItem>()
                for (i in 0 until list.length()) {
                    var one = list.getJSONObject(i)
                    var handover = Handover()
                    handover.uid = one.getString("uid")
                    handover.driveId = driveId
                    handover.familyUid = one.getString("family_uid")
                    handover.photoUrl = one.getString("photo")
                    handover.givenBy = one.getInt("given_by")
                    handover.givenByName = one.getString("given_by_name")
                    handover.createdAt = one.getLong("created_at")
                    handover.uploaded = true
                    handovers.add(handover)

                    var given = one.getJSONArray("items")
                    for (j in 0 until given.length()) {
                        var g = given.getJSONObject(j)
                        items.add(HandoverItem(handover.uid, g.getInt("item_id"), g.getInt("qty"), g.getString("reason")))
                    }
                }
                var db = MyDBHelper(c)
                var newHandovers = 0
                var names = newNames
                var userId = prefs.getInt("userId", 0)
                for (handover in handovers) {
                    if (handover.givenBy != userId && db.handoverSynced(handover.uid) == -1) {
                        newHandovers = newHandovers + 1
                        names = addName(names, handover.givenByName)
                    }
                }
                db.saveServerHandovers(driveId, handovers, items)
                db.close()

                if (newFamilies + newHandovers > 0) {
                    var editor = prefs.edit()
                    editor.putInt("downFamilies", newFamilies)
                    editor.putInt("downHandovers", newHandovers)
                    editor.putString("downNames", names)
                    editor.putLong("downTime", System.currentTimeMillis())
                    editor.commit()
                }
                downloadDuplicates(c)
            } catch (e: Exception) {
                stopSync(true)
            }
        },
        Response.ErrorListener { error ->
            stopSync(false)
        }
    ) {
        override fun getParams(): MutableMap<String, String> {
            var params = HashMap<String, String>()
            params["drive_id"] = driveId.toString()
            return params
        }
    }
    sendRequest(c, request)
}

fun downloadDuplicates(c: Context) {
    var prefs = c.getSharedPreferences("taqseem", Context.MODE_PRIVATE)
    var driveId = prefs.getInt("driveId", 0)

    var request = object : StringRequest(
        Request.Method.POST,
        serverUrl(c, "get_duplicates.php"),
        Response.Listener { response ->
            try {
                var obj = JSONObject(response)
                var list = obj.getJSONArray("duplicates")
                var duplicates = ArrayList<Duplicate>()
                for (i in 0 until list.length()) {
                    var one = list.getJSONObject(i)
                    duplicates.add(Duplicate(one.getInt("id"), driveId, one.getString("family_a"), one.getString("family_b"), one.getString("status"), one.getLong("created_at")))
                }
                var db = MyDBHelper(c)
                db.saveDuplicates(driveId, duplicates)
                db.close()
                downloadMembers(c)
            } catch (e: Exception) {
                stopSync(true)
            }
        },
        Response.ErrorListener { error ->
            stopSync(false)
        }
    ) {
        override fun getParams(): MutableMap<String, String> {
            var params = HashMap<String, String>()
            params["drive_id"] = driveId.toString()
            return params
        }
    }
    sendRequest(c, request)
}

fun downloadMembers(c: Context) {
    var prefs = c.getSharedPreferences("taqseem", Context.MODE_PRIVATE)
    var driveId = prefs.getInt("driveId", 0)

    var request = object : StringRequest(
        Request.Method.POST,
        serverUrl(c, "get_members.php"),
        Response.Listener { response ->
            try {
                var obj = JSONObject(response)
                var list = obj.getJSONArray("members")
                var members = ArrayList<Volunteer>()
                for (i in 0 until list.length()) {
                    var one = list.getJSONObject(i)
                    var member = Volunteer()
                    member.userId = one.getInt("user_id")
                    member.name = one.getString("name")
                    member.coordinator = one.getInt("coordinator") == 1
                    member.notUploaded = one.getInt("pending")
                    member.lastSync = one.getLong("last_sync")
                    members.add(member)
                }
                var db = MyDBHelper(c)
                db.saveMembers(driveId, members)
                db.close()
                downloadNotices(c)
            } catch (e: Exception) {
                stopSync(true)
            }
        },
        Response.ErrorListener { error ->
            stopSync(false)
        }
    ) {
        override fun getParams(): MutableMap<String, String> {
            var params = HashMap<String, String>()
            params["drive_id"] = driveId.toString()
            return params
        }
    }
    sendRequest(c, request)
}

fun downloadNotices(c: Context) {
    var prefs = c.getSharedPreferences("taqseem", Context.MODE_PRIVATE)
    var driveId = prefs.getInt("driveId", 0)

    var request = object : StringRequest(
        Request.Method.POST,
        serverUrl(c, "get_notifications.php"),
        Response.Listener { response ->
            try {
                var obj = JSONObject(response)
                var list = obj.getJSONArray("notifications")
                var notices = ArrayList<Notice>()
                for (i in 0 until list.length()) {
                    var one = list.getJSONObject(i)
                    notices.add(Notice(one.getInt("id"), driveId, one.getString("type"), one.getString("ref"), one.getString("text"), one.getString("from_name"), one.getLong("created_at"), false))
                }
                var db = MyDBHelper(c)
                db.saveNotices(driveId, notices)
                db.close()
                checkTokens(c)
            } catch (e: Exception) {
                stopSync(true)
            }
        },
        Response.ErrorListener { error ->
            stopSync(false)
        }
    ) {
        override fun getParams(): MutableMap<String, String> {
            var params = HashMap<String, String>()
            params["drive_id"] = driveId.toString()
            params["user_id"] = prefs.getInt("userId", 0).toString()
            return params
        }
    }
    sendRequest(c, request)
}

fun checkTokens(c: Context) {
    var prefs = c.getSharedPreferences("taqseem", Context.MODE_PRIVATE)
    var driveId = prefs.getInt("driveId", 0)
    var db = MyDBHelper(c)
    var drive = db.getDrive(driveId)
    var next = 0
    if (drive != null) {
        next = db.nextToken(driveId, drive.tokenStart, drive.tokenEnd)
    }
    db.close()
    if (drive == null || drive.tokenStart == 0 || drive.tokenEnd - next >= 10) {
        finishSync(c)
        return
    }

    var request = object : StringRequest(
        Request.Method.POST,
        serverUrl(c, "new_block.php"),
        Response.Listener { response ->
            try {
                var obj = JSONObject(response)
                if (obj.getInt("status") == 1) {
                    var db2 = MyDBHelper(c)
                    db2.updateTokens(driveId, obj.getInt("token_start"), obj.getInt("token_end"))
                    db2.close()
                }
            } catch (e: Exception) {
            }
            finishSync(c)
        },
        Response.ErrorListener { error ->
            stopSync(false)
        }
    ) {
        override fun getParams(): MutableMap<String, String> {
            var params = HashMap<String, String>()
            params["drive_id"] = driveId.toString()
            params["user_id"] = prefs.getInt("userId", 0).toString()
            return params
        }
    }
    sendRequest(c, request)
}
