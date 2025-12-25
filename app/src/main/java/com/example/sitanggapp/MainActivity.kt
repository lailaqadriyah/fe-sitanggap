package com.example.sitanggapp

import android.Manifest
import android.os.Bundle
import android.os.Build
import android.util.Log
import androidx.core.content.ContextCompat
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.sitanggapp.navigation.AppNavGraph
import com.example.sitanggapp.ui.theme.DarkBlue
import com.example.sitanggapp.ui.theme.SitanggappTheme
import com.example.sitanggapp.ui.viewmodel.ViewModelFactory
import com.google.firebase.messaging.FirebaseMessaging

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) == android.content.pm.PackageManager.PERMISSION_GRANTED
            if (!granted) {
                requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1001)
            }
        }

        FirebaseMessaging.getInstance().subscribeToTopic("sitanggap")
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    Log.d("SITanggapFCM", "Subscribed to topic sitanggap")
                } else {
                    Log.e("SITanggapFCM", "Failed to subscribe topic sitanggap", task.exception)
                }
            }

        setContent {
            SitanggappTheme {
                Sitanggapp()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Sitanggapp() {
    val navController = rememberNavController()
    val currentRoute = navController.currentBackStackEntryAsState().value?.destination?.route
    val scope = rememberCoroutineScope()

    val showMainBars = currentRoute == "home" ||
        currentRoute == "pengaduan" ||
        currentRoute == "saran" ||
        currentRoute == "review" ||
        currentRoute == "review_form" ||
        currentRoute == "review_form/{reviewId}"

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            if (showMainBars) {
                TopAppBar(
                    title = { Text(text = "SITanggap") },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = DarkBlue,
                        titleContentColor = Color.White
                    ),
                    navigationIcon = {
                        
                    },
                    actions = {
                        IconButton(onClick = { }) {
                            Icon(Icons.Default.Notifications, contentDescription = "Notif", tint = Color.White)
                        }
                    }
                )
            }
        },
        bottomBar = {
            if (showMainBars) {
                NavigationBar {
                    NavigationBarItem(
                        selected = currentRoute == "home",
                        onClick = {
                            navController.navigate("home") {
                                popUpTo("home") { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(Icons.Default.Home, contentDescription = "home") },
                        label = { Text("Home") }
                    )
                    NavigationBarItem(
                        selected = currentRoute == "pengaduan",
                        onClick = {
                            navController.navigate("pengaduan") {
                                popUpTo("home") { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(Icons.Default.Face, contentDescription = "Pengaduan") },
                        label = { Text("Pengaduan") }
                    )
                    NavigationBarItem(
                        selected = currentRoute == "saran",
                        onClick = {
                            navController.navigate("saran") {
                                popUpTo("home") { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(Icons.Default.MailOutline, contentDescription = "Saran") },
                        label = { Text("Saran") }
                    )
                    NavigationBarItem(
                        selected = currentRoute == "review",
                        onClick = {
                            navController.navigate("review") {
                                popUpTo("home") { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(Icons.Default.Star, contentDescription = "Review") },
                        label = { Text("Review") }
                    )
                }
            }
        }
    ) { innerPadding ->
        val contentPadding = if (showMainBars) innerPadding else PaddingValues()
        AppNavGraph(
            navController = navController,
            modifier = Modifier.padding(contentPadding),
            viewModelFactory= ViewModelFactory.getInstance(navController.context)
        )
    }
}

@Preview (
    showBackground = true,
    showSystemUi = true
)
@Composable
fun SitanggappPreview() {
    SitanggappTheme {
        Sitanggapp()
    }
}


