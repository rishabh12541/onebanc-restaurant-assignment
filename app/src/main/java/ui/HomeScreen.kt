package com.example.restaurantapp.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.restaurantapp.utils.loadImageBitmapFromUrl
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.restaurantapp.viewmodel.HomeViewModel

@Composable
fun HomeScreen(navController: NavController, viewModel: HomeViewModel = viewModel()) {
    var cuisines = viewModel.cuisines
    var isLoading = viewModel.isLoading
    val scrollState = rememberLazyListState()


    LaunchedEffect(Unit) {
        viewModel.loadFirstPage()
    }

    // Trigger pagination when nearing end
    LaunchedEffect(scrollState) {
        snapshotFlow { scrollState.layoutInfo.visibleItemsInfo }
            .collect { visibleItems ->
                val lastVisibleIndex = visibleItems.lastOrNull()?.index ?: 0
                if (lastVisibleIndex >= viewModel.cuisines.lastIndex - 2) {
                    viewModel.loadNextPageIfNeeded()
                }
            }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text("Select Cuisine", style = MaterialTheme.typography.titleLarge)

        Spacer(modifier = Modifier.height(12.dp))

        LazyRow(state = scrollState) {
            itemsIndexed(cuisines) { index, cuisine ->
                Column(
                    modifier = Modifier
                        .width(160.dp)
                        .padding(end = 8.dp)
                        .clickable {
                            navController.navigate("cuisine/${cuisine.cuisineId}/${cuisine.cuisineName}")
                        }
                ) {
                    val image = loadImageBitmapFromUrl(cuisine.cuisineImageUrl)
                    image?.let {
                        Image(
                            bitmap = it,
                            contentDescription = null,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(100.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(text = cuisine.cuisineName)
                }
            }

            if (isLoading) {
                item {
                    Box(
                        modifier = Modifier
                            .width(160.dp)
                            .height(100.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp))
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text("Top 3 Famous Dishes", style = MaterialTheme.typography.titleMedium)

        Spacer(modifier = Modifier.height(12.dp))

        val topDishes = cuisines.flatMap { it.items }.take(3)
        topDishes.forEach { item ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            ) {
                val image = loadImageBitmapFromUrl(item.imageUrl)
                image?.let {
                    Image(
                        bitmap = it,
                        contentDescription = null,
                        modifier = Modifier
                            .size(80.dp)
                            .padding(end = 8.dp)
                    )
                }

                Column {
                    Text(item.name)
                    Text("₹${item.price} | ⭐ ${item.rating}")
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = { navController.navigate("cart") },
            modifier = Modifier.align(Alignment.CenterHorizontally)
        ) {
            Text("Go to Cart")
        }
    }
}
