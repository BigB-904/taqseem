package com.fast.taqseem

import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.util.Base64
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.RelativeLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.squareup.picasso.Picasso

class FamilyDetailActivity : AppCompatActivity() {

    lateinit var db: MyDBHelper
    var uid = ""
    var rows = ArrayList<HistoryRow>()
    var items = ArrayList<Item>()
    lateinit var adapter: HistoryAdapter

    var itemsLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        if (it.resultCode == RESULT_OK) {
            finish()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_family_detail)

        var back = findViewById<ImageView>(R.id.back)
        var historyList = findViewById<RecyclerView>(R.id.historyList)

        db = MyDBHelper(this)
        var prefs = getSharedPreferences("taqseem", MODE_PRIVATE)
        items = db.getItems(prefs.getInt("driveId", 0))

        var uidExtra = intent.getStringExtra("uid")
        if (uidExtra != null) {
            uid = uidExtra
        } else {
            var tokenExtra = intent.getStringExtra("token")
            for (f in db.getFamilies(prefs.getInt("driveId", 0))) {
                if (f.token == tokenExtra) {
                    uid = f.uid
                }
            }
        }

        adapter = HistoryAdapter(rows, items, this)
        historyList.layoutManager = LinearLayoutManager(this)
        historyList.adapter = adapter

        back.setOnClickListener {
            finish()
        }
    }

    override fun onResume() {
        super.onResume()
        showFamily()
    }

    override fun onDestroy() {
        db.close()
        super.onDestroy()
    }

    fun showFamily() {
        var family = db.getFamily(uid)
        if (family == null) {
            Toast.makeText(this, getString(R.string.family_not_found), Toast.LENGTH_LONG).show()
            finish()
            return
        }

        var editBtn = findViewById<ImageView>(R.id.editBtn)
        var moreBtn = findViewById<ImageView>(R.id.moreBtn)
        var photoBox = findViewById<RelativeLayout>(R.id.photoBox)
        var familyPhoto = findViewById<ImageView>(R.id.familyPhoto)
        var photoLabel = findViewById<TextView>(R.id.photoLabel)
        var token = findViewById<TextView>(R.id.token)
        var name = findViewById<TextView>(R.id.name)
        var urgencyTag = findViewById<TextView>(R.id.urgencyTag)
        var statusTag = findViewById<TextView>(R.id.statusTag)
        var cnic = findViewById<TextView>(R.id.cnic)
        var phone = findViewById<TextView>(R.id.phone)
        var members = findViewById<TextView>(R.id.members)
        var area = findViewById<TextView>(R.id.area)
        var callBtn = findViewById<ImageView>(R.id.callBtn)
        var itemsCount = findViewById<TextView>(R.id.itemsCount)
        var historyCard = findViewById<LinearLayout>(R.id.historyCard)
        var noHistory = findViewById<TextView>(R.id.noHistory)
        var recordBtn = findViewById<TextView>(R.id.recordBtn)

        photoBox.clipToOutline = true
        if (family.photo.isNotEmpty()) {
            var b = Base64.decode(family.photo, Base64.DEFAULT)
            var bitmap = BitmapFactory.decodeByteArray(b, 0, b.size)
            familyPhoto.setImageBitmap(bitmap)
            familyPhoto.visibility = View.VISIBLE
            photoLabel.text = getString(R.string.photo_on_phone)
        } else if (family.photoUrl.isNotEmpty()) {
            Picasso.get().load(family.photoUrl).into(familyPhoto)
            familyPhoto.visibility = View.VISIBLE
            photoLabel.text = getString(R.string.photo_server_on, showShortDate(this, dateOf(family.createdAt)))
        } else {
            familyPhoto.visibility = View.GONE
            photoLabel.text = getString(R.string.photo_saved)
        }

        token.text = family.token
        name.text = family.name
        cnic.text = family.cnic
        members.text = getString(R.string.people_count, family.members)
        area.text = family.area

        if (family.phone.isEmpty()) {
            phone.text = getString(R.string.no_phone)
            callBtn.visibility = View.GONE
        } else {
            phone.text = family.phone
            callBtn.visibility = View.VISIBLE
        }

        if (family.urgency == "critical") {
            urgencyTag.visibility = View.VISIBLE
            urgencyTag.text = getString(R.string.critical)
            urgencyTag.setTextColor(getColor(R.color.red))
            urgencyTag.backgroundTintList = getColorStateList(R.color.red_soft)
        } else if (family.urgency == "high") {
            urgencyTag.visibility = View.VISIBLE
            urgencyTag.text = getString(R.string.high)
            urgencyTag.setTextColor(getColor(R.color.orange))
            urgencyTag.backgroundTintList = getColorStateList(R.color.orange_soft)
        } else {
            urgencyTag.visibility = View.GONE
        }

        if (family.status == "served") {
            statusTag.text = getString(R.string.fully_served)
            statusTag.setTextColor(getColor(R.color.success))
            statusTag.backgroundTintList = getColorStateList(R.color.success_soft)
        } else if (family.status == "partly") {
            statusTag.text = getString(R.string.partly_served)
            statusTag.setTextColor(getColor(R.color.blue))
            statusTag.backgroundTintList = getColorStateList(R.color.blue_soft)
        } else {
            statusTag.text = getString(R.string.waiting)
            statusTag.setTextColor(getColor(R.color.amber))
            statusTag.backgroundTintList = getColorStateList(R.color.amber_soft)
        }

        rows.clear()
        var got = ArrayList<Int>()
        for (one in db.getFamilyHandovers(uid)) {
            var handover = db.getHandover(one.uid)
            if (handover != null) {
                for (item in db.getHandoverItems(handover.uid)) {
                    rows.add(HistoryRow(handover, item))
                    if (!got.contains(item.itemId)) {
                        got.add(item.itemId)
                    }
                }
            }
        }
        adapter.notifyDataSetChanged()
        itemsCount.text = getString(R.string.items_of, got.size, items.size)

        if (rows.size == 0) {
            historyCard.visibility = View.GONE
            noHistory.visibility = View.VISIBLE
        } else {
            historyCard.visibility = View.VISIBLE
            noHistory.visibility = View.GONE
        }

        callBtn.setOnClickListener {
            var intent = Intent(Intent.ACTION_DIAL)
            intent.data = Uri.parse("tel:" + family.phone)
            startActivity(intent)
        }

        editBtn.setOnClickListener {
            var prefs = getSharedPreferences("taqseem", MODE_PRIVATE)
            if (prefs.getString("role", "volunteer") == "coordinator" || family.addedBy == prefs.getInt("userId", 0)) {
                var intent = Intent(this, RegisterFamilyActivity::class.java)
                intent.putExtra("editUid", family.uid)
                startActivity(intent)
            } else {
                Toast.makeText(this, getString(R.string.edit_family_note), Toast.LENGTH_SHORT).show()
            }
        }

        moreBtn.setOnClickListener {
            var intent = Intent(Intent.ACTION_SEND)
            intent.setType("text/plain")
            intent.putExtra(Intent.EXTRA_TEXT, getString(R.string.share_family_text, family.token, family.name))
            startActivity(intent)
        }

        recordBtn.setOnClickListener {
            var intent = Intent(this, ChooseItemsActivity::class.java)
            intent.putExtra("uid", family.uid)
            intent.putExtra("token", family.token)
            intent.putExtra("name", family.name)
            itemsLauncher.launch(intent)
        }
    }
}
