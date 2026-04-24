package com.example.j1compassapp

import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class ChecklistActivity : AppCompatActivity() {

    private val db   = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    // Holds task text + its Firestore document ID so we can delete it
    private val taskList    = mutableListOf<Pair<String, String>>()   // (taskText, docId)
    private lateinit var adapter: TaskListAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_checklist)

        val input    = findViewById<EditText>(R.id.taskInput)
        val addBtn   = findViewById<Button>(R.id.addTask)
        val listView = findViewById<ListView>(R.id.taskList)

        adapter  = TaskListAdapter()
        listView.adapter = adapter

        // ── Load existing tasks from Firestore ────────────────────────
        loadTasks()

        // ── Add new task ──────────────────────────────────────────────
        addBtn.setOnClickListener {
            val taskText = input.text.toString().trim()
            val user     = auth.currentUser

            if (taskText.isEmpty()) {
                input.error = "Please enter a task"
                return@setOnClickListener
            }
            if (user == null) {
                Toast.makeText(this, "Not logged in", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            db.collection("users")
                .document(user.uid)
                .collection("tasks")
                .add(hashMapOf("task" to taskText, "createdAt" to System.currentTimeMillis()))
                .addOnSuccessListener {
                    Toast.makeText(this, "Task added!", Toast.LENGTH_SHORT).show()
                    input.text.clear()
                    loadTasks()   // refresh list
                }
                .addOnFailureListener {
                    Toast.makeText(this, "Error: ${it.message}", Toast.LENGTH_SHORT).show()
                }
        }
    }

    // ── Fetch all tasks for this user ─────────────────────────────────
    private fun loadTasks() {
        val user = auth.currentUser ?: return
        db.collection("users")
            .document(user.uid)
            .collection("tasks")
            .orderBy("createdAt")
            .get()
            .addOnSuccessListener { snap ->
                taskList.clear()
                for (doc in snap.documents) {
                    val text = doc.getString("task") ?: continue
                    taskList.add(Pair(text, doc.id))
                }
                adapter.notifyDataSetChanged()
            }
    }

    // ── Delete a task ─────────────────────────────────────────────────
    private fun deleteTask(docId: String) {
        val user = auth.currentUser ?: return
        db.collection("users")
            .document(user.uid)
            .collection("tasks")
            .document(docId)
            .delete()
            .addOnSuccessListener {
                Toast.makeText(this, "Task removed", Toast.LENGTH_SHORT).show()
                loadTasks()
            }
    }

    // ── Custom adapter for the task list ──────────────────────────────
    inner class TaskListAdapter : BaseAdapter() {
        override fun getCount()                    = taskList.size
        override fun getItem(pos: Int)             = taskList[pos]
        override fun getItemId(pos: Int)           = pos.toLong()

        override fun getView(pos: Int, convertView: View?, parent: ViewGroup): View {
            val view = convertView ?: layoutInflater.inflate(R.layout.list_item_task, parent, false)
            val (text, docId) = taskList[pos]

            view.findViewById<TextView>(R.id.tvTaskText).text = text
            view.findViewById<TextView>(R.id.btnDeleteTask).setOnClickListener {
                deleteTask(docId)
            }
            return view
        }
    }
}
