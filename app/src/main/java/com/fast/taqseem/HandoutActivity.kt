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

class HandoutActivity : AppCompatActivity() {

    lateinit var db: MyDBHelper
    lateinit var cnicInput: EditText
    lateinit var nameInput: EditText
    var tab = 0
    var all = ArrayList<Family>()
    var token = ""
    var found: Family? = null
    lateinit var tokenDisplay: TextView
    lateinit var familyCard: LinearLayout
    lateinit var foundToken: TextView
    lateinit var foundName: TextView
    lateinit var foundInfo: TextView
    lateinit var foundStatus: TextView
    lateinit var notFound: TextView
    lateinit var continueBtn: TextView

    var itemsLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        if (it.resultCode == RESULT_OK) {
            token = ""
            cnicInput.setText("")
            nameInput.setText("")
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_handout)

        var back = findViewById<ImageView>(R.id.back)
        var tabToken = findViewById<TextView>(R.id.tabToken)
        var tabCnic = findViewById<TextView>(R.id.tabCnic)
        var tabName = findViewById<TextView>(R.id.tabName)
        var tokenBox = findViewById<LinearLayout>(R.id.tokenBox)
        var numberPad = findViewById<LinearLayout>(R.id.numberPad)
        cnicInput = findViewById(R.id.cnicInput)
        nameInput = findViewById(R.id.nameInput)
        var keyClear = findViewById<TextView>(R.id.keyClear)
        var keyBack = findViewById<ImageView>(R.id.keyBack)
        tokenDisplay = findViewById(R.id.tokenDisplay)
        familyCard = findViewById(R.id.familyCard)
        foundToken = findViewById(R.id.foundToken)
        foundName = findViewById(R.id.foundName)
        foundInfo = findViewById(R.id.foundInfo)
        foundStatus = findViewById(R.id.foundStatus)
        notFound = findViewById(R.id.notFound)
        continueBtn = findViewById(R.id.continueBtn)

        db = MyDBHelper(this)
        var prefs = getSharedPreferences("taqseem", MODE_PRIVATE)
        findViewById<TextView>(R.id.handoutDriveName).text = prefs.getString("driveName", "")

        var keys = arrayOf(
            findViewById<TextView>(R.id.key0),
            findViewById<TextView>(R.id.key1),
            findViewById<TextView>(R.id.key2),
            findViewById<TextView>(R.id.key3),
            findViewById<TextView>(R.id.key4),
            findViewById<TextView>(R.id.key5),
            findViewById<TextView>(R.id.key6),
            findViewById<TextView>(R.id.key7),
            findViewById<TextView>(R.id.key8),
            findViewById<TextView>(R.id.key9)
        )

        for (i in 0..9) {
            keys[i].setOnClickListener {
                if (token.length < 4) {
                    token = token + i
                    showToken()
                }
            }
        }

        keyClear.setOnClickListener {
            token = ""
            showToken()
        }

        keyBack.setOnClickListener {
            if (token.isNotEmpty()) {
                token = token.substring(0, token.length - 1)
                showToken()
            }
        }

        var tabs = arrayOf(tabToken, tabCnic, tabName)
        for (i in 0..2) {
            tabs[i].setOnClickListener {
                tab = i
                for (j in 0..2) {
                    if (i == j) {
                        tabs[j].setBackgroundResource(R.drawable.bg_round12)
                        tabs[j].setTextColor(getColor(R.color.text_dark))
                    } else {
                        tabs[j].setBackgroundResource(0)
                        tabs[j].setTextColor(getColor(R.color.text_muted))
                    }
                }

                tokenBox.visibility = View.GONE
                numberPad.visibility = View.GONE
                cnicInput.visibility = View.GONE
                nameInput.visibility = View.GONE
                if (i == 0) {
                    tokenBox.visibility = View.VISIBLE
                    numberPad.visibility = View.VISIBLE
                    showToken()
                } else if (i == 1) {
                    cnicInput.visibility = View.VISIBLE
                    cnicInput.requestFocus()
                    findByCnic(cnicInput.text.toString())
                } else {
                    nameInput.visibility = View.VISIBLE
                    nameInput.requestFocus()
                    findByName(nameInput.text.toString())
                }
            }
        }

        cnicInput.doAfterTextChanged {
            findByCnic(cnicInput.text.toString())
        }

        nameInput.doAfterTextChanged {
            findByName(nameInput.text.toString())
        }

        continueBtn.setOnClickListener {
            var family = found
            if (family != null) {
                var intent = Intent(this, ChooseItemsActivity::class.java)
                intent.putExtra("uid", family.uid)
                intent.putExtra("token", family.token)
                intent.putExtra("name", family.name)
                itemsLauncher.launch(intent)
            }
        }

        back.setOnClickListener {
            finish()
        }
    }

    override fun onResume() {
        super.onResume()
        var prefs = getSharedPreferences("taqseem", MODE_PRIVATE)
        all = db.getFamilies(prefs.getInt("driveId", 0))
        if (tab == 0) {
            showToken()
        } else if (tab == 1) {
            findByCnic(cnicInput.text.toString())
        } else {
            findByName(nameInput.text.toString())
        }
    }

    override fun onDestroy() {
        db.close()
        super.onDestroy()
    }

    fun showToken() {
        if (token.isEmpty()) {
            tokenDisplay.text = getString(R.string.token_placeholder)
            tokenDisplay.setTextColor(getColor(R.color.border_strong))
        } else {
            tokenDisplay.text = token
            tokenDisplay.setTextColor(getColor(R.color.amber))
        }

        var family: Family? = null
        if (token.length >= 3) {
            var typed = showToken(token.toInt())
            for (f in all) {
                if (f.token == typed) {
                    family = f
                }
            }
        }
        showFamily(family, token.length >= 3)
    }

    fun findByCnic(text: String) {
        var family: Family? = null
        var digits = text.replace("-", "")
        if (digits.length == 13) {
            for (f in all) {
                if (f.cnic.replace("-", "") == digits) {
                    family = f
                }
            }
        }
        showFamily(family, digits.length == 13)
    }

    fun findByName(text: String) {
        var family: Family? = null
        var query = text.trim().lowercase()
        if (query.length >= 3) {
            for (f in all) {
                if (family == null && f.name.lowercase().contains(query)) {
                    family = f
                }
            }
        }
        showFamily(family, query.length >= 3)
    }

    fun showFamily(family: Family?, searched: Boolean) {
        found = family
        if (family == null) {
            familyCard.visibility = View.INVISIBLE
            if (searched) {
                notFound.visibility = View.VISIBLE
            } else {
                notFound.visibility = View.GONE
            }
            continueBtn.text = getString(R.string.continue_btn_plain)
            continueBtn.backgroundTintList = getColorStateList(R.color.green_faded)
        } else {
            familyCard.visibility = View.VISIBLE
            notFound.visibility = View.GONE
            foundToken.text = family.token
            foundName.text = family.name
            foundInfo.text = getString(R.string.members_area, family.members, family.area)

            if (family.status == "served") {
                foundStatus.text = getString(R.string.fully_served)
                foundStatus.setTextColor(getColor(R.color.success))
                foundStatus.backgroundTintList = getColorStateList(R.color.success_soft)
            } else if (family.status == "partly") {
                foundStatus.text = getString(R.string.partly_served)
                foundStatus.setTextColor(getColor(R.color.blue))
                foundStatus.backgroundTintList = getColorStateList(R.color.blue_soft)
            } else {
                foundStatus.text = getString(R.string.waiting)
                foundStatus.setTextColor(getColor(R.color.amber))
                foundStatus.backgroundTintList = getColorStateList(R.color.amber_soft)
            }

            continueBtn.text = getString(R.string.continue_with_token, family.token)
            continueBtn.backgroundTintList = getColorStateList(R.color.green)
        }
    }
}
