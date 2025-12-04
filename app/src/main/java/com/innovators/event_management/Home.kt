package com.innovators.event_management

import android.annotation.SuppressLint
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.addCallback
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import com.innovators.event_management.Fragments.Filter
import com.innovators.eventmanagement.Fragments.Profile
import com.innovators.eventmanagement.Fragments.Home

class Home : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        window.statusBarColor = ContextCompat.getColor(this, R.color.primary_color)
        val textTiltle : TextView = findViewById(R.id.tv_app_name)
        val icon : ImageView = findViewById(R.id.TB_icon)

        supportFragmentManager.beginTransaction()
            .replace(R.id.homeFragmentContainer, Home())
            .commit()

        val btnHome : Button = findViewById(R.id.btn_home)
        val btnFilter: Button = findViewById(R.id.btn_filter)
        val btnProfile: Button = findViewById(R.id.btn_profile)
        btnHome.setOnClickListener {
            supportFragmentManager.beginTransaction()
                .replace(R.id.homeFragmentContainer, Home())
                .commit()
            textTiltle.text = "EventManagement"
            icon.setImageResource(R.drawable.ic_home)

            icon.setOnClickListener(null)
        }

        btnFilter.setOnClickListener {
            supportFragmentManager.beginTransaction()
                .replace(R.id.homeFragmentContainer, Filter())
                .commit()
            textTiltle.text = "Search"
            icon.setImageResource(R.drawable.ic_filter)

            icon.setOnClickListener {
                val dialogView = layoutInflater.inflate(R.layout.filter_dialog, null)
                val chipGroup = dialogView.findViewById<ChipGroup>(R.id.chipGroupProfession)
                val chipGroupCity = dialogView.findViewById<ChipGroup>(R.id.chipGroupCities)
                val btnApply = dialogView.findViewById<Button>(R.id.btnApplyFilter)

                val professions = listOf(
                    "Makeup artist", "Photographers", "Venues", "Mehandi artist",
                    "Fashion designer", "Caterers", "Invitation designer", "Choreographer",
                    "DJ’s", "Entertainment", "Pandits", "Vintage car", "Hampers", "Gifts"
                )

                val cities = listOf(
                    "Mumbai", "Delhi", "Bangalore", "Pune",
                    "Chennai", "Kolkata", "Jaipur", "Hyderabad"
                )

                professions.forEach { profession ->
                    val chip = Chip(this)
                    chip.text = profession
                    chip.isCheckable = true
                    chipGroup.addView(chip)
                }

                cities.forEach { city ->
                    val chip = Chip(this)
                    chip.text = city
                    chip.isCheckable = true
                    chipGroupCity.addView(chip)
                }

                val dialog = AlertDialog.Builder(this)
                    .setView(dialogView)
                    .create()

                btnApply.setOnClickListener {
                    val selectedProfessions = mutableListOf<String>()
                    for (i in 0 until chipGroup.childCount) {
                        val chip = chipGroup.getChildAt(i) as Chip
                        if (chip.isChecked) selectedProfessions.add(chip.text.toString())
                    }

                    val selectedCities = mutableListOf<String>()
                    for (i in 0 until chipGroupCity.childCount) {
                        val chip = chipGroupCity.getChildAt(i) as Chip
                        if (chip.isChecked) selectedCities.add(chip.text.toString())
                    }

                    if (selectedProfessions.isNotEmpty() || selectedCities.isNotEmpty()) {
                        Toast.makeText(this, "Professions: $selectedProfessions\nCities: $selectedCities", Toast.LENGTH_LONG).show()
                    } else {
                        Toast.makeText(this, "Please select at least one filter", Toast.LENGTH_SHORT).show()
                    }
                    dialog.dismiss()
                }

                dialog.show()
            }
        }

        btnProfile.setOnClickListener {
            supportFragmentManager.beginTransaction()
                .replace(R.id.homeFragmentContainer, Profile())
                .commit()
            textTiltle.text = "Profile"
            icon.setImageResource(R.drawable.ic_settings)

            icon.setOnClickListener(null)
        }
        onBackPressedDispatcher.addCallback(this) {
            finishAffinity()
        }
    }
}