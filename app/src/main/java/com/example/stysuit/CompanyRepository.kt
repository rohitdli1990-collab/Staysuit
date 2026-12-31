
package com.staysuite.app.data.company

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.stysuit.BuildConfig
import com.example.stysuit.ui.company.CompanyRegistrationRoute
import com.example.stysuit.ui.company.CompanyRegistrationScreen
import com.example.stysuit.ui.company.CompanyRegistrationUiState
import com.example.stysuit.ui.dashboard.StaySuiteDesignTheme
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject

data class CompanyCreationResult(
    val companyId: String,
    val role: String
)

class CompanyRepository {

    private val auth by lazy { FirebaseAuth.getInstance() }
    private val client by lazy { OkHttpClient() }

    suspend fun createCompany(
        companyName: String,
        contactName: String,
        phone: String
    ): CompanyCreationResult = withContext(Dispatchers.IO) {

        val user = auth.currentUser
            ?: throw Exception("Please log in again.")

        // Get Firebase ID token
        val tokenResult = user.getIdToken(false).await()
        val firebaseToken = tokenResult.token
            ?: throw Exception("Unable to obtain Firebase token.")

        // Prepare request body
        val json = JSONObject().apply {
            put("companyName", companyName.trim())
            put("contactName", contactName.trim())
            put("phone", phone.trim())
        }

        val requestBody = json.toString()
            .toRequestBody("application/json".toMediaType())

        val request = Request.Builder()
            .url("${BuildConfig.SUPABASE_URL}/functions/v1/create-company")
            .addHeader("Authorization", "Bearer $firebaseToken")
            .addHeader("apikey", BuildConfig.SUPABASE_ANON_KEY)
            .addHeader("Content-Type", "application/json")
            .post(requestBody)
            .build()

        client.newCall(request).execute().use { response ->

            val responseText = response.body.string()
                .ifBlank { throw Exception("Empty server response.") }

            val result = try {
                JSONObject(responseText)
            } catch (_: Exception) {
                throw Exception("Server returned an unexpected response (${response.code}).")
            }

            if (!response.isSuccessful || !result.optBoolean("success")) {
                throw Exception(
                    result.optString("error", "Company registration failed (${response.code}).")
                )
            }

            val companyId = result.optString("companyId")
            val role = result.optString("role")

            if (companyId.isBlank() || (role != "COMPANY_ADMIN")) {
                throw Exception("Invalid company registration response.")
            }

            CompanyCreationResult(
                companyId = companyId,
                role = role,
            )
        }
    }
}

@Composable
fun CompanyRepositoryRegistrationScreen(
    modifier: Modifier = Modifier,
    onBackClick: (() -> Unit)? = null,
    onContinueClick: (CompanyCreationResult) -> Unit = {}
) {
    CompanyRegistrationRoute(
        modifier = modifier,
        onBackClick = onBackClick,
        onContinueClick = onContinueClick
    )
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
fun CompanyRepositoryRegistrationPreview() {
    StaySuiteDesignTheme {
        CompanyRegistrationScreen(
            state = CompanyRegistrationUiState(
                companyName = "Harborline Hospitality",
                contactName = "Asha Mehta",
                phone = "+1 555 014 8890"
            )
        )
    }
}
