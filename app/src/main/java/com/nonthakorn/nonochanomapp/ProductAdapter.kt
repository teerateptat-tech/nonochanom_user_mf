package com.nonthakorn.nonochanomapp.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.nonthakorn.nonochanomapp.LocaleHelper
import com.nonthakorn.nonochanomapp.R
import com.nonthakorn.nonochanomapp.models.Product

class ProductViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
    private val imageProduct: ImageView = itemView.findViewById(R.id.imageProduct)
    private val tvProductName: TextView = itemView.findViewById(R.id.tvProductName)
    private val tvProductPrice: TextView = itemView.findViewById(R.id.tvPrice)

    fun bind(product: Product, onItemClick: (Product) -> Unit, isEnglish: Boolean) {
        imageProduct.setImageResource(product.imageResource)
        tvProductName.text = product.getName(isEnglish)
        tvProductPrice.text = if (isEnglish) {
            "${product.price.toInt()} Baht"
        } else {
            "${product.price.toInt()} บาท"
        }

        // Set click listener
        itemView.setOnClickListener {
            onItemClick(product)
        }

        // Set alpha based on availability
        itemView.alpha = if (product.isAvailable) 1.0f else 0.6f
    }
}

class ProductAdapter(
    private var products: List<Product>,
    private val onItemClick: (Product) -> Unit
) : RecyclerView.Adapter<ProductViewHolder>() {

    private var isEnglish = false

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_product, parent, false)
        isEnglish = LocaleHelper.isEnglishLanguage(parent.context)
        return ProductViewHolder(view)
    }

    override fun onBindViewHolder(holder: ProductViewHolder, position: Int) {
        holder.bind(products[position], onItemClick, isEnglish)
    }

    override fun getItemCount(): Int = products.size

    fun updateProducts(newProducts: List<Product>) {
        products = newProducts
        notifyDataSetChanged()
    }

    fun updateLanguage(context: android.content.Context) {
        isEnglish = LocaleHelper.isEnglishLanguage(context)
        notifyDataSetChanged()
    }
}