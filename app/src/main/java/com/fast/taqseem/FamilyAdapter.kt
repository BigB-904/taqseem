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

class FamilyAdapter(var ls: ArrayList<Family>, var c: Context) : RecyclerView.Adapter<FamilyAdapter.MyViewHolder>() {

    class MyViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        var row: LinearLayout = itemView.findViewById(R.id.row)
        var token: TextView = itemView.findViewById(R.id.token)
        var name: TextView = itemView.findViewById(R.id.name)
        var cnic: TextView = itemView.findViewById(R.id.cnic)
        var areaMembers: TextView = itemView.findViewById(R.id.areaMembers)
        var urgencyTag: TextView = itemView.findViewById(R.id.urgencyTag)
        var statusTag: TextView = itemView.findViewById(R.id.statusTag)
        var uploadIcon: ImageView = itemView.findViewById(R.id.uploadIcon)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyViewHolder {
        var v = LayoutInflater.from(c).inflate(R.layout.row_family, parent, false)
        return MyViewHolder(v)
    }

    override fun getItemCount(): Int {
        return ls.size
    }

    override fun onBindViewHolder(holder: MyViewHolder, position: Int) {
        var family = ls[position]

        holder.token.text = family.token
        holder.name.text = family.name
        holder.cnic.text = family.cnic.substring(0, 6) + "•••••••" + family.cnic.substring(13)
        holder.areaMembers.text = c.getString(R.string.area_members, family.area, family.members)

        if (family.urgency == "critical") {
            holder.urgencyTag.visibility = View.VISIBLE
            holder.urgencyTag.text = c.getString(R.string.critical)
            holder.urgencyTag.setTextColor(c.getColor(R.color.red))
            holder.urgencyTag.backgroundTintList = c.getColorStateList(R.color.red_soft)
        } else if (family.urgency == "high") {
            holder.urgencyTag.visibility = View.VISIBLE
            holder.urgencyTag.text = c.getString(R.string.high)
            holder.urgencyTag.setTextColor(c.getColor(R.color.orange))
            holder.urgencyTag.backgroundTintList = c.getColorStateList(R.color.orange_soft)
        } else {
            holder.urgencyTag.visibility = View.GONE
        }

        if (family.status == "served") {
            holder.statusTag.text = c.getString(R.string.fully_served)
            holder.statusTag.setTextColor(c.getColor(R.color.success))
            holder.statusTag.backgroundTintList = c.getColorStateList(R.color.success_soft)
        } else if (family.status == "partly") {
            holder.statusTag.text = c.getString(R.string.partly_served)
            holder.statusTag.setTextColor(c.getColor(R.color.blue))
            holder.statusTag.backgroundTintList = c.getColorStateList(R.color.blue_soft)
        } else {
            holder.statusTag.text = c.getString(R.string.waiting)
            holder.statusTag.setTextColor(c.getColor(R.color.amber))
            holder.statusTag.backgroundTintList = c.getColorStateList(R.color.amber_soft)
        }

        if (family.uploaded) {
            holder.uploadIcon.setImageResource(R.drawable.ic_cloud_check)
            holder.uploadIcon.imageTintList = c.getColorStateList(R.color.success)
        } else {
            holder.uploadIcon.setImageResource(R.drawable.ic_cloud_off)
            holder.uploadIcon.imageTintList = c.getColorStateList(R.color.amber)
        }

        holder.row.setOnClickListener {
            var intent = Intent(c, FamilyDetailActivity::class.java)
            intent.putExtra("uid", family.uid)
            intent.putExtra("token", family.token)
            c.startActivity(intent)
        }
    }
}
