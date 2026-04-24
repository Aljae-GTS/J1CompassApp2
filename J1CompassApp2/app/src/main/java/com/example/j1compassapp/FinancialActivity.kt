package com.example.j1compassapp

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class FinancialActivity : AppCompatActivity() {

    private val db   = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_financial)

        val goalInput       = findViewById<EditText>(R.id.goalInput)
        val savedInput      = findViewById<EditText>(R.id.savedInput)
        val saveBtn         = findViewById<Button>(R.id.saveGoal)
        val progressBar     = findViewById<ProgressBar>(R.id.savingsProgressBar)
        val tvPercent       = findViewById<TextView>(R.id.tvProgressPercent)
        val tvLabel         = findViewById<TextView>(R.id.tvProgressLabel)
        val tvGoalAmount    = findViewById<TextView>(R.id.tvGoalAmount)
        val tvSavedAmount   = findViewById<TextView>(R.id.tvSavedAmount)

        // ── Load existing data ────────────────────────────────────────
        val user = auth.currentUser
        if (user != null) {
            db.collection("finance")
                .whereEqualTo("userId", user.uid)
                .limit(1)
                .get()
                .addOnSuccessListener { snap ->
                    if (!snap.isEmpty) {
                        val doc   = snap.documents[0]
                        val goal  = (doc.get("goal")  as? Number)?.toDouble() ?: 0.0
                        val saved = (doc.get("saved") as? Number)?.toDouble() ?: 0.0
                        goalInput.setText(goal.toInt().toString())
                        savedInput.setText(saved.toInt().toString())
                        updateDisplay(goal, saved, progressBar, tvPercent, tvLabel, tvGoalAmount, tvSavedAmount)
                    }
                }
        }

        // ── Save / update ─────────────────────────────────────────────
        saveBtn.setOnClickListener {
            val goal  = goalInput.text.toString().toDoubleOrNull()
            val saved = savedInput.text.toString().toDoubleOrNull() ?: 0.0

            if (goal == null || goal <= 0) {
                goalInput.error = "Enter a valid goal amount"
                return@setOnClickListener
            }

            updateDisplay(goal, saved, progressBar, tvPercent, tvLabel, tvGoalAmount, tvSavedAmount)

            if (user != null) {
                val data = hashMapOf(
                    "goal"      to goal,
                    "saved"     to saved,
                    "userId"    to user.uid,
                    "updatedAt" to System.currentTimeMillis()
                )
                // Use set with userId doc so only one finance doc per user
                db.collection("finance")
                    .document(user.uid)
                    .set(data)
                    .addOnSuccessListener {
                        Toast.makeText(this, "Progress updated!", Toast.LENGTH_SHORT).show()
                    }
                    .addOnFailureListener {
                        Toast.makeText(this, "Error: ${it.message}", Toast.LENGTH_SHORT).show()
                    }
            }
        }
    }

    private fun updateDisplay(
        goal: Double,
        saved: Double,
        progressBar: ProgressBar,
        tvPercent: TextView,
        tvLabel: TextView,
        tvGoalAmount: TextView,
        tvSavedAmount: TextView
    ) {
        val percent = if (goal > 0) ((saved / goal) * 100).toInt().coerceIn(0, 100) else 0
        progressBar.progress  = percent
        tvPercent.text        = "$percent%"
        tvLabel.text          = "of your savings goal reached"
        tvGoalAmount.text     = "$${ goal.toInt() }"
        tvSavedAmount.text    = "$${ saved.toInt() }"
    }
}
