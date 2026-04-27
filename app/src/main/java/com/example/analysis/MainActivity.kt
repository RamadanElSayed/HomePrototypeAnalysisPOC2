package com.example.analysis

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.example.analysis.ui.screen.AnalysisScreen
import com.example.analysis.ui.theme.AnalysisTheme
import com.example.analysis.util.Haptics

/**
 * Single-activity entry point. Wires:
 *  - edge-to-edge insets
 *  - the app theme
 *  - a one-shot welcome vibration when the screen first lands
 */
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AnalysisTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    HapticOnEnter()
                    AnalysisScreen()
                }
            }
        }
    }
}

/**
 * Fires a single short vibration the first time the main screen composes.
 * `LaunchedEffect(Unit)` keys it to the composition lifetime so it never
 * repeats during recompositions.
 *
 * Requires <uses-permission android:name="android.permission.VIBRATE"/>.
 */
@Composable
private fun HapticOnEnter() {
    val context = LocalContext.current
    LaunchedEffect(Unit) {
        Haptics.oneShot(context, Haptics.WELCOME_MS)
    }
}
