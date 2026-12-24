package com.vida.az

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.*
import com.vida.az.game.LifeStorage
import com.vida.az.ui.VidaAzApp
import com.vida.az.ui.theme.VidaAzTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val storage = LifeStorage(this)

        setContent {
            var settings by remember { mutableStateOf(storage.loadSettings()) }

            SideEffect {
                val style = if (settings.isDark) {
                    SystemBarStyle.dark(Color.TRANSPARENT)
                } else {
                    SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                }
                enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
            }

            VidaAzTheme(isDark = settings.isDark, accentIndex = settings.accentIndex) {
                VidaAzApp(
                    storage = storage,
                    settings = settings,
                    onUpdateSettings = { updated ->
                        settings = updated
                        storage.saveSettings(updated)
                    }
                )
            }
        }
    }
}
