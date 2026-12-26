package com.roseride.admin

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.widget.*
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : Activity() {

    private val auth by lazy {
        FirebaseAuth.getInstance()
    }

    private val db by lazy {
        FirebaseFirestore.getInstance()
    }

    private lateinit var root: LinearLayout
    private lateinit var info: TextView

    private fun input(hint: String): EditText {
        return EditText(this).also {
            it.hint = hint
            root.addView(it)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 24, 24, 24)
        }

        val scroll = ScrollView(this)
        scroll.addView(root)
        setContentView(scroll)

        root.addView(TextView(this).apply {
            text = "ROSE RIDE ADMIN"
            textSize = 26f
            setTextColor(Color.rgb(20, 60, 100))
        })

        info = TextView(this).also {
            root.addView(it)
            it.text = "Admin Login Required"
        }

        val email = input("Admin Email")

        val password = input("Password").apply {
            inputType = 129
        }

        button("Admin Sign In") {
            auth.signInWithEmailAndPassword(
                email.text.toString().trim(),
                password.text.toString()
            )
                .addOnSuccessListener {
                    info.text = "Signed in successfully"
                }
                .addOnFailureListener {
                    info.text = "Login failed: ${it.message}"
                }
        }

        val city = input("City Name")
        val vehicle = input("Vehicle: Bike, Auto, Cab")
        val fare = input("Minimum Fare")
        val perKm = input("Minimum Per KM Rate")

        button("Save City Rate") {
            val v = vehicle.text.toString()
                .trim()
                .lowercase()

            val f = fare.text.toString().toDoubleOrNull()
            val k = perKm.text.toString().toDoubleOrNull()
            val c = city.text.toString().trim()

            if (
                c.isBlank() ||
                v !in listOf("bike", "auto", "cab") ||
                f == null ||
                k == null ||
                !f.isFinite() ||
                !k.isFinite() ||
                f < 0 ||
                k < 0
            ) {
                info.text = "Enter valid details"
                return@button
            }

            db.collection("cities")
                .document(c)
                .set(
                    mapOf(
                        "${v}MinFare" to f,
                        "${v}PerKm" to k
                    ),
                    com.google.firebase.firestore.SetOptions.merge()
                )
                .addOnSuccessListener {
                    info.text = "City rate saved"
                }
                .addOnFailureListener {
                    info.text = "Save failed: ${it.message}"
                }
        }

        button("Delete City") {
            val c = city.text.toString().trim()

            if (c.isBlank()) {
                info.text = "Enter city name"
                return@button
            }

            db.collection("cities")
                .document(c)
                .delete()
                .addOnSuccessListener {
                    info.text = "City deleted"
                }
                .addOnFailureListener {
                    info.text = "Delete failed: ${it.message}"
                }
        }

        val plan = input("24-Hour Plan Price")

        button("Update Plan Price") {
            val p = plan.text.toString().toDoubleOrNull()

            if (p == null || !p.isFinite() || p < 0) {
                info.text = "Invalid price"
                return@button
            }

            db.collection("settings")
                .document("global")
                .set(
                    mapOf("planPrice" to p),
                    com.google.firebase.firestore.SetOptions.merge()
                )
                .addOnSuccessListener {
                    info.text = "Plan price updated"
                }
                .addOnFailureListener {
                    info.text = "Update failed: ${it.message}"
                }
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
