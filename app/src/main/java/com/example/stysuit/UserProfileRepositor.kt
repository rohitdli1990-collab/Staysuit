package com.example.stysuit

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class UserProfileRepository {

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    suspend fun createPendingProfile() {
        val user = auth.currentUser ?: return

        val profileRef = db.collection("users")
            .document(user.uid)

        val existingProfile = profileRef.get().await()

        // Never overwrite an existing approval or role.
        if (existingProfile.exists()) return

        val profile = hashMapOf(
            "email" to (user.email ?: ""),
            "fullName" to "",
            "accountStatus" to "PENDING",
            "createdAt" to FieldValue.serverTimestamp()
        )

        profileRef.set(profile).await()
    }
}
