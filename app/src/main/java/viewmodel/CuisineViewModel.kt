package com.example.restaurantapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.restaurantapp.data.api.getCuisineList
import com.example.restaurantapp.data.models.Item
import kotlinx.coroutines.launch
import androidx.compose.runtime.*

class CuisineViewModel : ViewModel() {

    var dishes by mutableStateOf<List<Item>>(emptyList())
        private set

    var isLoading by mutableStateOf(true)
        private set

    fun loadCuisine(cuisineId: String) {
        viewModelScope.launch {
            isLoading = true
            val (cuisines, _) = getCuisineList(1)
            val selectedCuisine = cuisines.find { it.cuisineId == cuisineId }
            dishes = selectedCuisine?.items ?: emptyList()
            isLoading = false
        }
    }
}
