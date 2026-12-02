package com.fast.taqseem

import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.RelativeLayout
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class DashboardActivity : AppCompatActivity() {

    lateinit var db: MyDBHelper
    var items = ArrayList<Item>()
    var given = ArrayList<Int>()
    lateinit var stockAdapter: StockAdapter

    var notifyLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted: Boolean ->
    }

    var handler = Handler(Looper.getMainLooper())
    var refresh = object : Runnable {
        override fun run() {
            reload()
            handler.postDelayed(this, 5000)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_dashboard)

        startAutoSync(this)
        uploadFcmToken(this)
        db = MyDBHelper(this)

        if (Build.VERSION.SDK_INT >= 33) {
            if (ContextCompat.checkSelfPermission(this, android.Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                notifyLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
            }
        }

        var navFamilies = findViewById<LinearLayout>(R.id.navFamilies)
        var bell = findViewById<RelativeLayout>(R.id.bell)
        var navMore = findViewById<LinearLayout>(R.id.navMore)
        var navHandover = findViewById<LinearLayout>(R.id.navHandover)
        var liveChip = findViewById<LinearLayout>(R.id.liveChip)
        var duplicatesRow = findViewById<LinearLayout>(R.id.duplicatesRow)
        var stockList = findViewById<RecyclerView>(R.id.stockList)
        var cards = arrayOf(
            findViewById<LinearLayout>(R.id.registeredCard),
            findViewById<LinearLayout>(R.id.servedCard),
            findViewById<LinearLayout>(R.id.waitingCard),
            findViewById<LinearLayout>(R.id.urgentCard),
            findViewById<LinearLayout>(R.id.urgentRow)
        )
        var filters = arrayOf(0, 0, 2, 1, 1)

        stockAdapter = StockAdapter(items, given, this)
        stockList.layoutManager = LinearLayoutManager(this)
        stockList.adapter = stockAdapter

        navFamilies.setOnClickListener {
            var intent = Intent(this, FamiliesActivity::class.java)
            startActivity(intent)
        }

        for (i in 0..4) {
            cards[i].setOnClickListener {
                var intent = Intent(this, FamiliesActivity::class.java)
                intent.putExtra("filter", filters[i])
                startActivity(intent)
            }
        }

        navMore.setOnClickListener {
            var intent = Intent(this, SettingsActivity::class.java)
            startActivity(intent)
        }

        navHandover.setOnClickListener {
            var intent = Intent(this, HandoutActivity::class.java)
            startActivity(intent)
        }

        liveChip.setOnClickListener {
            var intent = Intent(this, SyncActivity::class.java)
            startActivity(intent)
        }

        duplicatesRow.setOnClickListener {
            var intent = Intent(this, DuplicateActivity::class.java)
            startActivity(intent)
        }

        bell.setOnClickListener {
            var intent = Intent(this, NotificationsActivity::class.java)
            startActivity(intent)
        }
    }

    override fun onResume() {
        super.onResume()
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
        if (db.countUnseen(driveId) > 0) {
            findViewById<View>(R.id.bellDot).visibility = View.VISIBLE
        } else {
            findViewById<View>(R.id.bellDot).visibility = View.INVISIBLE
        }

        var drive = db.getDrive(driveId)
        if (drive != null) {
            findViewById<TextView>(R.id.dashDriveName).text = drive.name
            findViewById<TextView>(R.id.dashDriveInfo).text = getString(R.string.drive_short, drive.area, driveDayText(this, drive))
        }

        var families = db.getFamilies(driveId)
        var served = 0
        var waiting = 0
        var urgent = 0
        var newUrgent = 0
        var hourAgo = System.currentTimeMillis() - 3600000
        for (family in families) {
            if (family.status == "served") {
                served = served + 1
            } else if (family.status == "waiting") {
                waiting = waiting + 1
            }
            if (family.urgency != "normal") {
                urgent = urgent + 1
                if (family.createdAt > hourAgo) {
                    newUrgent = newUrgent + 1
                }
            }
        }

        var percent = 0
        if (families.size > 0) {
            percent = served * 100 / families.size
        }
        findViewById<TextView>(R.id.percentText).text = getString(R.string.percent, percent)
        var headerFill = findViewById<View>(R.id.headerFill)
        var headerRest = findViewById<View>(R.id.headerRest)
        var fillParams = headerFill.layoutParams as LinearLayout.LayoutParams
        fillParams.weight = percent.toFloat()
        headerFill.layoutParams = fillParams
        var restParams = headerRest.layoutParams as LinearLayout.LayoutParams
        restParams.weight = (100 - percent).toFloat()
        headerRest.layoutParams = restParams

        findViewById<TextView>(R.id.countRegistered).text = families.size.toString()
        findViewById<TextView>(R.id.countServed).text = served.toString()
        findViewById<TextView>(R.id.countWaiting).text = waiting.toString()
        findViewById<TextView>(R.id.countUrgent).text = urgent.toString()

        var liveChip = findViewById<LinearLayout>(R.id.liveChip)
        var liveIcon = findViewById<ImageView>(R.id.liveIcon)
        var liveText = findViewById<TextView>(R.id.liveText)
        var lastSync = prefs.getLong("lastSync", 0)
        var time = getString(R.string.not_synced)
        if (lastSync > 0) {
            time = showClock(this, lastSync)
        }
        if (online) {
            liveText.text = getString(R.string.live_at, time)
            liveText.setTextColor(getColor(R.color.success))
            liveIcon.setImageResource(R.drawable.ic_cloud_check)
            liveIcon.imageTintList = getColorStateList(R.color.success)
            liveChip.backgroundTintList = getColorStateList(R.color.success_soft)
        } else {
            liveText.text = getString(R.string.offline_at, time)
            liveText.setTextColor(getColor(R.color.amber))
            liveIcon.setImageResource(R.drawable.ic_cloud_off)
            liveIcon.imageTintList = getColorStateList(R.color.amber)
            liveChip.backgroundTintList = getColorStateList(R.color.amber_soft)
        }

        var duplicates = db.countDuplicates(driveId)
        var duplicatesRow = findViewById<LinearLayout>(R.id.duplicatesRow)
        var urgentRow = findViewById<LinearLayout>(R.id.urgentRow)
        if (duplicates == 1) {
            findViewById<TextView>(R.id.dupText).text = getString(R.string.one_dup)
        } else {
            findViewById<TextView>(R.id.dupText).text = getString(R.string.dup_count, duplicates)
        }
        if (newUrgent == 1) {
            findViewById<TextView>(R.id.urgentText).text = getString(R.string.one_urgent)
        } else {
            findViewById<TextView>(R.id.urgentText).text = getString(R.string.urgent_count, newUrgent)
        }
        if (duplicates > 0) {
            duplicatesRow.visibility = View.VISIBLE
        } else {
            duplicatesRow.visibility = View.GONE
        }
        if (newUrgent > 0) {
            urgentRow.visibility = View.VISIBLE
        } else {
            urgentRow.visibility = View.GONE
        }
        if (duplicates > 0 && newUrgent > 0) {
            findViewById<View>(R.id.alertsDivider).visibility = View.VISIBLE
        } else {
            findViewById<View>(R.id.alertsDivider).visibility = View.GONE
        }
        if (duplicates > 0 || newUrgent > 0) {
            findViewById<LinearLayout>(R.id.alertsCard).visibility = View.VISIBLE
        } else {
            findViewById<LinearLayout>(R.id.alertsCard).visibility = View.GONE
        }

        items.clear()
        given.clear()
        for (item in db.getItems(driveId)) {
            items.add(item)
            given.add(db.handedOut(driveId, item.id))
        }
        stockAdapter.familyCount = families.size
        stockAdapter.notifyDataSetChanged()
    }
}
