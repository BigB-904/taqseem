package com.fast.taqseem

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class StockAdapter(var ls: ArrayList<Item>, var given: ArrayList<Int>, var c: Context) : RecyclerView.Adapter<StockAdapter.MyViewHolder>() {

    var familyCount = 0

    class MyViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        var name: TextView = itemView.findViewById(R.id.name)
        var count: TextView = itemView.findViewById(R.id.count)
        var barFill: View = itemView.findViewById(R.id.barFill)
        var barRest: View = itemView.findViewById(R.id.barRest)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyViewHolder {
        var v = LayoutInflater.from(c).inflate(R.layout.row_stock, parent, false)
        return MyViewHolder(v)
    }

    override fun getItemCount(): Int {
        return ls.size
    }

    override fun onBindViewHolder(holder: MyViewHolder, position: Int) {
        var item = ls[position]
        var out = given[position]

        holder.name.text = itemName(c, item.name)
        var total = item.stock
        if (item.stock > 0) {
            holder.count.text = c.getString(R.string.stock_count, out, item.stock)
        } else {
            holder.count.text = c.getString(R.string.given_count, out)
            total = familyCount * item.perFamily
        }

        var rest = total - out
        if (rest < 0) {
            rest = 0
        }
        if (out == 0 && rest == 0) {
            rest = 1
        }
        var fillParams = holder.barFill.layoutParams as LinearLayout.LayoutParams
        fillParams.weight = out.toFloat()
        holder.barFill.layoutParams = fillParams
        var restParams = holder.barRest.layoutParams as LinearLayout.LayoutParams
        restParams.weight = rest.toFloat()
        holder.barRest.layoutParams = restParams
    }
}
