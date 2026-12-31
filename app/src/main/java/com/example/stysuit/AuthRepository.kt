
package com.staysuite.app.data.auth

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.stysuit.StaySuiteApp
import com.example.stysuit.UserProfileRepository
import com.example.stysuit.ui.dashboard.StaySuiteDesignTheme
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.tasks.await

class AuthRepository {

    private val auth by lazy { FirebaseAuth.getInstance() }
    private val profileRepository by lazy { UserProfileRepository() }

    val currentUser
        get() = auth.currentUser

    suspend fun register(
        email: String,
        password: String
    ) {
        auth.createUserWithEmailAndPassword(
            email.trim(),
            password
        ).await()

        profileRepository.createPendingProfile()
    }

    suspend fun login(
        email: String,
        password: String
    ) {
        auth.signInWithEmailAndPassword(
            email.trim(),
            password
        ).await()

        // Create a profile if one is missing.
        // Existing profiles and assigned roles are preserved.
        profileRepository.createPendingProfile()
    }

    fun logout() {
        auth.signOut()
    }
}

@Composable
fun AuthRepositoryScreen(
    modifier: Modifier = Modifier,
    isLoading: Boolean = false,
    error: String? = null,
    onLogin: (String, String) -> Unit = { _, _ -> },
    onRegister: (String, String) -> Unit = { _, _ -> }
) {
    StaySuiteDesignTheme {
        androidx.compose.foundation.layout.Box(modifier = modifier) {
            StaySuiteApp(
                isLoggedIn = false,
                isLoading = isLoading,
                error = error,
                onLogin = onLogin,
                onRegister = onRegister,
                onLogout = {}
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844, name = "Auth Screen")
@Composable
fun AuthRepositoryScreenPreview() {
    AuthRepositoryScreen()
}
