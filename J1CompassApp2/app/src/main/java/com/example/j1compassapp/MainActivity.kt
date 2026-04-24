package com.example.j1compassapp

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth

class MainActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        auth = FirebaseAuth.getInstance()

        findViewById<LinearLayout>(R.id.checklistBtn).setOnClickListener {
            startActivity(Intent(this, ChecklistActivity::class.java))
        }

        findViewById<LinearLayout>(R.id.deadlineBtn).setOnClickListener {
            startActivity(Intent(this, DeadlineActivity::class.java))
        }

        findViewById<LinearLayout>(R.id.financeBtn).setOnClickListener {
            startActivity(Intent(this, FinancialActivity::class.java))
        }

        findViewById<Button>(R.id.logoutBtn).setOnClickListener {
            auth.signOut()
            startActivity(Intent(this, LoginActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            })
        }
    }
}