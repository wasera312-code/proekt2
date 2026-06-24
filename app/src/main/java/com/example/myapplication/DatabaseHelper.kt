package com.example.myapplication

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "furniture_store.db"
        private const val DATABASE_VERSION = 2

        private const val TABLE_PRODUCTS = "products"
        private const val COLUMN_PRODUCT_ID = "id"
        private const val COLUMN_PRODUCT_NAME = "name"
        private const val COLUMN_PRODUCT_DESC = "description"
        private const val COLUMN_PRODUCT_PRICE = "price"
        private const val COLUMN_PRODUCT_IMAGE = "image_res"

        private const val TABLE_CART = "cart"
        private const val COLUMN_CART_ID = "id"
        private const val COLUMN_CART_PRODUCT_ID = "product_id"
        private const val COLUMN_CART_QUANTITY = "quantity"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createProductsTable = ("CREATE TABLE " + TABLE_PRODUCTS + "("
                + COLUMN_PRODUCT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COLUMN_PRODUCT_NAME + " TEXT,"
                + COLUMN_PRODUCT_DESC + " TEXT,"
                + COLUMN_PRODUCT_PRICE + " REAL,"
                + COLUMN_PRODUCT_IMAGE + " TEXT" + ")")
        db.execSQL(createProductsTable)

        val createCartTable = ("CREATE TABLE " + TABLE_CART + "("
                + COLUMN_CART_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COLUMN_CART_PRODUCT_ID + " INTEGER,"
                + COLUMN_CART_QUANTITY + " INTEGER,"
                + "FOREIGN KEY(" + COLUMN_CART_PRODUCT_ID + ") REFERENCES " + TABLE_PRODUCTS + "(" + COLUMN_PRODUCT_ID + "))")
        db.execSQL(createCartTable)

        insertInitialProducts(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_CART")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_PRODUCTS")
        onCreate(db)
    }

    private fun insertInitialProducts(db: SQLiteDatabase) {
        val products = listOf(
            Product(0, "Диван 'Комфорт'", "Удобный трехместный диван с мягкой обивкой. Отлично подойдет для гостиной.", 25000.0, "img1"),
            Product(0, "Кресло 'Релакс'", "Мягкое кресло с высокой спинкой для отдыха после рабочего дня.", 12000.0, "img2"),
            Product(0, "Стол обеденный", "Деревянный стол из массива дуба. Вмещает до 6 человек.", 15500.0, "img3"),
            Product(0, "Стул кухонный", "Минималистичный стул с металлическими ножками.", 3500.0, "img4"),
            Product(0, "Шкаф 'Сканди'", "Вместительный шкаф в скандинавском стиле с двумя дверцами.", 22000.0, "img5")
        )

        for (product in products) {
            val values = ContentValues()
            values.put(COLUMN_PRODUCT_NAME, product.name)
            values.put(COLUMN_PRODUCT_DESC, product.description)
            values.put(COLUMN_PRODUCT_PRICE, product.price)
            values.put(COLUMN_PRODUCT_IMAGE, product.imageResName)
            db.insert(TABLE_PRODUCTS, null, values)
        }
    }

    fun getAllProducts(): List<Product> {
        val productList = mutableListOf<Product>()
        val db = this.readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_PRODUCTS", null)

        if (cursor.moveToFirst()) {
            do {
                val id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_PRODUCT_ID))
                val name = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PRODUCT_NAME))
                val desc = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PRODUCT_DESC))
                val price = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_PRODUCT_PRICE))
                val imageRes = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PRODUCT_IMAGE))

                productList.add(Product(id, name, desc, price, imageRes))
            } while (cursor.moveToNext())
        }
        cursor.close()
        db.close()
        return productList
    }
    
    fun getProductById(productId: Int): Product? {
        val db = this.readableDatabase
        val cursor = db.query(TABLE_PRODUCTS, null, "$COLUMN_PRODUCT_ID=?", arrayOf(productId.toString()), null, null, null)
        var product: Product? = null
        if (cursor.moveToFirst()) {
            val id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_PRODUCT_ID))
            val name = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PRODUCT_NAME))
            val desc = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PRODUCT_DESC))
            val price = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_PRODUCT_PRICE))
            val imageRes = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PRODUCT_IMAGE))
            product = Product(id, name, desc, price, imageRes)
        }
        cursor.close()
        db.close()
        return product
    }

    fun addToCart(productId: Int) {
        val db = this.writableDatabase
        
        val cursor = db.query(TABLE_CART, null, "$COLUMN_CART_PRODUCT_ID=?", arrayOf(productId.toString()), null, null, null)
        
        if (cursor.moveToFirst()) {
            val id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_CART_ID))
            val quantity = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_CART_QUANTITY))
            
            val values = ContentValues()
            values.put(COLUMN_CART_QUANTITY, quantity + 1)
            db.update(TABLE_CART, values, "$COLUMN_CART_ID=?", arrayOf(id.toString()))
        } else {
            val values = ContentValues()
            values.put(COLUMN_CART_PRODUCT_ID, productId)
            values.put(COLUMN_CART_QUANTITY, 1)
            db.insert(TABLE_CART, null, values)
        }
        cursor.close()
        db.close()
    }

    fun decrementCart(productId: Int) {
        val db = this.writableDatabase
        val cursor = db.query(TABLE_CART, null, "$COLUMN_CART_PRODUCT_ID=?", arrayOf(productId.toString()), null, null, null)
        if (cursor.moveToFirst()) {
            val id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_CART_ID))
            val quantity = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_CART_QUANTITY))
            if (quantity > 1) {
                val values = ContentValues()
                values.put(COLUMN_CART_QUANTITY, quantity - 1)
                db.update(TABLE_CART, values, "$COLUMN_CART_ID=?", arrayOf(id.toString()))
            } else {
                db.delete(TABLE_CART, "$COLUMN_CART_ID=?", arrayOf(id.toString()))
            }
        }
        cursor.close()
        db.close()
    }

    fun getCartQuantity(productId: Int): Int {
        val db = this.readableDatabase
        val cursor = db.query(TABLE_CART, arrayOf(COLUMN_CART_QUANTITY), "$COLUMN_CART_PRODUCT_ID=?", arrayOf(productId.toString()), null, null, null)
        var quantity = 0
        if (cursor.moveToFirst()) {
            quantity = cursor.getInt(0)
        }
        cursor.close()
        db.close()
        return quantity
    }

    fun removeFromCart(cartId: Int) {
        val db = this.writableDatabase
        db.delete(TABLE_CART, "$COLUMN_CART_ID=?", arrayOf(cartId.toString()))
        db.close()
    }

    fun getCartItems(): List<CartItem> {
        val cartList = mutableListOf<CartItem>()
        val db = this.readableDatabase
        val query = "SELECT c.$COLUMN_CART_ID, c.$COLUMN_CART_QUANTITY, " +
                    "p.$COLUMN_PRODUCT_ID, p.$COLUMN_PRODUCT_NAME, p.$COLUMN_PRODUCT_DESC, p.$COLUMN_PRODUCT_PRICE, p.$COLUMN_PRODUCT_IMAGE " +
                    "FROM $TABLE_CART c " +
                    "INNER JOIN $TABLE_PRODUCTS p ON c.$COLUMN_CART_PRODUCT_ID = p.$COLUMN_PRODUCT_ID"
                    
        val cursor = db.rawQuery(query, null)

        if (cursor.moveToFirst()) {
            do {
                val cartId = cursor.getInt(0)
                val quantity = cursor.getInt(1)
                
                val pId = cursor.getInt(2)
                val pName = cursor.getString(3)
                val pDesc = cursor.getString(4)
                val pPrice = cursor.getDouble(5)
                val pImage = cursor.getString(6)

                val product = Product(pId, pName, pDesc, pPrice, pImage)
                cartList.add(CartItem(cartId, product, quantity))
            } while (cursor.moveToNext())
        }
        cursor.close()
        db.close()
        return cartList
    }
    
    fun clearCart() {
        val db = this.writableDatabase
        db.delete(TABLE_CART, null, null)
        db.close()
    }
}
