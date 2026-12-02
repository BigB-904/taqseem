package com.fast.taqseem

import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class NewDriveActivity : AppCompatActivity() {

    var startDate = ""
    var endDate = ""

    var launcher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        if (it.resultCode == RESULT_OK) {
            var intent = Intent(this, DriveReadyActivity::class.java)
            intent.putExtra("code", it.data?.getStringExtra("code"))
            intent.putExtra("name", it.data?.getStringExtra("name"))
            startActivity(intent)
            finish()
        } else if (it.data?.getBooleanExtra("closed", false) == true) {
            finish()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_new_drive)

        var close = findViewById<ImageView>(R.id.close)
        var driveName = findViewById<EditText>(R.id.driveName)
        var area = findViewById<EditText>(R.id.area)
        var starts = findViewById<EditText>(R.id.starts)
        var ends = findViewById<EditText>(R.id.ends)
        var organisation = findViewById<EditText>(R.id.organisation)
        var notes = findViewById<EditText>(R.id.notes)
        var nameError = findViewById<TextView>(R.id.nameError)
        var areaError = findViewById<TextView>(R.id.areaError)
        var datesError = findViewById<TextView>(R.id.datesError)
        var nextBtn = findViewById<TextView>(R.id.nextBtn)

        starts.setOnClickListener {
            var calendar = Calendar.getInstance()
            if (startDate.isNotEmpty()) {
                calendar.timeInMillis = dateMillis(startDate)
            }
            var dialog = DatePickerDialog(this, { view, year, month, day ->
                var picked = Calendar.getInstance()
                picked.set(year, month, day)
                startDate = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(picked.time)
                starts.setText(showDate(this, startDate))
                if (endDate.isNotEmpty() && endDate < startDate) {
                    endDate = ""
                    ends.setText("")
                }
                if (endDate.isNotEmpty()) {
                    datesError.visibility = View.GONE
                }
            }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH))
            dialog.show()
        }

        ends.setOnClickListener {
            var calendar = Calendar.getInstance()
            if (endDate.isNotEmpty()) {
                calendar.timeInMillis = dateMillis(endDate)
            } else if (startDate.isNotEmpty()) {
                calendar.timeInMillis = dateMillis(startDate)
            }
            var dialog = DatePickerDialog(this, { view, year, month, day ->
                var picked = Calendar.getInstance()
                picked.set(year, month, day)
                endDate = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(picked.time)
                ends.setText(showDate(this, endDate))
                if (startDate.isNotEmpty()) {
                    datesError.visibility = View.GONE
                }
            }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH))
            if (startDate.isNotEmpty()) {
                dialog.datePicker.minDate = dateMillis(startDate)
            }
            dialog.show()
        }

        nextBtn.setOnClickListener {
            var ok = true

            if (driveName.text.toString().trim().isEmpty()) {
                nameError.visibility = View.VISIBLE
                ok = false
            } else {
                nameError.visibility = View.GONE
            }

            if (area.text.toString().trim().isEmpty()) {
                areaError.visibility = View.VISIBLE
                ok = false
            } else {
                areaError.visibility = View.GONE
            }

            if (startDate.isEmpty() || endDate.isEmpty()) {
                datesError.visibility = View.VISIBLE
                ok = false
            } else {
                datesError.visibility = View.GONE
            }

            if (ok) {
                var intent = Intent(this, NewDriveItemsActivity::class.java)
                intent.putExtra("driveName", driveName.text.toString().trim())
                intent.putExtra("area", area.text.toString().trim())
                intent.putExtra("starts", startDate)
                intent.putExtra("ends", endDate)
                intent.putExtra("organisation", organisation.text.toString().trim())
                intent.putExtra("notes", notes.text.toString().trim())
                launcher.launch(intent)
            }
        }

        close.setOnClickListener {
            finish()
        }
    }
}
