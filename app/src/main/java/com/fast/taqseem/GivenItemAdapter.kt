package com.fast.taqseem

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class GivenItemAdapter(var ls: ArrayList<HandoverItem>, var items: ArrayList<Item>, var c: Context) : RecyclerView.Adapter<GivenItemAdapter.MyViewHolder>() {

    class MyViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        var icon: ImageView = itemView.findViewById(R.id.icon)
        var name: TextView = itemView.findViewById(R.id.name)
        var qty: TextView = itemView.findViewById(R.id.qty)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyViewHolder {
        var v = LayoutInflater.from(c).inflate(R.layout.row_given_item, parent, false)
        return MyViewHolder(v)
    }

    override fun getItemCount(): Int {
        return ls.size
    }

    override fun onBindViewHolder(holder: MyViewHolder, position: Int) {
        var given = ls[position]
        var key = ""
        for (item in items) {
            if (item.id == given.itemId) {
                key = item.name
            }
        }

        holder.name.text = itemName(c, key)
        holder.icon.setImageResource(itemIcon(key))
        holder.icon.imageTintList = c.getColorStateList(itemColor(key))
        holder.icon.backgroundTintList = c.getColorStateList(itemSoftColor(key))
        holder.qty.text = c.getString(R.string.times_qty, given.qty)
    }
}
