package com.example.stysuit.ui.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.stysuit.R

@Composable
fun ExpensesScreen(
    switcherState: PropertySwitcherUiState,
    state: ExpensesUiState,
    modifier: Modifier = Modifier,
    onSwitchPropertyClick: () -> Unit = {},
    onAddExpenseClick: () -> Unit = {},
    onMonthClick: () -> Unit = {},
    onAllExpensesClick: () -> Unit = {},
    onFilterSelected: (ExpenseFilter) -> Unit = {},
    onExpenseClick: (ExpenseItem) -> Unit = {}
) {
    val palette = StaySuiteTheme.palette
    val scrollState = rememberScrollState()

    val filteredExpenses = state.recentExpenses.filter { expense ->
        when (state.selectedFilter) {
            ExpenseFilter.All -> true
            ExpenseFilter.Paid -> expense.status == ExpenseStatus.Paid
            ExpenseFilter.Pending -> expense.status == ExpenseStatus.Pending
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
            title = "Expenses",
            subtitle = "Monitor spend and track receipts",
            trailing = {
                PrimaryActionPillButton(
                    label = "Add",
                    iconRes = R.drawable.ic_ss_plus,
                    onClick = onAddExpenseClick
                )
            }
        )

        Spacer(modifier = Modifier.height(12.dp))

        TotalSpendCard(
            shortMonthLabel = state.shortMonthLabel,
            totalSpendFormatted = state.totalSpendFormatted,
            budgetFormatted = state.budgetFormatted,
            usedPercent = state.usedPercent,
            remainingFormatted = state.remainingFormatted,
            onMonthClick = onMonthClick
        )

        Spacer(modifier = Modifier.height(12.dp))

        GroupedCard(contentPadding = PaddingValues(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Spend by category",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    ),
                    color = palette.inkPrimary,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = state.monthLabel,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.inkSecondary
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            state.categories.forEachIndexed { index, category ->
                val barColor = when (category.icon) {
                    ExpenseCategoryIcon.Supplies -> palette.accent
                    ExpenseCategoryIcon.Utilities -> palette.sageProgress
                    ExpenseCategoryIcon.Maintenance -> palette.maintenanceBar
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = category.name,
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.inkSecondary,
                        modifier = Modifier.width(88.dp)
                    )
                    LinearProgressTrack(
                        progress = category.percent / 100f,
                        trackColor = palette.sageSoft,
                        fillColor = barColor,
                        height = 6.dp,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "${category.percent}%",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        ),
                        color = palette.inkPrimary,
                        textAlign = TextAlign.End,
                        modifier = Modifier.width(34.dp)
                    )
                }
                if (index < state.categories.lastIndex) {
                    Spacer(modifier = Modifier.height(10.dp))
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        SectionHeaderRow(
            title = "Recent expenses",
            trailing = {
                Row(
                    modifier = Modifier
                        .clickable(onClick = onAllExpensesClick)
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_ss_arrow_right),
                        contentDescription = null,
                        tint = palette.accent,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "All expenses",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp
                        ),
                        color = palette.accent
                    )
                }
            }
        )

        Spacer(modifier = Modifier.height(10.dp))

        FilterChipRow(
            items = ExpenseFilter.entries,
            selectedItem = state.selectedFilter,
            labelProvider = { it.label },
            onItemSelected = onFilterSelected
        )

        Spacer(modifier = Modifier.height(12.dp))

        GroupedCard {
            if (filteredExpenses.isEmpty()) {
                Text(
                    text = "No matching expenses",
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.inkSecondary,
                    modifier = Modifier.padding(16.dp)
                )
            } else {
                filteredExpenses.forEachIndexed { index, expense ->
                    ExpenseRow(
                        item = expense,
                        onClick = { onExpenseClick(expense) }
                    )
                    if (index < filteredExpenses.lastIndex) {
                        StaySuiteDivider(modifier = Modifier.padding(horizontal = 14.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun TotalSpendCard(
    shortMonthLabel: String,
    totalSpendFormatted: String,
    budgetFormatted: String,
    usedPercent: Int,
    remainingFormatted: String,
    onMonthClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = StaySuiteTheme.palette
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = palette.heroDark
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 15.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "TOTAL SPEND",
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.9.sp),
                    color = palette.heroDarkMuted,
                    modifier = Modifier.weight(1f)
                )
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(palette.heroDarkChip)
                        .clickable(onClick = onMonthClick)
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = shortMonthLabel,
                        style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp),
                        color = palette.heroDarkOn
                    )
                    Icon(
                        painter = painterResource(R.drawable.ic_ss_chevron_down),
                        contentDescription = "Select month",
                        tint = palette.heroDarkOn,
                        modifier = Modifier.size(13.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = totalSpendFormatted,
                style = MaterialTheme.typography.displaySmall.copy(fontSize = 36.sp),
                color = palette.heroDarkOn
            )

            Spacer(modifier = Modifier.height(3.dp))

            Text(
                text = budgetFormatted,
                style = MaterialTheme.typography.bodyMedium,
                color = palette.heroDarkMuted
            )

            Spacer(modifier = Modifier.height(14.dp))

            LinearProgressTrack(
                progress = usedPercent / 100f,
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
                    text = "$usedPercent% used",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.heroDarkMuted
                )
                Text(
                    text = remainingFormatted,
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                    color = palette.heroDarkOn
                )
            }
        }
    }
}

@Composable
private fun ExpenseRow(
    item: ExpenseItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = StaySuiteTheme.palette
    val iconRes = when (item.categoryIcon) {
        ExpenseCategoryIcon.Supplies -> R.drawable.ic_ss_receipt
        ExpenseCategoryIcon.Utilities -> R.drawable.ic_ss_bolt
        ExpenseCategoryIcon.Maintenance -> R.drawable.ic_ss_wrench
    }
    val badgeBg: Color
    val badgeTint: Color
    val statusColor: Color

    if (item.status == ExpenseStatus.Pending) {
        badgeBg = palette.amberSoft
        badgeTint = palette.amberInk
        statusColor = palette.amberInk
    } else {
        badgeBg = palette.sageSoft
        badgeTint = palette.sageInk
        statusColor = palette.inkSecondary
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
                text = item.title,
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
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = item.amountFormatted,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                ),
                color = palette.inkPrimary
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = item.status.label,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontSize = 11.sp,
                    fontWeight = if (item.status == ExpenseStatus.Pending) FontWeight.SemiBold else FontWeight.Normal
                ),
                color = statusColor
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
fun ExpensesScreenPreview() {
    StaySuiteDesignTheme {
        Column(modifier = Modifier.fillMaxSize()) {
            ExpensesScreen(
                switcherState = StaySuiteSampleData.switcherState,
                state = StaySuiteSampleData.expensesState,
                modifier = Modifier.weight(1f)
            )
            StaySuiteBottomNavBar(
                selectedTab = StaySuiteTab.Expenses,
                onTabSelected = {}
            )
        }
    }
}
