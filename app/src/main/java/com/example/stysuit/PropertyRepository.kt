package com.example.stysuit

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.stysuit.ui.dashboard.OverviewScreen
import com.example.stysuit.ui.dashboard.PropertyOption
import com.example.stysuit.ui.dashboard.StaySuiteDesignTheme
import com.example.stysuit.ui.dashboard.StaySuiteSampleData
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

class PropertyRepository {

    private val auth by lazy { FirebaseAuth.getInstance() }
    private val db by lazy { FirebaseFirestore.getInstance() }

    suspend fun fetchProperties(): List<PropertyOption> = withContext(Dispatchers.IO) {
        val user = auth.currentUser ?: return@withContext emptyList()
        val companyId = getCompanyId(user.uid) ?: return@withContext emptyList()

        val snapshot = db.collection("companies")
            .document(companyId)
            .collection("properties")
            .get()
            .await()

        snapshot.documents.mapNotNull { doc ->
            val name = doc.getString("name")?.trim().orEmpty()
            if (name.isEmpty()) return@mapNotNull null
            val roomsCount = (doc.getLong("roomsCount") ?: 0L).toInt()
            val occupiedRooms = (doc.getLong("occupiedRooms") ?: 0L).toInt()
            PropertyOption(
                id = doc.id,
                name = name,
                roomsCount = roomsCount,
                occupiedRooms = occupiedRooms
            )
        }
    }

    suspend fun addProperty(
        name: String,
        roomsCount: Int,
        occupiedRooms: Int = 0
    ): PropertyOption = withContext(Dispatchers.IO) {
        val user = auth.currentUser
            ?: throw Exception("Please log in again.")

        val trimmedName = name.trim()
        if (trimmedName.isBlank()) {
            throw Exception("Please enter a property name.")
        }
        if (roomsCount <= 0) {
            throw Exception("Total rooms must be greater than 0.")
        }
        val safeOccupied = occupiedRooms.coerceIn(0, roomsCount)

        val companyId = getCompanyId(user.uid)
            ?: throw Exception("Please register a company before adding a property.")

        val propertyRef = db.collection("companies")
            .document(companyId)
            .collection("properties")
            .document()

        val data = hashMapOf(
            "name" to trimmedName,
            "roomsCount" to roomsCount,
            "occupiedRooms" to safeOccupied,
            "companyId" to companyId,
            "createdBy" to user.uid,
            "status" to "ACTIVE",
            "createdAt" to FieldValue.serverTimestamp()
        )

        propertyRef.set(data).await()

        PropertyOption(
            id = propertyRef.id,
            name = trimmedName,
            roomsCount = roomsCount,
            occupiedRooms = safeOccupied
        )
    }

    private suspend fun getCompanyId(uid: String): String? {
        val userDoc = db.collection("users")
            .document(uid)
            .get()
            .await()
        return userDoc.getString("companyId")?.takeIf { it.isNotBlank() }
    }
}

@Composable
fun PropertyRepositoryOverviewScreen(
    modifier: Modifier = Modifier,
    onAddPropertyClick: () -> Unit = {},
    onSwitchPropertyClick: () -> Unit = {}
) {
    StaySuiteDesignTheme {
        OverviewScreen(
            switcherState = StaySuiteSampleData.switcherState,
            state = StaySuiteSampleData.overviewState,
            modifier = modifier,
            onAddPropertyClick = onAddPropertyClick,
            onSwitchPropertyClick = onSwitchPropertyClick
        )
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844, name = "Properties Overview")
@Composable
fun PropertyRepositoryPreview() {
    PropertyRepositoryOverviewScreen()
}
