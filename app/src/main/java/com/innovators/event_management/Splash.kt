package com.innovators.event_management

import android.animation.ObjectAnimator
import android.annotation.SuppressLint
import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.animation.AccelerateDecelerateInterpolator
import android.widget.ImageView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class Splash : AppCompatActivity() {
    private lateinit var sp : SharedPreferences
    private var IS_PRESENT = "is_present"
    private var USERNAME = "username"

    @SuppressLint("MissingInflatedId")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_splash)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        val logo = findViewById<ImageView>(R.id.ic_event_photos)


        logo.alpha = 0f
        logo.translationY = 900f
        logo.animate()
            .alpha(1f)
            .translationY(0f)
            .setStartDelay(150)
            .setDuration(1500)
            .start()

        Handler(Looper.getMainLooper()).postDelayed({
            if(sp.getBoolean(IS_PRESENT,false)){
                val intent = Intent(this, Home::class.java)
                startActivity(intent)
            }
            else{
                val intent = Intent(this, Login::class.java)
                startActivity(intent)
            }
        },2000)

    }
}