package com.example.stysuit

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.stysuit.ui.company.CompanyRegistrationScreen
import com.example.stysuit.ui.company.CompanyRegistrationUiState
import com.example.stysuit.ui.dashboard.GroupedCard
import com.example.stysuit.ui.dashboard.IconBadge
import com.example.stysuit.ui.dashboard.StaySuiteDashboardInteractive
import com.example.stysuit.ui.dashboard.StaySuiteDesignTheme
import com.example.stysuit.ui.dashboard.StaySuiteTheme
import com.example.stysuit.ui.theme.AuthViewModel
import com.staysuite.app.data.company.CompanyRepositoryRegistrationScreen

enum class AppDestination {
    CheckingCompany,
    Dashboard,
    CompanyRegistration,
    Profile,
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            StaySuiteDesignTheme {
                StaySuiteApp()
            }
        }
    }
}

@Composable
fun StaySuiteApp(
    authViewModel: AuthViewModel = viewModel(),
) {
    val state by authViewModel.state.collectAsStateWithLifecycle()
    val profileRepository = remember { UserProfileRepository() }

    StaySuiteApp(
        isLoggedIn = state.isLoggedIn,
        isLoading = state.isLoading,
        error = state.error,
        loadProfile = { profileRepository.getProfile() },
        onLogin = authViewModel::login,
        onRegister = authViewModel::register,
        onLogout = authViewModel::logout,
    )
}

@Composable
fun StaySuiteApp(
    isLoggedIn: Boolean,
    isLoading: Boolean,
    error: String?,
    onLogin: (String, String) -> Unit,
    onRegister: (String, String) -> Unit,
    onLogout: () -> Unit,
    loadProfile: suspend () -> UserProfile = { UserProfile() },
    initialDestination: AppDestination? = null,
) {
    var pendingCompanySetup by remember { mutableStateOf(false) }
    var currentDestination by remember {
        mutableStateOf(initialDestination ?: AppDestination.CheckingCompany)
    }
    var userProfile by remember { mutableStateOf(UserProfile()) }

    LaunchedEffect(isLoggedIn) {
        if (!isLoggedIn) {
            currentDestination = AppDestination.CheckingCompany
            userProfile = UserProfile()
            return@LaunchedEffect
        }
        if (initialDestination != null) {
            currentDestination = initialDestination
            return@LaunchedEffect
        }
        if (pendingCompanySetup) {
            pendingCompanySetup = false
            currentDestination = AppDestination.CompanyRegistration
            return@LaunchedEffect
        }
        currentDestination = AppDestination.CheckingCompany
        val profile = try {
            loadProfile()
        } catch (_: Exception) {
            UserProfile()
        }
        userProfile = profile
        currentDestination = if (profile.companyId != null) {
            AppDestination.Dashboard
        } else {
            AppDestination.CompanyRegistration
        }
    }

    LaunchedEffect(currentDestination, isLoggedIn) {
        if (isLoggedIn && currentDestination == AppDestination.Profile && initialDestination == null) {
            try {
                userProfile = loadProfile()
            } catch (_: Exception) {
                // Keep previously loaded profile visible on transient failure.
            }
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = StaySuiteTheme.palette.canvas,
    ) {
        if (isLoggedIn) {
            when (currentDestination) {
                AppDestination.CheckingCompany -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            CircularProgressIndicator(
                                color = StaySuiteTheme.palette.accent,
                                strokeWidth = 2.5.dp,
                                modifier = Modifier.size(32.dp),
                            )
                            Text(
                                text = "Loading your workspace...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = StaySuiteTheme.palette.inkSecondary,
                            )
                        }
                    }
                }

                AppDestination.Dashboard -> {
                    StaySuiteDashboardInteractive(
                        onOpenCompanyRegistration = {
                            currentDestination = AppDestination.CompanyRegistration
                        },
                        onOpenProfile = {
                            currentDestination = AppDestination.Profile
                        },
                        onLogout = {
                            pendingCompanySetup = false
                            onLogout()
                        },
                    )
                }

                AppDestination.CompanyRegistration -> {
                    BackHandler {
                        currentDestination = AppDestination.Dashboard
                    }
                    CompanyRepositoryRegistrationScreen(
                        onBackClick = {
                            currentDestination = AppDestination.Dashboard
                        },
                        onContinueClick = { result ->
                            userProfile = userProfile.copy(
                                accountStatus = "ACTIVE",
                                companyId = result.companyId,
                            )
                            currentDestination = AppDestination.Dashboard
                        },
                    )
                }

                AppDestination.Profile -> {
                    BackHandler {
                        currentDestination = AppDestination.Dashboard
                    }
                    UserProfileStatusScreen(
                        email = userProfile.email,
                        fullName = userProfile.fullName,
                        accountStatus = userProfile.accountStatus,
                        companyId = userProfile.companyId,
                        onBackClick = {
                            currentDestination = AppDestination.Dashboard
                        },
                        onRegisterCompanyClick = {
                            currentDestination = AppDestination.CompanyRegistration
                        },
                        onContinueClick = {
                            currentDestination = AppDestination.Dashboard
                        },
                    )
                }
            }
        } else {
            StaySuiteAuthScreen(
                isLoading = isLoading,
                error = error,
                onLogin = { email, password ->
                    pendingCompanySetup = false
                    onLogin(email, password)
                },
                onRegister = { email, password ->
                    pendingCompanySetup = true
                    onRegister(email, password)
                },
            )
        }
    }
}

@Composable
private fun StaySuiteAuthScreen(
    isLoading: Boolean,
    error: String?,
    onLogin: (String, String) -> Unit,
    onRegister: (String, String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = StaySuiteTheme.palette
    var isRegister by remember { mutableStateOf(false) }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(palette.canvas)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.Center,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconBadge(
                iconRes = R.drawable.ic_ss_building,
                contentDescription = null,
                containerColor = palette.accentSoft,
                iconTint = palette.accent,
                size = 42.dp,
                iconSize = 22.dp,
                cornerRadius = 12.dp,
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = "StaySuite",
                    style = MaterialTheme.typography.headlineSmall,
                    color = palette.inkPrimary,
                )
                Text(
                    text = "Hotel Portfolio Management",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.inkSecondary,
                )
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        Text(
            text = if (isRegister) "Create account" else "Welcome back",
            style = MaterialTheme.typography.headlineLarge,
            color = palette.inkPrimary,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = if (isRegister) {
                "Sign up to register your company and manage your properties."
            } else {
                "Sign in to monitor occupancy, bookings, attendance, and spend."
            },
            style = MaterialTheme.typography.bodyMedium,
            color = palette.inkSecondary,
        )

        Spacer(modifier = Modifier.height(20.dp))

        GroupedCard(
            cornerRadius = 18.dp,
            contentPadding = PaddingValues(16.dp),
        ) {
            Text(
                text = "Email address",
                style = MaterialTheme.typography.labelMedium.copy(
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                ),
                color = palette.inkPrimary,
            )
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                placeholder = {
                    Text(
                        text = "name@company.com",
                        color = palette.inkTertiary,
                    )
                },
                singleLine = true,
                enabled = !isLoading,
                shape = RoundedCornerShape(12.dp),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email,
                    imeAction = ImeAction.Next,
                ),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = palette.canvas,
                    unfocusedContainerColor = palette.canvas,
                    focusedBorderColor = palette.accent,
                    unfocusedBorderColor = palette.surfaceBorder,
                    cursorColor = palette.accent,
                ),
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "Password",
                style = MaterialTheme.typography.labelMedium.copy(
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                ),
                color = palette.inkPrimary,
            )
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                placeholder = {
                    Text(
                        text = "Minimum 6 characters",
                        color = palette.inkTertiary,
                    )
                },
                singleLine = true,
                enabled = !isLoading,
                visualTransformation = PasswordVisualTransformation(),
                shape = RoundedCornerShape(12.dp),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done,
                ),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = palette.canvas,
                    unfocusedContainerColor = palette.canvas,
                    focusedBorderColor = palette.accent,
                    unfocusedBorderColor = palette.surfaceBorder,
                    cursorColor = palette.accent,
                ),
                modifier = Modifier.fillMaxWidth(),
            )
        }

        if (error != null) {
            Spacer(modifier = Modifier.height(12.dp))
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = palette.roseSoft,
                border = BorderStroke(1.dp, palette.roseInk.copy(alpha = 0.25f)),
            ) {
                Text(
                    text = error,
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                    color = palette.roseInk,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = {
                if (isRegister) {
                    onRegister(email, password)
                } else {
                    onLogin(email, password)
                }
            },
            enabled = !isLoading,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = palette.accent,
                contentColor = Color.White,
                disabledContainerColor = palette.accent.copy(alpha = 0.6f),
                disabledContentColor = Color.White.copy(alpha = 0.9f),
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    color = Color.White,
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(20.dp),
                )
            } else {
                Text(
                    text = if (isRegister) "Create Account" else "Sign In",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp,
                    ),
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        TextButton(
            onClick = { isRegister = !isRegister },
            modifier = Modifier.align(Alignment.CenterHorizontally),
        ) {
            Text(
                text = if (isRegister) {
                    "Already have an account? Sign in"
                } else {
                    "New to StaySuite? Create account"
                },
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = palette.accent,
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844, name = "Auth Screen")
@Composable
fun StaySuiteAppPreview() {
    StaySuiteDesignTheme {
        StaySuiteApp(
            isLoggedIn = false,
            isLoading = false,
            error = null,
            onLogin = { _, _ -> },
            onRegister = { _, _ -> },
            onLogout = {},
        )
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844, name = "Logged In Dashboard")
@Composable
fun StaySuiteAppDashboardPreview() {
    StaySuiteDesignTheme {
        StaySuiteApp(
            isLoggedIn = true,
            isLoading = false,
            error = null,
            initialDestination = AppDestination.Dashboard,
            onLogin = { _, _ -> },
            onRegister = { _, _ -> },
            onLogout = {},
        )
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844, name = "Company Registration")
@Composable
fun StaySuiteAppCompanyRegistrationPreview() {
    StaySuiteDesignTheme {
        CompanyRegistrationScreen(
            state = CompanyRegistrationUiState(
                companyName = "Harborline Hospitality",
                contactName = "Asha Mehta",
                phone = "+1 555 014 8890",
            ),
            onBackClick = {},
        )
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844, name = "Account Profile")
@Composable
fun StaySuiteAppProfilePreview() {
    StaySuiteDesignTheme {
        UserProfileStatusScreen(
            email = "asha@harborline.com",
            fullName = "Asha Mehta",
            accountStatus = "ACTIVE",
            companyId = "cmp_8f42a9",
            onBackClick = {},
        )
    }
}
