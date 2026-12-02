package com.fast.taqseem

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class DriveItemAdapter(var ls: ArrayList<Item>, var c: NewDriveItemsActivity) : RecyclerView.Adapter<DriveItemAdapter.MyViewHolder>() {

    class MyViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        var icon: ImageView = itemView.findViewById(R.id.icon)
        var name: TextView = itemView.findViewById(R.id.name)
        var info: TextView = itemView.findViewById(R.id.info)
        var edit: ImageView = itemView.findViewById(R.id.edit)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyViewHolder {
        var v = LayoutInflater.from(c).inflate(R.layout.row_drive_item, parent, false)
        return MyViewHolder(v)
    }

    override fun getItemCount(): Int {
        return ls.size
    }

    override fun onBindViewHolder(holder: MyViewHolder, position: Int) {
        var item = ls[position]

        holder.name.text = itemName(c, item.name)
        holder.icon.setImageResource(itemIcon(item.name))
        holder.icon.imageTintList = c.getColorStateList(itemColor(item.name))
        holder.icon.backgroundTintList = c.getColorStateList(itemSoftColor(item.name))

        if (item.stock > 0) {
            holder.info.text = c.getString(R.string.item_info_stock, item.perFamily, item.stock)
        } else {
            holder.info.text = c.getString(R.string.item_info_later, item.perFamily)
        }

        holder.edit.setOnClickListener {
            c.editItem(position)
        }
    }
}
