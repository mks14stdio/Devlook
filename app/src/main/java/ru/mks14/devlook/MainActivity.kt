package ru.mks14.devlook

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import ru.mks14.devlook.ui.navigation.DevlookNavDisplay
import ru.mks14.devlook.ui.theme.DevlookTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DevlookTheme {
                DevlookNavDisplay()
            }
        }
    }
}
