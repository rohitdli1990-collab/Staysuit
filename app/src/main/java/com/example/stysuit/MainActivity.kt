
package com.example.stysuit

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.stysuit.ui.theme.AuthViewModel
import com.example.stysuit.ui.theme.StysuitTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme {
                StaySuiteApp()
            }
        }
    }
}

@Composable
fun StaySuiteApp(
    authViewModel: AuthViewModel = viewModel()
) {
    val state by authViewModel.state.collectAsStateWithLifecycle()

    StaySuiteApp(
        isLoggedIn = state.isLoggedIn,
        isLoading = state.isLoading,
        error = state.error,
        onLogin = authViewModel::login,
        onRegister = authViewModel::register,
        onLogout = authViewModel::logout
    )
}

@Composable
fun StaySuiteApp(
    isLoggedIn: Boolean,
    isLoading: Boolean,
    error: String?,
    onLogin: (String, String) -> Unit,
    onRegister: (String, String) -> Unit,
    onLogout: () -> Unit
) {
    var isRegister by remember { mutableStateOf(false) }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        if (isLoggedIn) {
            DashboardScreen(
                onLogout = onLogout
            )
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "StaySuite",
                    style = MaterialTheme.typography.headlineLarge
                )

                Spacer(Modifier.height(8.dp))

                Text(
                    text = if (isRegister)
                        "Create your account"
                    else
                        "Hotel Management System"
                )

                Spacer(Modifier.height(32.dp))

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email address") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(12.dp))

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Password") },
                    singleLine = true,
                    visualTransformation =
                        PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(20.dp))

                if (error != null) {
                    Text(
                        text = error,
                        color = MaterialTheme.colorScheme.error
                    )
                    Spacer(Modifier.height(12.dp))
                }

                Button(
                    onClick = {
                        if (isRegister) {
                            onRegister(email, password)
                        } else {
                            onLogin(email, password)
                        }
                    },
                    enabled = !isLoading,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text(
                            if (isRegister) "Create Account"
                            else "Sign In"
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))

                TextButton(
                    onClick = {
                        isRegister = !isRegister
                    }
                ) {
                    Text(
                        if (isRegister)
                            "Already have an account? Sign in"
                        else
                            "New to StaySuite? Create account"
                    )
                }
            }
        }
    }
}

@Composable
fun DashboardScreen(onLogout: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Welcome to StaySuite!",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(Modifier.height(16.dp))

        Text("You are successfully authenticated.")

        Spacer(Modifier.height(24.dp))

        Button(onClick = onLogout) {
            Text("Logout")
        }
    }
}

@Preview(showBackground = true)
@Composable
fun StaySuiteAppPreview() {
    StysuitTheme {
        StaySuiteApp(
            isLoggedIn = false,
            isLoading = false,
            error = null,
            onLogin = { _, _ -> },
            onRegister = { _, _ -> },
            onLogout = {}
        )
    }
}
