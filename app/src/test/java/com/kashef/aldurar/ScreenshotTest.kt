package com.kashef.aldurar

import android.content.Context
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.LayoutDirection
import androidx.test.core.app.ApplicationProvider
import com.github.takahirom.roborazzi.captureRoboImage
import com.kashef.aldurar.core.SettingsStore
import com.kashef.aldurar.ui.AzkarDetailScreen
import com.kashef.aldurar.ui.FavoritesScreen
import com.kashef.aldurar.ui.HomeScreen
import com.kashef.aldurar.ui.KashefTheme
import com.kashef.aldurar.ui.MoreScreen
import com.kashef.aldurar.ui.PrayerScreen
import com.kashef.aldurar.ui.QuranScreen
import com.kashef.aldurar.ui.SalawatScreen
import com.kashef.aldurar.ui.SplashScreen
import com.kashef.aldurar.ui.ZakatScreen
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.annotation.GraphicsMode.Mode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(Mode.NATIVE)
@Config(sdk = [33], qualifiers = "w411dp-h891dp-xxhdpi")
class ScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    private fun store(): SettingsStore =
        SettingsStore.get(ApplicationProvider.getApplicationContext<Context>())

    private fun shot(name: String, dark: Boolean = false, content: @androidx.compose.runtime.Composable () -> Unit) {
        compose.setContent {
            KashefTheme(dark = dark) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    androidx.compose.material3.Surface(
                        modifier = androidx.compose.ui.Modifier.fillMaxSize(),
                        color = androidx.compose.material3.MaterialTheme.colorScheme.background
                    ) {
                        content()
                    }
                }
            }
        }
        compose.onRoot().captureRoboImage("build/screenshots/$name.png")
    }

    @Test
    fun splash() = shot("01-splash") { SplashScreen {} }

    @Test
    fun home() = shot("02-home") { HomeScreen(store()) {} }

    @Test
    fun homeDark() = shot("03-home-dark", dark = true) { HomeScreen(store()) {} }

    @Test
    fun prayer() = shot("04-prayer") { PrayerScreen(store()) {} }

    @Test
    fun azkarDetail() = shot("05-azkar") { AzkarDetailScreen(store(), "morning") {} }

    @Test
    fun quran() = shot("06-quran") { QuranScreen(store()) {} }

    @Test
    fun salawat() = shot("07-salawat") { SalawatScreen(store()) {} }

    @Test
    fun zakat() = shot("08-zakat") { ZakatScreen {} }

    @Test
    fun favorites() = shot("09-favorites") { FavoritesScreen(store()) {} }

    @Test
    fun more() = shot("10-more") { MoreScreen(store()) {} }
}
