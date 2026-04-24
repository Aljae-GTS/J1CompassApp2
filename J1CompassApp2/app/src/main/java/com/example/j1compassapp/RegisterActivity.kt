package com.example.j1compassapp

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class RegisterActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private val db = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        auth = FirebaseAuth.getInstance()

        val fullName        = findViewById<EditText>(R.id.fullName)
        val email           = findViewById<EditText>(R.id.email)
        val password        = findViewById<EditText>(R.id.password)
        val confirmPassword = findViewById<EditText>(R.id.confirmPassword)
        val spinner         = findViewById<Spinner>(R.id.agencySpinner)
        val registerBtn     = findViewById<Button>(R.id.registerBtn)
        val loginLink       = findViewById<TextView>(R.id.loginLink)

        val agencies = arrayOf("Select Agency", "SNOW", "JOYST", "McLeans Travel Agency", "IRSS")
        spinner.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            agencies
        )

        loginLink.setOnClickListener { finish() }

        registerBtn.setOnClickListener {
            val name        = fullName.text.toString().trim()
            val userEmail   = email.text.toString().trim()
            val pass        = password.text.toString().trim()
            val confirmPass = confirmPassword.text.toString().trim()
            val agency      = spinner.selectedItem.toString()

            if (name.isEmpty()) { fullName.error = "Enter your name"; return@setOnClickListener }
            if (!Patterns.EMAIL_ADDRESS.matcher(userEmail).matches()) { email.error = "Enter a valid email"; return@setOnClickListener }
            if (pass.length < 6) { password.error = "Password must be at least 6 characters"; return@setOnClickListener }
            if (pass != confirmPass) { confirmPassword.error = "Passwords do not match"; return@setOnClickListener }
            if (agency == "Select Agency") { Toast.makeText(this, "Please select an agency", Toast.LENGTH_SHORT).show(); return@setOnClickListener }

            auth.createUserWithEmailAndPassword(userEmail, pass)
                .addOnSuccessListener {
                    val userId = auth.currentUser!!.uid
                    val userMap = hashMapOf(
                        "fullName"  to name,
                        "email"     to userEmail,
                        "agency"    to agency,
                        "createdAt" to System.currentTimeMillis()
                    )
                    db.collection("users").document(userId).set(userMap)
                    Toast.makeText(this, "Registration Successful!", Toast.LENGTH_SHORT).show()
                    startActivity(Intent(this, MainActivity::class.java))
                    finish()
                }
                .addOnFailureListener {
                    Toast.makeText(this, it.message, Toast.LENGTH_LONG).show()
                }
        }
    }
}
