package com.fast.taqseem

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doAfterTextChanged

class RegisterFamilyActivity : AppCompatActivity() {

    lateinit var db: MyDBHelper
    var members = 1
    var cnicValid = false

    var launcher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        if (it.resultCode == RESULT_OK) {
            finish()
        } else if (it.data?.getBooleanExtra("closed", false) == true) {
            finish()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register_family)

        var close = findViewById<ImageView>(R.id.close)
        var title = findViewById<TextView>(R.id.title)
        var headName = findViewById<EditText>(R.id.headName)
        var cnic = findViewById<EditText>(R.id.cnic)
        var phone = findViewById<EditText>(R.id.phone)
        var cnicCheck = findViewById<ImageView>(R.id.cnicCheck)
        var cnicOk = findViewById<TextView>(R.id.cnicOk)
        var cnicError = findViewById<TextView>(R.id.cnicError)
        var nameError = findViewById<TextView>(R.id.nameError)
        var membersMinus = findViewById<ImageView>(R.id.membersMinus)
        var membersPlus = findViewById<ImageView>(R.id.membersPlus)
        var membersCount = findViewById<TextView>(R.id.membersCount)
        var nextBtn = findViewById<TextView>(R.id.nextBtn)
        var offlineBanner = findViewById<LinearLayout>(R.id.offlineBanner)

        if (online) {
            offlineBanner.visibility = View.GONE
        } else {
            offlineBanner.visibility = View.VISIBLE
        }

        db = MyDBHelper(this)
        var prefs = getSharedPreferences("taqseem", MODE_PRIVATE)
        var driveId = prefs.getInt("driveId", 0)
        var editUid = intent.getStringExtra("editUid")

        cnic.doAfterTextChanged {
            var digits = cnic.text.toString().replace("-", "")
            cnicValid = false
            cnicCheck.visibility = View.GONE
            cnicOk.visibility = View.GONE
            cnicError.visibility = View.GONE

            if (digits.length == 13 && onlyDigits(digits)) {
                var same = db.findCnic(driveId, showCnic(digits))

                if (same == null || same.uid == editUid) {
                    cnicValid = true
                    cnicCheck.visibility = View.VISIBLE
                    cnicOk.visibility = View.VISIBLE
                } else {
                    cnicError.text = getString(R.string.cnic_duplicate, same.token)
                    cnicError.visibility = View.VISIBLE
                }
            }
        }

        membersMinus.setOnClickListener {
            if (members > 1) {
                members = members - 1
                membersCount.text = members.toString()
            }
        }

        membersPlus.setOnClickListener {
            if (members < 30) {
                members = members + 1
                membersCount.text = members.toString()
            }
        }

        nextBtn.setOnClickListener {
            var name = headName.text.toString().trim()
            var digits = cnic.text.toString().replace("-", "")
            var ok = true

            if (name.isEmpty()) {
                nameError.visibility = View.VISIBLE
                ok = false
            } else {
                nameError.visibility = View.GONE
            }

            if (digits.length != 13 || !onlyDigits(digits)) {
                cnicError.text = getString(R.string.error_cnic)
                cnicError.visibility = View.VISIBLE
                ok = false
            } else if (!cnicValid) {
                ok = false
            }

            if (ok) {
                var phoneText = phone.text.toString().replace(" ", "").replace("-", "")
                if (phoneText.startsWith("0")) {
                    phoneText = phoneText.substring(1)
                }
                if (phoneText.isNotEmpty()) {
                    phoneText = "+92" + phoneText
                }

                var intent = Intent(this, RegisterNeedsActivity::class.java)
                intent.putExtra("editUid", editUid)
                intent.putExtra("name", name)
                intent.putExtra("cnic", showCnic(digits))
                intent.putExtra("phone", phoneText)
                intent.putExtra("members", members)
                launcher.launch(intent)
            }
        }

        close.setOnClickListener {
            finish()
        }

        if (editUid != null) {
            var family = db.getFamily(editUid)
            if (family != null) {
                title.text = getString(R.string.edit_family)
                headName.setText(family.name)
                cnic.setText(family.cnic.replace("-", ""))
                var phoneText = family.phone
                if (phoneText.startsWith("+92")) {
                    phoneText = phoneText.substring(3)
                }
                phone.setText(phoneText)
                members = family.members
                membersCount.text = members.toString()
            }
        }
    }

    override fun onDestroy() {
        db.close()
        super.onDestroy()
    }

    fun onlyDigits(text: String): Boolean {
        for (ch in text) {
            if (ch < '0' || ch > '9') {
                return false
            }
        }
        return true
    }

    fun showCnic(digits: String): String {
        return digits.substring(0, 5) + "-" + digits.substring(5, 12) + "-" + digits.substring(12)
    }
}
