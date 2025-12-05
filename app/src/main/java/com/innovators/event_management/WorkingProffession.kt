package com.innovators.event_management

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.button.MaterialButton
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout

class WorkingProffession : AppCompatActivity() {
    private val professions = arrayOf(
    "Make Artist", "Event Manager", "Photographer", "Decorator",
    "Caterers", "Mehendi Artist", "Fashion Designer",
    "Vintage Car Owner", "Choreographer"
)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = ContextCompat.getColor(this, R.color.primary_color)
        setContentView(R.layout.activity_working_proffession)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val phone = intent.getStringExtra("PHN") ?: ""
        val username = intent.getStringExtra("Username") ?: ""

        val professionEditText = findViewById<TextInputEditText>(R.id.professionEditText)
        val professionInputLayout = findViewById<TextInputLayout>(R.id.professionInputLayout)
        val submitButton = findViewById<MaterialButton>(R.id.submitProfessionButton)

        professionEditText.setOnClickListener {
            val builder = AlertDialog.Builder(this)
            builder.setTitle("Select Profession")
            builder.setItems(professions) { _, which ->
                professionEditText.setText(professions[which])
                professionInputLayout.error = null
            }
            builder.show()
        }

        submitButton.setOnClickListener {
            val selectedProfession = professionEditText.text.toString().trim()
            if (selectedProfession in professions) {
                Toast.makeText(this, "Profession: $selectedProfession", Toast.LENGTH_SHORT).show()

                // 👉 Now pass phone + username + proff to Location
                val intent = Intent(this, Location::class.java)
                intent.putExtra("PHN", phone)
                intent.putExtra("Username", username)
                intent.putExtra("proff", selectedProfession)
                startActivity(intent)
                finish()
            } else {
                professionInputLayout.error = "Please select a valid profession"
            }
        }
    }
}