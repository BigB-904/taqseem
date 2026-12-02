package com.fast.taqseem

import android.content.Context
import android.graphics.BitmapFactory
import android.util.Base64
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.squareup.picasso.Picasso

class HistoryAdapter(var ls: ArrayList<HistoryRow>, var items: ArrayList<Item>, var c: Context) : RecyclerView.Adapter<HistoryAdapter.MyViewHolder>() {

    class MyViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        var icon: ImageView = itemView.findViewById(R.id.icon)
        var title: TextView = itemView.findViewById(R.id.title)
        var whenText: TextView = itemView.findViewById(R.id.whenText)
        var photo: ImageView = itemView.findViewById(R.id.photo)
        var status: ImageView = itemView.findViewById(R.id.status)
        var divider: View = itemView.findViewById(R.id.divider)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyViewHolder {
        var v = LayoutInflater.from(c).inflate(R.layout.row_history, parent, false)
        return MyViewHolder(v)
    }

    override fun getItemCount(): Int {
        return ls.size
    }

    override fun onBindViewHolder(holder: MyViewHolder, position: Int) {
        var row = ls[position]
        var key = ""
        for (item in items) {
            if (item.id == row.item.itemId) {
                key = item.name
            }
        }

        holder.title.text = c.getString(R.string.item_times, itemName(c, key), row.item.qty)
        holder.icon.setImageResource(itemIcon(key))
        holder.icon.imageTintList = c.getColorStateList(itemColor(key))
        holder.icon.backgroundTintList = c.getColorStateList(itemSoftColor(key))

        var whenText = c.getString(R.string.record_when, showTime(c, row.handover.createdAt), row.handover.givenByName)
        if (row.item.reason.isNotEmpty()) {
            whenText = whenText + "\n" + c.getString(R.string.reason_line, row.item.reason)
        }
        holder.whenText.text = whenText

        holder.photo.clipToOutline = true
        if (row.handover.photo.isNotEmpty()) {
            Picasso.get().cancelRequest(holder.photo)
            var b = Base64.decode(row.handover.photo, Base64.DEFAULT)
            var bitmap = BitmapFactory.decodeByteArray(b, 0, b.size)
            holder.photo.imageTintList = null
            holder.photo.setPadding(0, 0, 0, 0)
            holder.photo.scaleType = ImageView.ScaleType.CENTER_CROP
            holder.photo.setImageBitmap(bitmap)
        } else if (row.handover.photoUrl.isNotEmpty()) {
            holder.photo.imageTintList = null
            holder.photo.setPadding(0, 0, 0, 0)
            holder.photo.scaleType = ImageView.ScaleType.CENTER_CROP
            Picasso.get().load(row.handover.photoUrl).placeholder(R.drawable.ic_image).error(R.drawable.ic_image).into(holder.photo)
        } else {
            Picasso.get().cancelRequest(holder.photo)
            var pad = (12 * c.resources.displayMetrics.density).toInt()
            holder.photo.setPadding(pad, pad, pad, pad)
            holder.photo.scaleType = ImageView.ScaleType.FIT_CENTER
            holder.photo.imageTintList = c.getColorStateList(R.color.white)
            holder.photo.setImageResource(R.drawable.ic_image)
        }

        if (row.handover.uploaded) {
            holder.status.setImageResource(R.drawable.ic_cloud_check)
            holder.status.imageTintList = c.getColorStateList(R.color.success)
        } else {
            holder.status.setImageResource(R.drawable.ic_cloud_off)
            holder.status.imageTintList = c.getColorStateList(R.color.amber)
        }

        if (position == ls.size - 1) {
            holder.divider.visibility = View.GONE
        } else {
            holder.divider.visibility = View.VISIBLE
        }
    }
}
