package ru.mks14.devlook

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.androidx.compose.koinViewModel
import ru.mks14.devlook.domain.model.Session
import ru.mks14.devlook.ui.navigation.DevlookNavDisplay
import ru.mks14.devlook.ui.screen.auth.LoginScreen
import ru.mks14.devlook.ui.theme.DevlookTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val auth: AuthStateViewModel = koinViewModel()
            val stateAuth by auth.state.collectAsStateWithLifecycle()
            DevlookTheme {
                when (stateAuth) {
                    is Session.Authenticated -> DevlookNavDisplay()
                    Session.Unauthenticated -> LoginScreen()
                    Session.Unknown ->  {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator()
                        }
                    }
                }
            }
        }
    }
}
