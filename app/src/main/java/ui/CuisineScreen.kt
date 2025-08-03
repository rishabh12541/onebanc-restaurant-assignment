package com.example.restaurantapp.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.restaurantapp.data.CartManager
import com.example.restaurantapp.data.api.getCuisineList
import com.example.restaurantapp.data.models.Item
import com.example.restaurantapp.utils.loadImageBitmapFromUrl
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.restaurantapp.viewmodel.CuisineViewModel


@Composable
fun CuisineScreen(navController: NavController, cuisineId: String, cuisineName: String, viewModel: CuisineViewModel = viewModel()) {
    var dishes = viewModel.dishes
    var isLoading = viewModel.isLoading

    LaunchedEffect(Unit) {
        viewModel.loadCuisine(cuisineId)
    }

    if (isLoading) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Text(
                text = cuisineName,
                style = MaterialTheme.typography.titleLarge
            )

            Spacer(modifier = Modifier.height(12.dp))

            dishes.forEach { item ->
                val image = loadImageBitmapFromUrl(item.imageUrl)
                val quantity = CartManager.getQuantity(item.id)

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    image?.let {
                        Image(
                            bitmap = it,
                            contentDescription = item.name,
                            modifier = Modifier
                                .size(80.dp)
                                .padding(end = 8.dp)
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(item.name, style = MaterialTheme.typography.bodyLarge)
                        Text("₹${item.price} | ⭐ ${item.rating}")
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = {
                                if (quantity > 0) {
                                    CartManager.removeItem(item)
                                }
                            },
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Text("-")
                        }

                        Text(
                            text = quantity.toString(),
                            modifier = Modifier.padding(horizontal = 8.dp)
                        )

                        Button(
                            onClick = {
                                CartManager.addItem(item, cuisineId)
                            },
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Text("+")
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = { navController.navigate("cart") },
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                Text("Go to Cart")
            }
        }
    }
}
