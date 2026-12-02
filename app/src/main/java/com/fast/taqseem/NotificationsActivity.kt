package com.fast.taqseem

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class NotificationsActivity : AppCompatActivity() {

    lateinit var db: MyDBHelper
    var filter = 0
    var todayNotices = ArrayList<Notice>()
    var earlierNotices = ArrayList<Notice>()
    lateinit var todayAdapter: NoticeAdapter
    lateinit var earlierAdapter: NoticeAdapter
    lateinit var chips: Array<TextView>
    lateinit var todayLabel: TextView
    lateinit var todayCard: LinearLayout
    lateinit var yesterdayLabel: TextView
    lateinit var yesterdayCard: LinearLayout
    lateinit var noNotices: TextView

    var handler = Handler(Looper.getMainLooper())
    var refresh = object : Runnable {
        override fun run() {
            reload()
            handler.postDelayed(this, 5000)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_notifications)

        db = MyDBHelper(this)

        var moreBtn = findViewById<ImageView>(R.id.moreBtn)
        var todayList = findViewById<RecyclerView>(R.id.todayList)
        var earlierList = findViewById<RecyclerView>(R.id.earlierList)
        var navHome = findViewById<LinearLayout>(R.id.navHome)
        var navFamilies = findViewById<LinearLayout>(R.id.navFamilies)
        var navHandover = findViewById<LinearLayout>(R.id.navHandover)
        var navMore = findViewById<LinearLayout>(R.id.navMore)
        todayLabel = findViewById(R.id.todayLabel)
        todayCard = findViewById(R.id.todayCard)
        yesterdayLabel = findViewById(R.id.yesterdayLabel)
        yesterdayCard = findViewById(R.id.yesterdayCard)
        noNotices = findViewById(R.id.noNotices)

        chips = arrayOf(
            findViewById<TextView>(R.id.chipAll),
            findViewById<TextView>(R.id.chipUrgent),
            findViewById<TextView>(R.id.chipDuplicates),
            findViewById<TextView>(R.id.chipAnnouncements)
        )

        todayAdapter = NoticeAdapter(todayNotices, this)
        todayList.layoutManager = LinearLayoutManager(this)
        todayList.adapter = todayAdapter

        earlierAdapter = NoticeAdapter(earlierNotices, this)
        earlierList.layoutManager = LinearLayoutManager(this)
        earlierList.adapter = earlierAdapter

        for (i in 0..3) {
            chips[i].setOnClickListener {
                filter = i
                reload()
            }
        }

        moreBtn.setOnClickListener {
            var prefs = getSharedPreferences("taqseem", MODE_PRIVATE)
            db.markAllNoticesSeen(prefs.getInt("driveId", 0))
            reload()
            Toast.makeText(this, getString(R.string.marked_read), Toast.LENGTH_SHORT).show()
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
        for (i in 0..3) {
            if (i == filter) {
                chips[i].setBackgroundResource(R.drawable.bg_chip_on)
                chips[i].setTextColor(getColor(R.color.white))
                chips[i].setCompoundDrawablesRelativeWithIntrinsicBounds(R.drawable.ic_check_white, 0, 0, 0)
            } else {
                chips[i].setBackgroundResource(R.drawable.bg_chip)
                chips[i].setTextColor(getColor(R.color.text_dark))
                chips[i].setCompoundDrawablesRelativeWithIntrinsicBounds(0, 0, 0, 0)
            }
        }

        var types = arrayOf("", "urgent", "duplicate", "announcement")
        var prefs = getSharedPreferences("taqseem", MODE_PRIVATE)
        todayNotices.clear()
        earlierNotices.clear()
        for (notice in db.getNotices(prefs.getInt("driveId", 0))) {
            if (filter == 0 || notice.type == types[filter]) {
                if (dateOf(notice.createdAt) == today()) {
                    todayNotices.add(notice)
                } else {
                    earlierNotices.add(notice)
                }
            }
        }
        todayAdapter.notifyDataSetChanged()
        earlierAdapter.notifyDataSetChanged()

        if (todayNotices.size > 0) {
            todayLabel.visibility = View.VISIBLE
            todayCard.visibility = View.VISIBLE
        } else {
            todayLabel.visibility = View.GONE
            todayCard.visibility = View.GONE
        }
        if (earlierNotices.size > 0) {
            yesterdayLabel.visibility = View.VISIBLE
            yesterdayCard.visibility = View.VISIBLE
        } else {
            yesterdayLabel.visibility = View.GONE
            yesterdayCard.visibility = View.GONE
        }
        if (todayNotices.size == 0 && earlierNotices.size == 0) {
            noNotices.visibility = View.VISIBLE
        } else {
            noNotices.visibility = View.GONE
        }
    }

    fun openNotice(notice: Notice) {
        db.markNoticeSeen(notice.id)
        reload()
        if (notice.type == "urgent") {
            if (db.getFamily(notice.ref) != null) {
                var intent = Intent(this, FamilyDetailActivity::class.java)
                intent.putExtra("uid", notice.ref)
                startActivity(intent)
            }
        } else if (notice.type == "duplicate") {
            var intent = Intent(this, DuplicateActivity::class.java)
            intent.putExtra("id", notice.ref.toInt())
            startActivity(intent)
        } else if (notice.type == "sync") {
            var intent = Intent(this, SyncActivity::class.java)
            startActivity(intent)
        }
    }
}
