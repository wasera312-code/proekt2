package com.example.myapplication

import java.io.Serializable

data class Product(
    val id: Int,
    val name: String,
    val description: String,
    val price: Double,
    val imageResName: String
) : Serializable
