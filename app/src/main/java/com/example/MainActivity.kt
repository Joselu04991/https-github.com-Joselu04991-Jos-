package com.example

import android.os.Bundle
import android.os.Build
import android.content.Context
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.repository.FootballNotificationManager
import com.example.ui.screens.MainFootballApp
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.FootballViewModel

object AppContextHolder {
    @Volatile
    var context: Context? = null
}

class MainActivity : ComponentActivity() {

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            Log.d("MainActivity", "POST_NOTIFICATIONS permission granted successfully")
        } else {
            Log.w("MainActivity", "POST_NOTIFICATIONS permission denied by user")
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Save Context for global repository/notification uses
        AppContextHolder.context = applicationContext
        
        // Initialize Notification Channel
        FootballNotificationManager.initNotificationChannel(this)

        // Request Push Notification permission if on SDK 33+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val permission = android.Manifest.permission.POST_NOTIFICATIONS
            if (checkSelfPermission(permission) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                requestPermissionLauncher.launch(permission)
            }
        }

        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                val viewModel: FootballViewModel = viewModel()
                MainFootballApp(viewModel = viewModel)
            }
        }
    }
}

