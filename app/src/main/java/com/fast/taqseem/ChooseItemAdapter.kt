package com.fast.taqseem

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class ChooseItemAdapter(var ls: ArrayList<Item>, var c: ChooseItemsActivity) : RecyclerView.Adapter<ChooseItemAdapter.MyViewHolder>() {

    class MyViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        var card: LinearLayout = itemView.findViewById(R.id.card)
        var check: CheckBox = itemView.findViewById(R.id.check)
        var name: TextView = itemView.findViewById(R.id.name)
        var info: TextView = itemView.findViewById(R.id.info)
        var minus: ImageView = itemView.findViewById(R.id.minus)
        var qty: TextView = itemView.findViewById(R.id.qty)
        var plus: ImageView = itemView.findViewById(R.id.plus)
        var warningRow: LinearLayout = itemView.findViewById(R.id.warningRow)
        var warning: TextView = itemView.findViewById(R.id.warning)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyViewHolder {
        var v = LayoutInflater.from(c).inflate(R.layout.row_choose_item, parent, false)
        return MyViewHolder(v)
    }

    override fun getItemCount(): Int {
        return ls.size
    }

    override fun onBindViewHolder(holder: MyViewHolder, position: Int) {
        var item = ls[position]

        holder.name.text = itemName(c, item.name)
        holder.info.text = c.infos[position]
        holder.qty.text = c.counts[position].toString()
        holder.check.isChecked = c.checked[position]

        if (c.warnings[position].isEmpty()) {
            holder.warningRow.visibility = View.GONE
        } else {
            holder.warningRow.visibility = View.VISIBLE
            holder.warning.text = c.warnings[position]
        }

        if (c.checked[position]) {
            holder.card.setBackgroundResource(R.drawable.bg_card_checked)
        } else if (c.warnings[position].isNotEmpty()) {
            holder.card.setBackgroundResource(R.drawable.bg_card_warning)
        } else {
            holder.card.setBackgroundResource(R.drawable.bg_card)
        }

        holder.card.setOnClickListener {
            c.toggleItem(position)
        }

        holder.minus.setOnClickListener {
            if (c.counts[position] > 1) {
                c.counts[position] = c.counts[position] - 1
                holder.qty.text = c.counts[position].toString()
            }
        }

        holder.plus.setOnClickListener {
            if (c.counts[position] < item.perFamily) {
                c.counts[position] = c.counts[position] + 1
                holder.qty.text = c.counts[position].toString()
            }
        }
    }
}
