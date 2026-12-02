package com.fast.taqseem

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.RadioButton
import android.widget.RelativeLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class FiltersActivity : AppCompatActivity() {

    var all = ArrayList<Family>()
    var byToken = ArrayList<Family>()
    var areas = ArrayList<String>()
    var result = ArrayList<String>()
    lateinit var chips: Array<TextView>
    lateinit var showBtn: TextView
    lateinit var sortUrgent: RadioButton
    lateinit var sortNewest: RadioButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_filters)

        var dim = findViewById<RelativeLayout>(R.id.dim)
        var reset = findViewById<TextView>(R.id.reset)
        var sortToken = findViewById<RadioButton>(R.id.sortToken)
        showBtn = findViewById(R.id.showBtn)
        sortUrgent = findViewById(R.id.sortUrgent)
        sortNewest = findViewById(R.id.sortNewest)

        chips = arrayOf(
            findViewById<TextView>(R.id.fCritical),
            findViewById<TextView>(R.id.fHigh),
            findViewById<TextView>(R.id.fNormal),
            findViewById<TextView>(R.id.fNotServed),
            findViewById<TextView>(R.id.fPartly),
            findViewById<TextView>(R.id.fServed),
            findViewById<TextView>(R.id.fWaitingUpload),
            findViewById<TextView>(R.id.fUploaded),
            findViewById<TextView>(R.id.fMalana),
            findViewById<TextView>(R.id.fJhok),
            findViewById<TextView>(R.id.fCity)
        )

        var prefs = getSharedPreferences("taqseem", MODE_PRIVATE)
        var driveId = prefs.getInt("driveId", 0)
        var db = MyDBHelper(this)
        all = db.getFamilies(driveId)
        byToken = db.getFamiliesByToken(driveId)
        db.close()

        areas = topAreas(all, 3)
        for (i in 0..2) {
            if (i < areas.size) {
                chips[8 + i].text = areas[i]
                chips[8 + i].visibility = View.VISIBLE
            } else {
                chips[8 + i].visibility = View.GONE
            }
        }
        applyFilters()

        for (chip in chips) {
            chip.setOnClickListener {
                setChip(chip, !chip.isSelected)
                applyFilters()
            }
        }

        sortUrgent.setOnClickListener {
            applyFilters()
        }
        sortNewest.setOnClickListener {
            applyFilters()
        }
        sortToken.setOnClickListener {
            applyFilters()
        }

        reset.setOnClickListener {
            for (chip in chips) {
                setChip(chip, false)
            }
            sortUrgent.isChecked = true
            applyFilters()
        }

        showBtn.setOnClickListener {
            var sortName = getString(R.string.token_number)
            if (sortUrgent.isChecked) {
                sortName = getString(R.string.most_urgent_first)
            } else if (sortNewest.isChecked) {
                sortName = getString(R.string.newest_first)
            }

            var intent = Intent()
            intent.putStringArrayListExtra("tokens", result)
            intent.putExtra("sortName", sortName)
            setResult(RESULT_OK, intent)
            finish()
        }

        dim.setOnClickListener {
            finish()
        }
    }

    fun setChip(chip: TextView, on: Boolean) {
        chip.isSelected = on
        if (on) {
            chip.setBackgroundResource(R.drawable.bg_chip_on)
            chip.setTextColor(getColor(R.color.white))
            chip.setCompoundDrawablesRelativeWithIntrinsicBounds(R.drawable.ic_check_white, 0, 0, 0)
        } else {
            chip.setBackgroundResource(R.drawable.bg_chip)
            chip.setTextColor(getColor(R.color.text_dark))
            chip.setCompoundDrawablesRelativeWithIntrinsicBounds(0, 0, 0, 0)
        }
    }

    fun matches(family: Family): Boolean {
        var urgencyOn = chips[0].isSelected || chips[1].isSelected || chips[2].isSelected
        var statusOn = chips[3].isSelected || chips[4].isSelected || chips[5].isSelected
        var uploadOn = chips[6].isSelected || chips[7].isSelected
        var areaOn = chips[8].isSelected || chips[9].isSelected || chips[10].isSelected

        if (urgencyOn) {
            if (family.urgency == "critical" && !chips[0].isSelected) return false
            if (family.urgency == "high" && !chips[1].isSelected) return false
            if (family.urgency == "normal" && !chips[2].isSelected) return false
        }
        if (statusOn) {
            if (family.status == "waiting" && !chips[3].isSelected) return false
            if (family.status == "partly" && !chips[4].isSelected) return false
            if (family.status == "served" && !chips[5].isSelected) return false
        }
        if (uploadOn) {
            if (!family.uploaded && !chips[6].isSelected) return false
            if (family.uploaded && !chips[7].isSelected) return false
        }
        if (areaOn) {
            var picked = false
            for (i in 0 until areas.size) {
                if (chips[8 + i].isSelected && sameArea(family.area, areas[i])) {
                    picked = true
                }
            }
            if (!picked) return false
        }
        return true
    }

    fun applyFilters() {
        result.clear()

        if (sortUrgent.isChecked) {
            var levels = arrayOf("critical", "high", "normal")
            for (level in levels) {
                for (family in all) {
                    if (family.urgency == level && matches(family)) {
                        result.add(family.token)
                    }
                }
            }
        } else if (sortNewest.isChecked) {
            for (family in all) {
                if (matches(family)) {
                    result.add(family.token)
                }
            }
        } else {
            for (family in byToken) {
                if (matches(family)) {
                    result.add(family.token)
                }
            }
        }

        if (result.size == 1) {
            showBtn.text = getString(R.string.show_one_family)
        } else {
            showBtn.text = getString(R.string.show_families, result.size)
        }
    }
}
