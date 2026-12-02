package com.fast.taqseem

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import android.widget.RelativeLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.android.volley.Request
import com.android.volley.Response
import com.android.volley.toolbox.StringRequest
import org.json.JSONObject

class MyDrivesActivity : AppCompatActivity() {

    lateinit var db: MyDBHelper
    var mainDrive: Drive? = null
    var activeDrives = ArrayList<Drive>()
    var upcomingDrives = ArrayList<Drive>()
    var completedDrives = ArrayList<Drive>()
    lateinit var activeAdapter: DriveAdapter
    lateinit var upcomingAdapter: DriveAdapter
    lateinit var completedAdapter: DriveAdapter

    lateinit var activeCard: LinearLayout
    lateinit var activeChip: TextView
    lateinit var dayText: TextView
    lateinit var activeName: TextView
    lateinit var activePlace: TextView
    lateinit var servedText: TextView
    lateinit var percentText: TextView
    lateinit var barFill: View
    lateinit var barRest: View
    lateinit var volunteersText: TextView
    lateinit var avatars: Array<LinearLayout>
    lateinit var avatarTexts: Array<TextView>
    lateinit var noDrives: TextView
    lateinit var activeLabel: TextView
    lateinit var upcomingLabel: TextView
    lateinit var completedLabel: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_my_drives)

        db = MyDBHelper(this)
        startAutoSync(this)

        var bell = findViewById<RelativeLayout>(R.id.bell)
        var newDriveBtn = findViewById<LinearLayout>(R.id.newDriveBtn)
        var activeList = findViewById<RecyclerView>(R.id.activeList)
        var upcomingList = findViewById<RecyclerView>(R.id.upcomingList)
        var completedList = findViewById<RecyclerView>(R.id.completedList)
        activeCard = findViewById(R.id.activeCard)
        activeChip = findViewById(R.id.activeChip)
        dayText = findViewById(R.id.dayText)
        activeName = findViewById(R.id.activeName)
        activePlace = findViewById(R.id.activePlace)
        servedText = findViewById(R.id.servedText)
        percentText = findViewById(R.id.percentText)
        barFill = findViewById(R.id.barFill)
        barRest = findViewById(R.id.barRest)
        volunteersText = findViewById(R.id.volunteersText)
        noDrives = findViewById(R.id.noDrives)
        activeLabel = findViewById(R.id.activeLabel)
        upcomingLabel = findViewById(R.id.upcomingLabel)
        completedLabel = findViewById(R.id.completedLabel)

        avatars = arrayOf(
            findViewById<LinearLayout>(R.id.avatar1),
            findViewById<LinearLayout>(R.id.avatar2),
            findViewById<LinearLayout>(R.id.avatar3),
            findViewById<LinearLayout>(R.id.avatar4)
        )
        avatarTexts = arrayOf(
            findViewById<TextView>(R.id.avatarText1),
            findViewById<TextView>(R.id.avatarText2),
            findViewById<TextView>(R.id.avatarText3),
            findViewById<TextView>(R.id.avatarText4)
        )

        activeAdapter = DriveAdapter(activeDrives, this)
        activeList.layoutManager = LinearLayoutManager(this)
        activeList.adapter = activeAdapter

        upcomingAdapter = DriveAdapter(upcomingDrives, this)
        upcomingList.layoutManager = LinearLayoutManager(this)
        upcomingList.adapter = upcomingAdapter

        completedAdapter = DriveAdapter(completedDrives, this)
        completedList.layoutManager = LinearLayoutManager(this)
        completedList.adapter = completedAdapter

        activeCard.setOnClickListener {
            var drive = mainDrive
            if (drive != null) {
                openDrive(drive)
            }
        }

        newDriveBtn.setOnClickListener {
            var intent = Intent(this, NewDriveActivity::class.java)
            startActivity(intent)
        }

        bell.setOnClickListener {
            var intent = Intent(this, NotificationsActivity::class.java)
            startActivity(intent)
        }
    }

    override fun onResume() {
        super.onResume()
        showDrives()
        loadDrives()
    }

    override fun onDestroy() {
        db.close()
        super.onDestroy()
    }

    fun loadDrives() {
        var prefs = getSharedPreferences("taqseem", MODE_PRIVATE)
        var request = object : StringRequest(
            Request.Method.POST,
            serverUrl(this, "my_drives.php"),
            Response.Listener { response ->
                try {
                    var obj = JSONObject(response)
                    var list = obj.getJSONArray("drives")
                    for (i in 0 until list.length()) {
                        saveDriveJson(db, list.getJSONObject(i))
                    }
                    showDrives()
                } catch (e: Exception) {
                }
            },
            Response.ErrorListener { error ->
            }
        ) {
            override fun getParams(): MutableMap<String, String> {
                var params = HashMap<String, String>()
                params["user_id"] = prefs.getInt("userId", 0).toString()
                return params
            }
        }
        sendRequest(this, request)
    }

    fun showDrives() {
        var prefs = getSharedPreferences("taqseem", MODE_PRIVATE)
        var drives = db.getMyDrives(prefs.getInt("userId", 0))
        var currentId = prefs.getInt("driveId", 0)
        if (db.countUnseen(currentId) > 0) {
            findViewById<View>(R.id.bellDot).visibility = View.VISIBLE
        } else {
            findViewById<View>(R.id.bellDot).visibility = View.INVISIBLE
        }

        mainDrive = null
        for (drive in drives) {
            if (drive.id == currentId) {
                mainDrive = drive
            }
        }
        for (drive in drives) {
            if (mainDrive == null && driveState(drive) == "active") {
                mainDrive = drive
            }
        }
        for (drive in drives) {
            if (mainDrive == null && driveState(drive) == "upcoming") {
                mainDrive = drive
            }
        }
        if (mainDrive == null && drives.size > 0) {
            mainDrive = drives[0]
        }

        activeDrives.clear()
        upcomingDrives.clear()
        completedDrives.clear()
        for (drive in drives) {
            if (drive.id != mainDrive?.id) {
                var state = driveState(drive)
                if (state == "active") {
                    activeDrives.add(drive)
                } else if (state == "upcoming") {
                    upcomingDrives.add(drive)
                } else {
                    completedDrives.add(drive)
                }
            }
        }
        activeAdapter.notifyDataSetChanged()
        upcomingAdapter.notifyDataSetChanged()
        completedAdapter.notifyDataSetChanged()

        showLabel(activeLabel, activeDrives.size)
        showLabel(upcomingLabel, upcomingDrives.size)
        showLabel(completedLabel, completedDrives.size)

        var drive = mainDrive
        if (drive == null) {
            activeCard.visibility = View.GONE
            noDrives.visibility = View.VISIBLE
            return
        }
        activeCard.visibility = View.VISIBLE
        noDrives.visibility = View.GONE

        showDriveChip(this, activeChip, drive)
        if (driveState(drive) == "active") {
            dayText.text = getString(R.string.day_of, daysBetween(drive.starts, today()) + 1, daysBetween(drive.starts, drive.ends) + 1)
        } else if (driveState(drive) == "completed") {
            dayText.text = getString(R.string.ended_on, showShortDate(this, drive.ends))
        } else {
            dayText.text = getString(R.string.date_range, showShortDate(this, drive.starts), showShortDate(this, drive.ends))
        }
        activeName.text = drive.name
        activePlace.text = drive.area
        servedText.text = getString(R.string.families_served_count, drive.served, drive.families)

        var percent = 0
        if (drive.families > 0) {
            percent = drive.served * 100 / drive.families
        }
        percentText.text = getString(R.string.percent, percent)
        var fillParams = barFill.layoutParams as LinearLayout.LayoutParams
        fillParams.weight = percent.toFloat()
        barFill.layoutParams = fillParams
        var restParams = barRest.layoutParams as LinearLayout.LayoutParams
        restParams.weight = (100 - percent).toFloat()
        barRest.layoutParams = restParams

        var names = drive.names.split(",")
        for (i in 0..3) {
            if (i < names.size && names[i].isNotEmpty()) {
                avatars[i].visibility = View.VISIBLE
                avatarTexts[i].text = initials(names[i])
            } else {
                avatars[i].visibility = View.GONE
            }
        }

        if (drive.volunteers == 1) {
            volunteersText.text = getString(R.string.one_volunteer)
        } else {
            volunteersText.text = getString(R.string.volunteers_count, drive.volunteers)
        }
    }

    fun showLabel(label: TextView, count: Int) {
        if (count > 0) {
            label.visibility = View.VISIBLE
        } else {
            label.visibility = View.GONE
        }
    }

    fun openDrive(drive: Drive) {
        var prefs = getSharedPreferences("taqseem", MODE_PRIVATE)
        var editor = prefs.edit()
        editor.putInt("driveId", drive.id)
        editor.putString("driveCode", drive.code)
        editor.putString("driveName", drive.name)
        editor.commit()

        var intent = Intent(this, DashboardActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        startActivity(intent)
    }
}
