package com.example.restaurantapp.data.models

data class Item(
    val id: String,
    val name: String,
    val imageUrl: String,
    val price: String,
    val rating: String
)

data class Cuisine(
    val cuisineId: String,
    val cuisineName: String,
    val cuisineImageUrl: String,
    val items: List<Item>
)
