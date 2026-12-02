package com.fast.taqseem

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat

class LanguageActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_language)

        var lang = getString(R.string.current_lang)

        var englishCard = findViewById<LinearLayout>(R.id.englishCard)
        var urduCard = findViewById<LinearLayout>(R.id.urduCard)
        var englishRadio = findViewById<ImageView>(R.id.englishRadio)
        var urduRadio = findViewById<ImageView>(R.id.urduRadio)
        var continueBtn = findViewById<TextView>(R.id.continueBtn)

        if (lang == "ur") {
            englishCard.setBackgroundResource(R.drawable.bg_card)
            englishRadio.setImageResource(R.drawable.ic_radio_off)
            urduCard.setBackgroundResource(R.drawable.bg_card_selected)
            urduRadio.setImageResource(R.drawable.ic_radio_on)
        }

        englishCard.setOnClickListener {
            if (lang != "en") {
                AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags("en"))
            }
        }

        urduCard.setOnClickListener {
            if (lang != "ur") {
                AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags("ur"))
            }
        }

        continueBtn.setOnClickListener {
            var intent = Intent(this, Intro1Activity::class.java)
            startActivity(intent)
        }
    }
}
