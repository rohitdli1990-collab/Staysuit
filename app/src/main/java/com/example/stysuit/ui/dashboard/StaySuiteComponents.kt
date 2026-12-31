package com.example.stysuit.ui.dashboard

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.stysuit.R

@Composable
fun PropertySwitcherBar(
    state: PropertySwitcherUiState,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {}
) {
    val palette = StaySuiteTheme.palette
    Surface(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = palette.surface,
        border = BorderStroke(1.dp, palette.surfaceBorder),
        shadowElevation = 0.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconBadge(
                iconRes = R.drawable.ic_ss_building,
                contentDescription = null,
                containerColor = palette.accentSoft,
                iconTint = palette.accent,
                size = 32.dp,
                iconSize = 18.dp,
                cornerRadius = 9.dp
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = state.selectedLabel,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = palette.inkPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(palette.sageSoft)
                    .padding(horizontal = 10.dp, vertical = 5.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = state.badgeLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.sageInk
                )
            }
            Spacer(modifier = Modifier.width(6.dp))
            Icon(
                painter = painterResource(R.drawable.ic_ss_chevron_down),
                contentDescription = "Switch property",
                tint = palette.inkSecondary,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
fun ScreenHeader(
    title: String,
    subtitle: String,
    trailing: @Composable () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = StaySuiteTheme.palette
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineLarge,
                color = palette.inkPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = palette.inkSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Box(modifier = Modifier.padding(top = 2.dp)) {
            trailing()
        }
    }
}

@Composable
fun PrimaryActionPillButton(
    label: String,
    @DrawableRes iconRes: Int,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {},
) {
    val palette = StaySuiteTheme.palette
    Surface(
        onClick = onClick,
        modifier = modifier.height(40.dp),
        shape = RoundedCornerShape(12.dp),
        color = palette.accent,
        contentColor = Color.White
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                painter = painterResource(iconRes),
                contentDescription = null,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp
                )
            )
        }
    }
}

@Composable
fun IconSquareButton(
    @DrawableRes iconRes: Int,
    contentDescription: String,
    onClick: () -> Unit = {},
    modifier: Modifier = Modifier,
    size: Dp = 42.dp
) {
    val palette = StaySuiteTheme.palette
    Surface(
        onClick = onClick,
        modifier = modifier.size(size),
        shape = RoundedCornerShape(12.dp),
        color = palette.surface,
        border = BorderStroke(1.dp, palette.surfaceBorder)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                painter = painterResource(iconRes),
                contentDescription = contentDescription,
                tint = palette.inkPrimary,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
fun IconBadge(
    @DrawableRes iconRes: Int,
    contentDescription: String?,
    containerColor: Color,
    iconTint: Color,
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
    iconSize: Dp = 20.dp,
    cornerRadius: Dp = 11.dp
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(cornerRadius))
            .background(containerColor),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = contentDescription,
            tint = iconTint,
            modifier = Modifier.size(iconSize)
        )
    }
}

@Composable
fun StatusPill(
    text: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(containerColor)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp),
            color = contentColor,
            maxLines = 1
        )
    }
}

@Composable
fun LinearProgressTrack(
    progress: Float,
    trackColor: Color,
    fillColor: Color,
    modifier: Modifier = Modifier,
    height: Dp = 6.dp
) {
    val clamped = progress.coerceIn(0f, 1f)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(50))
            .background(trackColor)
    ) {
        if (clamped > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(clamped)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(50))
                    .background(fillColor)
            )
        }
    }
}

@Composable
fun SectionHeaderRow(
    title: String,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null
) {
    val palette = StaySuiteTheme.palette
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = palette.inkPrimary,
            modifier = Modifier.weight(1f)
        )
        if (trailing != null) {
            trailing()
        }
    }
}

@Composable
fun <T> FilterChipRow(
    items: List<T>,
    selectedItem: T,
    labelProvider: (T) -> String,
    onItemSelected: (T) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = StaySuiteTheme.palette
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items.forEach { item ->
            val selected = item == selectedItem
            Surface(
                onClick = { onItemSelected(item) },
                shape = RoundedCornerShape(10.dp),
                color = if (selected) palette.chipSelected else palette.surface,
                border = if (selected) null else BorderStroke(1.dp, palette.surfaceBorder)
            ) {
                Text(
                    text = labelProvider(item),
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontSize = 12.sp,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                    ),
                    color = if (selected) Color.White else palette.inkPrimary,
                    modifier = Modifier.padding(horizontal = 13.dp, vertical = 7.dp)
                )
            }
        }
    }
}

@Composable
fun GroupedCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 16.dp,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    val palette = StaySuiteTheme.palette
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(cornerRadius),
        color = palette.surface,
        border = BorderStroke(1.dp, palette.surfaceBorder)
    ) {
        Column(
            modifier = Modifier.padding(contentPadding),
            content = content
        )
    }
}

@Composable
fun StaySuiteDivider(
    modifier: Modifier = Modifier
) {
    HorizontalDivider(
        modifier = modifier,
        thickness = 1.dp,
        color = StaySuiteTheme.palette.divider
    )
}

@Composable
fun StaySuiteBottomNavBar(
    selectedTab: StaySuiteTab,
    onTabSelected: (StaySuiteTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = StaySuiteTheme.palette
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = palette.surface
    ) {
        Column {
            HorizontalDivider(thickness = 1.dp, color = palette.divider)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                StaySuiteTab.entries.forEach { tab ->
                    val isSelected = tab == selectedTab
                    val iconRes = when (tab) {
                        StaySuiteTab.Overview -> R.drawable.ic_ss_home
                        StaySuiteTab.Bookings -> R.drawable.ic_ss_calendar
                        StaySuiteTab.Attendance -> R.drawable.ic_ss_people
                        StaySuiteTab.Expenses -> R.drawable.ic_ss_wallet
                    }
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(
                                role = Role.Tab,
                                onClick = { onTabSelected(tab) }
                            )
                            .padding(vertical = 2.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .width(54.dp)
                                .height(30.dp)
                                .clip(RoundedCornerShape(50))
                                .background(if (isSelected) palette.accentSoft else Color.Transparent),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                painter = painterResource(iconRes),
                                contentDescription = tab.label,
                                tint = if (isSelected) palette.accent else palette.inkSecondary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = if (isSelected) palette.accent else palette.inkSecondary,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SwitchPropertySheetContent(
    state: PropertySwitcherUiState,
    modifier: Modifier = Modifier,
    onSelectProperty: (String?) -> Unit = {},
    onAddPropertyClick: () -> Unit = {},
    onDismiss: () -> Unit = {}
) {
    val palette = StaySuiteTheme.palette
    val allSelected = state.selectedPropertyId == null

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        color = palette.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Switch property",
                        style = MaterialTheme.typography.headlineSmall,
                        color = palette.inkPrimary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Choose which property's data to view.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.inkSecondary
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(palette.sageSoft)
                        .clickable(onClick = onDismiss),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_ss_close),
                        contentDescription = "Close",
                        tint = palette.inkPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Surface(
                onClick = { onSelectProperty(null) },
                shape = RoundedCornerShape(14.dp),
                color = if (allSelected) palette.amberSoft else palette.surface,
                border = BorderStroke(
                    1.dp,
                    if (allSelected) palette.amberSoft else palette.surfaceBorder
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconBadge(
                        iconRes = R.drawable.ic_ss_building,
                        contentDescription = null,
                        containerColor = palette.accentSoft,
                        iconTint = palette.accent,
                        size = 40.dp,
                        iconSize = 20.dp,
                        cornerRadius = 11.dp
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "All properties",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = palette.inkPrimary
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Combined view · ${state.totalRooms} rooms",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.inkSecondary
                        )
                    }
                    PropertyRadioIndicator(selected = allSelected)
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = "INDIVIDUAL PROPERTIES",
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp),
                color = palette.inkSecondary
            )

            Spacer(modifier = Modifier.height(10.dp))

            GroupedCard(cornerRadius = 14.dp) {
                state.properties.forEachIndexed { index, property ->
                    val isSelected = state.selectedPropertyId == property.id
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectProperty(property.id) }
                            .padding(horizontal = 12.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconBadge(
                            iconRes = R.drawable.ic_ss_building,
                            contentDescription = null,
                            containerColor = palette.sageSoft,
                            iconTint = palette.sageInk,
                            size = 40.dp,
                            iconSize = 20.dp,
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
                                text = "${property.roomsCount} rooms",
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.inkSecondary
                            )
                        }
                        PropertyRadioIndicator(selected = isSelected)
                    }
                    if (index < state.properties.lastIndex) {
                        StaySuiteDivider(modifier = Modifier.padding(start = 64.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Surface(
                onClick = onAddPropertyClick,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = palette.accent
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_ss_plus),
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Add property",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp
                        ),
                        color = Color.White
                    )
                }
            }
        }
    }
}

@Composable
private fun PropertyRadioIndicator(
    selected: Boolean,
    modifier: Modifier = Modifier
) {
    val palette = StaySuiteTheme.palette
    if (selected) {
        Box(
            modifier = modifier
                .size(22.dp)
                .clip(CircleShape)
                .background(palette.sageProgress),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_ss_check),
                contentDescription = "Selected",
                tint = Color.White,
                modifier = Modifier.size(13.dp)
            )
        }
    } else {
        Box(
            modifier = modifier
                .size(22.dp)
                .clip(CircleShape)
                .border(1.5.dp, palette.surfaceBorder, CircleShape)
        )
    }
}

@Preview(showBackground = true, widthDp = 390, name = "Shared Components")
@Composable
fun StaySuiteComponentsPreview() {
    StaySuiteDesignTheme {
        Column(
            modifier = Modifier
                .background(StaySuiteTheme.palette.canvas)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            PropertySwitcherBar(state = StaySuiteSampleData.switcherState)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PrimaryActionPillButton(
                    label = "New",
                    iconRes = R.drawable.ic_ss_plus
                )
                StatusPill(
                    text = "Arriving",
                    containerColor = StaySuiteTheme.palette.amberSoft,
                    contentColor = StaySuiteTheme.palette.amberInk
                )
                StatusPill(
                    text = "On time",
                    containerColor = StaySuiteTheme.palette.sageSoft,
                    contentColor = StaySuiteTheme.palette.sageInk
                )
            }
            StaySuiteBottomNavBar(
                selectedTab = StaySuiteTab.Overview,
                onTabSelected = {}
            )
        }
    }
}
