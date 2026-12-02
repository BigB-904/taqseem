package com.fast.taqseem

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class FamiliesActivity : AppCompatActivity() {

    lateinit var db: MyDBHelper
    var all = ArrayList<Family>()
    var shown = ArrayList<Family>()
    var chip = 0
    var filterTokens: ArrayList<String>? = null
    lateinit var adapter: FamilyAdapter
    lateinit var chips: Array<TextView>
    lateinit var sortLabel: TextView
    lateinit var driveInfo: TextView
    lateinit var emptyText: TextView

    var handler = Handler(Looper.getMainLooper())
    var refresh = object : Runnable {
        override fun run() {
            reload()
            handler.postDelayed(this, 5000)
        }
    }

    var filterLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        if (it.resultCode == RESULT_OK) {
            filterTokens = it.data?.getStringArrayListExtra("tokens")
            chip = -1
            sortLabel.text = it.data?.getStringExtra("sortName")
            showList()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_families)

        var rv = findViewById<RecyclerView>(R.id.rv)
        var sortBtn = findViewById<LinearLayout>(R.id.sortBtn)
        var searchBar = findViewById<LinearLayout>(R.id.searchBar)
        var filterBtn = findViewById<ImageView>(R.id.filterBtn)
        var registerBtn = findViewById<LinearLayout>(R.id.registerBtn)
        var more = findViewById<ImageView>(R.id.more)
        sortLabel = findViewById(R.id.sortLabel)
        driveInfo = findViewById(R.id.driveInfo)
        emptyText = findViewById(R.id.emptyText)
        var navHome = findViewById<LinearLayout>(R.id.navHome)
        var navHandover = findViewById<LinearLayout>(R.id.navHandover)
        var navMore = findViewById<LinearLayout>(R.id.navMore)

        chips = arrayOf(
            findViewById<TextView>(R.id.chipAll),
            findViewById<TextView>(R.id.chipUrgent),
            findViewById<TextView>(R.id.chipNotServed),
            findViewById<TextView>(R.id.chipPartly)
        )

        db = MyDBHelper(this)
        adapter = FamilyAdapter(shown, this)
        rv.layoutManager = LinearLayoutManager(this)
        rv.adapter = adapter

        chip = intent.getIntExtra("filter", 0)

        chips[0].setOnClickListener {
            selectChip(0)
        }
        chips[1].setOnClickListener {
            selectChip(1)
        }
        chips[2].setOnClickListener {
            selectChip(2)
        }
        chips[3].setOnClickListener {
            selectChip(3)
        }

        more.setOnClickListener {
            var intent = Intent(this, SyncActivity::class.java)
            startActivity(intent)
        }

        registerBtn.setOnClickListener {
            var intent = Intent(this, RegisterFamilyActivity::class.java)
            startActivity(intent)
        }

        searchBar.setOnClickListener {
            var intent = Intent(this, SearchActivity::class.java)
            startActivity(intent)
        }

        filterBtn.setOnClickListener {
            var intent = Intent(this, FiltersActivity::class.java)
            filterLauncher.launch(intent)
        }

        sortBtn.setOnClickListener {
            var intent = Intent(this, FiltersActivity::class.java)
            filterLauncher.launch(intent)
        }

        navHandover.setOnClickListener {
            var intent = Intent(this, HandoutActivity::class.java)
            openTab(this, intent)
        }

        navHome.setOnClickListener {
            goHome(this)
            finish()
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
        all.clear()
        all.addAll(db.getFamilies(prefs.getInt("driveId", 0)))
        driveInfo.text = getString(R.string.families_in_drive_count, all.size, prefs.getString("driveName", ""))

        var urgent = 0
        var notServed = 0
        var partly = 0
        for (family in all) {
            if (family.urgency != "normal") {
                urgent = urgent + 1
            }
            if (family.status == "waiting") {
                notServed = notServed + 1
            } else if (family.status == "partly") {
                partly = partly + 1
            }
        }
        chips[0].text = getString(R.string.chip_all_count, all.size)
        chips[1].text = getString(R.string.chip_urgent_count, urgent)
        chips[2].text = getString(R.string.chip_not_served_count, notServed)
        chips[3].text = getString(R.string.chip_partly_count, partly)
        showList()
    }

    fun selectChip(index: Int) {
        chip = index
        filterTokens = null
        sortLabel.text = getString(R.string.newest_first)
        showList()
    }

    fun showList() {
        for (i in 0..3) {
            if (i == chip) {
                chips[i].setBackgroundResource(R.drawable.bg_chip_on)
                chips[i].setTextColor(getColor(R.color.white))
                chips[i].setCompoundDrawablesRelativeWithIntrinsicBounds(R.drawable.ic_check_white, 0, 0, 0)
            } else {
                chips[i].setBackgroundResource(R.drawable.bg_chip)
                chips[i].setTextColor(getColor(R.color.text_dark))
                chips[i].setCompoundDrawablesRelativeWithIntrinsicBounds(0, 0, 0, 0)
            }
        }

        shown.clear()
        var tokens = filterTokens
        if (tokens != null) {
            for (token in tokens) {
                for (family in all) {
                    if (family.token == token) {
                        shown.add(family)
                    }
                }
            }
        } else {
            for (family in all) {
                if (chip == 0) {
                    shown.add(family)
                } else if (chip == 1 && family.urgency != "normal") {
                    shown.add(family)
                } else if (chip == 2 && family.status == "waiting") {
                    shown.add(family)
                } else if (chip == 3 && family.status == "partly") {
                    shown.add(family)
                }
            }
        }
        adapter.notifyDataSetChanged()

        if (all.size == 0) {
            emptyText.text = getString(R.string.no_families)
            emptyText.visibility = View.VISIBLE
        } else if (shown.size == 0) {
            emptyText.text = getString(R.string.no_match)
            emptyText.visibility = View.VISIBLE
        } else {
            emptyText.visibility = View.GONE
        }
    }
}
