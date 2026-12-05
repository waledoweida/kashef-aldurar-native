package com.kashef.aldurar.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import com.kashef.aldurar.core.SettingsStore

@Composable
fun KashefApp(store: SettingsStore) {
    val dark = when (store.themeMode) {
        1 -> false
        2 -> true
        else -> isSystemInDarkTheme()
    }
    KashefTheme(dark = dark) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                var splash by remember { mutableStateOf(true) }
                androidx.compose.runtime.LaunchedEffect(Unit) {
                    kotlinx.coroutines.delay(1800)
                    splash = false
                }
                if (splash) {
                    SplashScreen { splash = false }
                    return@Surface
                }
                var tab by remember { mutableStateOf("home") }
                var pushed by remember { mutableStateOf<String?>(null) }
                Column(modifier = Modifier.fillMaxSize()) {
                    Box(modifier = Modifier.weight(1f)) {
                        val screen = pushed
                        when {
                            screen == "prayer" -> PrayerScreen(store) { pushed = null }
                            screen == "quran" -> QuranScreen(store) { pushed = null }
                            screen == "salawat" -> SalawatScreen(store) { pushed = null }
                            screen == "zakat" -> ZakatScreen { pushed = null }
                            screen == "azkar" -> AzkarSectionsScreen(
                                store,
                                onOpenSection = { pushed = "azkar:$it" },
                                onBack = { pushed = null }
                            )
                            screen != null && screen.startsWith("azkar:") ->
                                AzkarDetailScreen(store, screen.removePrefix("azkar:")) { pushed = null }
                            tab == "favorites" -> FavoritesScreen(store) { pushed = it }
                            tab == "search" -> SearchScreen(store) { pushed = it }
                            tab == "more" -> MoreScreen(store) { pushed = it }
                            else -> HomeScreen(store) { pushed = it }
                        }
                    }
                    if (pushed == null) {
                        KashefBottomBar(tab) { tab = it }
                    }
                }
            }
        }
    }
}
