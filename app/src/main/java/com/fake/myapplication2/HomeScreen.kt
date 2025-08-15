package com.fake.myapplication2

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun HomeScreen(
    userEmail: String,
    onLogout: () -> Unit,
    onEnableBiometric: () -> Unit
) {
    Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("Welcome", style = MaterialTheme.typography.headlineMedium)
        Text("Signed in as: $userEmail")

        Button(onClick = onEnableBiometric, modifier = Modifier.fillMaxWidth()) {
            Text("Enable biometric unlock")
        }
        OutlinedButton(onClick = onLogout, modifier = Modifier.fillMaxWidth()) {
            Text("Logout")
        }
    }
}