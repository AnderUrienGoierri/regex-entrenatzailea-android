package com.example.regexentrenatzailea

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.example.regexentrenatzailea.data.ProgressStore
import com.example.regexentrenatzailea.theme.LocalAppColors
import com.example.regexentrenatzailea.theme.RegexEntrenatzaileaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val progressStore = ProgressStore(this)
        setContent {
            var isDarkTheme by remember { mutableStateOf(progressStore.isDarkTheme()) }
            RegexEntrenatzaileaTheme(darkTheme = isDarkTheme) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = LocalAppColors.current.bg
                ) {
                    MainNavigation(
                        progressStore = progressStore,
                        isDarkTheme = isDarkTheme,
                        onToggleTheme = {
                            isDarkTheme = !isDarkTheme
                            progressStore.setDarkTheme(isDarkTheme)
                        }
                    )
                }
            }
        }
    }
}
