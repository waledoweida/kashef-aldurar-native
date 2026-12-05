package com.kashef.aldurar

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.core.content.ContextCompat
import com.kashef.aldurar.core.AdhanPlayer
import com.kashef.aldurar.core.RemoteConfig
import com.kashef.aldurar.core.Scheduler
import com.kashef.aldurar.core.SettingsStore
import com.kashef.aldurar.ui.KashefApp
import com.kashef.aldurar.ui.KashefTheme
import com.kashef.aldurar.ui.LockScreen

class MainActivity : ComponentActivity() {
    private val requestNotifications =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { }
    private val requestLocation =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val store = SettingsStore.get(this)
        RemoteConfig.loadCache(this)
        Scheduler.scheduleUpcoming(this)

        val hasLocation = com.kashef.aldurar.core.LocationHelper.hasPermission(this)
        if (store.useGps && !hasLocation) {
            requestLocation.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            requestNotifications.launch(Manifest.permission.POST_NOTIFICATIONS)
        }

        setContent {
            KashefTheme {
                val locked = remember { mutableStateOf(RemoteConfig.closed) }
                if (locked.value) {
                    LockScreen(RemoteConfig.message, RemoteConfig.imageUrl)
                } else {
                    KashefApp(store)
                }
            }
        }
    }

    override fun onDestroy() {
        AdhanPlayer.stop()
        super.onDestroy()
    }
}
