package com.example.myapplication

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.appbar.MaterialToolbar

class ItemActivity : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper
    private var productId: Int = -1

    private lateinit var btnAddToCart: Button
    private lateinit var llQuantitySelector: LinearLayout
    private lateinit var btnMinus: ImageButton
    private lateinit var btnPlus: ImageButton
    private lateinit var tvQuantity: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_item)

        dbHelper = DatabaseHelper(this)

        val toolbar: MaterialToolbar = findViewById(R.id.toolbar)
        setSupportActionBar(toolbar)
        toolbar.setNavigationOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        productId = intent.getIntExtra("product_id", -1)
        if (productId != -1) {
            val product = dbHelper.getProductById(productId)
            if (product != null) {
                populateUI(product)
            } else {
                Toast.makeText(this, "Товар не найден", Toast.LENGTH_SHORT).show()
                finish()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        if (productId != -1) {
            val product = dbHelper.getProductById(productId)
            if (product != null) {
                updateCartUI(product)
            }
        }
    }

    private fun populateUI(product: Product) {
        val ivImage: ImageView = findViewById(R.id.ivItemImage)
        val tvName: TextView = findViewById(R.id.tvItemName)
        val tvPrice: TextView = findViewById(R.id.tvItemPrice)
        val tvDesc: TextView = findViewById(R.id.tvItemDesc)
        
        btnAddToCart = findViewById(R.id.btnAddToCart)
        llQuantitySelector = findViewById(R.id.llQuantitySelector)
        btnMinus = findViewById(R.id.btnMinus)
        btnPlus = findViewById(R.id.btnPlus)
        tvQuantity = findViewById(R.id.tvQuantity)

        tvName.text = product.name
        tvPrice.text = "${product.price.toInt()} руб."
        tvDesc.text = product.description

        val imageResId = resources.getIdentifier(product.imageResName, "drawable", packageName)
        if (imageResId != 0) {
            ivImage.setImageResource(imageResId)
        }

        btnAddToCart.setOnClickListener {
            dbHelper.addToCart(product.id)
            updateCartUI(product)
        }

        btnMinus.setOnClickListener {
            dbHelper.decrementCart(product.id)
            updateCartUI(product)
        }

        btnPlus.setOnClickListener {
            dbHelper.addToCart(product.id)
            updateCartUI(product)
        }

        updateCartUI(product)
    }

    private fun updateCartUI(product: Product) {
        val quantity = dbHelper.getCartQuantity(product.id)
        if (quantity > 0) {
            btnAddToCart.visibility = View.GONE
            llQuantitySelector.visibility = View.VISIBLE
            tvQuantity.text = quantity.toString()
        } else {
            btnAddToCart.visibility = View.VISIBLE
            llQuantitySelector.visibility = View.GONE
        }
    }
}
