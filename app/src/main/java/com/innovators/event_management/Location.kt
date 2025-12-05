package com.innovators.event_management

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.addCallback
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

class Location : AppCompatActivity() {private val TAG = "LocationActivity"

    private val Cities = arrayOf(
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

    // SharedPreferences (optional, helpful to persist chosen city)
    private lateinit var sp: SharedPreferences
    private val PREFS_NAME = "event_prefs"
    private val KEY_CITY = "city"
    private val KEY_IS_PRESENT = "is_present"
    private val KEY_USERNAME = "username"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // keep original UI behaviors
        window.statusBarColor = ContextCompat.getColor(this, R.color.primary_color)
        setContentView(R.layout.activity_location)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // init prefs
        sp = getSharedPreferences(PREFS_NAME, MODE_PRIVATE)

        // firebase reference
        val database = FirebaseDatabase.getInstance()
        val userDetailsRef = database.getReference("Donations")

        // views
        val cityEditText = findViewById<TextInputEditText>(R.id.cityEditText)
        val cityInputLayout = findViewById<TextInputLayout>(R.id.cityInputLayout)
        val submitButton = findViewById<MaterialButton>(R.id.continueButton)

        // Optional: prefill city if saved earlier
        val savedCity = sp.getString(KEY_CITY, "")
        if (!savedCity.isNullOrBlank()) {
            cityEditText.setText(savedCity)
        }

        // show city list
        cityEditText.setOnClickListener {
            val builder = AlertDialog.Builder(this)
            builder.setTitle("Select City")
            builder.setItems(Cities) { _, which ->
                cityEditText.setText(Cities[which])
                cityInputLayout.error = null
            }
            builder.show()
        }

        submitButton.setOnClickListener {
            val selectedCity = cityEditText.text.toString().trim()

            // validate city
            if (selectedCity !in Cities) {
                cityInputLayout.error = "Please select a valid City"
                return@setOnClickListener
            }

            // SAFELY read extras (don't call .toString() on nullable)
            val phone = intent.getStringExtra("PHN") ?: ""
            val username = intent.getStringExtra("Username") ?: ""
            val profession = intent.getStringExtra("proff") ?: ""

            Log.d(TAG, "Received extras -> phn:'$phone', user:'$username', proff:'$profession'")

            // require at least one identifier (phone preferred). If none present, prevent write
            if (phone.isBlank() && username.isBlank()) {
                Toast.makeText(
                    this,
                    "Missing identifier: phone or username must be provided. Can't save to DB.",
                    Toast.LENGTH_LONG
                ).show()
                return@setOnClickListener
            }

            // Prepare data object (use the same constructor/order your data class expects)
            val userData = UserDetails(
                phone,
                username,
                profession,
                selectedCity
            )

            // Choose child key: prefer phone (stable). If phone empty, use push() key so we don't write under "null".
            val key = if (phone.isNotBlank()) phone else (userDetailsRef.push().key ?: username)

            // disable button to prevent double click
            submitButton.isEnabled = false

            userDetailsRef.child(key).setValue(userData)
                .addOnSuccessListener {
                    // save selected city and basic flags in SharedPreferences
                    sp.edit()
                        .putString(KEY_CITY, selectedCity)
                        .putString(KEY_USERNAME, username)
                        .putBoolean(KEY_IS_PRESENT, true)
                        .apply()

                    Toast.makeText(this, "Account created", Toast.LENGTH_SHORT).show()
                    Log.d(TAG, "Write success. Node key: $key")

                    // pass phone if available, else pass the key (so Home can identify user)
                    val homeIntent = Intent(this, Home::class.java)
                    if (phone.isNotBlank()) {
                        homeIntent.putExtra("phn", phone)
                    } else {
                        homeIntent.putExtra("phn", key)
                    }
                    startActivity(homeIntent)
                    finish()
                }
                .addOnFailureListener { ex ->
                    Log.e(TAG, "Firebase write failed", ex)
                    Toast.makeText(this, "Error: ${ex.message}", Toast.LENGTH_SHORT).show()
                    submitButton.isEnabled = true
                }
        }

        onBackPressedDispatcher.addCallback(this) {
            finishAffinity()
        }
    }
}