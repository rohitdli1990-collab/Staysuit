package com.example.stysuit.ui.company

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.stysuit.R
import com.example.stysuit.ui.dashboard.GroupedCard
import com.example.stysuit.ui.dashboard.IconBadge
import com.example.stysuit.ui.dashboard.IconSquareButton
import com.example.stysuit.ui.dashboard.StatusPill
import com.example.stysuit.ui.dashboard.StaySuiteDesignTheme
import com.example.stysuit.ui.dashboard.StaySuiteDivider
import com.example.stysuit.ui.dashboard.StaySuiteTheme
import com.staysuite.app.data.company.CompanyCreationResult

@Composable
fun CompanyRegistrationRoute(
    modifier: Modifier = Modifier,
    viewModel: CompanyRegistrationViewModel = viewModel(),
    onBackClick: (() -> Unit)? = null,
    onContinueClick: (CompanyCreationResult) -> Unit = {}
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    CompanyRegistrationScreen(
        state = state,
        modifier = modifier,
        onCompanyNameChange = viewModel::onCompanyNameChange,
        onContactNameChange = viewModel::onContactNameChange,
        onPhoneChange = viewModel::onPhoneChange,
        onSubmitClick = viewModel::submit,
        onBackClick = onBackClick,
        onContinueClick = onContinueClick
    )
}

@Composable
fun CompanyRegistrationScreen(
    state: CompanyRegistrationUiState,
    modifier: Modifier = Modifier,
    onCompanyNameChange: (String) -> Unit = {},
    onContactNameChange: (String) -> Unit = {},
    onPhoneChange: (String) -> Unit = {},
    onSubmitClick: () -> Unit = {},
    onBackClick: (() -> Unit)? = null,
    onContinueClick: (CompanyCreationResult) -> Unit = {}
) {
    val palette = StaySuiteTheme.palette
    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(palette.canvas)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .verticalScroll(scrollState)
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (onBackClick != null) {
                IconSquareButton(
                    iconRes = R.drawable.ic_ss_chevron_left,
                    contentDescription = "Back",
                    onClick = onBackClick,
                    size = 40.dp
                )
                Spacer(modifier = Modifier.width(12.dp))
            }
            IconBadge(
                iconRes = R.drawable.ic_ss_building,
                contentDescription = null,
                containerColor = palette.accentSoft,
                iconTint = palette.accent,
                size = 34.dp,
                iconSize = 18.dp,
                cornerRadius = 10.dp
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = "StaySuite",
                style = MaterialTheme.typography.titleMedium,
                color = palette.inkPrimary
            )
        }

        Spacer(modifier = Modifier.height(22.dp))

        Text(
            text = "Register company",
            style = MaterialTheme.typography.headlineLarge,
            color = palette.inkPrimary
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Create your company profile to start managing properties, bookings, staff, and expenses.",
            style = MaterialTheme.typography.bodyMedium,
            color = palette.inkSecondary
        )

        Spacer(modifier = Modifier.height(18.dp))

        val createdResult = state.result
        if (createdResult != null) {
            CompanyCreatedCard(
                result = createdResult,
                companyName = state.companyName.ifBlank { "Your company" },
                onContinueClick = { onContinueClick(createdResult) }
            )
        } else {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = palette.heroDark
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconBadge(
                        iconRes = R.drawable.ic_ss_building,
                        contentDescription = null,
                        containerColor = palette.heroDarkChip,
                        iconTint = palette.heroDarkProgress,
                        size = 42.dp,
                        iconSize = 20.dp,
                        cornerRadius = 12.dp
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "COMPANY ADMIN ACCESS",
                            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp),
                            color = palette.heroDarkMuted
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = "Your account will be assigned the COMPANY_ADMIN role upon registration.",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.heroDarkOn
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            GroupedCard(
                cornerRadius = 18.dp,
                contentPadding = PaddingValues(16.dp)
            ) {
                Text(
                    text = "Company details",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    ),
                    color = palette.inkPrimary
                )
                Spacer(modifier = Modifier.height(14.dp))

                CompanyFormField(
                    value = state.companyName,
                    onValueChange = onCompanyNameChange,
                    label = "Company name",
                    placeholder = "e.g. Harborline Hospitality",
                    enabled = !state.isLoading,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Words,
                        imeAction = ImeAction.Next
                    )
                )

                Spacer(modifier = Modifier.height(12.dp))

                CompanyFormField(
                    value = state.contactName,
                    onValueChange = onContactNameChange,
                    label = "Primary contact name",
                    placeholder = "e.g. Asha Mehta",
                    enabled = !state.isLoading,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Words,
                        imeAction = ImeAction.Next
                    )
                )

                Spacer(modifier = Modifier.height(12.dp))

                CompanyFormField(
                    value = state.phone,
                    onValueChange = onPhoneChange,
                    label = "Phone number",
                    placeholder = "e.g. +1 555 014 8890",
                    enabled = !state.isLoading,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Phone,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = { onSubmitClick() }
                    )
                )
            }

            if (state.error != null) {
                Spacer(modifier = Modifier.height(12.dp))
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = palette.roseSoft,
                    border = BorderStroke(1.dp, palette.roseInk.copy(alpha = 0.25f))
                ) {
                    Text(
                        text = state.error,
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                        color = palette.roseInk,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = onSubmitClick,
                enabled = !state.isLoading,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = palette.accent,
                    contentColor = Color.White,
                    disabledContainerColor = palette.accent.copy(alpha = 0.6f),
                    disabledContentColor = Color.White.copy(alpha = 0.9f)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                if (state.isLoading) {
                    CircularProgressIndicator(
                        color = Color.White,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Creating company...",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold)
                    )
                } else {
                    Text(
                        text = "Create company",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp
                        )
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        painter = painterResource(R.drawable.ic_ss_arrow_right),
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun CompanyFormField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    enabled: Boolean,
    keyboardOptions: KeyboardOptions,
    modifier: Modifier = Modifier,
    keyboardActions: KeyboardActions = KeyboardActions.Default
) {
    val palette = StaySuiteTheme.palette
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            ),
            color = palette.inkPrimary
        )
        Spacer(modifier = Modifier.height(6.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = {
                Text(
                    text = placeholder,
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.inkTertiary
                )
            },
            singleLine = true,
            enabled = enabled,
            shape = RoundedCornerShape(12.dp),
            textStyle = MaterialTheme.typography.bodyMedium.copy(
                color = palette.inkPrimary,
                fontSize = 14.sp
            ),
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = palette.canvas,
                unfocusedContainerColor = palette.canvas,
                disabledContainerColor = palette.neutralSoft,
                focusedBorderColor = palette.accent,
                unfocusedBorderColor = palette.surfaceBorder,
                cursorColor = palette.accent
            ),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun CompanyCreatedCard(
    result: CompanyCreationResult,
    companyName: String,
    onContinueClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = StaySuiteTheme.palette
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = palette.sageSoft,
            border = BorderStroke(1.dp, palette.sageBorder)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(palette.sageProgress),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_ss_check),
                        contentDescription = "Company created",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Company registered",
                    style = MaterialTheme.typography.headlineSmall,
                    color = palette.inkPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "$companyName is ready to use in StaySuite.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.inkSecondary
                )
            }
        }

        GroupedCard(cornerRadius = 16.dp) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Company ID",
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.inkSecondary,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = result.companyId,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = palette.inkPrimary
                )
            }
            StaySuiteDivider(modifier = Modifier.padding(horizontal = 16.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Assigned role",
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.inkSecondary,
                    modifier = Modifier.weight(1f)
                )
                StatusPill(
                    text = result.role,
                    containerColor = palette.sageSoft,
                    contentColor = palette.sageInk
                )
            }
        }

        Button(
            onClick = onContinueClick,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = palette.accent,
                contentColor = Color.White
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            Text(
                text = "Go to dashboard",
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp
                )
            )
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
                painter = painterResource(R.drawable.ic_ss_arrow_right),
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844, name = "Registration Form")
@Composable
fun CompanyRegistrationScreenPreview() {
    StaySuiteDesignTheme {
        CompanyRegistrationScreen(
            state = CompanyRegistrationUiState(
                companyName = "Harborline Hospitality",
                contactName = "Asha Mehta",
                phone = "+1 555 014 8890"
            ),
            onBackClick = {}
        )
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844, name = "Error State")
@Composable
fun CompanyRegistrationErrorPreview() {
    StaySuiteDesignTheme {
        CompanyRegistrationScreen(
            state = CompanyRegistrationUiState(
                companyName = "Harborline Hospitality",
                error = "Unable to obtain Firebase token."
            )
        )
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844, name = "Success State")
@Composable
fun CompanyRegistrationSuccessPreview() {
    StaySuiteDesignTheme {
        CompanyRegistrationScreen(
            state = CompanyRegistrationUiState(
                companyName = "Harborline Hospitality",
                result = CompanyCreationResult(
                    companyId = "cmp_8f42a9",
                    role = "COMPANY_ADMIN"
                )
            )
        )
    }
}
