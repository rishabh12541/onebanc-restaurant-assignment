// MainActivity.kt
package ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.navigation.compose.*
import com.example.restaurantapp.ui.CartScreen
import com.example.restaurantapp.ui.CuisineScreen
import com.example.restaurantapp.ui.HomeScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            RestaurantApp()
        }
    }
}

@Composable
fun RestaurantApp() {
    val navController = rememberNavController()

    NavHost(navController, startDestination = "home") {
        composable("home") {
            HomeScreen(navController)
        }
        composable("cuisine/{cuisineId}/{cuisineName}") { backStackEntry ->
            val cuisineId = backStackEntry.arguments?.getString("cuisineId") ?: ""
            val cuisineName = backStackEntry.arguments?.getString("cuisineName") ?: ""
            CuisineScreen(navController, cuisineId, cuisineName)
        }
        composable("cart") {
            CartScreen(navController)
        }
    }
}
