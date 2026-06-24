package com.example.myapplication

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.appbar.MaterialToolbar

class CartActivity : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var rvCartItems: RecyclerView
    private lateinit var cartAdapter: CartAdapter
    private lateinit var tvTotalPrice: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_cart)

        dbHelper = DatabaseHelper(this)

        val toolbar: MaterialToolbar = findViewById(R.id.toolbar)
        setSupportActionBar(toolbar)
        toolbar.setNavigationOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        tvTotalPrice = findViewById(R.id.tvTotalPrice)
        rvCartItems = findViewById(R.id.rvCartItems)
        rvCartItems.layoutManager = LinearLayoutManager(this)

        val btnCheckout: Button = findViewById(R.id.btnCheckout)
        btnCheckout.setOnClickListener {
            val cartItems = dbHelper.getCartItems()
            if (cartItems.isNotEmpty()) {
                dbHelper.clearCart()
                updateCart()
                Toast.makeText(this, "Заказ успешно оформлен!", Toast.LENGTH_LONG).show()
                finish()
            } else {
                Toast.makeText(this, "Корзина пуста", Toast.LENGTH_SHORT).show()
            }
        }

        loadCart()
    }

    private fun loadCart() {
        val cartItems = dbHelper.getCartItems()
        cartAdapter = CartAdapter(cartItems) { item ->
            dbHelper.removeFromCart(item.id)
            updateCart()
        }
        rvCartItems.adapter = cartAdapter
        updateTotalPrice(cartItems)
    }

    private fun updateCart() {
        val cartItems = dbHelper.getCartItems()
        cartAdapter.updateData(cartItems)
        updateTotalPrice(cartItems)
    }

    private fun updateTotalPrice(cartItems: List<CartItem>) {
        var total = 0.0
        for (item in cartItems) {
            total += item.product.price * item.quantity
        }
        tvTotalPrice.text = "${total.toInt()} руб."
    }
}
