package com.roseride.driver

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.provider.Settings
import android.graphics.Color
import android.widget.*
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : Activity() {

    private val db by lazy {
        FirebaseFirestore.getInstance()
    }

    private val auth by lazy {
        FirebaseAuth.getInstance()
    }

    private lateinit var root: LinearLayout
    private lateinit var status: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 24, 24, 24)
        }

        val scroll = ScrollView(this)
        scroll.addView(root)
        setContentView(scroll)

        title("🌹 ROSE RIDE")
        label("Driver Dashboard")

        status = label("Demo Mode")

        title("Wallet")
        label("Wallet integration pending")

        title("24-Hour Plan")
        label("Plan inactive")

        title("Ride Automation")
        label("Auto-Accept disabled")

        button("Accessibility Settings") {
            startActivity(
                Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
            )
        }

        title("Vehicle Type")

        val vehicle = Spinner(this).apply {
            adapter = ArrayAdapter(
                this@MainActivity,
                android.R.layout.simple_spinner_dropdown_item,
                listOf("Bike", "Auto", "Cab")
            )
        }

        root.addView(vehicle)

        title("Pickup Distance")

        val pickup = SeekBar(this).apply {
            max = 60
            progress = 30
        }

        root.addView(pickup)

        title("Drop Distance")

        val drop = SeekBar(this).apply {
            max = 95
            progress = 25
        }

        root.addView(drop)

        title("Excluded Areas")

        val excluded = EditText(this).apply {
            hint = "Enter up to 20 areas, separated by commas"
        }

        root.addView(excluded)

        button("Save Preferences") {
            val areas = excluded.text.toString()
                .split(",")
                .map { it.trim() }
                .filter { it.isNotEmpty() }
                .distinct()

            if (areas.size > 20) {
                status.text = "Maximum 20 areas allowed"
            } else {
                getSharedPreferences("filters", MODE_PRIVATE)
                    .edit()
                    .putString(
                        "vehicle",
                        vehicle.selectedItem.toString()
                    )
                    .putFloat(
                        "pickup",
                        pickup.progress / 10f
                    )
                    .putInt(
                        "drop",
                        drop.progress + 5
                    )
                    .putString(
                        "excluded",
                        areas.joinToString(",")
                    )
                    .apply()

                status.text = "Preferences saved"
            }
        }

        title("Today's Rides")
        label("No rides accepted yet")

        button("Demo Login") {
            auth.signInAnonymously()
                .addOnSuccessListener {
                    status.text = "Demo login successful"
                }
                .addOnFailureListener {
                    status.text = "Login failed: ${it.message}"
                }
        }
    }

    private fun title(text: String) {
        root.addView(TextView(this).apply {
            this.text = text
            textSize = 23f
            setTextColor(Color.rgb(22, 54, 90))
            setPadding(0, 16, 0, 12)
        })
    }

    private fun label(text: String): TextView {
        return TextView(this).also {
            it.text = text
            it.textSize = 16f
            it.setPadding(0, 8, 0, 8)
            root.addView(it)
        }
    }

    private fun button(
        text: String,
        action: () -> Unit
    ) {
        root.addView(Button(this).apply {
            this.text = text
            setOnClickListener { action() }
        })
    }
}
