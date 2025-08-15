package com.fake.myapplication2

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

@Composable
fun BiometricGate(
    onAuthenticated: () -> Unit,
    onCancel: () -> Unit
) {
    val activity = androidx.compose.ui.platform.LocalContext.current as ComponentActivity
    var error by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        val helper = BiometricAuth(activity, onSuccess = {
            val token = SecurePrefs.getUnlockToken(activity)
            if (token != null) onAuthenticated() else onCancel()
        }, onFailure = { msg ->
            error = msg
        })
        if (helper.canAuthenticate(activity)) {
            helper.authenticate()
        } else {
            error = "Biometric not available"
        }
    }

    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        if (error != null) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(error!!)
                Spacer(Modifier.height(12.dp))
                OutlinedButton(onClick = onCancel) { Text("Back to login") }
            }
        } else {
            CircularProgressIndicator()
        }
    }
}