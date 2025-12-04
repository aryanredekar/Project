package com.innovators.event_management

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.os.CountDownTimer
import android.telephony.SmsManager
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

class OTP : AppCompatActivity() {
    private lateinit var otpEditText: EditText
    private lateinit var verifyOtpButton: Button
    private lateinit var resendOTPGen: TextView

    private lateinit var enteredPhoneNo: String

    // OTP currently expected
    private var generatedOtp: String = ""

    // Resend limit & timer
    private var resendCount = 0
    private val maxResendAttempts = 3
    private var cooldownTimer: CountDownTimer? = null

    companion object {
        private const val SMS_PERMISSION_REQUEST = 100
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = ContextCompat.getColor(this, R.color.primary_color)
        setContentView(R.layout.activity_otp)

        otpEditText = findViewById(R.id.otpEditText)
        verifyOtpButton = findViewById(R.id.verifyOtpButton)
        resendOTPGen = findViewById(R.id.resendOtpText)

        // Get OTP and phone from Login activity
        generatedOtp = intent.getStringExtra("OTP_CODE") ?: ""
        enteredPhoneNo = intent.getStringExtra("PHONE_NUMBER") ?: ""

        // Verify button logic
        verifyOtpButton.setOnClickListener {
            val enteredOtp = otpEditText.text.toString().trim()

            if (enteredOtp.isEmpty()) {
                Toast.makeText(this, "Please enter OTP", Toast.LENGTH_SHORT).show()
            } else if (enteredOtp == generatedOtp) {
                Toast.makeText(this, "OTP Verified", Toast.LENGTH_LONG).show()
                val intent = Intent(this, Username::class.java)
                startActivity(intent)
                finish()
            } else {
                Toast.makeText(this, "Invalid OTP", Toast.LENGTH_LONG).show()
            }
        }

        // Resend OTP text click
        resendOTPGen.setOnClickListener {
            // Check max attempts
            if (resendCount >= maxResendAttempts) {
                Toast.makeText(this, "You reached max resend attempts", Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }

            val phone = enteredPhoneNo.trim()

            if (phone.isEmpty()) {
                Toast.makeText(this, "Phone number missing", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (phone.length != 10) {
                Toast.makeText(this, "Enter valid phone number", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Generate new OTP
            generatedOtp = (100000..999999).random().toString()

            // Check SMS permission
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.SEND_SMS)
                == PackageManager.PERMISSION_GRANTED
            ) {
                sendOtp(phone, generatedOtp)
                resendCount++
                startCooldownTimer()
            } else {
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
        } catch (e: Exception) {
            Toast.makeText(this, "Failed: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    // 1-minute cooldown after each resend
    private fun startCooldownTimer() {
        resendOTPGen.isEnabled = false

        cooldownTimer?.cancel()
        cooldownTimer = object : CountDownTimer(60_000, 1000) { // 60 seconds
            override fun onTick(millisUntilFinished: Long) {
                val seconds = millisUntilFinished / 1000
                resendOTPGen.text = "Resend in ${seconds}s"
            }

            override fun onFinish() {
                if (resendCount >= maxResendAttempts) {
                    resendOTPGen.text = "Max Attempts Reached"
                    resendOTPGen.isEnabled = false
                } else {
                    resendOTPGen.text = "Resend OTP"
                    resendOTPGen.isEnabled = true
                }
            }
        }.start()
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)

        if (requestCode == SMS_PERMISSION_REQUEST &&
            grantResults.isNotEmpty() &&
            grantResults[0] == PackageManager.PERMISSION_GRANTED
        ) {
            val phoneNo = enteredPhoneNo.trim()
            if (phoneNo.isNotEmpty()) {
                sendOtp(phoneNo, generatedOtp)
                resendCount++
                startCooldownTimer()
            } else {
                Toast.makeText(this, "Phone number missing", Toast.LENGTH_SHORT).show()
            }
        } else if (requestCode == SMS_PERMISSION_REQUEST) {
            Toast.makeText(this, "SMS Permission Denied", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        cooldownTimer?.cancel()
    }
}