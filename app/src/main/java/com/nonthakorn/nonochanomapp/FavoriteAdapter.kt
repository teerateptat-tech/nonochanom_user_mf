package com.nonthakorn.nonochanomapp

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class FavoriteAdapter(private var favoriteList: List<FavoriteOrder>) :
    RecyclerView.Adapter<FavoriteAdapter.FavoriteViewHolder>() {

    class FavoriteViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val ivMenuImage: ImageView = itemView.findViewById(R.id.iv_menu_image)
        val tvMenuName: TextView = itemView.findViewById(R.id.tv_menu_name)
        val tvOrderCount: TextView = itemView.findViewById(R.id.tv_order_count)

    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FavoriteViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_favorite_order, parent, false)
        return FavoriteViewHolder(view)
    }

    override fun onBindViewHolder(holder: FavoriteViewHolder, position: Int) {
        val item = favoriteList[position]

        holder.ivMenuImage.setImageResource(item.imageResource)
        holder.tvMenuName.text = item.menuName
        holder.tvOrderCount.text = "สั่งไปแล้ว ${item.orderCount} ครั้ง"

    }

    override fun getItemCount(): Int = favoriteList.size

    fun updateData(newList: List<FavoriteOrder>) {
        favoriteList = newList
        notifyDataSetChanged()
    }
}