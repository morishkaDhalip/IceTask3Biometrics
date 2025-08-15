package com.fake.myapplication2

import android.content.Intent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch

@Composable
fun LoginScreen(
    onLoginSuccess: () -> Unit,
    onGoRegister: () -> Unit,
    startGoogle: (((Intent) -> Unit) -> Unit) -> Unit
) {
    val auth = remember { FirebaseAuth.getInstance() }
    val scope = rememberCoroutineScope()
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    Column(
        Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Login", style = MaterialTheme.typography.headlineMedium)

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email") },
            singleLine = true
        )
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation()
        )

        Button(
            onClick = {
                loading = true; error = null
                scope.launch {
                    try {
                        auth.signInWithEmailAndPassword(email.trim(), password).await()
                        onLoginSuccess()
                    } catch (e: Exception) {
                        error = e.localizedMessage
                    } finally {
                        loading = false
                    }
                }
            },
            enabled = !loading,
            modifier = Modifier.fillMaxWidth()
        ) { Text(if (loading) "Signing in..." else "Login") }

        OutlinedButton(
            onClick = { startGoogle { launcher -> launcher(it) } }, // Will call StartActivityForResult
            modifier = Modifier.fillMaxWidth()
        ) { Text("Continue with Google") }

        TextButton(onClick = onGoRegister) { Text("Create an account") }

        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
    }
}