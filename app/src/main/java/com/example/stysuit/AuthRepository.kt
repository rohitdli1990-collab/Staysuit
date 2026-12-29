
package com.staysuite.app.data.auth

import com.example.stysuit.UserProfileRepository
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.tasks.await

class AuthRepository {

    private val auth = FirebaseAuth.getInstance()
    private val profileRepository = UserProfileRepository()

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
