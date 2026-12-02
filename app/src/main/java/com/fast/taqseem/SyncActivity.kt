package com.fast.taqseem

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.Switch
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class SyncActivity : AppCompatActivity() {

    lateinit var db: MyDBHelper
    var rows = ArrayList<RecentRow>()
    lateinit var adapter: QueueAdapter

    var handler = Handler(Looper.getMainLooper())
    var refresh = object : Runnable {
        override fun run() {
            reload()
            handler.postDelayed(this, 2000)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_sync)

        db = MyDBHelper(this)

        var back = findViewById<ImageView>(R.id.back)
        var photosSwitch = findViewById<Switch>(R.id.photosSwitch)
        var queueList = findViewById<RecyclerView>(R.id.queueList)

        adapter = QueueAdapter(rows, this)
        queueList.layoutManager = LinearLayoutManager(this)
        queueList.adapter = adapter

        var prefs = getSharedPreferences("taqseem", MODE_PRIVATE)
        photosSwitch.isChecked = prefs.getBoolean("photosOnData", true)

        photosSwitch.setOnClickListener {
            var editor = prefs.edit()
            editor.putBoolean("photosOnData", photosSwitch.isChecked)
            editor.commit()
            syncNow(this)
        }

        back.setOnClickListener {
            finish()
        }
    }

    override fun onResume() {
        super.onResume()
        syncNow(this)
        handler.post(refresh)
    }

    override fun onPause() {
        handler.removeCallbacks(refresh)
        super.onPause()
    }

    override fun onDestroy() {
        db.close()
        super.onDestroy()
    }

    fun reload() {
        var prefs = getSharedPreferences("taqseem", MODE_PRIVATE)
        var driveId = prefs.getInt("driveId", 0)
        var userId = prefs.getInt("userId", 0)
        var allowed = photosAllowed(this)

        var families = db.getFamilies(driveId)
        var waitingPhotos = db.photoWaitingUids()
        var total = 0
        var done = 0
        var waiting = ArrayList<RecentRow>()
        var uploaded = ArrayList<RecentRow>()

        for (family in families) {
            if (family.addedBy == userId) {
                total = total + 1
                var sub = getString(R.string.queue_with_photo, family.token)
                if (waitingPhotos.contains(family.uid) && !allowed) {
                    sub = getString(R.string.queue_photo_wifi, family.token)
                }
                if (family.uploaded && !waitingPhotos.contains(family.uid)) {
                    done = done + 1
                    uploaded.add(RecentRow(getString(R.string.queue_family, family.name), sub, family.createdAt, true, family.uid, false))
                } else {
                    waiting.add(RecentRow(getString(R.string.queue_family, family.name), sub, family.createdAt, false, family.uid, false))
                }
            }
        }

        for (handover in db.getDriveHandovers(driveId)) {
            if (handover.givenBy == userId) {
                total = total + 1
                var name = ""
                var token = ""
                for (family in families) {
                    if (family.uid == handover.familyUid) {
                        name = family.name
                        token = family.token
                    }
                }
                var sub = getString(R.string.queue_with_photo, token)
                if (waitingPhotos.contains(handover.uid) && !allowed) {
                    sub = getString(R.string.queue_photo_wifi, token)
                }
                if (handover.uploaded && !waitingPhotos.contains(handover.uid)) {
                    done = done + 1
                    uploaded.add(RecentRow(getString(R.string.queue_handover, name), sub, handover.createdAt, true, handover.familyUid, true))
                } else {
                    waiting.add(RecentRow(getString(R.string.queue_handover, name), sub, handover.createdAt, false, handover.familyUid, true))
                }
            }
        }

        rows.clear()
        while (waiting.size > 0) {
            var oldest = 0
            for (i in 0 until waiting.size) {
                if (waiting[i].time < waiting[oldest].time) {
                    oldest = i
                }
            }
            rows.add(waiting[oldest])
            waiting.removeAt(oldest)
        }
        var pendingRows = rows.size
        var shown = 0
        while (shown < 3 && uploaded.size > 0) {
            var newest = 0
            for (i in 0 until uploaded.size) {
                if (uploaded[i].time > uploaded[newest].time) {
                    newest = i
                }
            }
            rows.add(uploaded[newest])
            uploaded.removeAt(newest)
            shown = shown + 1
        }
        adapter.uploadingFirst = syncing && online && pendingRows > 0
        adapter.notifyDataSetChanged()

        var noQueue = findViewById<TextView>(R.id.noQueue)
        if (rows.size == 0) {
            noQueue.visibility = View.VISIBLE
        } else {
            noQueue.visibility = View.GONE
        }

        var statusIcon = findViewById<ImageView>(R.id.statusIcon)
        var statusTitle = findViewById<TextView>(R.id.statusTitle)
        var statusSub = findViewById<TextView>(R.id.statusSub)
        if (!online) {
            statusIcon.setImageResource(R.drawable.ic_wifi_off)
            statusTitle.text = getString(R.string.you_offline)
            statusSub.text = getString(R.string.offline_sub)
        } else if (pendingRows > 0) {
            statusIcon.setImageResource(R.drawable.ic_retake)
            statusTitle.text = getString(R.string.back_online)
            statusSub.text = getString(R.string.started_at, showClock(this, syncStartedAt))
        } else {
            statusIcon.setImageResource(R.drawable.ic_check_circle)
            statusTitle.text = getString(R.string.all_uploaded)
            var lastSync = prefs.getLong("lastSync", 0)
            if (lastSync > 0) {
                statusSub.text = getString(R.string.last_sync_at, showClock(this, lastSync))
            } else {
                statusSub.text = getString(R.string.not_synced)
            }
        }

        var headerFill = findViewById<View>(R.id.headerFill)
        var headerRest = findViewById<View>(R.id.headerRest)
        var fillParams = headerFill.layoutParams as LinearLayout.LayoutParams
        var restParams = headerRest.layoutParams as LinearLayout.LayoutParams
        if (total == 0) {
            fillParams.weight = 0f
            restParams.weight = 1f
        } else {
            fillParams.weight = done.toFloat()
            restParams.weight = (total - done).toFloat()
        }
        headerFill.layoutParams = fillParams
        headerRest.layoutParams = restParams

        findViewById<TextView>(R.id.recordsText).text = getString(R.string.records_uploaded, done, total)
        var bytes = db.photoWaitingBytes()
        if (bytes > 0) {
            var kb = bytes / 1024
            if (kb == 0) {
                kb = 1
            }
            findViewById<TextView>(R.id.sizeText).text = getString(R.string.photos_waiting, kb)
        } else {
            findViewById<TextView>(R.id.sizeText).text = getString(R.string.no_photos_waiting)
        }

        var downTitle = findViewById<TextView>(R.id.downTitle)
        var downSub = findViewById<TextView>(R.id.downSub)
        var downTime = prefs.getLong("downTime", 0)
        if (downTime == 0L) {
            downTitle.text = getString(R.string.nothing_new)
            downSub.visibility = View.GONE
        } else {
            downTitle.text = getString(R.string.down_title, prefs.getInt("downFamilies", 0), prefs.getInt("downHandovers", 0))
            var names = prefs.getString("downNames", "").toString().replace(",", getString(R.string.list_separator))
            downSub.text = getString(R.string.down_sub, names, showClock(this, downTime))
            downSub.visibility = View.VISIBLE
        }

        var drive = db.getDrive(driveId)
        if (drive != null) {
            findViewById<TextView>(R.id.syncDriveName).text = drive.name
        }
    }
}
