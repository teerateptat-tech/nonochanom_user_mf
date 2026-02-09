package com.nonthakorn.nonochanomapp.adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.nonthakorn.nonochanomapp.LocaleHelper
import com.nonthakorn.nonochanomapp.R
import com.nonthakorn.nonochanomapp.models.Order

class OrderAdapter(private var orders: List<Order>) :
    RecyclerView.Adapter<OrderAdapter.OrderViewHolder>() {

    private var currentContext: Context? = null

    inner class OrderViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val imageProduct: ImageView = itemView.findViewById(R.id.imageProduct)
        val tvDateTime: TextView = itemView.findViewById(R.id.tvDateTime)
        val tvStatus: TextView = itemView.findViewById(R.id.tvStatus)
        val tvMenu: TextView = itemView.findViewById(R.id.tvMenu)
        val tvMenuSize: TextView = itemView.findViewById(R.id.tvMenuSize)
        val tvToppings: TextView = itemView.findViewById(R.id.tvToppings)
        val tvCustomerNote: TextView = itemView.findViewById(R.id.tvCustomerNote)  // ⭐ เพิ่มบรรทัดนี้
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OrderViewHolder {
        currentContext = parent.context
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_history, parent, false)
        return OrderViewHolder(view)
    }

    override fun onBindViewHolder(holder: OrderViewHolder, position: Int) {
        val order = orders[position]
        val context = holder.itemView.context
        val isEnglish = LocaleHelper.isEnglishLanguage(context)

        holder.imageProduct.setImageResource(order.imageResource)
        holder.tvDateTime.text = order.dateTime

        // Status
        holder.tvStatus.text = if (isEnglish) order.statusEn else order.statusTh
        holder.tvStatus.setTextColor(order.statusColor)

        // Menu
        holder.tvMenu.text = if (isEnglish) {
            "Menu: ${order.menuEn}"
        } else {
            "เมนู: ${order.menuTh}"
        }

        // Size
        holder.tvMenuSize.text = if (isEnglish) {
            "Cup size: ${order.menuSizeEn}"
        } else {
            "ขนาดแก้ว: ${order.menuSizeTh}"
        }

        // Toppings
        holder.tvToppings.text = if (isEnglish) {
            order.toppingsEn
        } else {
            order.toppingsTh
        }

        // ⭐ แสดงโน้ตลูกค้า (ถ้ามี)
        if (!order.customerNote.isNullOrEmpty()) {
            holder.tvCustomerNote.visibility = View.VISIBLE
            holder.tvCustomerNote.text = if (isEnglish) {
                "Note: ${order.customerNote}"
            } else {
                "โน้ต: ${order.customerNote}"
            }
        } else {
            holder.tvCustomerNote.visibility = View.GONE
        }
    }

    override fun getItemCount(): Int = orders.size

    fun updateOrders(newOrders: List<Order>) {
        orders = newOrders
        notifyDataSetChanged()
    }

    fun updateLanguage(context: Context) {
        currentContext = context
        notifyDataSetChanged()
    }
}