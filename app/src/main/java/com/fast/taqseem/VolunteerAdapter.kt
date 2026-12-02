package com.fast.taqseem

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class VolunteerAdapter(var ls: ArrayList<Volunteer>, var c: Context) : RecyclerView.Adapter<VolunteerAdapter.MyViewHolder>() {

    class MyViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        var avatar: TextView = itemView.findViewById(R.id.avatar)
        var name: TextView = itemView.findViewById(R.id.name)
        var info: TextView = itemView.findViewById(R.id.info)
        var roleTag: TextView = itemView.findViewById(R.id.roleTag)
        var syncIcon: ImageView = itemView.findViewById(R.id.syncIcon)
        var syncText: TextView = itemView.findViewById(R.id.syncText)
        var divider: View = itemView.findViewById(R.id.divider)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyViewHolder {
        var v = LayoutInflater.from(c).inflate(R.layout.row_volunteer, parent, false)
        return MyViewHolder(v)
    }

    override fun getItemCount(): Int {
        return ls.size
    }

    override fun onBindViewHolder(holder: MyViewHolder, position: Int) {
        var volunteer = ls[position]

        var softColors = arrayOf(R.color.green_soft, R.color.blue_soft, R.color.orange_soft, R.color.amber_soft, R.color.red_soft)
        var textColors = arrayOf(R.color.green, R.color.blue, R.color.orange, R.color.amber, R.color.red)

        holder.avatar.text = volunteer.initials
        holder.avatar.backgroundTintList = c.getColorStateList(softColors[volunteer.color])
        holder.avatar.setTextColor(c.getColor(textColors[volunteer.color]))
        holder.name.text = volunteer.name

        if (volunteer.coordinator) {
            holder.info.visibility = View.GONE
            holder.roleTag.visibility = View.VISIBLE
        } else {
            holder.info.visibility = View.VISIBLE
            holder.roleTag.visibility = View.GONE
            holder.info.text = c.getString(R.string.families_handovers, volunteer.families, volunteer.handovers)
        }

        if (volunteer.notUploaded > 0) {
            holder.syncIcon.setImageResource(R.drawable.ic_cloud_off)
            holder.syncIcon.imageTintList = c.getColorStateList(R.color.amber)
            holder.syncText.text = c.getString(R.string.not_uploaded_count, volunteer.notUploaded)
            holder.syncText.setTextColor(c.getColor(R.color.amber))
        } else {
            holder.syncIcon.setImageResource(R.drawable.ic_cloud_check)
            holder.syncIcon.imageTintList = c.getColorStateList(R.color.success)
            if (volunteer.syncTime.isEmpty()) {
                holder.syncText.text = c.getString(R.string.never_synced)
            } else {
                holder.syncText.text = c.getString(R.string.synced_at, volunteer.syncTime)
            }
            holder.syncText.setTextColor(c.getColor(R.color.text_gray))
        }

        if (position == ls.size - 1) {
            holder.divider.visibility = View.GONE
        } else {
            holder.divider.visibility = View.VISIBLE
        }
    }
}
