package com.fast.taqseem

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class NoticeAdapter(var ls: ArrayList<Notice>, var c: NotificationsActivity) : RecyclerView.Adapter<NoticeAdapter.MyViewHolder>() {

    class MyViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        var row: LinearLayout = itemView.findViewById(R.id.row)
        var icon: ImageView = itemView.findViewById(R.id.icon)
        var title: TextView = itemView.findViewById(R.id.title)
        var time: TextView = itemView.findViewById(R.id.time)
        var dot: View = itemView.findViewById(R.id.dot)
        var body: TextView = itemView.findViewById(R.id.body)
        var divider: View = itemView.findViewById(R.id.divider)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyViewHolder {
        var v = LayoutInflater.from(c).inflate(R.layout.row_notification, parent, false)
        return MyViewHolder(v)
    }

    override fun getItemCount(): Int {
        return ls.size
    }

    override fun onBindViewHolder(holder: MyViewHolder, position: Int) {
        var notice = ls[position]

        if (notice.type == "urgent") {
            holder.icon.setImageResource(R.drawable.ic_alert)
            holder.icon.imageTintList = c.getColorStateList(R.color.red)
            holder.icon.backgroundTintList = c.getColorStateList(R.color.red_soft)
            holder.title.text = c.getString(R.string.notif_urgent_title)
            var family = c.db.getFamily(notice.ref)
            if (family == null) {
                holder.body.text = c.getString(R.string.notif_family_gone)
            } else {
                holder.body.text = c.getString(R.string.notif_urgent_text, family.name, family.members, family.addedByName, family.area)
            }
        } else if (notice.type == "duplicate") {
            holder.icon.setImageResource(R.drawable.ic_alert)
            holder.icon.imageTintList = c.getColorStateList(R.color.amber)
            holder.icon.backgroundTintList = c.getColorStateList(R.color.amber_soft)
            holder.title.text = c.getString(R.string.notif_dup_title)
            var parts = notice.text.split("|")
            if (parts.size == 3) {
                holder.body.text = c.getString(R.string.notif_dup_text, parts[0], showToken(parts[1].toInt()), showToken(parts[2].toInt()))
            } else {
                holder.body.text = notice.text
            }
        } else if (notice.type == "sync") {
            holder.icon.setImageResource(R.drawable.ic_cloud_check)
            holder.icon.imageTintList = c.getColorStateList(R.color.success)
            holder.icon.backgroundTintList = c.getColorStateList(R.color.success_soft)
            holder.title.text = c.getString(R.string.notif_sync_title)
            var parts = notice.text.split(",")
            if (parts.size == 2) {
                holder.body.text = c.getString(R.string.notif_sync_text, parts[0].toInt(), parts[1].toInt())
            } else {
                holder.body.text = notice.text
            }
        } else {
            holder.icon.setImageResource(R.drawable.ic_megaphone)
            holder.icon.imageTintList = c.getColorStateList(R.color.blue)
            holder.icon.backgroundTintList = c.getColorStateList(R.color.blue_soft)
            if (notice.ref == "sent") {
                holder.title.text = c.getString(R.string.notif_ann_title)
            } else {
                holder.title.text = c.getString(R.string.ann_from, notice.fromName)
            }
            holder.body.text = notice.text
        }

        if (dateOf(notice.createdAt) == today()) {
            holder.time.text = showClock(c, notice.createdAt)
        } else {
            holder.time.text = showTime(c, notice.createdAt)
        }

        if (notice.seen) {
            holder.dot.visibility = View.INVISIBLE
        } else {
            holder.dot.visibility = View.VISIBLE
        }

        if (position == ls.size - 1) {
            holder.divider.visibility = View.GONE
        } else {
            holder.divider.visibility = View.VISIBLE
        }

        holder.row.setOnClickListener {
            c.openNotice(notice)
        }
    }
}
