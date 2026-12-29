package com.example.stysuit.ui.dashboard

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.stysuit.R

@Composable
fun BookingsScreen(
    switcherState: PropertySwitcherUiState,
    state: BookingsUiState,
    modifier: Modifier = Modifier,
    onSwitchPropertyClick: () -> Unit = {},
    onNewBookingClick: () -> Unit = {},
    onSearchQueryChange: (String) -> Unit = {},
    onFilterButtonClick: () -> Unit = {},
    onPreviousWeekClick: () -> Unit = {},
    onNextWeekClick: () -> Unit = {},
    onDaySelected: (CalendarDayItem) -> Unit = {},
    onFilterSelected: (BookingFilter) -> Unit = {},
    onReservationClick: (ReservationItem) -> Unit = {}
) {
    val palette = StaySuiteTheme.palette
    val scrollState = rememberScrollState()

    val filteredReservations = state.reservations.filter { item ->
        val matchesFilter = when (state.selectedFilter) {
            BookingFilter.All -> true
            BookingFilter.Arrivals -> (item.status == BookingStatus.Arriving) || (item.status == BookingStatus.Confirmed)
            BookingFilter.InHouse -> item.status == BookingStatus.InHouse
            BookingFilter.Departures -> item.status == BookingStatus.Departing
        }
        val query = state.searchQuery.trim()
        val matchesQuery = query.isEmpty() ||
            item.guestName.contains(query, ignoreCase = true) ||
            item.propertyName.contains(query, ignoreCase = true) ||
            item.details.contains(query, ignoreCase = true)
        matchesFilter && matchesQuery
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
            title = "Bookings",
            subtitle = "Manage arrivals, stays, and departures",
            trailing = {
                PrimaryActionPillButton(
                    label = "New",
                    iconRes = R.drawable.ic_ss_plus,
                    onClick = onNewBookingClick
                )
            }
        )

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .height(44.dp),
                shape = RoundedCornerShape(12.dp),
                color = palette.surface,
                border = BorderStroke(1.dp, palette.surfaceBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_ss_search),
                        contentDescription = null,
                        tint = palette.inkSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(modifier = Modifier.weight(1f)) {
                        if (state.searchQuery.isEmpty()) {
                            Text(
                                text = "Search guests, rooms, or booking IDs",
                                style = MaterialTheme.typography.bodyMedium,
                                color = palette.inkTertiary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        BasicTextField(
                            value = state.searchQuery,
                            onValueChange = onSearchQueryChange,
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyMedium.copy(
                                color = palette.inkPrimary
                            ),
                            cursorBrush = SolidColor(palette.accent),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            IconSquareButton(
                iconRes = R.drawable.ic_ss_sliders,
                contentDescription = "Filter bookings",
                onClick = onFilterButtonClick,
                size = 44.dp
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        WeeklyCalendarStripCard(
            monthLabel = state.monthLabel,
            days = state.weekDays,
            onPreviousWeekClick = onPreviousWeekClick,
            onNextWeekClick = onNextWeekClick,
            onDaySelected = onDaySelected
        )

        Spacer(modifier = Modifier.height(12.dp))

        BookingsSummarySegmentBar(
            arrivalsCount = state.arrivalsCount,
            inHouseCount = state.inHouseCount,
            departuresCount = state.departuresCount
        )

        Spacer(modifier = Modifier.height(14.dp))

        SectionHeaderRow(
            title = "Reservations",
            trailing = {
                Text(
                    text = state.selectedDateLabel,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp
                    ),
                    color = palette.accent
                )
            }
        )

        Spacer(modifier = Modifier.height(10.dp))

        FilterChipRow(
            items = BookingFilter.entries,
            selectedItem = state.selectedFilter,
            labelProvider = { it.label },
            onItemSelected = onFilterSelected
        )

        Spacer(modifier = Modifier.height(12.dp))

        GroupedCard {
            if (filteredReservations.isEmpty()) {
                Text(
                    text = "No matching reservations",
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.inkSecondary,
                    modifier = Modifier.padding(16.dp)
                )
            } else {
                filteredReservations.forEachIndexed { index, reservation ->
                    ReservationRow(
                        item = reservation,
                        onClick = { onReservationClick(reservation) }
                    )
                    if (index < filteredReservations.lastIndex) {
                        StaySuiteDivider(modifier = Modifier.padding(horizontal = 14.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun WeeklyCalendarStripCard(
    monthLabel: String,
    days: List<CalendarDayItem>,
    onPreviousWeekClick: () -> Unit,
    onNextWeekClick: () -> Unit,
    onDaySelected: (CalendarDayItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = StaySuiteTheme.palette
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = palette.surface,
        border = BorderStroke(1.dp, palette.surfaceBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = monthLabel,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    ),
                    color = palette.inkPrimary,
                    modifier = Modifier.weight(1f)
                )
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = onPreviousWeekClick),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_ss_chevron_left),
                        contentDescription = "Previous week",
                        tint = palette.inkSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = onNextWeekClick),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_ss_chevron_right),
                        contentDescription = "Next week",
                        tint = palette.inkPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                days.forEach { day ->
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 2.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (day.isSelected) palette.accent else Color.Transparent)
                            .clickable { onDaySelected(day) }
                            .padding(vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = day.dayOfWeek,
                            style = MaterialTheme.typography.labelSmall.copy(
                                letterSpacing = 0.sp,
                                fontWeight = FontWeight.Medium,
                                fontSize = 11.sp
                            ),
                            color = if (day.isSelected) Color.White.copy(alpha = 0.9f) else palette.inkSecondary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = day.dayNumber,
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            ),
                            color = if (day.isSelected) Color.White else palette.inkPrimary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BookingsSummarySegmentBar(
    arrivalsCount: Int,
    inHouseCount: Int,
    departuresCount: Int,
    modifier: Modifier = Modifier
) {
    val palette = StaySuiteTheme.palette
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min),
        shape = RoundedCornerShape(14.dp),
        color = palette.surface,
        border = BorderStroke(1.dp, palette.surfaceBorder)
    ) {
        Row(modifier = Modifier.fillMaxWidth()) {
            SummarySegmentCell(
                value = arrivalsCount.toString(),
                label = "Arrivals",
                backgroundColor = palette.amberSoft,
                modifier = Modifier.weight(1f)
            )
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .fillMaxHeight()
                    .background(palette.surfaceBorder)
            )
            SummarySegmentCell(
                value = inHouseCount.toString(),
                label = "In house",
                backgroundColor = palette.creamSegment,
                modifier = Modifier.weight(1f)
            )
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .fillMaxHeight()
                    .background(palette.surfaceBorder)
            )
            SummarySegmentCell(
                value = departuresCount.toString(),
                label = "Departures",
                backgroundColor = palette.sageSoft,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun SummarySegmentCell(
    value: String,
    label: String,
    backgroundColor: Color,
    modifier: Modifier = Modifier
) {
    val palette = StaySuiteTheme.palette
    Column(
        modifier = modifier
            .background(backgroundColor)
            .padding(horizontal = 12.dp, vertical = 12.dp)
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            ),
            color = palette.inkPrimary
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = palette.inkSecondary
        )
    }
}

@Composable
private fun ReservationRow(
    item: ReservationItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = StaySuiteTheme.palette
    val iconRes: Int
    val badgeBg: Color
    val badgeTint: Color
    val pillBg: Color
    val pillTint: Color

    when (item.status) {
        BookingStatus.Arriving -> {
            iconRes = R.drawable.ic_ss_arrival
            badgeBg = palette.amberSoft
            badgeTint = palette.amberInk
            pillBg = palette.amberSoft
            pillTint = palette.amberInk
        }
        BookingStatus.Departing -> {
            iconRes = R.drawable.ic_ss_departure
            badgeBg = palette.neutralSoft
            badgeTint = palette.neutralInk
            pillBg = palette.neutralSoft
            pillTint = palette.neutralInk
        }
        BookingStatus.InHouse -> {
            iconRes = R.drawable.ic_ss_bed
            badgeBg = palette.sageSoft
            badgeTint = palette.sageInk
            pillBg = palette.sageSoft
            pillTint = palette.sageInk
        }
        BookingStatus.Confirmed -> {
            iconRes = R.drawable.ic_ss_calendar
            badgeBg = palette.sageSoft
            badgeTint = palette.sageInk
            pillBg = palette.sageSoft
            pillTint = palette.sageInk
        }
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconBadge(
            iconRes = iconRes,
            contentDescription = null,
            containerColor = badgeBg,
            iconTint = badgeTint,
            size = 38.dp,
            iconSize = 18.dp,
            cornerRadius = 10.dp
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = item.guestName,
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
fun BookingsScreenPreview() {
    StaySuiteDesignTheme {
        Column(modifier = Modifier.fillMaxSize()) {
            BookingsScreen(
                switcherState = StaySuiteSampleData.switcherState,
                state = StaySuiteSampleData.bookingsState,
                modifier = Modifier.weight(1f)
            )
            StaySuiteBottomNavBar(
                selectedTab = StaySuiteTab.Bookings,
                onTabSelected = {}
            )
        }
    }
}
