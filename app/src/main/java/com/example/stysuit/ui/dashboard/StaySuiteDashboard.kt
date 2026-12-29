package com.example.stysuit.ui.dashboard

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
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
import com.example.stysuit.PropertyRepository
import com.example.stysuit.R
import kotlinx.coroutines.launch

@Composable
fun StaySuiteDashboard(
    switcherState: PropertySwitcherUiState,
    overviewState: OverviewUiState,
    bookingsState: BookingsUiState,
    attendanceState: AttendanceUiState,
    expensesState: ExpensesUiState,
    modifier: Modifier = Modifier,
    selectedTab: StaySuiteTab = StaySuiteTab.Overview,
    isPropertySheetVisible: Boolean = false,
    onTabSelected: (StaySuiteTab) -> Unit = {},
    onShowPropertySheet: () -> Unit = {},
    onDismissPropertySheet: () -> Unit = {},
    onSelectProperty: (String?) -> Unit = {},
    onAddPropertyClick: () -> Unit = {},
    onNotificationsClick: () -> Unit = {},
    onNewBookingClick: () -> Unit = {},
    onBookingSearchChange: (String) -> Unit = {},
    onBookingFilterSelected: (BookingFilter) -> Unit = {},
    onBookingDaySelected: (CalendarDayItem) -> Unit = {},
    onLogShiftClick: () -> Unit = {},
    onAttendanceFilterSelected: (AttendanceFilter) -> Unit = {},
    onAddExpenseClick: () -> Unit = {},
    onAllExpensesClick: () -> Unit = {},
    onExpenseFilterSelected: (ExpenseFilter) -> Unit = {}
) {
    val palette = StaySuiteTheme.palette

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(palette.canvas)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            Box(modifier = Modifier.weight(1f)) {
                when (selectedTab) {
                    StaySuiteTab.Overview -> OverviewScreen(
                        switcherState = switcherState,
                        state = overviewState,
                        onSwitchPropertyClick = onShowPropertySheet,
                        onNotificationsClick = onNotificationsClick,
                        onPropertyClick = { property -> onSelectProperty(property.id) },
                        onAddPropertyClick = onAddPropertyClick,
                        onStaffingClick = { onTabSelected(StaySuiteTab.Attendance) }
                    )

                    StaySuiteTab.Bookings -> BookingsScreen(
                        switcherState = switcherState,
                        state = bookingsState,
                        onSwitchPropertyClick = onShowPropertySheet,
                        onNewBookingClick = onNewBookingClick,
                        onSearchQueryChange = onBookingSearchChange,
                        onFilterSelected = onBookingFilterSelected,
                        onDaySelected = onBookingDaySelected
                    )

                    StaySuiteTab.Attendance -> AttendanceScreen(
                        switcherState = switcherState,
                        state = attendanceState,
                        onSwitchPropertyClick = onShowPropertySheet,
                        onLogShiftClick = onLogShiftClick,
                        onFilterSelected = onAttendanceFilterSelected
                    )

                    StaySuiteTab.Expenses -> ExpensesScreen(
                        switcherState = switcherState,
                        state = expensesState,
                        onSwitchPropertyClick = onShowPropertySheet,
                        onAddExpenseClick = onAddExpenseClick,
                        onAllExpensesClick = onAllExpensesClick,
                        onFilterSelected = onExpenseFilterSelected
                    )
                }
            }

            StaySuiteBottomNavBar(
                selectedTab = selectedTab,
                onTabSelected = onTabSelected
            )
        }

        if (isPropertySheetVisible) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(palette.scrim)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onDismissPropertySheet
                    )
            ) {
                SwitchPropertySheetContent(
                    state = switcherState,
                    onSelectProperty = { propertyId ->
                        onSelectProperty(propertyId)
                        onDismissPropertySheet()
                    },
                    onAddPropertyClick = {
                        onDismissPropertySheet()
                        onAddPropertyClick()
                    },
                    onDismiss = onDismissPropertySheet,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {}
                        )
                )
            }
        }
    }
}

@Composable
fun StaySuiteDashboardInteractive(
    modifier: Modifier = Modifier,
    initialTab: StaySuiteTab = StaySuiteTab.Overview,
    onOpenCompanyRegistration: () -> Unit = {},
    onLogout: () -> Unit = {}
) {
    val propertyRepository = remember { PropertyRepository() }
    val scope = rememberCoroutineScope()

    var selectedTab by remember { mutableStateOf(initialTab) }
    var isSheetVisible by remember { mutableStateOf(false) }
    var isAccountDialogVisible by remember { mutableStateOf(false) }
    var isAddPropertyDialogVisible by remember { mutableStateOf(false) }
    var isSavingProperty by remember { mutableStateOf(false) }
    var addPropertyError by remember { mutableStateOf<String?>(null) }

    var properties by remember { mutableStateOf(StaySuiteSampleData.properties) }
    var hasLoadedFromDb by remember { mutableStateOf(false) }
    var selectedPropertyId by remember { mutableStateOf<String?>(null) }
    var bookingsState by remember { mutableStateOf(StaySuiteSampleData.bookingsState) }
    var attendanceState by remember { mutableStateOf(StaySuiteSampleData.attendanceState) }
    var expensesState by remember { mutableStateOf(StaySuiteSampleData.expensesState) }

    LaunchedEffect(Unit) {
        try {
            val remoteProperties = propertyRepository.fetchProperties()
            if (remoteProperties.isNotEmpty()) {
                properties = remoteProperties
                hasLoadedFromDb = true
            }
        } catch (_: Exception) {
            // Keep sample properties visible if offline or before company setup.
        }
    }

    val selectedProperty = properties.find { it.id == selectedPropertyId }
    val totalRoomsAll = properties.sumOf { it.roomsCount }
    val totalOccupiedAll = properties.sumOf { it.occupiedRooms }

    val switcherState = PropertySwitcherUiState(
        selectedPropertyId = selectedPropertyId,
        selectedLabel = selectedProperty?.name ?: "All properties",
        badgeLabel = if (selectedProperty != null) {
            "${selectedProperty.roomsCount} rooms"
        } else {
            "${properties.size} ${if (properties.size == 1) "property" else "properties"}"
        },
        totalRooms = totalRoomsAll,
        properties = properties
    )

    val filteredOverviewState = if (selectedProperty != null) {
        val percent = if (selectedProperty.roomsCount > 0) {
            (selectedProperty.occupiedRooms * 100) / selectedProperty.roomsCount
        } else {
            0
        }
        val available = (selectedProperty.roomsCount - selectedProperty.occupiedRooms).coerceAtLeast(0)
        StaySuiteSampleData.overviewState.copy(
            occupancyPercent = percent,
            occupiedRooms = selectedProperty.occupiedRooms,
            totalRooms = selectedProperty.roomsCount,
            availableRooms = available,
            propertyOccupancies = listOf(selectedProperty)
        )
    } else {
        val percent = if (totalRoomsAll > 0) {
            (totalOccupiedAll * 100) / totalRoomsAll
        } else {
            0
        }
        val available = (totalRoomsAll - totalOccupiedAll).coerceAtLeast(0)
        StaySuiteSampleData.overviewState.copy(
            occupancyPercent = percent,
            occupiedRooms = totalOccupiedAll,
            totalRooms = totalRoomsAll,
            availableRooms = available,
            propertyOccupancies = properties
        )
    }

    val filteredBookingsState = if (selectedProperty != null) {
        bookingsState.copy(
            reservations = bookingsState.reservations.filter { it.propertyName == selectedProperty.name }
        )
    } else {
        bookingsState
    }

    val filteredAttendanceState = if (selectedProperty != null) {
        val logs = attendanceState.staffLogs.filter { it.propertyName == selectedProperty.name }
        attendanceState.copy(
            staffLogs = logs,
            onTimeCount = logs.count { it.status == AttendanceStatus.OnTime },
            lateCount = logs.count { it.status == AttendanceStatus.Late },
            notInCount = logs.count { it.status == AttendanceStatus.NotIn },
            checkedInCount = logs.count { it.status != AttendanceStatus.NotIn },
            totalScheduled = logs.size
        )
    } else {
        attendanceState
    }

    val filteredExpensesState = if (selectedProperty != null) {
        expensesState.copy(
            recentExpenses = expensesState.recentExpenses.filter { it.propertyName == selectedProperty.name }
        )
    } else {
        expensesState
    }

    StaySuiteDashboard(
        switcherState = switcherState,
        overviewState = filteredOverviewState,
        bookingsState = filteredBookingsState,
        attendanceState = filteredAttendanceState,
        expensesState = filteredExpensesState,
        modifier = modifier,
        selectedTab = selectedTab,
        isPropertySheetVisible = isSheetVisible,
        onTabSelected = { selectedTab = it },
        onShowPropertySheet = { isSheetVisible = true },
        onDismissPropertySheet = { isSheetVisible = false },
        onSelectProperty = { selectedPropertyId = it },
        onAddPropertyClick = {
            addPropertyError = null
            isAddPropertyDialogVisible = true
        },
        onNotificationsClick = { isAccountDialogVisible = true },
        onBookingSearchChange = { query ->
            bookingsState = bookingsState.copy(searchQuery = query)
        },
        onBookingFilterSelected = { filter ->
            bookingsState = bookingsState.copy(selectedFilter = filter)
        },
        onBookingDaySelected = { clicked ->
            bookingsState = bookingsState.copy(
                selectedDateLabel = "${clicked.dayOfWeek}, ${clicked.dayNumber} Oct",
                weekDays = bookingsState.weekDays.map { day ->
                    day.copy(isSelected = day.dayNumber == clicked.dayNumber)
                }
            )
        },
        onAttendanceFilterSelected = { filter ->
            attendanceState = attendanceState.copy(selectedFilter = filter)
        },
        onAllExpensesClick = {
            expensesState = expensesState.copy(selectedFilter = ExpenseFilter.All)
        },
        onExpenseFilterSelected = { filter ->
            expensesState = expensesState.copy(selectedFilter = filter)
        }
    )

    if (isAccountDialogVisible) {
        DashboardQuickActionsDialog(
            selectedPropertyLabel = switcherState.selectedLabel,
            onDismiss = { isAccountDialogVisible = false },
            onAddProperty = {
                isAccountDialogVisible = false
                addPropertyError = null
                isAddPropertyDialogVisible = true
            },
            onSwitchProperty = {
                isAccountDialogVisible = false
                isSheetVisible = true
            },
            onRegisterCompany = {
                isAccountDialogVisible = false
                onOpenCompanyRegistration()
            },
            onLogout = {
                isAccountDialogVisible = false
                onLogout()
            }
        )
    }

    if (isAddPropertyDialogVisible) {
        AddPropertyDialog(
            isSaving = isSavingProperty,
            error = addPropertyError,
            onDismiss = {
                if (!isSavingProperty) {
                    isAddPropertyDialogVisible = false
                    addPropertyError = null
                }
            },
            onSubmit = { name, roomsCount, occupiedRooms ->
                scope.launch {
                    isSavingProperty = true
                    addPropertyError = null
                    try {
                        val saved = propertyRepository.addProperty(
                            name = name,
                            roomsCount = roomsCount,
                            occupiedRooms = occupiedRooms
                        )
                        properties = if (hasLoadedFromDb) {
                            properties + saved
                        } else {
                            hasLoadedFromDb = true
                            listOf(saved)
                        }
                        selectedPropertyId = null
                        isAddPropertyDialogVisible = false
                    } catch (e: Exception) {
                        addPropertyError = e.localizedMessage ?: "Failed to add property."
                    } finally {
                        isSavingProperty = false
                    }
                }
            }
        )
    }
}

@Composable
private fun AddPropertyDialog(
    isSaving: Boolean,
    error: String?,
    onDismiss: () -> Unit,
    onSubmit: (name: String, roomsCount: Int, occupiedRooms: Int) -> Unit
) {
    val palette = StaySuiteTheme.palette
    var name by remember { mutableStateOf("") }
    var roomsText by remember { mutableStateOf("") }
    var occupiedText by remember { mutableStateOf("") }
    var localError by remember { mutableStateOf<String?>(null) }

    val displayError = localError ?: error

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.surface,
        shape = RoundedCornerShape(22.dp),
        title = {
            Column {
                Text(
                    text = "Add property",
                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 19.sp),
                    color = palette.inkPrimary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Save a new property to Firestore.",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.inkSecondary
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                DialogTextField(
                    label = "Property name",
                    value = name,
                    placeholder = "e.g. Cedar Ridge Suites",
                    enabled = !isSaving,
                    onValueChange = {
                        name = it
                        localError = null
                    },
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Words,
                        imeAction = ImeAction.Next
                    )
                )
                DialogTextField(
                    label = "Total rooms",
                    value = roomsText,
                    placeholder = "e.g. 45",
                    enabled = !isSaving,
                    onValueChange = {
                        roomsText = it.filter(Char::isDigit)
                        localError = null
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Next
                    )
                )
                DialogTextField(
                    label = "Occupied rooms (optional)",
                    value = occupiedText,
                    placeholder = "e.g. 0",
                    enabled = !isSaving,
                    onValueChange = {
                        occupiedText = it.filter(Char::isDigit)
                        localError = null
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Done
                    )
                )
                if (displayError != null) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        color = palette.roseSoft,
                        border = BorderStroke(1.dp, palette.roseInk.copy(alpha = 0.25f))
                    ) {
                        Text(
                            text = displayError,
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                            color = palette.roseInk,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                enabled = !isSaving
            ) {
                Text(
                    text = "Cancel",
                    color = palette.inkSecondary,
                    fontWeight = FontWeight.SemiBold
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val trimmedName = name.trim()
                    val rooms = roomsText.toIntOrNull() ?: 0
                    val occupied = occupiedText.toIntOrNull() ?: 0
                    when {
                        trimmedName.isBlank() -> localError = "Enter a property name."
                        rooms <= 0 -> localError = "Enter a valid number of rooms (> 0)."
                        occupied > rooms -> localError = "Occupied rooms cannot exceed total rooms."
                        else -> onSubmit(trimmedName, rooms, occupied)
                    }
                },
                enabled = !isSaving,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = palette.accent,
                    contentColor = Color.White
                )
            ) {
                if (isSaving) {
                    CircularProgressIndicator(
                        color = Color.White,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = "Saving...")
                } else {
                    Text(
                        text = "Save",
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    )
}

@Composable
private fun DialogTextField(
    label: String,
    value: String,
    placeholder: String,
    enabled: Boolean,
    onValueChange: (String) -> Unit,
    keyboardOptions: KeyboardOptions
) {
    val palette = StaySuiteTheme.palette
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            ),
            color = palette.inkPrimary
        )
        Spacer(modifier = Modifier.height(4.dp))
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
            keyboardOptions = keyboardOptions,
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = palette.canvas,
                unfocusedContainerColor = palette.canvas,
                focusedBorderColor = palette.accent,
                unfocusedBorderColor = palette.surfaceBorder,
                cursorColor = palette.accent
            ),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun DashboardQuickActionsDialog(
    selectedPropertyLabel: String,
    onDismiss: () -> Unit,
    onAddProperty: () -> Unit,
    onSwitchProperty: () -> Unit,
    onRegisterCompany: () -> Unit,
    onLogout: () -> Unit
) {
    val palette = StaySuiteTheme.palette
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.surface,
        shape = RoundedCornerShape(20.dp),
        title = {
            Column {
                Text(
                    text = "StaySuite menu",
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.inkPrimary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Viewing: $selectedPropertyLabel",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.inkSecondary
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                QuickActionRow(
                    iconRes = R.drawable.ic_ss_plus,
                    title = "Add property",
                    subtitle = "Save a new property to Firestore",
                    onClick = onAddProperty
                )
                QuickActionRow(
                    iconRes = R.drawable.ic_ss_building,
                    title = "Register company",
                    subtitle = "Create a company via CompanyRepository",
                    onClick = onRegisterCompany
                )
                QuickActionRow(
                    iconRes = R.drawable.ic_ss_home,
                    title = "Switch property",
                    subtitle = "Filter dashboard data by property",
                    onClick = onSwitchProperty
                )
                QuickActionRow(
                    iconRes = R.drawable.ic_ss_departure,
                    title = "Sign out",
                    subtitle = "Return to the login screen",
                    isDestructive = true,
                    onClick = onLogout
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = "Close",
                    color = palette.inkSecondary,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    )
}

@Composable
private fun QuickActionRow(
    iconRes: Int,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    isDestructive: Boolean = false
) {
    val palette = StaySuiteTheme.palette
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = if (isDestructive) palette.roseSoft else palette.canvas
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = painterResource(iconRes),
                contentDescription = null,
                tint = if (isDestructive) palette.roseInk else palette.sageInk,
                modifier = Modifier.size(19.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = if (isDestructive) palette.roseInk else palette.inkPrimary
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.inkSecondary
                )
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844, name = "Switch Property Sheet")
@Composable
fun SwitchPropertySheetPreview() {
    StaySuiteDesignTheme {
        StaySuiteDashboard(
            switcherState = StaySuiteSampleData.switcherState,
            overviewState = StaySuiteSampleData.overviewState,
            bookingsState = StaySuiteSampleData.bookingsState,
            attendanceState = StaySuiteSampleData.attendanceState,
            expensesState = StaySuiteSampleData.expensesState,
            selectedTab = StaySuiteTab.Overview,
            isPropertySheetVisible = true
        )
    }
}
