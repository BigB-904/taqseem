package com.fast.taqseem

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat

class SettingsActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        var prefs = getSharedPreferences("taqseem", MODE_PRIVATE)
        var lang = getString(R.string.current_lang)
        var role = prefs.getString("role", "volunteer")

        var avatar = findViewById<TextView>(R.id.avatar)
        var profileName = findViewById<TextView>(R.id.profileName)
        var profileEmail = findViewById<TextView>(R.id.profileEmail)
        var roleTag = findViewById<TextView>(R.id.roleTag)
        var editProfile = findViewById<ImageView>(R.id.editProfile)
        var currentDrive = findViewById<LinearLayout>(R.id.currentDrive)
        var volunteersRow = findViewById<LinearLayout>(R.id.volunteersRow)
        var storageRow = findViewById<LinearLayout>(R.id.storageRow)
        var announcementRow = findViewById<LinearLayout>(R.id.announcementRow)
        var announcementDivider = findViewById<View>(R.id.announcementDivider)
        var langEn = findViewById<TextView>(R.id.langEn)
        var langUr = findViewById<TextView>(R.id.langUr)
        var photosSwitch = findViewById<Switch>(R.id.photosSwitch)
        var notificationsSwitch = findViewById<Switch>(R.id.notificationsSwitch)
        var logoutRow = findViewById<LinearLayout>(R.id.logoutRow)
        var navHome = findViewById<LinearLayout>(R.id.navHome)
        var navHandover = findViewById<LinearLayout>(R.id.navHandover)
        var navFamilies = findViewById<LinearLayout>(R.id.navFamilies)
        var driveNameText = findViewById<TextView>(R.id.driveNameText)
        var volunteersInfo = findViewById<TextView>(R.id.volunteersInfo)
        var storageInfo = findViewById<TextView>(R.id.storageInfo)
        var logoutInfo = findViewById<TextView>(R.id.logoutInfo)

        var name = prefs.getString("name", "")
        var email = prefs.getString("email", "")
        if (name != null && name.isNotEmpty()) {
            profileName.text = name
            avatar.text = initials(name)
        }

        var driveId = prefs.getInt("driveId", 0)
        var db = MyDBHelper(this)
        var drive = db.getDrive(driveId)
        var volunteers = 0
        for (member in db.getMembers(driveId)) {
            if (!member.coordinator) {
                volunteers = volunteers + 1
            }
        }
        var waiting = db.countWaiting()
        var familyCount = db.getFamilies(driveId).size
        var photoCount = db.countPhotos()
        db.close()
        findViewById<TextView>(R.id.storageTitle).text = getString(R.string.storage_counts, familyCount, photoCount)
        if (drive != null) {
            driveNameText.text = drive.name
            volunteersInfo.text = getString(R.string.volunteers_code, volunteers, showCode(drive.code))
        }

        var bytes = getDatabasePath(MYDB.DATABASE_NAME).length()
        if (bytes < 1024 * 1024) {
            storageInfo.text = getString(R.string.storage_kb, (bytes / 1024).toInt())
        } else {
            storageInfo.text = getString(R.string.storage_mb, bytes / (1024.0 * 1024.0))
        }

        if (waiting > 0) {
            logoutInfo.text = getString(R.string.pending_records, waiting)
            logoutInfo.setTextColor(getColor(R.color.red))
        } else {
            logoutInfo.text = getString(R.string.all_records_uploaded)
            logoutInfo.setTextColor(getColor(R.color.text_muted))
        }
        if (email != null && email.isNotEmpty()) {
            profileEmail.text = email
        }

        if (role == "volunteer") {
            announcementRow.visibility = View.GONE
            announcementDivider.visibility = View.GONE
            roleTag.text = getString(R.string.volunteer)
            roleTag.setTextColor(getColor(R.color.green))
            roleTag.backgroundTintList = getColorStateList(R.color.green_soft)
        }

        if (lang == "ur") {
            langEn.setBackgroundResource(0)
            langEn.setTextColor(getColor(R.color.text_muted))
            langUr.setBackgroundResource(R.drawable.bg_pill)
            langUr.setTextColor(getColor(R.color.text_dark))
        }

        photosSwitch.isChecked = prefs.getBoolean("photosOnData", true)
        notificationsSwitch.isChecked = prefs.getBoolean("notificationsOn", true)

        editProfile.setOnClickListener {
            Toast.makeText(this, getString(R.string.profile_note), Toast.LENGTH_SHORT).show()
        }

        currentDrive.setOnClickListener {
            var intent = Intent(this, JoinDriveActivity::class.java)
            if (role == "coordinator") {
                intent = Intent(this, MyDrivesActivity::class.java)
            }
            startActivity(intent)
        }

        volunteersRow.setOnClickListener {
            var intent = Intent(this, VolunteersActivity::class.java)
            startActivity(intent)
        }

        announcementRow.setOnClickListener {
            var intent = Intent(this, AnnouncementActivity::class.java)
            startActivity(intent)
        }

        storageRow.setOnClickListener {
            var intent = Intent(this, SyncActivity::class.java)
            startActivity(intent)
        }

        langEn.setOnClickListener {
            if (lang != "en") {
                AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags("en"))
            }
        }

        langUr.setOnClickListener {
            if (lang != "ur") {
                AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags("ur"))
            }
        }

        photosSwitch.setOnClickListener {
            var editor = prefs.edit()
            editor.putBoolean("photosOnData", photosSwitch.isChecked)
            editor.commit()
        }

        notificationsSwitch.setOnClickListener {
            var editor = prefs.edit()
            editor.putBoolean("notificationsOn", notificationsSwitch.isChecked)
            editor.commit()
        }

        logoutRow.setOnClickListener {
            var check = MyDBHelper(this)
            var left = check.countWaiting()
            check.close()

            if (left > 0) {
                Toast.makeText(this, getString(R.string.logout_blocked, left), Toast.LENGTH_LONG).show()
            } else {
                saveFcmToken(this, "")

                var clear = MyDBHelper(this)
                clear.clearAll()
                clear.close()

                var editor = prefs.edit()
                editor.putBoolean("loggedIn", false)
                editor.putBoolean("driveJoined", false)
                editor.putInt("userId", 0)
                editor.putInt("driveId", 0)
                editor.putString("driveCode", "")
                editor.putString("driveName", "")
                editor.putLong("lastSync", 0)
                editor.putLong("downTime", 0)
                editor.commit()

                var intent = Intent(this, LoginActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
            }
        }

        navHandover.setOnClickListener {
            var intent = Intent(this, HandoutActivity::class.java)
            openTab(this, intent)
        }

        navHome.setOnClickListener {
            goHome(this)
            finish()
        }

        navFamilies.setOnClickListener {
            var intent = Intent(this, FamiliesActivity::class.java)
            openTab(this, intent)
        }
    }
}
