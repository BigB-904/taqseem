package com.fast.taqseem

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class RecentAdapter(var ls: ArrayList<RecentRow>, var c: Context) : RecyclerView.Adapter<RecentAdapter.MyViewHolder>() {

    class MyViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        var row: LinearLayout = itemView.findViewById(R.id.row)
        var icon: ImageView = itemView.findViewById(R.id.icon)
        var title: TextView = itemView.findViewById(R.id.title)
        var sub: TextView = itemView.findViewById(R.id.sub)
        var status: ImageView = itemView.findViewById(R.id.status)
        var divider: View = itemView.findViewById(R.id.divider)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyViewHolder {
        var v = LayoutInflater.from(c).inflate(R.layout.row_recent, parent, false)
        return MyViewHolder(v)
    }

    override fun getItemCount(): Int {
        return ls.size
    }

    override fun onBindViewHolder(holder: MyViewHolder, position: Int) {
        var recent = ls[position]

        holder.title.text = recent.title
        holder.sub.text = recent.sub
        if (recent.handover) {
            holder.icon.setImageResource(R.drawable.ic_package)
        } else {
            holder.icon.setImageResource(R.drawable.ic_ticket)
        }

        if (recent.uploaded) {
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

        holder.row.setOnClickListener {
            var intent = Intent(c, FamilyDetailActivity::class.java)
            intent.putExtra("uid", recent.familyUid)
            c.startActivity(intent)
        }
    }
}
