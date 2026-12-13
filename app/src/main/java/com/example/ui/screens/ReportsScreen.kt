package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.CompareArrows
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ReportPeriod
import com.example.domain.PeriodComparisonReport
import com.example.domain.formatCurrency
import com.example.export.ExportFormat
import com.example.export.ReportExporter
import com.example.ui.components.ExpenseDistributionDonutCard
import com.example.ui.components.IncomeSourceDistributionCard
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalHisoraColors
import com.example.ui.viewmodel.HisoraAppData
import java.util.Calendar
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ReportsScreen(
    appData: HisoraAppData,
    reportPeriod: ReportPeriod,
    anchorMillis: Long,
    comparisonOffset: Int,
    comparisonReport: PeriodComparisonReport?,
    onSelectPeriod: (ReportPeriod) -> Unit,
    onSetAnchorMillis: (Long) -> Unit,
    onSetComparisonOffset: (Int) -> Unit,
    onNotify: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val currencySymbol = appData.profile?.currencySymbol ?: "$"
    val semantic = LocalHisoraColors.current

    var pendingExportFormat by remember { mutableStateOf<ExportFormat?>(null) }

    val saveFileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("*/*")
    ) { uri ->
        val format = pendingExportFormat
        val currentMetrics = comparisonReport?.current
        if (uri != null && format != null && currentMetrics != null) {
            try {
                val bytes = ReportExporter.generateBytes(
                    format = format,
                    title = "${reportPeriod.label} Financial Report",
                    currencySymbol = currencySymbol,
                    metrics = currentMetrics
                )
                ReportExporter.writeToUri(context, uri, bytes)
                onNotify("Saved ${format.label} report.")
            } catch (e: Exception) {
                onNotify("Export failed: ${e.localizedMessage ?: "Unknown error"}")
            }
        }
        pendingExportFormat = null
    }

    fun stepPeriod(delta: Int) {
        val cal = Calendar.getInstance().apply { timeInMillis = anchorMillis }
        when (reportPeriod) {
            ReportPeriod.DAILY -> cal.add(Calendar.DAY_OF_YEAR, delta)
            ReportPeriod.WEEKLY -> cal.add(Calendar.WEEK_OF_YEAR, delta)
            ReportPeriod.MONTHLY -> cal.add(Calendar.MONTH, delta)
            ReportPeriod.YEARLY -> cal.add(Calendar.YEAR, delta)
        }
        onSetAnchorMillis(cal.timeInMillis)
    }

    fun shareReport(format: ExportFormat) {
        val currentMetrics = comparisonReport?.current ?: return
        try {
            val bytes = ReportExporter.generateBytes(
                format = format,
                title = "${reportPeriod.label} Financial Report",
                currencySymbol = currencySymbol,
                metrics = currentMetrics
            )
            val safeLabel = currentMetrics.label.replace(Regex("[^a-zA-Z0-9_-]"), "_")
            val fileName = "hisora_${reportPeriod.name.lowercase()}_$safeLabel.${format.extension}"
            val uri = ReportExporter.writeToCacheForShare(context, fileName, bytes)
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = format.mimeType
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "Hisora ${reportPeriod.label} Report - ${currentMetrics.label}")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(intent, "Share ${format.label} Report"))
        } catch (e: Exception) {
            onNotify("Share failed: ${e.localizedMessage ?: "Unknown error"}")
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                ReportPeriod.entries.forEachIndexed { idx, period ->
                    SegmentedButton(
                        selected = reportPeriod == period,
                        onClick = { onSelectPeriod(period) },
                        shape = SegmentedButtonDefaults.itemShape(idx, ReportPeriod.entries.size),
                        modifier = Modifier.testTag("report_period_${period.name.lowercase()}")
                    ) {
                        Text(period.label, maxLines = 1)
                    }
                }
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(onClick = { stepPeriod(-1) }) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Previous period")
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = comparisonReport?.current?.label ?: "Current Period",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "vs ${comparisonReport?.previous?.label ?: "Previous"}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = { stepPeriod(1) }) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Next period")
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.AutoMirrored.Filled.CompareArrows, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text("Compare:", style = MaterialTheme.typography.labelLarge)
                FilterChip(
                    selected = comparisonOffset == -1,
                    onClick = { onSetComparisonOffset(-1) },
                    label = { Text("Prev Period") }
                )
                FilterChip(
                    selected = comparisonOffset == -2,
                    onClick = { onSetComparisonOffset(-2) },
                    label = { Text("2 Ago") }
                )
                if (reportPeriod == ReportPeriod.MONTHLY) {
                    FilterChip(
                        selected = comparisonOffset == -12,
                        onClick = { onSetComparisonOffset(-12) },
                        label = { Text("Last Year") }
                    )
                }
            }
        }

        if (comparisonReport != null) {
            item {
                val cur = comparisonReport.current
                val prev = comparisonReport.previous
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("Period Comparison (${cur.transactionCount} entries)", style = MaterialTheme.typography.titleMedium)

                        ComparisonMetricRow(
                            label = "Total Income",
                            currentValue = cur.totalIncome,
                            previousValue = prev.totalIncome,
                            delta = comparisonReport.incomeDelta,
                            deltaPercent = comparisonReport.incomeDeltaPercent,
                            currencySymbol = currencySymbol,
                            positiveIsGood = true,
                            accentColor = semantic.income
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                        ComparisonMetricRow(
                            label = "Total Expenses",
                            currentValue = cur.totalExpenses,
                            previousValue = prev.totalExpenses,
                            delta = comparisonReport.expenseDelta,
                            deltaPercent = comparisonReport.expenseDeltaPercent,
                            currencySymbol = currencySymbol,
                            positiveIsGood = false,
                            accentColor = semantic.expense
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                        ComparisonMetricRow(
                            label = "Net Savings",
                            currentValue = cur.netSavings,
                            previousValue = prev.netSavings,
                            delta = comparisonReport.savingsDelta,
                            deltaPercent = null,
                            currencySymbol = currencySymbol,
                            positiveIsGood = true,
                            accentColor = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("Export Financial Report", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = "Save directly to your device or share your ${reportPeriod.label.lowercase()} summary and transaction ledger.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        ExportFormat.entries.forEach { format ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Button(
                                    onClick = {
                                        val safeLabel = comparisonReport.current.label.replace(Regex("[^a-zA-Z0-9_-]"), "_")
                                        pendingExportFormat = format
                                        saveFileLauncher.launch("hisora_${reportPeriod.name.lowercase()}_$safeLabel.${format.extension}")
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("export_${format.name.lowercase()}_button")
                                ) {
                                    Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Save ${format.label}")
                                }
                                OutlinedButton(
                                    onClick = { shareReport(format) },
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Icon(Icons.Default.Share, contentDescription = "Share ${format.label}", modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Share")
                                }
                            }
                        }
                    }
                }
            }

            item {
                ExpenseDistributionDonutCard(
                    slices = comparisonReport.current.expenseDistribution,
                    totalExpenses = comparisonReport.current.totalExpenses,
                    currencySymbol = currencySymbol
                )
            }

            item {
                IncomeSourceDistributionCard(
                    slices = comparisonReport.current.incomeDistribution,
                    totalIncome = comparisonReport.current.totalIncome,
                    currencySymbol = currencySymbol
                )
            }
        }

        item { Spacer(modifier = Modifier.height(72.dp)) }
    }
}

@Composable
private fun ComparisonMetricRow(
    label: String,
    currentValue: Double,
    previousValue: Double,
    delta: Double,
    deltaPercent: Double?,
    currencySymbol: String,
    positiveIsGood: Boolean,
    accentColor: Color
) {
    val semantic = LocalHisoraColors.current
    val isGood = if (positiveIsGood) delta >= 0 else delta <= 0
    val deltaColor = if (delta == 0.0) MaterialTheme.colorScheme.onSurfaceVariant else if (isGood) semantic.income else semantic.expense
    val pctSuffix = deltaPercent?.let { " (${if (it > 0) "+" else ""}${String.format(Locale.US, "%.1f", it)}%)" } ?: ""

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(label, style = MaterialTheme.typography.titleSmall)
            Text(
                text = "Prev: ${formatCurrency(previousValue, currencySymbol)}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = formatCurrency(currentValue, currencySymbol),
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = accentColor
            )
            Text(
                text = "${formatCurrency(delta, currencySymbol, showPlusSign = true)}$pctSuffix",
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 11.5.sp,
                color = deltaColor
            )
        }
    }
}
