package com.example.stysuit.ui.dashboard

import androidx.compose.runtime.Immutable

enum class StaySuiteTab(val label: String) {
    Overview("Overview"),
    Bookings("Bookings"),
    Attendance("Attendance"),
    Expenses("Expenses")
}

@Immutable
data class PropertyOption(
    val id: String,
    val name: String,
    val roomsCount: Int,
    val occupiedRooms: Int
)

@Immutable
data class PropertySwitcherUiState(
    val selectedPropertyId: String? = null,
    val selectedLabel: String = "All properties",
    val badgeLabel: String = "3 properties",
    val totalRooms: Int = 150,
    val properties: List<PropertyOption> = emptyList()
)

@Immutable
data class OverviewUiState(
    val dateLabel: String,
    val occupancyPercent: Int,
    val occupiedRooms: Int,
    val totalRooms: Int,
    val availableRooms: Int,
    val arrivalsCount: Int,
    val departuresCount: Int,
    val isLive: Boolean = true,
    val propertyOccupancies: List<PropertyOption>,
    val staffingCheckedIn: Int,
    val staffingScheduled: Int
)

enum class BookingStatus(val label: String) {
    Arriving("Arriving"),
    Departing("Departing"),
    InHouse("In house"),
    Confirmed("Confirmed")
}

enum class BookingFilter(val label: String) {
    All("All"),
    Arrivals("Arrivals"),
    InHouse("In house"),
    Departures("Departures")
}

@Immutable
data class CalendarDayItem(
    val dayOfWeek: String,
    val dayNumber: String,
    val isSelected: Boolean = false
)

@Immutable
data class ReservationItem(
    val id: String,
    val guestName: String,
    val propertyName: String,
    val details: String,
    val status: BookingStatus
)

@Immutable
data class BookingsUiState(
    val monthLabel: String,
    val selectedDateLabel: String,
    val searchQuery: String = "",
    val weekDays: List<CalendarDayItem>,
    val arrivalsCount: Int,
    val inHouseCount: Int,
    val departuresCount: Int,
    val selectedFilter: BookingFilter = BookingFilter.All,
    val reservations: List<ReservationItem>
)

enum class AttendanceStatus(val label: String) {
    OnTime("On time"),
    Late("Late"),
    NotIn("Not in")
}

enum class AttendanceFilter(val label: String) {
    All("All staff"),
    OnTime("On time"),
    Late("Late"),
    NotIn("Not in")
}

enum class StaffDepartmentIcon {
    FrontDesk,
    Housekeeping,
    FoodAndBeverage,
    Maintenance
}

@Immutable
data class StaffLogItem(
    val id: String,
    val name: String,
    val propertyName: String,
    val details: String,
    val status: AttendanceStatus,
    val departmentIcon: StaffDepartmentIcon
)

@Immutable
data class AttendanceUiState(
    val dateLabel: String,
    val checkedInCount: Int,
    val totalScheduled: Int,
    val onTimeCount: Int,
    val lateCount: Int,
    val notInCount: Int,
    val selectedFilter: AttendanceFilter = AttendanceFilter.All,
    val staffLogs: List<StaffLogItem>
)

enum class ExpenseStatus(val label: String) {
    Paid("Paid"),
    Pending("Pending")
}

enum class ExpenseFilter(val label: String) {
    All("All"),
    Paid("Paid"),
    Pending("Pending")
}

enum class ExpenseCategoryIcon {
    Supplies,
    Utilities,
    Maintenance
}

@Immutable
data class CategorySpendItem(
    val name: String,
    val percent: Int,
    val icon: ExpenseCategoryIcon
)

@Immutable
data class ExpenseItem(
    val id: String,
    val title: String,
    val propertyName: String,
    val details: String,
    val amountFormatted: String,
    val status: ExpenseStatus,
    val categoryIcon: ExpenseCategoryIcon
)

@Immutable
data class ExpensesUiState(
    val monthLabel: String,
    val shortMonthLabel: String,
    val totalSpendFormatted: String,
    val budgetFormatted: String,
    val usedPercent: Int,
    val remainingFormatted: String,
    val categories: List<CategorySpendItem>,
    val selectedFilter: ExpenseFilter = ExpenseFilter.All,
    val recentExpenses: List<ExpenseItem>
)

object StaySuiteSampleData {
    val properties = listOf(
        PropertyOption(id = "juniper", name = "Juniper Hotel", roomsCount = 50, occupiedRooms = 39),
        PropertyOption(id = "harbor", name = "Harbor House", roomsCount = 60, occupiedRooms = 48),
        PropertyOption(id = "alder", name = "Alder Lodge", roomsCount = 40, occupiedRooms = 32)
    )

    val switcherState = PropertySwitcherUiState(
        selectedPropertyId = null,
        selectedLabel = "All properties",
        badgeLabel = "3 properties",
        totalRooms = 150,
        properties = properties
    )

    val overviewState = OverviewUiState(
        dateLabel = "Saturday, 24 October 2026",
        occupancyPercent = 79,
        occupiedRooms = 119,
        totalRooms = 150,
        availableRooms = 31,
        arrivalsCount = 24,
        departuresCount = 15,
        isLive = true,
        propertyOccupancies = properties,
        staffingCheckedIn = 58,
        staffingScheduled = 70
    )

    val bookingsState = BookingsUiState(
        monthLabel = "October 2026",
        selectedDateLabel = "Sat, 24 Oct",
        weekDays = listOf(
            CalendarDayItem("Mon", "19"),
            CalendarDayItem("Tue", "20"),
            CalendarDayItem("Wed", "21"),
            CalendarDayItem("Thu", "22"),
            CalendarDayItem("Fri", "23"),
            CalendarDayItem("Sat", "24", isSelected = true),
            CalendarDayItem("Sun", "25")
        ),
        arrivalsCount = 24,
        inHouseCount = 119,
        departuresCount = 15,
        reservations = listOf(
            ReservationItem(
                id = "BK-2408",
                guestName = "Maya Patel",
                propertyName = "Juniper Hotel",
                details = "BK-2408 · Room 204 · 2:00 PM",
                status = BookingStatus.Arriving
            ),
            ReservationItem(
                id = "BK-2391",
                guestName = "Daniel Kim",
                propertyName = "Harbor House",
                details = "BK-2391 · Room 108 · 11:00 AM",
                status = BookingStatus.Departing
            ),
            ReservationItem(
                id = "BK-2402",
                guestName = "Sofia Martinez",
                propertyName = "Alder Lodge",
                details = "BK-2402 · Room 312 · 2 nights",
                status = BookingStatus.InHouse
            ),
            ReservationItem(
                id = "BK-2411",
                guestName = "Oliver Brown",
                propertyName = "Harbor House",
                details = "BK-2411 · Room 205 · 4:00 PM",
                status = BookingStatus.Confirmed
            )
        )
    )

    val attendanceState = AttendanceUiState(
        dateLabel = "Saturday, 24 October",
        checkedInCount = 58,
        totalScheduled = 70,
        onTimeCount = 52,
        lateCount = 6,
        notInCount = 12,
        staffLogs = listOf(
            StaffLogItem(
                id = "asha",
                name = "Asha Mehta",
                propertyName = "Juniper Hotel",
                details = "Front desk · 7:54 AM",
                status = AttendanceStatus.OnTime,
                departmentIcon = StaffDepartmentIcon.FrontDesk
            ),
            StaffLogItem(
                id = "luis",
                name = "Luis Ortega",
                propertyName = "Harbor House",
                details = "Housekeeping · 8:02 AM",
                status = AttendanceStatus.OnTime,
                departmentIcon = StaffDepartmentIcon.Housekeeping
            ),
            StaffLogItem(
                id = "nina",
                name = "Nina Park",
                propertyName = "Alder Lodge",
                details = "Food & beverage · 8:21 AM",
                status = AttendanceStatus.Late,
                departmentIcon = StaffDepartmentIcon.FoodAndBeverage
            ),
            StaffLogItem(
                id = "samir",
                name = "Samir Rao",
                propertyName = "Harbor House",
                details = "Maintenance · 9:00 AM shift",
                status = AttendanceStatus.NotIn,
                departmentIcon = StaffDepartmentIcon.Maintenance
            )
        )
    )

    val expensesState = ExpensesUiState(
        monthLabel = "October",
        shortMonthLabel = "Oct 2026",
        totalSpendFormatted = "$32,480",
        budgetFormatted = "of $40,000 monthly budget",
        usedPercent = 81,
        remainingFormatted = "$7,520 remaining",
        categories = listOf(
            CategorySpendItem("Supplies", 41, ExpenseCategoryIcon.Supplies),
            CategorySpendItem("Utilities", 34, ExpenseCategoryIcon.Utilities),
            CategorySpendItem("Maintenance", 25, ExpenseCategoryIcon.Maintenance)
        ),
        recentExpenses = listOf(
            ExpenseItem(
                id = "exp-1",
                title = "Linen restock",
                propertyName = "Juniper Hotel",
                details = "Supplies · 24 Oct",
                amountFormatted = "$620.00",
                status = ExpenseStatus.Paid,
                categoryIcon = ExpenseCategoryIcon.Supplies
            ),
            ExpenseItem(
                id = "exp-2",
                title = "Electricity bill",
                propertyName = "Harbor House",
                details = "Utilities · 23 Oct",
                amountFormatted = "$1,450.00",
                status = ExpenseStatus.Paid,
                categoryIcon = ExpenseCategoryIcon.Utilities
            ),
            ExpenseItem(
                id = "exp-3",
                title = "HVAC service",
                propertyName = "Alder Lodge",
                details = "Maintenance · 22 Oct",
                amountFormatted = "$380.00",
                status = ExpenseStatus.Pending,
                categoryIcon = ExpenseCategoryIcon.Maintenance
            )
        )
    )
}
