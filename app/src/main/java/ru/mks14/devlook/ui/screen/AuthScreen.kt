package ru.mks14.devlook.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import ru.mks14.devlook.ui.navigation.AuthRoute
import ru.mks14.devlook.ui.theme.DevlookTheme

fun EntryProviderScope<NavKey>.authScreen() {
    entry<AuthRoute> {
        HomeScreen()
    }
}

@Composable
fun HomeScreen(
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Devlook",
            style = MaterialTheme.typography.headlineLarge
        )
        Button(onClick = {  }) {
            Text("Открыть детали")
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun HomeScreenPreview() {
    DevlookTheme {
        HomeScreen()
    }
}
