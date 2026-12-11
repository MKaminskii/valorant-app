package com.mkaminskii.valorantagents

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.mkaminskii.valorantagents.navigation.ValorantNavDisplay
import com.mkaminskii.valorantagents.ui.theme.ValorantTheme

/** Única Activity do app. Todas as telas são Composables navegadas pelo Navigation 3. */
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ValorantTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background,
                ) {
                    ValorantNavDisplay()
                }
            }
        }
    }
}
