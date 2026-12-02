package com.fast.taqseem

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class QueueAdapter(var ls: ArrayList<RecentRow>, var c: Context) : RecyclerView.Adapter<QueueAdapter.MyViewHolder>() {

    var uploadingFirst = false

    class MyViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        var icon: ImageView = itemView.findViewById(R.id.icon)
        var title: TextView = itemView.findViewById(R.id.title)
        var sub: TextView = itemView.findViewById(R.id.sub)
        var state: TextView = itemView.findViewById(R.id.state)
        var divider: View = itemView.findViewById(R.id.divider)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyViewHolder {
        var v = LayoutInflater.from(c).inflate(R.layout.row_queue, parent, false)
        return MyViewHolder(v)
    }

    override fun getItemCount(): Int {
        return ls.size
    }

    override fun onBindViewHolder(holder: MyViewHolder, position: Int) {
        var row = ls[position]

        holder.title.text = row.title
        holder.sub.text = row.sub

        if (row.uploaded) {
            holder.icon.setImageResource(R.drawable.ic_check_circle)
            holder.icon.imageTintList = c.getColorStateList(R.color.success)
            holder.state.text = c.getString(R.string.uploaded)
            holder.state.setTextColor(c.getColor(R.color.success))
        } else if (position == 0 && uploadingFirst) {
            holder.icon.setImageResource(R.drawable.ic_retake)
            holder.icon.imageTintList = c.getColorStateList(R.color.blue)
            holder.state.text = c.getString(R.string.uploading)
            holder.state.setTextColor(c.getColor(R.color.blue))
        } else {
            holder.icon.setImageResource(R.drawable.ic_clock)
            holder.icon.imageTintList = c.getColorStateList(R.color.text_muted)
            holder.state.text = c.getString(R.string.waiting)
            holder.state.setTextColor(c.getColor(R.color.text_muted))
        }

        if (position == ls.size - 1) {
            holder.divider.visibility = View.GONE
        } else {
            holder.divider.visibility = View.VISIBLE
        }
    }
}
