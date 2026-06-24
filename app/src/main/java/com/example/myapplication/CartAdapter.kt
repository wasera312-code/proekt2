package com.example.myapplication

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class CartAdapter(
    private var cartItems: List<CartItem>,
    private val onRemoveClick: (CartItem) -> Unit
) : RecyclerView.Adapter<CartAdapter.CartViewHolder>() {

    class CartViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val ivImage: ImageView = view.findViewById(R.id.ivCartProductImage)
        val tvName: TextView = view.findViewById(R.id.tvCartProductName)
        val tvQuantity: TextView = view.findViewById(R.id.tvCartProductQuantity)
        val tvPrice: TextView = view.findViewById(R.id.tvCartProductPrice)
        val btnRemove: ImageButton = view.findViewById(R.id.btnRemoveFromCart)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CartViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_cart, parent, false)
        return CartViewHolder(view)
    }

    override fun onBindViewHolder(holder: CartViewHolder, position: Int) {
        val cartItem = cartItems[position]
        val product = cartItem.product
        
        holder.tvName.text = product.name
        holder.tvQuantity.text = "Количество: ${cartItem.quantity} шт."
        holder.tvPrice.text = "Сумма: ${(product.price * cartItem.quantity).toInt()} руб."

        val context = holder.itemView.context
        val imageResId = context.resources.getIdentifier(product.imageResName, "drawable", context.packageName)
        if (imageResId != 0) {
            holder.ivImage.setImageResource(imageResId)
        } else {
            holder.ivImage.setImageResource(R.mipmap.ic_launcher)
        }

        holder.btnRemove.setOnClickListener {
            onRemoveClick(cartItem)
        }
    }

    override fun getItemCount(): Int = cartItems.size

    fun updateData(newCartItems: List<CartItem>) {
        cartItems = newCartItems
        notifyDataSetChanged()
    }
}
