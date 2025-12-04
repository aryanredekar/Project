package com.innovators.event_management

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.addCallback
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import com.google.firebase.database.FirebaseDatabase
import com.innovators.event_management.Modules.UserDetails
import kotlin.collections.contains

class Location : AppCompatActivity() {private val Cities = arrayOf(
    "Mumbai", "Delhi", "Bengaluru", "Kolkata", "Chennai", "Ahmedabad",
    "Hyderabad", "Pune", "Surat", "Kanpur", "Jaipur", "Lucknow",
    "Nagpur", "Indore", "Patna", "Bhopal", "Ludhiana", "Agra",
    "Vadodara", "Nashik", "Meerut", "Rajkot", "Varanasi", "Amritsar",
    "Allahabad", "Visakhapatnam", "Aurangabad", "Solapur", "Srinagar",
    "Chandigarh", "Coimbatore", "Jodhpur", "Madurai", "Guwahati",
    "Gwalior", "Vijayawada", "Mysore", "Ranchi", "Jabalpur",
    "Thiruvananthapuram", "Salem", "Tiruchirappalli", "Kota",
    "Bhubaneswar", "Aligarh", "Bareilly", "Moradabad", "Raipur",
    "Jamshedpur", "Kochi", "Kolhapur", "Dehradun", "Ujjain",
    "Ajmer", "Warangal"
    )
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = ContextCompat.getColor(this, R.color.primary_color)
        setContentView(R.layout.activity_location)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        val database = FirebaseDatabase.getInstance()
        val userDetails = database.getReference("Donations")

        val cityEditText = findViewById<TextInputEditText>(R.id.cityEditText)
        val cityInputLayout = findViewById<TextInputLayout>(R.id.cityInputLayout)
        val submitButton = findViewById<MaterialButton>(R.id.continueButton)

        cityEditText.setOnClickListener {
            val builder = AlertDialog.Builder(this)
            builder.setTitle("Select City")
            builder.setItems(Cities) { _, which ->
                cityEditText.setText(Cities[which])
            }
            builder.show()
        }

        submitButton.setOnClickListener {
            val selectedCity = cityEditText.text.toString().trim()

            if (selectedCity in Cities) {
                Toast.makeText(this, "City: $selectedCity", Toast.LENGTH_SHORT).show()

                val phone = intent.getStringExtra("phn") ?: ""
                val username = intent.getStringExtra("user") ?: ""
                val profession = intent.getStringExtra("proff") ?: ""

                val userData = UserDetails(
                    phone,
                    username,
                    profession,
                    selectedCity
                )

                userDetails.child(phone).setValue(userData)
                    .addOnSuccessListener {
                        Toast.makeText(this, "Account created", Toast.LENGTH_SHORT).show()

                        val homeIntent = Intent(this, Home::class.java)
                        homeIntent.putExtra("phn", phone)
                        startActivity(homeIntent)
                        finish()
                    }
                    .addOnFailureListener {
                        Toast.makeText(this, "Error: ${it.message}", Toast.LENGTH_SHORT).show()
                    }
            } else {
                cityInputLayout.error = "Please select a valid City"
            }
        }
        onBackPressedDispatcher.addCallback(this) {
            finishAffinity()
        }
    }
}