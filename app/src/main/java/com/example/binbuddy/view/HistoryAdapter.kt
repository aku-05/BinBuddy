package com.example.binbuddy.view

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.binbuddy.databinding.ItemScanBinding
import com.example.binbuddy.model.ScanItem
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Owner: Javier – one row per saved scan (long-press to delete)
class HistoryAdapter(private val onLongClick: (ScanItem) -> Unit)
    : RecyclerView.Adapter<HistoryAdapter.ScanViewHolder>() {

    private var scans = listOf<ScanItem>()
    private val dateFormat = SimpleDateFormat("MMM d, h:mm a", Locale.getDefault())

    inner class ScanViewHolder(val binding: ItemScanBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ScanViewHolder {
        val binding = ItemScanBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ScanViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ScanViewHolder, position: Int) {
        val scan = scans[position]
        val context = holder.itemView.context
        val main = ContextCompat.getColor(context, BinStyle.mainColor(scan.category))
        val light = ContextCompat.getColor(context, BinStyle.lightColor(scan.category))

        holder.binding.apply {
            textViewItemName.text = scan.itemName
            textViewDetails.text = "${scan.category} · ${dateFormat.format(Date(scan.timestamp))}"
            textViewDetails.setTextColor(main)

            val photo = PhotoLoader.load(scan.imagePath, 4)
            if (photo != null) {
                imageViewPhoto.setImageBitmap(photo)
                imageViewPhoto.visibility = View.VISIBLE
                imageViewIcon.visibility = View.GONE
            } else {
                imageViewPhoto.visibility = View.GONE
                imageViewIcon.visibility = View.VISIBLE
                imageViewIcon.imageTintList = ColorStateList.valueOf(main)
                imageViewIcon.backgroundTintList = ColorStateList.valueOf(light)
            }
        }

        holder.itemView.setOnLongClickListener {
            onLongClick(scan)
            true
        }
    }

    override fun getItemCount() = scans.size

    fun setScans(list: List<ScanItem>) {
        scans = list
        notifyDataSetChanged()
    }
}
