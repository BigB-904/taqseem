package com.fast.taqseem

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Bundle
import android.util.Base64
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.RelativeLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.squareup.picasso.Picasso
import java.io.ByteArrayOutputStream

class RegisterNeedsActivity : AppCompatActivity() {

    var urgency = "normal"
    var hasPhoto = false
    var photoText = ""
    lateinit var photo: ImageView
    lateinit var photoHint: LinearLayout
    lateinit var photoSaved: LinearLayout
    lateinit var retake: LinearLayout
    lateinit var photoError: TextView

    var cameraLauncher = registerForActivityResult(ActivityResultContracts.TakePicturePreview()) { bitmap ->
        if (bitmap != null) {
            var stream = ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.JPEG, 80, stream)
            photoText = Base64.encodeToString(stream.toByteArray(), Base64.NO_WRAP)
            photo.setImageBitmap(bitmap)
            photo.visibility = View.VISIBLE
            photoSaved.visibility = View.VISIBLE
            retake.visibility = View.VISIBLE
            photoHint.visibility = View.GONE
            photoError.visibility = View.GONE
            hasPhoto = true
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register_needs)

        var close = findViewById<ImageView>(R.id.close)
        var title = findViewById<TextView>(R.id.title)
        var area = findViewById<EditText>(R.id.area)
        var areaError = findViewById<TextView>(R.id.areaError)
        var photoBox = findViewById<RelativeLayout>(R.id.photoBox)
        var saveBtn = findViewById<TextView>(R.id.saveBtn)
        photo = findViewById(R.id.photo)
        photoHint = findViewById(R.id.photoHint)
        photoSaved = findViewById(R.id.photoSaved)
        retake = findViewById(R.id.retake)
        photoError = findViewById(R.id.photoError)

        var needs = arrayOf(
            findViewById<TextView>(R.id.needFood),
            findViewById<TextView>(R.id.needShelter),
            findViewById<TextView>(R.id.needMedicine),
            findViewById<TextView>(R.id.needClothes),
            findViewById<TextView>(R.id.needWater),
            findViewById<TextView>(R.id.needBaby)
        )
        var needKeys = arrayOf("food", "shelter", "medicine", "clothes", "water", "baby")
        needs[0].isSelected = true
        needs[1].isSelected = true

        var prefs = getSharedPreferences("taqseem", MODE_PRIVATE)
        area.setText(prefs.getString("lastArea", ""))

        for (chip in needs) {
            chip.setOnClickListener {
                chip.isSelected = !chip.isSelected
                showNeed(chip)
            }
        }

        var options = arrayOf(
            findViewById<LinearLayout>(R.id.urgencyNormal),
            findViewById<LinearLayout>(R.id.urgencyHigh),
            findViewById<LinearLayout>(R.id.urgencyCritical)
        )
        var optionTexts = arrayOf(
            findViewById<TextView>(R.id.urgencyNormalText),
            findViewById<TextView>(R.id.urgencyHighText),
            findViewById<TextView>(R.id.urgencyCriticalText)
        )
        var levels = arrayOf("normal", "high", "critical")
        var selectedBacks = arrayOf(R.drawable.bg_urgency_normal, R.drawable.bg_urgency_high, R.drawable.bg_urgency_critical)
        var selectedColors = arrayOf(R.color.text_dark, R.color.orange, R.color.red)

        for (i in 0..2) {
            options[i].setOnClickListener {
                urgency = levels[i]
                for (j in 0..2) {
                    if (i == j) {
                        options[j].setBackgroundResource(selectedBacks[j])
                        optionTexts[j].setTextColor(getColor(selectedColors[j]))
                    } else {
                        options[j].setBackgroundResource(R.drawable.bg_input_normal)
                        optionTexts[j].setTextColor(getColor(R.color.text_dark))
                    }
                }
            }
        }
        options[0].performClick()

        var editUid = intent.getStringExtra("editUid")
        var editing: Family? = null
        if (editUid != null) {
            var db = MyDBHelper(this)
            editing = db.getFamily(editUid)
            db.close()
        }
        if (editing != null) {
            title.text = getString(R.string.edit_family)
            saveBtn.text = getString(R.string.save_changes)
            area.setText(editing.area)

            var chosen = editing.needs.split(",")
            for (i in 0..5) {
                needs[i].isSelected = chosen.contains(needKeys[i])
                showNeed(needs[i])
            }

            for (i in 0..2) {
                if (levels[i] == editing.urgency) {
                    options[i].performClick()
                }
            }

            if (editing.photo.isNotEmpty()) {
                var b = Base64.decode(editing.photo, Base64.DEFAULT)
                photo.setImageBitmap(BitmapFactory.decodeByteArray(b, 0, b.size))
            } else if (editing.photoUrl.isNotEmpty()) {
                Picasso.get().load(editing.photoUrl).into(photo)
            }
            if (editing.photo.isNotEmpty() || editing.photoUrl.isNotEmpty()) {
                photo.visibility = View.VISIBLE
                photoSaved.visibility = View.VISIBLE
                retake.visibility = View.VISIBLE
                photoHint.visibility = View.GONE
                hasPhoto = true
            }
        }

        photoBox.setOnClickListener {
            cameraLauncher.launch(null)
        }

        retake.setOnClickListener {
            cameraLauncher.launch(null)
        }

        saveBtn.setOnClickListener {
            var ok = true

            if (area.text.toString().trim().isEmpty()) {
                areaError.visibility = View.VISIBLE
                ok = false
            } else {
                areaError.visibility = View.GONE
            }

            if (!hasPhoto) {
                photoError.visibility = View.VISIBLE
                ok = false
            }

            var family = editing
            if (ok && family != null) {
                saveBtn.isEnabled = false
                var chosen = ""
                for (i in 0..5) {
                    if (needs[i].isSelected) {
                        if (chosen.isNotEmpty()) {
                            chosen = chosen + ","
                        }
                        chosen = chosen + needKeys[i]
                    }
                }

                family.name = intent.getStringExtra("name").toString()
                family.cnic = intent.getStringExtra("cnic").toString()
                family.phone = intent.getStringExtra("phone").toString()
                family.members = intent.getIntExtra("members", 1)
                family.area = area.text.toString().trim()
                family.needs = chosen
                family.urgency = urgency
                if (photoText.isNotEmpty()) {
                    family.photo = photoText
                    family.photoUrl = ""
                }

                var db = MyDBHelper(this)
                db.updateFamily(family)
                db.close()
                syncNow(this)

                Toast.makeText(this, getString(R.string.changes_saved), Toast.LENGTH_SHORT).show()
                setResult(RESULT_OK)
                finish()
            } else if (ok) {
                saveBtn.isEnabled = false
                var db = MyDBHelper(this)
                var driveId = prefs.getInt("driveId", 0)
                var drive = db.getDrive(driveId)
                var token = 0
                if (drive != null) {
                    token = db.nextToken(driveId, drive.tokenStart, drive.tokenEnd)
                }

                if (drive == null || drive.tokenStart == 0 || token > drive.tokenEnd) {
                    db.close()
                    saveBtn.isEnabled = true
                    Toast.makeText(this, getString(R.string.error_tokens_used), Toast.LENGTH_LONG).show()
                } else {
                    var chosen = ""
                    for (i in 0..5) {
                        if (needs[i].isSelected) {
                            if (chosen.isNotEmpty()) {
                                chosen = chosen + ","
                            }
                            chosen = chosen + needKeys[i]
                        }
                    }

                    var userId = prefs.getInt("userId", 0)
                    var family = Family()
                    family.uid = userId.toString() + "-" + System.currentTimeMillis()
                    family.driveId = driveId
                    family.token = showToken(token)
                    family.name = intent.getStringExtra("name").toString()
                    family.cnic = intent.getStringExtra("cnic").toString()
                    family.phone = intent.getStringExtra("phone").toString()
                    family.area = area.text.toString().trim()
                    family.members = intent.getIntExtra("members", 1)
                    family.needs = chosen
                    family.urgency = urgency
                    family.photo = photoText
                    family.addedBy = userId
                    family.addedByName = prefs.getString("name", "").toString()
                    family.createdAt = System.currentTimeMillis()
                    family.uploaded = false
                    var saved = db.insertFamily(family)
                    db.close()

                    if (saved == -1L) {
                        saveBtn.isEnabled = true
                        Toast.makeText(this, getString(R.string.error_save), Toast.LENGTH_LONG).show()
                    } else {
                        var editor = prefs.edit()
                        editor.putString("lastArea", family.area)
                        editor.commit()
                        syncNow(this)

                        var next = Intent(this, TokenIssuedActivity::class.java)
                        next.putExtra("uid", family.uid)
                        next.putExtra("token", family.token)
                        next.putExtra("name", family.name)
                        next.putExtra("cnic", family.cnic)
                        next.putExtra("members", family.members)
                        next.putExtra("area", family.area)
                        next.putExtra("urgency", family.urgency)
                        startActivity(next)

                        setResult(RESULT_OK)
                        finish()
                    }
                }
            }
        }

        close.setOnClickListener {
            var closeIntent = Intent()
            closeIntent.putExtra("closed", true)
            setResult(RESULT_CANCELED, closeIntent)
            finish()
        }
    }

    fun showNeed(chip: TextView) {
        if (chip.isSelected) {
            chip.setBackgroundResource(R.drawable.bg_chip_on)
            chip.setTextColor(getColor(R.color.white))
            chip.setCompoundDrawablesRelativeWithIntrinsicBounds(R.drawable.ic_check_white, 0, 0, 0)
        } else {
            chip.setBackgroundResource(R.drawable.bg_chip)
            chip.setTextColor(getColor(R.color.text_dark))
            chip.setCompoundDrawablesRelativeWithIntrinsicBounds(0, 0, 0, 0)
        }
    }
}
