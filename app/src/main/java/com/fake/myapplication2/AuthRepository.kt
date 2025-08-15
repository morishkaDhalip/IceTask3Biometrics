package com.fake.myapplication2

import android.app.Activity
import android.content.Intent
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.google.firebase.auth.AuthCredential
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.tasks.await

class AuthRepository(private val auth: FirebaseAuth) {
    fun isLoggedIn() = auth.currentUser != null
    fun currentUser() = auth.currentUser

    suspend fun register(email: String, password: String) {
        auth.createUserWithEmailAndPassword(email, password).await()
    }

    suspend fun login(email: String, password: String) {
        auth.signInWithEmailAndPassword(email, password).await()
    }

    fun logout() { auth.signOut() }

    // --- Google Sign-In helpers ---
    fun googleClient(activity: Activity, webClientId: String): GoogleSignInClient {
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(webClientId) // Web client ID from Firebase
            .requestEmail()
            .build()
        return GoogleSignIn.getClient(activity, gso)
    }

    suspend fun firebaseAuthWithGoogle(acct: GoogleSignInAccount) {
        val credential: AuthCredential =
            GoogleAuthProvider.getCredential(acct.idToken, null)
        auth.signInWithCredential(credential).await()
    }

    fun parseGoogleResult(data: Intent?): GoogleSignInAccount? =
        try { GoogleSignIn.getSignedInAccountFromIntent(data).getResult(ApiException::class.java) }
        catch (e: Exception) { null }
}