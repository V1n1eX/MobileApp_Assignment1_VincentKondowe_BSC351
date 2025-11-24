package com.example.publiccomplaintreporter

import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide

/**
 * Displays a full complaint detail. Data is passed via Intent extras from MainActivity.
 */
class ComplaintDetailActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_complaint_detail)

        val ivImage: ImageView = findViewById(R.id.ivImage)
        val tvTitle: TextView = findViewById(R.id.tvTitle)
        val tvDescription: TextView = findViewById(R.id.tvDescription)
        val tvLocation: TextView = findViewById(R.id.tvLocation)
        val tvCategory: TextView = findViewById(R.id.tvCategory)
        val tvStatus: TextView = findViewById(R.id.tvStatus)

        val title = intent.getStringExtra("title") ?: ""
        val description = intent.getStringExtra("description") ?: ""
        val location = intent.getStringExtra("location") ?: ""
        val category = intent.getStringExtra("category") ?: ""
        val imageUrl = intent.getStringExtra("imageUrl") ?: ""
        val status = intent.getStringExtra("status") ?: "Pending"

        tvTitle.text = title
        tvDescription.text = description
        tvLocation.text = location
        tvCategory.text = category
        tvStatus.text = status

        Glide.with(this)
            .load(imageUrl)
            .into(ivImage)
    }
}
