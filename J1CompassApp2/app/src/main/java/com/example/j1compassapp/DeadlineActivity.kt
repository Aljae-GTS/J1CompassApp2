package com.example.j1compassapp

import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class DeadlineActivity : AppCompatActivity() {

    private val db   = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    // Holds (eventName, date, docId)
    private val deadlineList = mutableListOf<Triple<String, String, String>>()
    private lateinit var adapter: DeadlineListAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_deadline)

        val eventInput  = findViewById<EditText>(R.id.eventNameInput)
        val dateInput   = findViewById<EditText>(R.id.dateInput)
        val saveBtn     = findViewById<Button>(R.id.saveDeadline)
        val listView    = findViewById<ListView>(R.id.deadlineList)

        adapter  = DeadlineListAdapter()
        listView.adapter = adapter

        loadDeadlines()

        saveBtn.setOnClickListener {
            val eventName = eventInput.text.toString().trim()
            val date      = dateInput.text.toString().trim()
            val user      = auth.currentUser

            if (eventName.isEmpty()) { eventInput.error = "Enter event name"; return@setOnClickListener }
            if (date.isEmpty()) { dateInput.error = "Enter a date"; return@setOnClickListener }
            if (user == null) { Toast.makeText(this, "Not logged in", Toast.LENGTH_SHORT).show(); return@setOnClickListener }

            val data = hashMapOf(
                "eventName" to eventName,
                "date"      to date,
                "userId"    to user.uid,
                "createdAt" to System.currentTimeMillis()
            )

            db.collection("deadlines")
                .add(data)
                .addOnSuccessListener {
                    Toast.makeText(this, "Deadline saved!", Toast.LENGTH_SHORT).show()
                    eventInput.text.clear()
                    dateInput.text.clear()
                    loadDeadlines()
                }
                .addOnFailureListener {
                    Toast.makeText(this, "Error: ${it.message}", Toast.LENGTH_LONG).show()
                }
        }
    }

    private fun loadDeadlines() {
        val user = auth.currentUser ?: return
        db.collection("deadlines")
            .whereEqualTo("userId", user.uid)
            .orderBy("createdAt")
            .get()
            .addOnSuccessListener { snap ->
                deadlineList.clear()
                for (doc in snap.documents) {
                    val name = doc.getString("eventName") ?: ""
                    val date = doc.getString("date") ?: ""
                    deadlineList.add(Triple(name, date, doc.id))
                }
                adapter.notifyDataSetChanged()
            }
    }

    private fun deleteDeadline(docId: String) {
        db.collection("deadlines").document(docId).delete()
            .addOnSuccessListener {
                Toast.makeText(this, "Deadline removed", Toast.LENGTH_SHORT).show()
                loadDeadlines()
            }
    }

    inner class DeadlineListAdapter : BaseAdapter() {
        override fun getCount()          = deadlineList.size
        override fun getItem(pos: Int)   = deadlineList[pos]
        override fun getItemId(pos: Int) = pos.toLong()

        override fun getView(pos: Int, convertView: View?, parent: ViewGroup): View {
            val view = convertView ?: layoutInflater.inflate(R.layout.list_item_deadline, parent, false)
            val (name, date, docId) = deadlineList[pos]

            view.findViewById<TextView>(R.id.tvDeadlineTitle).text = name
            view.findViewById<TextView>(R.id.tvDeadlineDate).text  = date
            view.findViewById<TextView>(R.id.btnDeleteDeadline).setOnClickListener {
                deleteDeadline(docId)
            }
            return view
        }
    }
}
