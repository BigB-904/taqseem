package com.fast.taqseem

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doAfterTextChanged
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class VolunteersActivity : AppCompatActivity() {

    lateinit var db: MyDBHelper
    var code = ""
    var all = ArrayList<Volunteer>()
    var shown = ArrayList<Volunteer>()
    var filter = 0
    lateinit var adapter: VolunteerAdapter
    lateinit var searchText: EditText
    lateinit var chips: Array<TextView>
    lateinit var driveInfo: TextView
    lateinit var codeText: TextView

    var handler = Handler(Looper.getMainLooper())
    var refresh = object : Runnable {
        override fun run() {
            reload()
            handler.postDelayed(this, 5000)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_volunteers)

        var back = findViewById<ImageView>(R.id.back)
        var searchBtn = findViewById<ImageView>(R.id.searchBtn)
        var shareBtn = findViewById<LinearLayout>(R.id.shareBtn)
        var rv = findViewById<RecyclerView>(R.id.rv)
        var navHome = findViewById<LinearLayout>(R.id.navHome)
        var navFamilies = findViewById<LinearLayout>(R.id.navFamilies)
        var navHandover = findViewById<LinearLayout>(R.id.navHandover)
        var navMore = findViewById<LinearLayout>(R.id.navMore)
        searchText = findViewById(R.id.searchText)

        chips = arrayOf(
            findViewById<TextView>(R.id.chipAll),
            findViewById<TextView>(R.id.chipActive),
            findViewById<TextView>(R.id.chipPending)
        )

        db = MyDBHelper(this)
        driveInfo = findViewById(R.id.driveInfo)
        codeText = findViewById(R.id.codeText)

        adapter = VolunteerAdapter(shown, this)
        rv.layoutManager = LinearLayoutManager(this)
        rv.adapter = adapter

        for (i in 0..2) {
            chips[i].setOnClickListener {
                if (filter == i + 1) {
                    filter = 0
                } else {
                    filter = i + 1
                }
                for (j in 0..2) {
                    if (filter == j + 1) {
                        chips[j].setBackgroundResource(R.drawable.bg_chip_on)
                        chips[j].setTextColor(getColor(R.color.white))
                        chips[j].setCompoundDrawablesRelativeWithIntrinsicBounds(R.drawable.ic_check_white, 0, 0, 0)
                    } else {
                        chips[j].setBackgroundResource(R.drawable.bg_chip)
                        chips[j].setTextColor(getColor(R.color.text_dark))
                        chips[j].setCompoundDrawablesRelativeWithIntrinsicBounds(0, 0, 0, 0)
                    }
                }
                showVolunteers()
            }
        }

        searchBtn.setOnClickListener {
            if (searchText.visibility == View.VISIBLE) {
                searchText.setText("")
                searchText.visibility = View.GONE
            } else {
                searchText.visibility = View.VISIBLE
                searchText.requestFocus()
            }
        }

        searchText.doAfterTextChanged {
            showVolunteers()
        }

        shareBtn.setOnClickListener {
            var intent = Intent(Intent.ACTION_SEND)
            intent.setType("text/plain")
            intent.putExtra(Intent.EXTRA_TEXT, getString(R.string.share_drive_code, showCode(code)))
            startActivity(intent)
        }

        back.setOnClickListener {
            finish()
        }

        navHome.setOnClickListener {
            goHome(this)
            finish()
        }

        navFamilies.setOnClickListener {
            var intent = Intent(this, FamiliesActivity::class.java)
            openTab(this, intent)
        }

        navHandover.setOnClickListener {
            var intent = Intent(this, HandoutActivity::class.java)
            openTab(this, intent)
        }

        navMore.setOnClickListener {
            var intent = Intent(this, SettingsActivity::class.java)
            openTab(this, intent)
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
        var userId = prefs.getInt("userId", 0)
        var drive = db.getDrive(driveId)
        if (drive != null) {
            code = drive.code
            codeText.text = showCode(drive.code)
        }

        var members = db.getMembers(driveId)
        var families = db.getFamilies(driveId)
        var handovers = db.getDriveHandovers(driveId)
        for (member in members) {
            member.initials = initials(member.name)
            for (family in families) {
                if (family.addedBy == member.userId) {
                    member.families = member.families + 1
                }
            }
            for (handover in handovers) {
                if (handover.givenBy == member.userId) {
                    member.handovers = member.handovers + 1
                }
            }
            if (member.userId == userId) {
                member.notUploaded = db.countPending()
                member.lastSync = prefs.getLong("lastSync", member.lastSync)
            }
            if (member.lastSync == 0L) {
                member.syncTime = ""
            } else if (dateOf(member.lastSync) == today()) {
                member.syncTime = showClock(this, member.lastSync)
            } else {
                member.syncTime = showTime(this, member.lastSync)
            }
            member.activeToday = member.lastSync > 0 && dateOf(member.lastSync) == today()
        }

        all.clear()
        while (members.size > 0) {
            var best = 0
            for (i in 0 until members.size) {
                if (members[i].coordinator && !members[best].coordinator) {
                    best = i
                } else if (members[i].coordinator == members[best].coordinator && members[i].families > members[best].families) {
                    best = i
                }
            }
            all.add(members[best])
            members.removeAt(best)
        }

        var active = 0
        var pending = 0
        for (i in 0 until all.size) {
            all[i].color = i % 5
            if (all[i].activeToday) {
                active = active + 1
            }
            if (all[i].notUploaded > 0) {
                pending = pending + 1
            }
        }
        chips[0].text = getString(R.string.chip_all_n, all.size)
        chips[1].text = getString(R.string.chip_active_n, active)
        chips[2].text = getString(R.string.chip_pending_n, pending)
        driveInfo.text = getString(R.string.volunteers_in, all.size, prefs.getString("driveName", ""))
        showVolunteers()
    }

    fun showVolunteers() {
        var query = searchText.text.toString().trim().lowercase()
        shown.clear()
        for (volunteer in all) {
            var ok = true
            if (query.isNotEmpty() && !volunteer.name.lowercase().contains(query)) {
                ok = false
            }
            if (filter == 2 && !volunteer.activeToday) {
                ok = false
            }
            if (filter == 3 && volunteer.notUploaded == 0) {
                ok = false
            }
            if (ok) {
                shown.add(volunteer)
            }
        }
        adapter.notifyDataSetChanged()
    }
}
