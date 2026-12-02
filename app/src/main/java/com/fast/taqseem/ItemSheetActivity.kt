package com.fast.taqseem

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class ItemSheetActivity : AppCompatActivity() {

    var perFamily = 1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_item_sheet)

        var dim = findViewById<View>(R.id.dim)
        var icon = findViewById<ImageView>(R.id.icon)
        var name = findViewById<TextView>(R.id.name)
        var minus = findViewById<ImageView>(R.id.minus)
        var plus = findViewById<ImageView>(R.id.plus)
        var perFamilyText = findViewById<TextView>(R.id.perFamily)
        var stock = findViewById<EditText>(R.id.stock)
        var saveBtn = findViewById<TextView>(R.id.saveBtn)
        var removeBtn = findViewById<TextView>(R.id.removeBtn)

        var itemKey = intent.getStringExtra("name").toString()
        var position = intent.getIntExtra("position", 0)
        perFamily = intent.getIntExtra("perFamily", 1)
        var stockValue = intent.getIntExtra("stock", 0)

        name.text = itemName(this, itemKey)
        icon.setImageResource(itemIcon(itemKey))
        icon.imageTintList = getColorStateList(itemColor(itemKey))
        icon.backgroundTintList = getColorStateList(itemSoftColor(itemKey))
        perFamilyText.text = perFamily.toString()
        if (stockValue > 0) {
            stock.setText(stockValue.toString())
        }

        minus.setOnClickListener {
            if (perFamily > 1) {
                perFamily = perFamily - 1
                perFamilyText.text = perFamily.toString()
            }
        }

        plus.setOnClickListener {
            if (perFamily < 20) {
                perFamily = perFamily + 1
                perFamilyText.text = perFamily.toString()
            }
        }

        saveBtn.setOnClickListener {
            var number = 0
            var text = stock.text.toString().trim()
            if (text.isNotEmpty()) {
                number = text.toInt()
            }

            var result = Intent()
            result.putExtra("position", position)
            result.putExtra("perFamily", perFamily)
            result.putExtra("stock", number)
            result.putExtra("removed", false)
            setResult(RESULT_OK, result)
            finish()
        }

        removeBtn.setOnClickListener {
            var result = Intent()
            result.putExtra("position", position)
            result.putExtra("removed", true)
            setResult(RESULT_OK, result)
            finish()
        }

        dim.setOnClickListener {
            finish()
        }
    }
}
