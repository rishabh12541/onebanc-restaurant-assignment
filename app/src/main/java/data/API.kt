package com.example.restaurantapp.data.api

import com.example.restaurantapp.data.CartManager
import com.example.restaurantapp.data.models.Cuisine
import com.example.restaurantapp.data.models.Item
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

suspend fun getCuisineList(page: Int): Pair<List<Cuisine>, Int> = withContext(Dispatchers.IO) {
    val url = URL("https://uat.onebanc.ai/emulator/interview/get_item_list")
    val connection = url.openConnection() as HttpURLConnection
    connection.requestMethod = "POST"
    connection.setRequestProperty("Content-Type", "application/json")
    connection.setRequestProperty("X-Partner-API-Key", "uonebancservceemultrS3cg8RaL30")
    connection.setRequestProperty("X-Forward-Proxy-Action", "get_item_list")
    connection.doOutput = true

    val body = JSONObject().apply {
        put("page", page)
        put("count", 10)
    }

    connection.outputStream.use {
        it.write(body.toString().toByteArray())
    }

    val response = connection.inputStream.bufferedReader().readText()
    val result = JSONObject(response)
    val cuisinesJson = result.getJSONArray("cuisines")
    val totalPages = result.optInt("total_pages", 1)

    val cuisines = mutableListOf<Cuisine>()
    for (i in 0 until cuisinesJson.length()) {
        val cuisineObj = cuisinesJson.getJSONObject(i)
        val cuisineId = cuisineObj.getString("cuisine_id")
        val cuisineName = cuisineObj.getString("cuisine_name")
        val cuisineImage = cuisineObj.getString("cuisine_image_url")

        val items = mutableListOf<Item>()
        val itemsJson = cuisineObj.getJSONArray("items")
        for (j in 0 until itemsJson.length()) {
            val itemObj = itemsJson.getJSONObject(j)
            items.add(
                Item(
                    id = itemObj.getString("id"),
                    name = itemObj.getString("name"),
                    imageUrl = itemObj.getString("image_url"),
                    price = itemObj.getString("price"),
                    rating = itemObj.getString("rating")
                )
            )
        }

        cuisines.add(
            Cuisine(
                cuisineId = cuisineId,
                cuisineName = cuisineName,
                cuisineImageUrl = cuisineImage,
                items = items
            )
        )
    }

    Pair(cuisines, totalPages)
}


fun placeOrder(): Boolean {
    val url = URL("https://uat.onebanc.ai/emulator/interview/make_payment")
    val conn = url.openConnection() as HttpURLConnection
    conn.requestMethod = "POST"
    conn.setRequestProperty("Content-Type", "application/json")
    conn.setRequestProperty("X-Partner-API-Key", "uonebancservceemultrS3cg8RaL30")
    conn.setRequestProperty("X-Forward-Proxy-Action", "make_payment")
    conn.doOutput = true

    val items = CartManager.getItems()
    val total = CartManager.getTotalAmount()
    val dataArray = org.json.JSONArray()

    for (item in items) {
        val obj = org.json.JSONObject()
        obj.put("cuisine_id", item.cuisineId)
        obj.put("item_id", item.item.id)
        obj.put("item_price", item.item.price.toInt())
        obj.put("item_quantity", item.quantity)
        dataArray.put(obj)
    }

    val payload = org.json.JSONObject()
    payload.put("total_amount", total.toString())
    payload.put("total_items", items.sumOf { it.quantity })
    payload.put("data", dataArray)

    conn.outputStream.use {
        it.write(payload.toString().toByteArray())
    }

    val responseCode = conn.responseCode
    return responseCode == 200
}
