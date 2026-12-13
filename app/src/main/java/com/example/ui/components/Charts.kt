package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.DailySummaryPoint
import com.example.domain.DistributionSlice
import com.example.domain.MonthlyComparisonPoint
import com.example.domain.formatCompactCurrency
import com.example.domain.formatCurrency
import com.example.ui.theme.ChartColorsPalette
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalHisoraColors
import java.util.Locale

@Composable
fun ExpenseDistributionDonutCard(
    slices: List<DistributionSlice>,
    totalExpenses: Double,
    currencySymbol: String,
    modifier: Modifier = Modifier
) {
    val animProgress by animateFloatAsState(
        targetValue = 1f,
        animationSpec = tween(durationMillis = 650),
        label = "donut_anim"
    )
    val trackColor = MaterialTheme.colorScheme.surfaceVariant

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Expense Category Distribution",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "Spending amount and % share per category",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (slices.isEmpty() || totalExpenses <= 0.0) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No expense transactions recorded for this period.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    Box(
                        modifier = Modifier.size(138.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.size(132.dp)) {
                            val strokeWidth = 22.dp.toPx()
                            val diameter = size.minDimension - strokeWidth
                            val topLeft = Offset(strokeWidth / 2f, strokeWidth / 2f)
                            val arcSize = Size(diameter, diameter)

                            drawArc(
                                color = trackColor,
                                startAngle = 0f,
                                sweepAngle = 360f,
                                useCenter = false,
                                topLeft = topLeft,
                                size = arcSize,
                                style = Stroke(width = strokeWidth)
                            )

                            var startAngle = -90f
                            slices.forEachIndexed { idx, slice ->
                                val sweep = ((slice.percentage / 100.0) * 360.0).toFloat() * animProgress
                                val sliceColor = parseHexColor(
                                    slice.colorHex,
                                    ChartColorsPalette[idx % ChartColorsPalette.size]
                                )
                                if (sweep > 0.5f) {
                                    drawArc(
                                        color = sliceColor,
                                        startAngle = startAngle,
                                        sweepAngle = (sweep - 1.5f).coerceAtLeast(0.5f),
                                        useCenter = false,
                                        topLeft = topLeft,
                                        size = arcSize,
                                        style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
                                    )
                                }
                                startAngle += sweep
                            }
                        }

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "Spent",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = formatCompactCurrency(totalExpenses, currencySymbol),
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                        }
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        slices.take(6).forEachIndexed { idx, slice ->
                            val color = parseHexColor(
                                slice.colorHex,
                                ChartColorsPalette[idx % ChartColorsPalette.size]
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .clip(CircleShape)
                                            .background(color)
                                    )
                                    Text(
                                        text = slice.name,
                                        style = MaterialTheme.typography.bodySmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Text(
                                    text = "${String.format(Locale.US, "%.1f", slice.percentage)}%",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }

                // Detailed Category Percentage Table
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    slices.forEachIndexed { idx, slice ->
                        val color = parseHexColor(
                            slice.colorHex,
                            ChartColorsPalette[idx % ChartColorsPalette.size]
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = slice.name,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.weight(1.2f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            LinearProgressIndicator(
                                progress = { (slice.percentage / 100.0).toFloat().coerceIn(0f, 1f) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(4.dp)),
                                color = color,
                                trackColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = formatCurrency(slice.amount, currencySymbol),
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun IncomeSourceDistributionCard(
    slices: List<DistributionSlice>,
    totalIncome: Double,
    currencySymbol: String,
    modifier: Modifier = Modifier
) {
    val semantic = LocalHisoraColors.current

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column {
                Text(
                    text = "Income Source Distribution",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "Earnings breakdown by source",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (slices.isEmpty() || totalIncome <= 0.0) {
                Text(
                    text = "No income transactions recorded for this period.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 12.dp)
                )
            } else {
                slices.forEachIndexed { idx, slice ->
                    val color = parseHexColor(
                        slice.colorHex,
                        ChartColorsPalette[idx % ChartColorsPalette.size]
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = slice.name,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Medium
                                )
                                if (slice.isBaseEarnings) {
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = MaterialTheme.colorScheme.secondaryContainer
                                    ) {
                                        Text(
                                            text = "Base",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                            Text(
                                text = "${formatCurrency(slice.amount, currencySymbol)} (${String.format(Locale.US, "%.1f", slice.percentage)}%)",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 12.5.sp,
                                color = semantic.income,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        LinearProgressIndicator(
                            progress = { (slice.percentage / 100.0).toFloat().coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = color,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun DailyExpenseSummaryChartCard(
    dailySummaries: List<DailySummaryPoint>,
    currencySymbol: String,
    modifier: Modifier = Modifier
) {
    val semantic = LocalHisoraColors.current
    val maxExpense = dailySummaries.maxOfOrNull { it.expenseAmount } ?: 0.0
    val activeDays = dailySummaries.filter { it.expenseAmount > 0.0 }
    val avgDaily = if (activeDays.isNotEmpty()) activeDays.sumOf { it.expenseAmount } / activeDays.size else 0.0
    val peakDay = dailySummaries.maxByOrNull { it.expenseAmount }
    val gridColor = MaterialTheme.colorScheme.outlineVariant

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Daily Expense Summary", style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = if (peakDay != null && peakDay.expenseAmount > 0) {
                            "Peak: Day ${peakDay.dayOfMonth} (${formatCurrency(peakDay.expenseAmount, currencySymbol)})"
                        } else "Daily spending rhythm",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("Active-day avg", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    CurrencyAmountText(
                        amount = avgDaily,
                        currencySymbol = currencySymbol,
                        fontSize = 13.sp,
                        color = semantic.expense
                    )
                }
            }

            if (maxExpense <= 0.0) {
                Text(
                    text = "No daily expenses recorded this month.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 16.dp)
                )
            } else {
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp)
                ) {
                    val count = dailySummaries.size.coerceAtLeast(1)
                    val slotWidth = size.width / count
                    val barWidth = (slotWidth * 0.62f).coerceAtLeast(3f)

                    // Horizontal guide lines
                    listOf(0.25f, 0.5f, 0.75f, 1f).forEach { frac ->
                        val y = size.height * (1f - frac)
                        drawLine(
                            color = gridColor.copy(alpha = 0.55f),
                            start = Offset(0f, y),
                            end = Offset(size.width, y),
                            strokeWidth = 1f
                        )
                    }

                    dailySummaries.forEachIndexed { idx, point ->
                        val ratio = (point.expenseAmount / maxExpense).toFloat().coerceIn(0f, 1f)
                        val barHeight = (size.height * ratio).coerceAtLeast(if (point.expenseAmount > 0) 4f else 0f)
                        val x = idx * slotWidth + (slotWidth - barWidth) / 2f
                        val y = size.height - barHeight
                        if (barHeight > 0f) {
                            drawRoundRect(
                                color = semantic.expense,
                                topLeft = Offset(x, y),
                                size = Size(barWidth, barHeight),
                                cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    listOf(1, 8, 15, 22, dailySummaries.size).distinct().forEach { day ->
                        Text(
                            text = "D$day",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MonthlyIncomeVsExpenseChartCard(
    year: Int,
    monthlyPoints: List<MonthlyComparisonPoint>,
    currencySymbol: String,
    modifier: Modifier = Modifier
) {
    val semantic = LocalHisoraColors.current
    val maxVal = monthlyPoints.maxOfOrNull { maxOf(it.income, it.expenses) } ?: 0.0
    val gridColor = MaterialTheme.colorScheme.outlineVariant

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Monthly Income vs Expenses ($year)", style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "Annual cashflow comparison with net trend",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                LegendPill("Income", semantic.income)
                LegendPill("Expenses", semantic.expense)
                LegendPill("Net", semantic.goldAccent)
            }

            if (maxVal <= 0.0) {
                Text(
                    text = "No transactions recorded in $year yet.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 16.dp)
                )
            } else {
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(145.dp)
                ) {
                    val count = monthlyPoints.size.coerceAtLeast(1)
                    val groupW = size.width / count
                    val barW = (groupW * 0.28f).coerceAtLeast(4f)
                    val chartH = size.height - 8.dp.toPx()

                    listOf(0.25f, 0.5f, 0.75f, 1f).forEach { frac ->
                        val y = chartH * (1f - frac)
                        drawLine(
                            color = gridColor.copy(alpha = 0.55f),
                            start = Offset(0f, y),
                            end = Offset(size.width, y),
                            strokeWidth = 1f
                        )
                    }

                    val netPath = Path()
                    monthlyPoints.forEachIndexed { idx, pt ->
                        val incH = ((pt.income / maxVal) * chartH).toFloat().coerceAtLeast(if (pt.income > 0) 3f else 0f)
                        val expH = ((pt.expenses / maxVal) * chartH).toFloat().coerceAtLeast(if (pt.expenses > 0) 3f else 0f)
                        val center = idx * groupW + groupW / 2f

                        if (incH > 0f) {
                            drawRoundRect(
                                color = semantic.income,
                                topLeft = Offset(center - barW - 1.5f, chartH - incH),
                                size = Size(barW, incH),
                                cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
                            )
                        }
                        if (expH > 0f) {
                            drawRoundRect(
                                color = semantic.expense,
                                topLeft = Offset(center + 1.5f, chartH - expH),
                                size = Size(barW, expH),
                                cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
                            )
                        }

                        val netRatio = (pt.netSavings.coerceAtLeast(0.0) / maxVal).toFloat().coerceIn(0f, 1f)
                        val netY = chartH * (1f - netRatio)
                        if (idx == 0) netPath.moveTo(center, netY) else netPath.lineTo(center, netY)
                    }

                    drawPath(
                        path = netPath,
                        color = semantic.goldAccent,
                        style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    monthlyPoints.forEach { pt ->
                        Text(
                            text = pt.label.take(1),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                val yearInc = monthlyPoints.sumOf { it.income }
                val yearExp = monthlyPoints.sumOf { it.expenses }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "YTD Income: ${formatCompactCurrency(yearInc, currencySymbol)}",
                        style = MaterialTheme.typography.labelMedium,
                        color = semantic.income
                    )
                    Text(
                        text = "YTD Expenses: ${formatCompactCurrency(yearExp, currencySymbol)}",
                        style = MaterialTheme.typography.labelMedium,
                        color = semantic.expense
                    )
                }
            }
        }
    }
}

@Composable
private fun LegendPill(label: String, color: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
