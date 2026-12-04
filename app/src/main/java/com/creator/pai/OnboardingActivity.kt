package com.creator.pai

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.widget.Button
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class OnboardingActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val prefs: SharedPreferences = getSharedPreferences("PAI_Prefs", MODE_PRIVATE)
        if (prefs.contains("creator_niche")) {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
            return
        }

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(64, 120, 64, 64)
        }

        val title = TextView(this).apply {
            text = "Select Creator Modeling Style"
            textSize = 22f
        }

        val radioGroup = RadioGroup(this).apply {
            orientation = RadioGroup.VERTICAL
            setPadding(0, 32, 0, 32)
        }

        val editorialBtn = RadioButton(this).apply {
            text = "High Fashion & Editorial"
            id = 1
        }
        val streetwearBtn = RadioButton(this).apply {
            text = "Streetwear & Oversized"
            id = 2
        }
        val lifestyleBtn = RadioButton(this).apply {
            text = "Lifestyle & Portrait"
            id = 3
        }
        val fitnessBtn = RadioButton(this).apply {
            text = "Athletic & Physique"
            id = 4
        }

        radioGroup.addView(editorialBtn)
        radioGroup.addView(streetwearBtn)
        radioGroup.addView(lifestyleBtn)
        radioGroup.addView(fitnessBtn)
        radioGroup.check(1)

        val saveBtn = Button(this).apply {
            text = "Launch Studio"
            setOnClickListener {
                val selectedNiche = when (radioGroup.checkedRadioButtonId) {
                    2 -> "Streetwear"
                    3 -> "Lifestyle"
                    4 -> "Fitness"
                    else -> "Editorial"
                }
                prefs.edit().putString("creator_niche", selectedNiche).apply()

                startActivity(Intent(this@OnboardingActivity, MainActivity::class.java))
                finish()
            }
        }

        layout.addView(title)
        layout.addView(radioGroup)
        layout.addView(saveBtn)
        setContentView(layout)
    }
}
