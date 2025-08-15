package com.fake.myapplication2

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider

class MainActivity : ComponentActivity() {

    private val webClientId =
        "640430882772-mtfu0cb1dn1c4dh3q2hdupirejbvirr8.apps.googleusercontent.com"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Build Google Sign-In client once (safe to pass into composables)
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(webClientId)
            .requestEmail()
            .build()
        val googleClient = GoogleSignIn.getClient(this, gso)

        setContent {
            MaterialTheme {
                val nav = rememberNavController()
                val ctx = this@MainActivity
                val auth = remember { FirebaseAuth.getInstance() }

                // Choose start destination
                val start = when {
                    auth.currentUser != null && SecurePrefs.isBiometricEnabled(ctx) -> Routes.BIOMETRIC
                    auth.currentUser != null -> Routes.HOME
                    else -> Routes.LOGIN
                }

                // Google launcher (inside composition)
                val googleLauncher = rememberLauncherForActivityResult(
                    ActivityResultContracts.StartActivityForResult()
                ) { res ->
                    val acct = try {
                        GoogleSignIn.getSignedInAccountFromIntent(res.data)
                            .getResult(ApiException::class.java)
                    } catch (_: Exception) { null }

                    acct?.let {
                        val cred = GoogleAuthProvider.getCredential(it.idToken, null)
                        auth.signInWithCredential(cred).addOnCompleteListener { task ->
                            if (task.isSuccessful) {
                                nav.navigate(Routes.HOME) { popUpTo(0) }
                            }
                            // else: you can show a snackbar/toast if you want
                        }
                    }
                }

                NavHost(navController = nav, startDestination = start) {
                    composable(Routes.LOGIN) {
                        LoginScreen(
                            onLoginSuccess = { nav.navigate(Routes.HOME) { popUpTo(0) } },
                            onGoRegister = { nav.navigate(Routes.REGISTER) },
                            startGoogle = { googleLauncher.launch(googleClient.signInIntent) }
                        )
                    }
                    composable(Routes.REGISTER) {
                        RegisterScreen(onRegistered = { nav.popBackStack() })
                    }
                    composable(Routes.HOME) {
                        HomeScreen(
                            userEmail = auth.currentUser?.email ?: "(no email)",
                            onLogout = {
                                auth.signOut()
                                SecurePrefs.clear(ctx)
                                nav.navigate(Routes.LOGIN) { popUpTo(0) }
                            },
                            onEnableBiometric = {
                                SecurePrefs.saveUnlockToken(ctx, "ok")
                                SecurePrefs.setBiometricEnabled(ctx, true)
                            }
                        )
                    }
                    composable(Routes.BIOMETRIC) {
                        BiometricGate(
                            onAuthenticated = { nav.navigate(Routes.HOME) { popUpTo(0) } },
                            onCancel = { nav.navigate(Routes.LOGIN) { popUpTo(0) } }
                        )
                    }
                }
            }
        }
    }
}
