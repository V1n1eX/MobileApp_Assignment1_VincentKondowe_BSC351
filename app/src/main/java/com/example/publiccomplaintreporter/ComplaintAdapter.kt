package com.example.publiccomplaintreporter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide

/**
 * RecyclerView Adapter for listing complaints.
 */
class ComplaintAdapter(
    private val context: Context,
    private var items: MutableList<Complaint>,
    private val onItemClick: (Complaint) -> Unit
) : RecyclerView.Adapter<ComplaintAdapter.ComplaintViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ComplaintViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_complaint, parent, false)
        return ComplaintViewHolder(view)
    }

    override fun onBindViewHolder(holder: ComplaintViewHolder, position: Int) {
        val complaint = items[position]
        holder.title.text = complaint.title
        holder.category.text = complaint.category
        holder.status.text = complaint.status

        // Load thumbnail using Glide
        Glide.with(context)
            .load(complaint.imageUrl)
            .centerCrop()
            .into(holder.thumbnail)

        holder.itemView.setOnClickListener { onItemClick(complaint) }
    }

    override fun getItemCount(): Int = items.size

    fun setData(newItems: List<Complaint>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }

    class ComplaintViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val thumbnail: ImageView = itemView.findViewById(R.id.ivThumbnail)
        val title: TextView = itemView.findViewById(R.id.tvTitle)
        val category: TextView = itemView.findViewById(R.id.tvCategory)
        val status: TextView = itemView.findViewById(R.id.tvStatus)
    }
}
