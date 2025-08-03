package com.example.restaurantapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.restaurantapp.data.api.getCuisineList
import com.example.restaurantapp.data.models.Cuisine
import kotlinx.coroutines.launch
import androidx.compose.runtime.*

class HomeViewModel : ViewModel() {

    var cuisines by mutableStateOf<List<Cuisine>>(emptyList())
        private set

    var currentPage by mutableStateOf(1)
        private set

    var totalPages by mutableStateOf(1)
        private set

    var isLoading by mutableStateOf(false)
        private set

    fun loadFirstPage() {
        viewModelScope.launch {
            isLoading = true
            val (newCuisines, pages) = getCuisineList(1)
            cuisines = newCuisines
            totalPages = pages
            isLoading = false
        }
    }

    fun loadNextPageIfNeeded() {
        if (isLoading || currentPage >= totalPages) return

        viewModelScope.launch {
            isLoading = true
            val nextPage = currentPage + 1
            val (newCuisines, _) = getCuisineList(nextPage)
            cuisines = cuisines + newCuisines
            currentPage = nextPage
            isLoading = false
        }
    }
}
