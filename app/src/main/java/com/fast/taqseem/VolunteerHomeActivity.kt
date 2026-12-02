package com.fast.taqseem

import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.LinearLayout
import android.widget.RelativeLayout
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class VolunteerHomeActivity : AppCompatActivity() {

    lateinit var db: MyDBHelper
    var recent = ArrayList<RecentRow>()
    lateinit var adapter: RecentAdapter
    lateinit var homeDriveName: TextView
    lateinit var homeDriveInfo: TextView
    lateinit var offlineBanner: LinearLayout
    lateinit var offlineText: TextView
    lateinit var statRegistered: TextView
    lateinit var statHandovers: TextView
    lateinit var statPending: TextView
    lateinit var noRecent: TextView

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
        setContentView(R.layout.activity_volunteer_home)

        startAutoSync(this)
        uploadFcmToken(this)
        db = MyDBHelper(this)

        if (Build.VERSION.SDK_INT >= 33) {
            if (ContextCompat.checkSelfPermission(this, android.Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                notifyLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
            }
        }

        var userName = findViewById<TextView>(R.id.userName)
        var driveSwitch = findViewById<LinearLayout>(R.id.driveSwitch)
        var bell = findViewById<RelativeLayout>(R.id.bell)
        var navFamilies = findViewById<LinearLayout>(R.id.navFamilies)
        var navMore = findViewById<LinearLayout>(R.id.navMore)
        var navHandover = findViewById<LinearLayout>(R.id.navHandover)
        var seeAll = findViewById<TextView>(R.id.seeAll)
        var statsCard = findViewById<LinearLayout>(R.id.statsCard)
        var handoutCard = findViewById<LinearLayout>(R.id.handoutCard)
        var registerCard = findViewById<LinearLayout>(R.id.registerCard)
        var recentList = findViewById<RecyclerView>(R.id.recentList)
        homeDriveName = findViewById(R.id.homeDriveName)
        homeDriveInfo = findViewById(R.id.homeDriveInfo)
        offlineBanner = findViewById(R.id.offlineBanner)
        offlineText = findViewById(R.id.offlineText)
        statRegistered = findViewById(R.id.statRegistered)
        statHandovers = findViewById(R.id.statHandovers)
        statPending = findViewById(R.id.statPending)
        noRecent = findViewById(R.id.noRecent)

        adapter = RecentAdapter(recent, this)
        recentList.layoutManager = LinearLayoutManager(this)
        recentList.adapter = adapter

        var prefs = getSharedPreferences("taqseem", MODE_PRIVATE)
        var name = prefs.getString("name", "")
        if (name != null && name.isNotEmpty()) {
            userName.text = name.split(" ")[0]
        }

        driveSwitch.setOnClickListener {
            var intent = Intent(this, JoinDriveActivity::class.java)
            startActivity(intent)
        }

        navFamilies.setOnClickListener {
            var intent = Intent(this, FamiliesActivity::class.java)
            startActivity(intent)
        }

        seeAll.setOnClickListener {
            var intent = Intent(this, FamiliesActivity::class.java)
            startActivity(intent)
        }

        statsCard.setOnClickListener {
            var intent = Intent(this, FamiliesActivity::class.java)
            startActivity(intent)
        }

        navMore.setOnClickListener {
            var intent = Intent(this, SettingsActivity::class.java)
            startActivity(intent)
        }

        navHandover.setOnClickListener {
            var intent = Intent(this, HandoutActivity::class.java)
            startActivity(intent)
        }

        handoutCard.setOnClickListener {
            var intent = Intent(this, HandoutActivity::class.java)
            startActivity(intent)
        }

        registerCard.setOnClickListener {
            var intent = Intent(this, RegisterFamilyActivity::class.java)
            startActivity(intent)
        }

        offlineBanner.setOnClickListener {
            var intent = Intent(this, SyncActivity::class.java)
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
        var userId = prefs.getInt("userId", 0)

        var drive = db.getDrive(driveId)
        if (drive != null) {
            homeDriveName.text = drive.name
            homeDriveInfo.text = getString(R.string.drive_short, drive.area, driveDayText(this, drive))
        }

        var pending = db.countPending()
        if (online) {
            offlineBanner.visibility = View.GONE
        } else {
            offlineBanner.visibility = View.VISIBLE
            if (pending > 0) {
                offlineText.text = getString(R.string.offline_count, pending)
            } else {
                offlineText.text = getString(R.string.offline_nothing)
            }
        }

        var families = db.getFamilies(driveId)
        var items = db.getItems(driveId)
        var registered = 0
        recent.clear()
        for (family in families) {
            if (family.addedBy == userId) {
                registered = registered + 1
                recent.add(RecentRow(getString(R.string.recent_registered, family.name), getString(R.string.token_and_name, family.token, showClock(this, family.createdAt)), family.createdAt, family.uploaded, family.uid, false))
            }
        }

        var handovers = 0
        for (handover in db.getDriveHandovers(driveId)) {
            if (handover.givenBy == userId) {
                handovers = handovers + 1
                var names = ""
                for (given in db.getHandoverItems(handover.uid)) {
                    for (item in items) {
                        if (item.id == given.itemId) {
                            if (names.isNotEmpty()) {
                                names = names + getString(R.string.list_separator)
                            }
                            names = names + itemName(this, item.name)
                        }
                    }
                }
                var familyName = ""
                var token = ""
                for (family in families) {
                    if (family.uid == handover.familyUid) {
                        familyName = family.name
                        token = family.token
                    }
                }
                recent.add(RecentRow(getString(R.string.recent_gave, names, familyName), getString(R.string.token_and_name, token, showClock(this, handover.createdAt)), handover.createdAt, handover.uploaded, handover.familyUid, true))
            }
        }

        statRegistered.text = registered.toString()
        statHandovers.text = handovers.toString()
        statPending.text = pending.toString()

        var newest = ArrayList<RecentRow>()
        while (newest.size < 3 && recent.size > 0) {
            var best = 0
            for (i in 0 until recent.size) {
                if (recent[i].time > recent[best].time) {
                    best = i
                }
            }
            newest.add(recent[best])
            recent.removeAt(best)
        }
        recent.clear()
        recent.addAll(newest)
        adapter.notifyDataSetChanged()

        if (recent.size == 0) {
            noRecent.visibility = View.VISIBLE
        } else {
            noRecent.visibility = View.GONE
        }
    }
}
