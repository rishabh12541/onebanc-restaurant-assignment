package com.example.restaurantapp.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.restaurantapp.data.api.placeOrder
import com.example.restaurantapp.utils.loadImageBitmapFromUrl
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import com.example.restaurantapp.data.CartManager

@Composable
fun CartScreen(navController: NavController) {
    val cartItems = remember { CartManager.getItems() }
    val subtotal = CartManager.getTotalAmount()
    val tax = subtotal * 0.05
    val grandTotal = subtotal + tax

    var orderPlaced by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text("Cart", style = MaterialTheme.typography.titleLarge)

        Spacer(modifier = Modifier.height(12.dp))

        cartItems.forEach {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val image = loadImageBitmapFromUrl(it.item.imageUrl)
                image?.let {
                    Image(
                        bitmap = it,
                        contentDescription = null,
                        modifier = Modifier
                            .size(70.dp)
                            .padding(end = 8.dp)
                    )
                }
                Column {
                    Text(it.item.name)
                    Text("₹${it.item.price} x ${it.quantity}")
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text("Subtotal: ₹$subtotal")
        Text("CGST (2.5%): ₹${"%.2f".format(tax / 2)}")
        Text("SGST (2.5%): ₹${"%.2f".format(tax / 2)}")
        Text("Total: ₹${"%.2f".format(grandTotal)}", style = MaterialTheme.typography.titleMedium)

        Spacer(modifier = Modifier.height(24.dp))

        if (loading) {
            CircularProgressIndicator()
        } else {
            Button(
                onClick = {
                    loading = true
                    CoroutineScope(Dispatchers.IO).launch {
                        val success = placeOrder()
                        if (success) {
                            CartManager.clearCart()
                            orderPlaced = true
                        }
                        loading = false
                    }
                },
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                Text("Place Order")
            }
        }

        if (orderPlaced) {
            Spacer(modifier = Modifier.height(20.dp))
            Text("Order placed successfully!", color = MaterialTheme.colorScheme.primary)
        }
    }
}
