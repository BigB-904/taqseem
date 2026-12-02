package com.fast.taqseem

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.RelativeLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class DriveAdapter(var ls: ArrayList<Drive>, var c: MyDrivesActivity) : RecyclerView.Adapter<DriveAdapter.MyViewHolder>() {

    class MyViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        var row: RelativeLayout = itemView.findViewById(R.id.row)
        var chip: TextView = itemView.findViewById(R.id.chip)
        var title: TextView = itemView.findViewById(R.id.title)
        var info: TextView = itemView.findViewById(R.id.info)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyViewHolder {
        var v = LayoutInflater.from(c).inflate(R.layout.row_drive, parent, false)
        return MyViewHolder(v)
    }

    override fun getItemCount(): Int {
        return ls.size
    }

    override fun onBindViewHolder(holder: MyViewHolder, position: Int) {
        var drive = ls[position]

        showDriveChip(c, holder.chip, drive)
        holder.title.text = drive.name
        holder.info.text = c.getString(R.string.drive_row_info, drive.area, drive.families, drive.volunteers)

        holder.row.setOnClickListener {
            c.openDrive(drive)
        }
    }
}
