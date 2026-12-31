package com.example.stysuit

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.stysuit.ui.dashboard.GroupedCard
import com.example.stysuit.ui.dashboard.IconBadge
import com.example.stysuit.ui.dashboard.IconSquareButton
import com.example.stysuit.ui.dashboard.StatusPill
import com.example.stysuit.ui.dashboard.StaySuiteDesignTheme
import com.example.stysuit.ui.dashboard.StaySuiteDivider
import com.example.stysuit.ui.dashboard.StaySuiteTheme
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

@Immutable
data class UserProfile(
    val email: String = "",
    val fullName: String = "",
    val accountStatus: String = "PENDING",
    val companyId: String? = null,
)

class UserProfileRepository {

    private val auth by lazy { FirebaseAuth.getInstance() }
    private val db by lazy { FirebaseFirestore.getInstance() }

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
            "createdAt" to FieldValue.serverTimestamp(),
        )

        profileRef.set(profile).await()
    }

    suspend fun getProfile(): UserProfile {
        val user = auth.currentUser ?: return UserProfile()
        val snapshot = db.collection("users")
            .document(user.uid)
            .get()
            .await()

        return UserProfile(
            email = snapshot.getString("email").orEmpty().ifBlank { user.email.orEmpty() },
            fullName = snapshot.getString("fullName").orEmpty(),
            accountStatus = snapshot.getString("accountStatus").orEmpty().ifBlank { "PENDING" },
            companyId = snapshot.getString("companyId")?.takeIf { it.isNotBlank() },
        )
    }

    suspend fun getCompanyId(): String? = getProfile().companyId

    suspend fun hasCompany(): Boolean = getCompanyId() != null
}

@Composable
fun UserProfileStatusScreen(
    email: String,
    fullName: String,
    accountStatus: String,
    companyId: String?,
    modifier: Modifier = Modifier,
    onBackClick: (() -> Unit)? = null,
    onRegisterCompanyClick: () -> Unit = {},
    onContinueClick: () -> Unit = {},
) {
    val palette = StaySuiteTheme.palette
    val isActive = accountStatus.equals("ACTIVE", ignoreCase = true)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(palette.canvas)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (onBackClick != null) {
                IconSquareButton(
                    iconRes = R.drawable.ic_ss_chevron_left,
                    contentDescription = "Back",
                    onClick = onBackClick,
                    size = 40.dp,
                )
                Spacer(modifier = Modifier.width(12.dp))
            }
            IconBadge(
                iconRes = R.drawable.ic_ss_people,
                contentDescription = null,
                containerColor = palette.sageSoft,
                iconTint = palette.sageInk,
                size = 42.dp,
                iconSize = 22.dp,
                cornerRadius = 12.dp,
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = "Account profile",
                    style = MaterialTheme.typography.headlineSmall,
                    color = palette.inkPrimary,
                )
                Text(
                    text = "Synced with Firestore users collection",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.inkSecondary,
                )
            }
        }

        GroupedCard(
            cornerRadius = 16.dp,
            contentPadding = PaddingValues(0.dp),
        ) {
            ProfileDetailRow(label = "Email", value = email.ifBlank { "Not set" })
            StaySuiteDivider(modifier = Modifier.padding(horizontal = 16.dp))
            ProfileDetailRow(label = "Full name", value = fullName.ifBlank { "Pending setup" })
            StaySuiteDivider(modifier = Modifier.padding(horizontal = 16.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Account status",
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.inkSecondary,
                    modifier = Modifier.weight(1f),
                )
                StatusPill(
                    text = accountStatus,
                    containerColor = if (isActive) palette.sageSoft else palette.amberSoft,
                    contentColor = if (isActive) palette.sageInk else palette.amberInk,
                )
            }
            StaySuiteDivider(modifier = Modifier.padding(horizontal = 16.dp))
            ProfileDetailRow(
                label = "Company ID",
                value = companyId ?: "Not registered",
            )
        }

        Spacer(modifier = Modifier.height(4.dp))

        if (companyId.isNullOrBlank()) {
            Button(
                onClick = onRegisterCompanyClick,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = palette.accent,
                    contentColor = Color.White,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
            ) {
                Text(
                    text = "Register company",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                )
            }
        } else {
            Button(
                onClick = onContinueClick,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = palette.accent,
                    contentColor = Color.White,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
            ) {
                Text(
                    text = "Open dashboard",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                )
            }
        }
    }
}

@Composable
private fun ProfileDetailRow(
    label: String,
    value: String,
) {
    val palette = StaySuiteTheme.palette
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = palette.inkSecondary,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
            color = palette.inkPrimary,
        )
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844, name = "User Profile (Pending)")
@Composable
fun UserProfileStatusPreview() {
    StaySuiteDesignTheme {
        UserProfileStatusScreen(
            email = "asha@harborline.com",
            fullName = "Asha Mehta",
            accountStatus = "PENDING",
            companyId = null,
            onBackClick = {},
        )
    }
}
