package com.example.publiccomplaintreporter

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ProgressBar
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.ktx.toObjects

/**
 * MainActivity shows a real-time list of complaints from Firestore.
 */
class MainActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: ComplaintAdapter
    private val items = mutableListOf<Complaint>()
    private lateinit var progressBar: ProgressBar

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Initialize Firebase helper
        FirebaseUtils.init(this)

        setContentView(R.layout.activity_main)

        recyclerView = findViewById(R.id.recyclerView)
        progressBar = findViewById(R.id.progressBar)

        adapter = ComplaintAdapter(this, items) { complaint ->
            // Open detail activity, pass data via intent extras
            val intent = Intent(this, ComplaintDetailActivity::class.java)
            intent.putExtra("id", complaint.id)
            intent.putExtra("title", complaint.title)
            intent.putExtra("description", complaint.description)
            intent.putExtra("location", complaint.location)
            intent.putExtra("category", complaint.category)
            intent.putExtra("imageUrl", complaint.imageUrl)
            intent.putExtra("status", complaint.status)
            intent.putExtra("timestamp", complaint.timestamp)
            startActivity(intent)
        }

        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        val fab: FloatingActionButton = findViewById(R.id.fabAdd)
        fab.setOnClickListener {
            startActivity(Intent(this, AddComplaintActivity::class.java))
        }

        // Only subscribe if Firebase has been initialized successfully.
        if (com.google.firebase.FirebaseApp.getApps(this).isNotEmpty()) {
            subscribeToComplaints()
        } else {
            // Firebase not configured at runtime (missing google-services.json)
            android.widget.Toast.makeText(
                this,
                "Firebase not initialized. Add google-services.json to app/ to enable Firestore.",
                android.widget.Toast.LENGTH_LONG
            ).show()
        }
    }

    private fun subscribeToComplaints() {
        progressBar.visibility = View.VISIBLE
        try {
            val firestore = FirebaseUtils.firestore()
            firestore
                .collection("complaints")
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .addSnapshotListener { snapshots, error ->
                    if (error != null) {
                        progressBar.visibility = View.GONE
                        return@addSnapshotListener
                    }

                    if (snapshots != null) {
                        val list = snapshots.toObjects<Complaint>()
                        adapter.setData(list)
                    }

                    progressBar.visibility = View.GONE
                }
        } catch (ise: IllegalStateException) {
            // Firebase not configured properly at runtime
            progressBar.visibility = View.GONE
            android.widget.Toast.makeText(
                this,
                "Firebase not initialized. Add google-services.json to app/ to enable Firestore.",
                android.widget.Toast.LENGTH_LONG
            ).show()
        }
    }
}
