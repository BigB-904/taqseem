package com.fast.taqseem

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.android.volley.Request
import com.android.volley.Response
import com.android.volley.toolbox.StringRequest
import org.json.JSONArray
import org.json.JSONObject

class NewDriveItemsActivity : AppCompatActivity() {

    var items = ArrayList<Item>()
    var quickKeys = arrayOf("blanket", "clothes", "water", "baby_food")
    lateinit var adapter: DriveItemAdapter
    lateinit var quickChips: Array<TextView>
    lateinit var quickLabel: TextView

    var sheetLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        if (it.resultCode == RESULT_OK) {
            var data = it.data
            if (data != null) {
                var position = data.getIntExtra("position", -1)
                if (position >= 0 && position < items.size) {
                    if (data.getBooleanExtra("removed", false)) {
                        items.removeAt(position)
                    } else {
                        items[position].perFamily = data.getIntExtra("perFamily", 1)
                        items[position].stock = data.getIntExtra("stock", 0)
                    }
                    adapter.notifyDataSetChanged()
                    updateQuick()
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_new_drive_items)

        var close = findViewById<ImageView>(R.id.close)
        var itemsList = findViewById<RecyclerView>(R.id.itemsList)
        var addAnother = findViewById<LinearLayout>(R.id.addAnother)
        var addBox = findViewById<LinearLayout>(R.id.addBox)
        var newItemName = findViewById<EditText>(R.id.newItemName)
        var addItemBtn = findViewById<TextView>(R.id.addItemBtn)
        var createBtn = findViewById<TextView>(R.id.createBtn)
        quickLabel = findViewById(R.id.quickLabel)

        quickChips = arrayOf(
            findViewById<TextView>(R.id.quickBlanket),
            findViewById<TextView>(R.id.quickClothes),
            findViewById<TextView>(R.id.quickWater),
            findViewById<TextView>(R.id.quickBabyFood)
        )

        items.add(Item(0, 0, "ration", 1, 0))
        items.add(Item(0, 0, "tent", 1, 0))
        items.add(Item(0, 0, "medicine", 1, 0))
        items.add(Item(0, 0, "hygiene", 1, 0))

        adapter = DriveItemAdapter(items, this)
        itemsList.layoutManager = LinearLayoutManager(this)
        itemsList.adapter = adapter
        updateQuick()

        for (i in 0..3) {
            quickChips[i].setOnClickListener {
                addItem(quickKeys[i])
            }
        }

        addAnother.setOnClickListener {
            addBox.visibility = View.VISIBLE
            addAnother.visibility = View.GONE
            newItemName.requestFocus()
        }

        addItemBtn.setOnClickListener {
            var name = newItemName.text.toString().trim()
            if (name.isNotEmpty()) {
                if (addItem(name)) {
                    newItemName.setText("")
                    addBox.visibility = View.GONE
                    addAnother.visibility = View.VISIBLE
                }
            }
        }

        createBtn.setOnClickListener {
            if (items.size == 0) {
                Toast.makeText(this, getString(R.string.error_no_items), Toast.LENGTH_SHORT).show()
            } else {
                createBtn.isEnabled = false
                createBtn.text = getString(R.string.please_wait)

                var list = JSONArray()
                for (item in items) {
                    var obj = JSONObject()
                    obj.put("name", item.name)
                    obj.put("per_family", item.perFamily)
                    obj.put("stock", item.stock)
                    list.put(obj)
                }

                var prefs = getSharedPreferences("taqseem", MODE_PRIVATE)
                var driveName = intent.getStringExtra("driveName").toString()

                var request = object : StringRequest(
                    Request.Method.POST,
                    serverUrl(this, "create_drive.php"),
                    Response.Listener { response ->
                        createBtn.isEnabled = true
                        createBtn.text = getString(R.string.create_drive)
                        try {
                            var obj = JSONObject(response)
                            if (obj.getInt("status") == 1) {
                                var db = MyDBHelper(this)
                                saveDriveJson(db, obj)
                                db.close()

                                var editor = prefs.edit()
                                editor.putInt("driveId", obj.getInt("drive_id"))
                                editor.putString("driveCode", obj.getString("code"))
                                editor.putString("driveName", driveName)
                                editor.commit()

                                var result = Intent()
                                result.putExtra("code", obj.getString("code"))
                                result.putExtra("name", driveName)
                                setResult(RESULT_OK, result)
                                finish()
                            } else {
                                Toast.makeText(this, getString(R.string.error_server), Toast.LENGTH_LONG).show()
                            }
                        } catch (e: Exception) {
                            Toast.makeText(this, getString(R.string.error_server), Toast.LENGTH_LONG).show()
                        }
                    },
                    Response.ErrorListener { error ->
                        createBtn.isEnabled = true
                        createBtn.text = getString(R.string.create_drive)
                        Toast.makeText(this, getString(R.string.error_server), Toast.LENGTH_LONG).show()
                    }
                ) {
                    override fun getParams(): MutableMap<String, String> {
                        var params = HashMap<String, String>()
                        params["coordinator_id"] = prefs.getInt("userId", 0).toString()
                        params["name"] = driveName
                        params["area"] = intent.getStringExtra("area").toString()
                        params["starts"] = intent.getStringExtra("starts").toString()
                        params["ends"] = intent.getStringExtra("ends").toString()
                        params["organisation"] = intent.getStringExtra("organisation").toString()
                        params["notes"] = intent.getStringExtra("notes").toString()
                        params["items"] = list.toString()
                        return params
                    }
                }
                sendRequest(this, request)
            }
        }

        close.setOnClickListener {
            var intent = Intent()
            intent.putExtra("closed", true)
            setResult(RESULT_CANCELED, intent)
            finish()
        }
    }

    fun addItem(name: String): Boolean {
        for (item in items) {
            if (item.name.lowercase() == name.lowercase() || itemName(this, item.name).lowercase() == name.lowercase()) {
                Toast.makeText(this, getString(R.string.error_item_exists), Toast.LENGTH_SHORT).show()
                return false
            }
        }
        items.add(Item(0, 0, name, 1, 0))
        adapter.notifyDataSetChanged()
        updateQuick()
        return true
    }

    fun editItem(position: Int) {
        var item = items[position]
        var intent = Intent(this, ItemSheetActivity::class.java)
        intent.putExtra("position", position)
        intent.putExtra("name", item.name)
        intent.putExtra("perFamily", item.perFamily)
        intent.putExtra("stock", item.stock)
        sheetLauncher.launch(intent)
    }

    fun updateQuick() {
        var shown = 0
        for (i in 0..3) {
            var found = false
            for (item in items) {
                if (item.name == quickKeys[i]) {
                    found = true
                }
            }
            if (found) {
                quickChips[i].visibility = View.GONE
            } else {
                quickChips[i].visibility = View.VISIBLE
                shown = shown + 1
            }
        }
        if (shown == 0) {
            quickLabel.visibility = View.GONE
        } else {
            quickLabel.visibility = View.VISIBLE
        }
    }
}
