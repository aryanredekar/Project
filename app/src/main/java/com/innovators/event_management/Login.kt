package com.innovators.event_management

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.telephony.SmsManager
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class Login : AppCompatActivity() {
    private lateinit var phno: EditText
    private lateinit var btn: Button
    private var generatedOtp: String = ""

    companion object {
        private const val SMS_PERMISSION_REQUEST = 100
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        window.statusBarColor = ContextCompat.getColor(this, R.color.primary_color)

        phno = findViewById(R.id.phoneEditText)
        btn = findViewById(R.id.loginButton)

        btn.setOnClickListener {
            val phone = phno.text.toString().trim()

            if (phone.isEmpty()) {
                Toast.makeText(this, "Enter Phone Number", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (phone.length != 10) { // change if you need country code
                Toast.makeText(this, "Enter Valid Phone Number", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            generatedOtp = (100000..999999).random().toString()

            if (ContextCompat.checkSelfPermission(this, Manifest.permission.SEND_SMS)
                == PackageManager.PERMISSION_GRANTED
            ) {
                // Permission already granted
                sendOtp(phone, generatedOtp)
            } else {
                // Ask for permission; onRequestPermissionsResult will handle send
                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(Manifest.permission.SEND_SMS),
                    SMS_PERMISSION_REQUEST
                )
            }
        }
    }

    private fun sendOtp(phone: String, otp: String) {
        try {
            val smsManager: SmsManager = SmsManager.getDefault()
            smsManager.sendTextMessage(
                phone,
                null,
                "Your OTP is: $otp. Please don't share it with anyone.",
                null,
                null
            )

            Toast.makeText(this, "OTP Sent to $phone", Toast.LENGTH_LONG).show()

            // 👉 Pass BOTH OTP and phone to OTP screen
            val intent = Intent(this, OTP::class.java)
            intent.putExtra("OTP_CODE", otp)
            intent.putExtra("PHN", phone)
            startActivity(intent)

        } catch (e: Exception) {
            Toast.makeText(this, "Failed to send SMS: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)

        if (requestCode == SMS_PERMISSION_REQUEST) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                val phone = phno.text.toString().trim()
                if (phone.isNotEmpty() && generatedOtp.isNotEmpty()) {
                    sendOtp(phone, generatedOtp)
                } else {
                    Toast.makeText(this, "Phone or OTP missing", Toast.LENGTH_SHORT).show()
                }
            } else {
                Toast.makeText(this, "SMS Permission Denied", Toast.LENGTH_SHORT).show()
            }
        }
    }
}