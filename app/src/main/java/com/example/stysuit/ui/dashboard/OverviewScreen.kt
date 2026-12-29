package com.example.stysuit.ui.dashboard

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.stysuit.R

@Composable
fun OverviewScreen(
    switcherState: PropertySwitcherUiState,
    state: OverviewUiState,
    modifier: Modifier = Modifier,
    onSwitchPropertyClick: () -> Unit = {},
    onNotificationsClick: () -> Unit = {},
    onPropertyClick: (PropertyOption) -> Unit = {},
    onAddPropertyClick: () -> Unit = {},
    onStaffingClick: () -> Unit = {}
) {
    val palette = StaySuiteTheme.palette
    val scrollState = rememberScrollState()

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

        Spacer(modifier = Modifier.height(16.dp))

        ScreenHeader(
            title = "Overview",
            subtitle = state.dateLabel,
            trailing = {
                IconSquareButton(
                    iconRes = R.drawable.ic_ss_bell,
                    contentDescription = "Notifications",
                    onClick = onNotificationsClick
                )
            }
        )

        Spacer(modifier = Modifier.height(16.dp))

        PortfolioOccupancyCard(
            occupancyPercent = state.occupancyPercent,
            occupiedRooms = state.occupiedRooms,
            totalRooms = state.totalRooms,
            availableRooms = state.availableRooms,
            isLive = state.isLive
        )

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OverviewStatCard(
                iconRes = R.drawable.ic_ss_arrival,
                value = state.arrivalsCount.toString(),
                label = "Arrivals",
                modifier = Modifier.weight(1f)
            )
            OverviewStatCard(
                iconRes = R.drawable.ic_ss_departure,
                value = state.departuresCount.toString(),
                label = "Departures",
                modifier = Modifier.weight(1f)
            )
            OverviewStatCard(
                iconRes = R.drawable.ic_ss_bed,
                value = state.availableRooms.toString(),
                label = "Available",
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        SectionHeaderRow(
            title = "Occupancy by property",
            trailing = {
                Surface(
                    onClick = onAddPropertyClick,
                    shape = RoundedCornerShape(10.dp),
                    color = palette.accent
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_ss_plus),
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = "Add property",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = Color.White
                        )
                    }
                }
            }
        )

        Spacer(modifier = Modifier.height(8.dp))

        GroupedCard {
            state.propertyOccupancies.forEachIndexed { index, property ->
                val percent = if (property.roomsCount > 0) {
                    (property.occupiedRooms * 100) / property.roomsCount
                } else {
                    0
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onPropertyClick(property) }
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconBadge(
                        iconRes = R.drawable.ic_ss_building,
                        contentDescription = null,
                        containerColor = palette.sageSoft,
                        iconTint = palette.sageInk,
                        size = 40.dp,
                        iconSize = 19.dp,
                        cornerRadius = 11.dp
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = property.name,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = palette.inkPrimary
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "${property.occupiedRooms} of ${property.roomsCount} rooms occupied",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.inkSecondary
                        )
                    }
                    StatusPill(
                        text = "$percent%",
                        containerColor = palette.sageSoft,
                        contentColor = palette.sageInk
                    )
                }
                if (index < state.propertyOccupancies.lastIndex) {
                    StaySuiteDivider(modifier = Modifier.padding(horizontal = 14.dp))
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Surface(
            onClick = onStaffingClick,
            shape = RoundedCornerShape(16.dp),
            color = palette.sageSoft,
            border = BorderStroke(1.dp, palette.sageBorder)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_ss_people),
                    contentDescription = null,
                    tint = palette.sageInk,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Portfolio staffing",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = palette.inkPrimary
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "${state.staffingCheckedIn} of ${state.staffingScheduled} scheduled staff checked in",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.inkSecondary
                    )
                }
                Icon(
                    painter = painterResource(R.drawable.ic_ss_chevron_right),
                    contentDescription = "Open attendance",
                    tint = palette.inkSecondary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun PortfolioOccupancyCard(
    occupancyPercent: Int,
    occupiedRooms: Int,
    totalRooms: Int,
    availableRooms: Int,
    isLive: Boolean,
    modifier: Modifier = Modifier
) {
    val palette = StaySuiteTheme.palette
    val progress = if (totalRooms > 0) occupiedRooms.toFloat() / totalRooms.toFloat() else 0f

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = palette.heroDark
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "PORTFOLIO OCCUPANCY",
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.9.sp),
                    color = palette.heroDarkMuted,
                    modifier = Modifier.weight(1f)
                )
                if (isLive) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(palette.heroDarkChip)
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(palette.liveDot)
                        )
                        Text(
                            text = "Live",
                            style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp),
                            color = palette.heroDarkOn
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "$occupancyPercent%",
                    style = MaterialTheme.typography.displaySmall,
                    color = palette.heroDarkOn
                )
                Text(
                    text = "$occupiedRooms of $totalRooms rooms occupied",
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.heroDarkMuted,
                    modifier = Modifier.padding(bottom = 7.dp)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            LinearProgressTrack(
                progress = progress,
                trackColor = palette.heroDarkTrack,
                fillColor = palette.heroDarkProgress,
                height = 6.dp
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "$occupiedRooms occupied",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.heroDarkMuted
                )
                Text(
                    text = "$availableRooms available",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.heroDarkMuted
                )
            }
        }
    }
}

@Composable
private fun OverviewStatCard(
    @DrawableRes iconRes: Int,
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    val palette = StaySuiteTheme.palette
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = palette.surface,
        border = BorderStroke(1.dp, palette.surfaceBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 14.dp)
        ) {
            IconBadge(
                iconRes = iconRes,
                contentDescription = null,
                containerColor = palette.sageSoft,
                iconTint = palette.sageInk,
                size = 30.dp,
                iconSize = 16.dp,
                cornerRadius = 9.dp
            )
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 23.sp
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
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
fun OverviewScreenPreview() {
    StaySuiteDesignTheme {
        Column(modifier = Modifier.fillMaxSize()) {
            OverviewScreen(
                switcherState = StaySuiteSampleData.switcherState,
                state = StaySuiteSampleData.overviewState,
                modifier = Modifier.weight(1f)
            )
            StaySuiteBottomNavBar(
                selectedTab = StaySuiteTab.Overview,
                onTabSelected = {}
            )
        }
    }
}
