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
        if (prefs.contains("user_gender")) {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
            return
        }

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(64, 120, 64, 64)
        }

        val title = TextView(this).apply {
            text = "Select Pose Category"
            textSize = 22f
        }

        val radioGroup = RadioGroup(this).apply {
            orientation = RadioGroup.VERTICAL
            setPadding(0, 32, 0, 32)
        }

        val maleBtn = RadioButton(this).apply {
            text = "Male (V-Taper & Athletic Focus)"
            id = 1
        }
        val femaleBtn = RadioButton(this).apply {
            text = "Female (Contour & Dynamic Pose Focus)"
            id = 2
        }

        radioGroup.addView(maleBtn)
        radioGroup.addView(femaleBtn)
        radioGroup.check(1)

        val saveBtn = Button(this).apply {
            text = "Continue to Studio"
            setOnClickListener {
                val selectedGender = if (radioGroup.checkedRadioButtonId == 2) "Female" else "Male"
                prefs.edit().putString("user_gender", selectedGender).apply()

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
