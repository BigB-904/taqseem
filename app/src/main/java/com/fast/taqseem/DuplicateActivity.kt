package com.fast.taqseem

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.android.volley.Request
import com.android.volley.Response
import com.android.volley.toolbox.StringRequest
import org.json.JSONObject

class DuplicateActivity : AppCompatActivity() {

    lateinit var db: MyDBHelper
    var dupId = 0
    var current: Duplicate? = null
    var tokenA = ""
    lateinit var mergeBtn: TextView
    lateinit var notSameBtn: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_duplicate)

        db = MyDBHelper(this)
        dupId = intent.getIntExtra("id", 0)

        var back = findViewById<ImageView>(R.id.back)
        var moreBtn = findViewById<ImageView>(R.id.moreBtn)
        mergeBtn = findViewById(R.id.mergeBtn)
        notSameBtn = findViewById(R.id.notSameBtn)

        mergeBtn.setOnClickListener {
            resolve("merge")
        }

        notSameBtn.setOnClickListener {
            resolve("different")
        }

        moreBtn.setOnClickListener {
            var duplicate = current
            if (duplicate != null) {
                var intent = Intent(this, FamilyDetailActivity::class.java)
                intent.putExtra("uid", duplicate.familyA)
                startActivity(intent)
            }
        }

        back.setOnClickListener {
            finish()
        }
    }

    override fun onResume() {
        super.onResume()
        show()
    }

    override fun onDestroy() {
        db.close()
        super.onDestroy()
    }

    fun show() {
        var prefs = getSharedPreferences("taqseem", MODE_PRIVATE)
        var driveId = prefs.getInt("driveId", 0)
        var duplicate = db.getDuplicate(driveId, dupId)
        if (duplicate == null && dupId > 0) {
            duplicate = db.getDuplicate(driveId, 0)
        }
        var a: Family? = null
        var b: Family? = null
        if (duplicate != null) {
            a = db.getFamily(duplicate.familyA)
            b = db.getFamily(duplicate.familyB)
        }
        if (duplicate == null || a == null || b == null) {
            Toast.makeText(this, getString(R.string.no_duplicates), Toast.LENGTH_SHORT).show()
            finish()
            return
        }
        current = duplicate
        tokenA = a.token

        findViewById<TextView>(R.id.flaggedText).text = getString(R.string.flagged_at, showTime(this, duplicate.createdAt))
        findViewById<TextView>(R.id.cnicText).text = a.cnic
        mergeBtn.text = getString(R.string.merge_into_token, a.token)

        var items = db.getItems(driveId)
        var gotA = gotItems(a.uid)
        var gotB = gotItems(b.uid)

        findViewById<TextView>(R.id.aToken).text = a.token
        findViewById<TextView>(R.id.aName).text = a.name
        findViewById<TextView>(R.id.aBy).text = a.addedByName
        findViewById<TextView>(R.id.aAdded).text = showTime(this, a.createdAt)
        findViewById<TextView>(R.id.aPhone).text = phoneText(a)
        findViewById<TextView>(R.id.aMembers).text = a.members.toString()
        findViewById<TextView>(R.id.aGot).text = itemNames(gotA, items)

        findViewById<TextView>(R.id.bToken).text = b.token
        findViewById<TextView>(R.id.bName).text = b.name
        findViewById<TextView>(R.id.bBy).text = b.addedByName
        findViewById<TextView>(R.id.bAdded).text = showTime(this, b.createdAt)
        findViewById<TextView>(R.id.bPhone).text = phoneText(b)
        findViewById<TextView>(R.id.bMembers).text = b.members.toString()
        findViewById<TextView>(R.id.bGot).text = itemNames(gotB, items)

        var both = ArrayList<Int>()
        for (id in gotA) {
            if (gotB.contains(id)) {
                both.add(id)
            }
        }
        var warnRow = findViewById<LinearLayout>(R.id.warnRow)
        if (both.size > 0) {
            findViewById<TextView>(R.id.warnText).text = getString(R.string.both_got, itemNames(both, items))
            warnRow.visibility = View.VISIBLE
        } else {
            warnRow.visibility = View.GONE
        }
    }

    fun gotItems(familyUid: String): ArrayList<Int> {
        var got = ArrayList<Int>()
        for (handover in db.getFamilyHandovers(familyUid)) {
            for (given in db.getHandoverItems(handover.uid)) {
                if (!got.contains(given.itemId)) {
                    got.add(given.itemId)
                }
            }
        }
        return got
    }

    fun itemNames(ids: ArrayList<Int>, items: ArrayList<Item>): String {
        var names = ""
        for (item in items) {
            if (ids.contains(item.id)) {
                if (names.isNotEmpty()) {
                    names = names + getString(R.string.list_separator)
                }
                names = names + itemName(this, item.name)
            }
        }
        if (names.isEmpty()) {
            names = getString(R.string.nothing_yet)
        }
        return names
    }

    fun phoneText(family: Family): String {
        if (family.phone.isEmpty()) {
            return getString(R.string.no_phone)
        }
        return family.phone
    }

    fun resolve(action: String) {
        var duplicate = current
        if (duplicate == null) {
            return
        }
        var chosen: Duplicate = duplicate
        mergeBtn.isEnabled = false
        notSameBtn.isEnabled = false

        var prefs = getSharedPreferences("taqseem", MODE_PRIVATE)
        var request = object : StringRequest(
            Request.Method.POST,
            serverUrl(this, "resolve_duplicate.php"),
            Response.Listener { response ->
                mergeBtn.isEnabled = true
                notSameBtn.isEnabled = true
                try {
                    var obj = JSONObject(response)
                    if (obj.getInt("status") == 1) {
                        if (action == "merge") {
                            db.mergeFamilies(chosen)
                            Toast.makeText(this, getString(R.string.merged_into, tokenA), Toast.LENGTH_SHORT).show()
                        } else {
                            db.setDuplicateStatus(chosen.id, "different")
                            Toast.makeText(this, getString(R.string.kept_toast), Toast.LENGTH_SHORT).show()
                        }
                        dupId = 0
                        if (db.getDuplicate(prefs.getInt("driveId", 0), 0) == null) {
                            finish()
                        } else {
                            show()
                        }
                    } else {
                        Toast.makeText(this, getString(R.string.error_server), Toast.LENGTH_LONG).show()
                    }
                } catch (e: Exception) {
                    Toast.makeText(this, getString(R.string.error_server), Toast.LENGTH_LONG).show()
                }
            },
            Response.ErrorListener { error ->
                mergeBtn.isEnabled = true
                notSameBtn.isEnabled = true
                Toast.makeText(this, getString(R.string.error_server), Toast.LENGTH_LONG).show()
            }
        ) {
            override fun getParams(): MutableMap<String, String> {
                var params = HashMap<String, String>()
                params["id"] = chosen.id.toString()
                params["user_id"] = prefs.getInt("userId", 0).toString()
                params["action"] = action
                return params
            }
        }
        sendRequest(this, request)
    }
}
