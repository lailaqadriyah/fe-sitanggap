package com.example.sitanggapp.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.sitanggapp.screens.component.HomeScreen
import com.example.sitanggapp.screens.pengaduan.DetailPengaduanScreen
import com.example.sitanggapp.screens.saran.CreateSaranScreen
import com.example.sitanggapp.screens.pengaduan.CreatePengaduanScreen
import com.example.sitanggapp.screens.saran.DetailSaranScreen
import com.example.sitanggapp.screens.pengaduan.EditPengaduanScreen
import com.example.sitanggapp.screens.pengaduan.PengaduanScreen
import com.example.sitanggapp.screens.review.ReviewHistoryScreen
import com.example.sitanggapp.screens.review.ReviewScreen
import com.example.sitanggapp.screens.saran.EditSaranScreen
import com.example.sitanggapp.screens.saran.SaranScreen
import com.example.sitanggapp.ui.viewmodel.ViewModelFactory

@Composable
fun AppNavGraph(
    navController: NavHostController,
    modifier: Modifier = Modifier,
    viewModelFactory: ViewModelFactory
) {
    NavHost(
        navController = navController,
        startDestination = "home",
        modifier = modifier
    ) {
        composable("home") { HomeScreen() }
        composable("pengaduan") {
            PengaduanScreen(navController = navController)
        }
        composable("tambahpengaduan") {
            CreatePengaduanScreen(
                modifier = modifier,
                navController = navController,
                pengaduanId = 0,
                viewModelFactory = viewModelFactory
            )
        }
        composable("saran") { 
            SaranScreen(navController = navController)
        }
        composable("tambahsaran") { 
            CreateSaranScreen(
                modifier = modifier,
                navController = navController,
                saranId = 0,
                viewModelFactory = viewModelFactory
            )
        }
        composable("review") {
            ReviewHistoryScreen(navController)
        }
        composable("review_form") {
            ReviewScreen(navController)
        }
        composable("review_form/{reviewId}") { backStackEntry ->
            ReviewScreen(
                navController = navController,
                reviewId = backStackEntry.arguments?.getString("reviewId")?.toIntOrNull()
            )
        }
        composable("editsaran/{saranId}") { backStackEntry ->
            EditSaranScreen(
                modifier = modifier,
                navController = navController,
                saranId = backStackEntry.arguments?.getString("saranId") ?: "0",
                existingData = emptyMap(),
                viewModelFactory = viewModelFactory
            )
         }
        composable("editpengaduan/{pengaduanId}") { backStackEntry ->
            EditPengaduanScreen(
                modifier = modifier,
                navController = navController,
                pengaduanId = backStackEntry.arguments?.getString("pengaduanId") ?: "0",
                existingData = emptyMap(),
                viewModelFactory = viewModelFactory
            )
        }
        composable("detailpengaduan/{pengaduanId}") { backStackEntry ->
            DetailPengaduanScreen(
                modifier = modifier,
                navController = navController,
                pengaduanId = backStackEntry.arguments?.getString("pengaduanId") ?: "0",
                viewModelFactory = viewModelFactory
            )
        }
        composable("detailsaran/{saranId}") { backStackEntry ->
            DetailSaranScreen(
                modifier = modifier,
                navController = navController,
                saranId = backStackEntry.arguments?.getString("saranId") ?: "0",
                viewModelFactory = viewModelFactory
            )
        }
    }
}
