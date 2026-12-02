package com.fast.taqseem

import android.content.Intent
import android.graphics.Bitmap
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
import java.io.ByteArrayOutputStream

class ChooseItemsActivity : AppCompatActivity() {

    lateinit var db: MyDBHelper
    var hasPhoto = false
    var photoText = ""
    var familyUid = ""
    var token = ""
    var name = ""
    var items = ArrayList<Item>()
    var checked = ArrayList<Boolean>()
    var counts = ArrayList<Int>()
    var reasons = ArrayList<String>()
    var warnings = ArrayList<String>()
    var infos = ArrayList<String>()
    lateinit var adapter: ChooseItemAdapter
    lateinit var saveBtn: TextView
    lateinit var photoNote: LinearLayout
    lateinit var photo: ImageView
    lateinit var photoHint: LinearLayout
    lateinit var retake: LinearLayout

    var cameraLauncher = registerForActivityResult(ActivityResultContracts.TakePicturePreview()) { bitmap ->
        if (bitmap != null) {
            var stream = ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.JPEG, 80, stream)
            photoText = Base64.encodeToString(stream.toByteArray(), Base64.NO_WRAP)
            photo.setImageBitmap(bitmap)
            photo.visibility = View.VISIBLE
            retake.visibility = View.VISIBLE
            photoHint.visibility = View.GONE
            hasPhoto = true
            updateSave()
        }
    }

    var receivedLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        if (it.resultCode == RESULT_OK) {
            var position = it.data?.getIntExtra("position", -1)
            if (position != null && position >= 0 && position < items.size) {
                checked[position] = true
                reasons[position] = it.data?.getStringExtra("reason").toString()
                adapter.notifyItemChanged(position)
                updateSave()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_choose_items)

        var back = findViewById<ImageView>(R.id.back)
        var subtitle = findViewById<TextView>(R.id.subtitle)
        var photoBox = findViewById<RelativeLayout>(R.id.photoBox)
        var itemsList = findViewById<RecyclerView>(R.id.itemsList)
        saveBtn = findViewById(R.id.saveBtn)
        photoNote = findViewById(R.id.photoNote)
        photo = findViewById(R.id.photo)
        photoHint = findViewById(R.id.photoHint)
        retake = findViewById(R.id.retake)

        db = MyDBHelper(this)
        var prefs = getSharedPreferences("taqseem", MODE_PRIVATE)
        var driveId = prefs.getInt("driveId", 0)

        var family: Family? = null
        var uidExtra = intent.getStringExtra("uid")
        if (uidExtra != null) {
            family = db.getFamily(uidExtra)
        } else {
            var tokenExtra = intent.getStringExtra("token")
            for (f in db.getFamilies(driveId)) {
                if (f.token == tokenExtra) {
                    family = f
                }
            }
        }
        if (family == null) {
            Toast.makeText(this, getString(R.string.family_not_found), Toast.LENGTH_LONG).show()
            finish()
            return
        }
        familyUid = family.uid
        token = family.token
        name = family.name
        subtitle.text = getString(R.string.token_and_name, token, name)

        items = db.getItems(driveId)
        for (item in items) {
            checked.add(false)
            counts.add(item.perFamily)
            reasons.add("")

            var record = db.lastItemRecord(familyUid, item.id)
            if (record == null) {
                warnings.add("")
            } else {
                warnings.add(getString(R.string.received_warning, showTime(this, record.createdAt), record.givenByName))
            }

            if (item.stock > 0) {
                var left = item.stock - db.handedOut(driveId, item.id)
                if (left < 0) {
                    left = 0
                }
                infos.add(getString(R.string.item_info_left, item.perFamily, left))
            } else {
                infos.add(getString(R.string.item_info_plain, item.perFamily))
            }
        }

        adapter = ChooseItemAdapter(items, this)
        itemsList.layoutManager = LinearLayoutManager(this)
        itemsList.adapter = adapter

        photoBox.setOnClickListener {
            cameraLauncher.launch(null)
        }

        retake.setOnClickListener {
            cameraLauncher.launch(null)
        }

        saveBtn.setOnClickListener {
            if (countChecked() == 0) {
                Toast.makeText(this, getString(R.string.pick_one_item), Toast.LENGTH_SHORT).show()
            } else if (!hasPhoto) {
                Toast.makeText(this, getString(R.string.add_photo_to_save), Toast.LENGTH_SHORT).show()
            } else {
                saveBtn.isEnabled = false
                var userId = prefs.getInt("userId", 0)
                var handover = Handover()
                handover.uid = userId.toString() + "-" + System.currentTimeMillis()
                handover.driveId = driveId
                handover.familyUid = familyUid
                handover.photo = photoText
                handover.givenBy = userId
                handover.givenByName = prefs.getString("name", "").toString()
                handover.createdAt = System.currentTimeMillis()
                handover.uploaded = false

                if (db.insertHandover(handover) == -1L) {
                    saveBtn.isEnabled = true
                    Toast.makeText(this, getString(R.string.error_save), Toast.LENGTH_LONG).show()
                } else {
                    for (i in 0 until items.size) {
                        if (checked[i]) {
                            db.insertHandoverItem(HandoverItem(handover.uid, items[i].id, counts[i], reasons[i]))
                        }
                    }
                    syncNow(this)

                    var intent = Intent(this, HandoverSavedActivity::class.java)
                    intent.putExtra("uid", handover.uid)
                    intent.putExtra("token", token)
                    intent.putExtra("name", name)
                    startActivity(intent)

                    setResult(RESULT_OK)
                    finish()
                }
            }
        }

        back.setOnClickListener {
            finish()
        }

        updateSave()
    }

    override fun onDestroy() {
        db.close()
        super.onDestroy()
    }

    fun toggleItem(position: Int) {
        if (!checked[position] && warnings[position].isNotEmpty()) {
            var intent = Intent(this, AlreadyReceivedActivity::class.java)
            intent.putExtra("position", position)
            intent.putExtra("itemId", items[position].id)
            intent.putExtra("familyUid", familyUid)
            intent.putExtra("token", token)
            intent.putExtra("name", name)
            receivedLauncher.launch(intent)
        } else {
            checked[position] = !checked[position]
            if (!checked[position]) {
                reasons[position] = ""
            }
            adapter.notifyItemChanged(position)
            updateSave()
        }
    }

    fun countChecked(): Int {
        var count = 0
        for (one in checked) {
            if (one) {
                count = count + 1
            }
        }
        return count
    }

    fun updateSave() {
        var count = countChecked()
        if (count == 1) {
            saveBtn.text = getString(R.string.save_handover_one)
        } else {
            saveBtn.text = getString(R.string.save_handover, count)
        }

        if (count > 0 && hasPhoto) {
            saveBtn.backgroundTintList = getColorStateList(R.color.green)
        } else {
            saveBtn.backgroundTintList = getColorStateList(R.color.green_faded)
        }

        if (hasPhoto) {
            photoNote.visibility = View.GONE
        } else {
            photoNote.visibility = View.VISIBLE
        }
    }
}
