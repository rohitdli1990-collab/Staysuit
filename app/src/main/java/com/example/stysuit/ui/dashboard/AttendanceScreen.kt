package com.example.stysuit.ui.dashboard

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.stysuit.R

@Composable
fun AttendanceScreen(
    switcherState: PropertySwitcherUiState,
    state: AttendanceUiState,
    modifier: Modifier = Modifier,
    onSwitchPropertyClick: () -> Unit = {},
    onLogShiftClick: () -> Unit = {},
    onDateClick: () -> Unit = {},
    onDepartmentsClick: () -> Unit = {},
    onFilterSelected: (AttendanceFilter) -> Unit = {},
    onStaffClick: (StaffLogItem) -> Unit = {}
) {
    val palette = StaySuiteTheme.palette
    val scrollState = rememberScrollState()

    val filteredStaff = state.staffLogs.filter { staff ->
        when (state.selectedFilter) {
            AttendanceFilter.All -> true
            AttendanceFilter.OnTime -> staff.status == AttendanceStatus.OnTime
            AttendanceFilter.Late -> staff.status == AttendanceStatus.Late
            AttendanceFilter.NotIn -> staff.status == AttendanceStatus.NotIn
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(palette.canvas)
            .verticalScroll(scrollState)
            .padding(horizontal = 16.dp)
            .padding(top = 12.dp, bottom = 20.dp)
    ) {
        PropertySwitcherBar(
            state = switcherState,
            onClick = onSwitchPropertyClick
        )

        Spacer(modifier = Modifier.height(12.dp))

        ScreenHeader(
            title = "Attendance",
            subtitle = "Track shifts and daily check-ins",
            trailing = {
                PrimaryActionPillButton(
                    label = "Log",
                    iconRes = R.drawable.ic_ss_clock,
                    onClick = onLogShiftClick
                )
            }
        )

        Spacer(modifier = Modifier.height(10.dp))

        Surface(
            onClick = onDateClick,
            shape = RoundedCornerShape(14.dp),
            color = palette.surface,
            border = BorderStroke(1.dp, palette.surfaceBorder)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_ss_calendar),
                    contentDescription = null,
                    tint = palette.accent,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = state.dateLabel,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = palette.inkPrimary,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    painter = painterResource(R.drawable.ic_ss_chevron_down),
                    contentDescription = "Choose date",
                    tint = palette.inkSecondary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        ShiftCoverageCard(
            checkedIn = state.checkedInCount,
            totalScheduled = state.totalScheduled,
            lateCount = state.lateCount,
            notInCount = state.notInCount
        )

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            AttendanceMetricBox(
                value = state.onTimeCount.toString().padStart(2, '0'),
                label = "On time",
                containerColor = palette.sageSoft,
                valueColor = palette.inkPrimary,
                modifier = Modifier.weight(1f)
            )
            AttendanceMetricBox(
                value = state.lateCount.toString().padStart(2, '0'),
                label = "Late",
                containerColor = palette.amberSoft,
                valueColor = palette.amberInk,
                modifier = Modifier.weight(1f)
            )
            AttendanceMetricBox(
                value = state.notInCount.toString().padStart(2, '0'),
                label = "Not in",
                containerColor = palette.roseSoft,
                valueColor = palette.roseInk,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        SectionHeaderRow(
            title = "Staff log",
            trailing = {
                Row(
                    modifier = Modifier
                        .clickable(onClick = onDepartmentsClick)
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_ss_filter),
                        contentDescription = null,
                        tint = palette.accent,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = "Departments",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp
                        ),
                        color = palette.accent
                    )
                }
            }
        )

        Spacer(modifier = Modifier.height(8.dp))

        FilterChipRow(
            items = AttendanceFilter.entries,
            selectedItem = state.selectedFilter,
            labelProvider = { it.label },
            onItemSelected = onFilterSelected
        )

        Spacer(modifier = Modifier.height(10.dp))

        GroupedCard {
            if (filteredStaff.isEmpty()) {
                Text(
                    text = "No staff match this filter",
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.inkSecondary,
                    modifier = Modifier.padding(16.dp)
                )
            } else {
                filteredStaff.forEachIndexed { index, staff ->
                    StaffLogRow(
                        item = staff,
                        onClick = { onStaffClick(staff) }
                    )
                    if (index < filteredStaff.lastIndex) {
                        StaySuiteDivider(modifier = Modifier.padding(horizontal = 14.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun ShiftCoverageCard(
    checkedIn: Int,
    totalScheduled: Int,
    lateCount: Int,
    notInCount: Int,
    modifier: Modifier = Modifier
) {
    val palette = StaySuiteTheme.palette
    val progress = if (totalScheduled > 0) checkedIn.toFloat() / totalScheduled.toFloat() else 0f

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = palette.sageSoft,
        border = BorderStroke(1.dp, palette.sageBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 13.dp)
        ) {
            Text(
                text = "SHIFT COVERAGE",
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.9.sp),
                color = palette.inkSecondary
            )

            Spacer(modifier = Modifier.height(4.dp))

            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = checkedIn.toString(),
                    style = MaterialTheme.typography.displaySmall.copy(fontSize = 32.sp, lineHeight = 36.sp),
                    color = palette.inkPrimary
                )
                Text(
                    text = "/ $totalScheduled checked in",
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    ),
                    color = palette.inkSecondary,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            LinearProgressTrack(
                progress = progress,
                trackColor = palette.sageTrack,
                fillColor = palette.sageProgress,
                height = 6.dp
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "$lateCount checked in late · $notInCount not checked in",
                style = MaterialTheme.typography.bodySmall,
                color = palette.inkSecondary
            )
        }
    }
}

@Composable
private fun AttendanceMetricBox(
    value: String,
    label: String,
    containerColor: Color,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    val palette = StaySuiteTheme.palette
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = containerColor
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp)
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp
                ),
                color = valueColor
            )
            Spacer(modifier = Modifier.height(1.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = palette.inkSecondary
            )
        }
    }
}

@Composable
private fun StaffLogRow(
    item: StaffLogItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = StaySuiteTheme.palette
    val iconRes = when (item.departmentIcon) {
        StaffDepartmentIcon.FrontDesk -> R.drawable.ic_ss_desk
        StaffDepartmentIcon.Housekeeping -> R.drawable.ic_ss_sparkle
        StaffDepartmentIcon.FoodAndBeverage -> R.drawable.ic_ss_cup
        StaffDepartmentIcon.Maintenance -> R.drawable.ic_ss_wrench
    }
    val badgeBg: Color
    val badgeTint: Color
    val pillBg: Color
    val pillTint: Color

    when (item.status) {
        AttendanceStatus.OnTime -> {
            badgeBg = palette.sageSoft
            badgeTint = palette.sageInk
            pillBg = palette.sageSoft
            pillTint = palette.sageInk
        }
        AttendanceStatus.Late -> {
            badgeBg = palette.amberSoft
            badgeTint = palette.amberInk
            pillBg = palette.amberSoft
            pillTint = palette.amberInk
        }
        AttendanceStatus.NotIn -> {
            badgeBg = palette.roseSoft
            badgeTint = palette.roseInk
            pillBg = palette.roseSoft
            pillTint = palette.roseInk
        }
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconBadge(
            iconRes = iconRes,
            contentDescription = null,
            containerColor = badgeBg,
            iconTint = badgeTint,
            size = 36.dp,
            iconSize = 18.dp,
            cornerRadius = 10.dp
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = item.name,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = palette.inkPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = item.propertyName,
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                color = palette.inkSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = item.details,
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                color = palette.inkTertiary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        StatusPill(
            text = item.status.label,
            containerColor = pillBg,
            contentColor = pillTint
        )
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
fun AttendanceScreenPreview() {
    StaySuiteDesignTheme {
        Column(modifier = Modifier.fillMaxSize()) {
            AttendanceScreen(
                switcherState = StaySuiteSampleData.switcherState,
                state = StaySuiteSampleData.attendanceState,
                modifier = Modifier.weight(1f)
            )
            StaySuiteBottomNavBar(
                selectedTab = StaySuiteTab.Attendance,
                onTabSelected = {}
            )
        }
    }
}
