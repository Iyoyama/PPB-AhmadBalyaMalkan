package com.example.task14_moneytracker.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.task14_moneytracker.database.MoneyTrackerDbHelper
import com.example.task14_moneytracker.model.MoneyTransaction
import com.example.task14_moneytracker.model.TransactionType
import com.example.task14_moneytracker.ui.components.HeaderDashboard
import com.example.task14_moneytracker.ui.components.SummaryCard
import com.example.task14_moneytracker.ui.theme.ChartPalette
import com.example.task14_moneytracker.ui.theme.ExpenseRed
import com.example.task14_moneytracker.ui.theme.ExpenseRedBg
import com.example.task14_moneytracker.ui.theme.ExpenseRedBgDark
import com.example.task14_moneytracker.ui.theme.IncomeGreen
import com.example.task14_moneytracker.ui.theme.IncomeGreenBg
import com.example.task14_moneytracker.ui.theme.IncomeGreenBgDark
import com.example.task14_moneytracker.ui.theme.PrimaryBlue
import com.example.task14_moneytracker.ui.theme.Task14MoneyTrackerTheme
import com.example.task14_moneytracker.utils.calculateTotalExpense
import com.example.task14_moneytracker.utils.calculateTotalIncome
import com.example.task14_moneytracker.utils.currentYearMonth
import com.example.task14_moneytracker.utils.formatMonthYear
import com.example.task14_moneytracker.utils.formatRupiah
import com.example.task14_moneytracker.utils.parseYearMonth
import kotlin.math.roundToInt

private enum class AnalyticsPeriod(val label: String) {
    MONTH("Bulan"),
    YEAR("Tahun"),
    ALL("Semua")
}

private data class CategorySlice(
    val category: String,
    val amount: Double,
    val color: Color
)

@Composable
fun AnalyticsScreen(
    transactions: List<MoneyTransaction>,
    contentPadding: PaddingValues = PaddingValues(0.dp)
) {
    val isDark = isSystemInDarkTheme()
    val initialPeriodAnchor = remember(transactions.firstOrNull()?.date) {
        transactions.firstOrNull()?.date?.let(::parseYearMonth) ?: currentYearMonth()
    }

    var period by remember { mutableStateOf(AnalyticsPeriod.MONTH) }
    var selectedYear by remember(initialPeriodAnchor) { mutableIntStateOf(initialPeriodAnchor.first) }
    var selectedMonth by remember(initialPeriodAnchor) { mutableIntStateOf(initialPeriodAnchor.second) }

    val filteredTransactions = remember(transactions, period, selectedYear, selectedMonth) {
        transactions.filter { item ->
            val ym = parseYearMonth(item.date)
            when (period) {
                AnalyticsPeriod.ALL -> true
                AnalyticsPeriod.YEAR -> ym?.first == selectedYear
                AnalyticsPeriod.MONTH -> ym?.first == selectedYear && ym.second == selectedMonth
            }
        }
    }

    val income = remember(filteredTransactions) { calculateTotalIncome(filteredTransactions) }
    val expense = remember(filteredTransactions) { calculateTotalExpense(filteredTransactions) }
    val periodBalance = income - expense

    val categorySlices = remember(filteredTransactions) {
        val grouped = linkedMapOf<String, Double>()
        filteredTransactions
            .filter { it.type == TransactionType.EXPENSE }
            .forEach { item ->
                grouped[item.category] = (grouped[item.category] ?: 0.0) + item.amount
            }
        grouped.entries
            .sortedByDescending { it.value }
            .mapIndexed { index, entry ->
                CategorySlice(
                    category = entry.key,
                    amount = entry.value,
                    color = ChartPalette[index % ChartPalette.size]
                )
            }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = contentPadding.calculateTopPadding() + 16.dp,
            bottom = contentPadding.calculateBottomPadding() + 88.dp
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            HeaderDashboard(
                greeting = "Analitik Keuangan",
                subtitle = "Ringkasan pemasukan, pengeluaran & distribusi kategori",
                badgeText = period.label
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AnalyticsPeriod.entries.forEach { option ->
                    FilterChip(
                        selected = period == option,
                        onClick = { period = option },
                        label = {
                            Text(
                                text = option.label,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                        ),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        if (period != AnalyticsPeriod.ALL) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = {
                                if (period == AnalyticsPeriod.YEAR) {
                                    selectedYear -= 1
                                } else {
                                    if (selectedMonth == 1) {
                                        selectedMonth = 12
                                        selectedYear -= 1
                                    } else {
                                        selectedMonth -= 1
                                    }
                                }
                            }
                        ) {
                            Icon(Icons.Filled.ChevronLeft, contentDescription = "Periode Sebelumnya")
                        }

                        Text(
                            text = if (period == AnalyticsPeriod.YEAR) {
                                selectedYear.toString()
                            } else {
                                formatMonthYear(selectedYear, selectedMonth)
                            },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )

                        IconButton(
                            onClick = {
                                if (period == AnalyticsPeriod.YEAR) {
                                    selectedYear += 1
                                } else {
                                    if (selectedMonth == 12) {
                                        selectedMonth = 1
                                        selectedYear += 1
                                    } else {
                                        selectedMonth += 1
                                    }
                                }
                            }
                        ) {
                            Icon(Icons.Filled.ChevronRight, contentDescription = "Periode Berikutnya")
                        }
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SummaryCard(
                    title = "Pemasukan",
                    amount = income,
                    icon = Icons.Filled.ArrowUpward,
                    accentColor = IncomeGreen,
                    backgroundColor = if (isDark) IncomeGreenBgDark else IncomeGreenBg,
                    subtitle = "${filteredTransactions.count { it.isIncome }} transaksi",
                    modifier = Modifier.weight(1f)
                )
                SummaryCard(
                    title = "Pengeluaran",
                    amount = expense,
                    icon = Icons.Filled.ArrowDownward,
                    accentColor = ExpenseRed,
                    backgroundColor = if (isDark) ExpenseRedBgDark else ExpenseRedBg,
                    subtitle = "${filteredTransactions.count { !it.isIncome }} transaksi",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Ringkasan Saldo Periode",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AccountBalanceWallet,
                            contentDescription = null,
                            tint = PrimaryBlue
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Selisih Bersih",
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = formatRupiah(periodBalance),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (periodBalance >= 0) PrimaryBlue else ExpenseRed
                        )
                    }
                }
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = "Pengeluaran per Kategori",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    if (expense <= 0.0 || categorySlices.isEmpty()) {
                        Text(
                            text = "Belum ada pengeluaran pada periode ini.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 24.dp)
                        )
                    } else {
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            DonutChart(
                                slices = categorySlices,
                                totalExpense = expense
                            )
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        categorySlices.forEach { slice ->
                            val percentage = ((slice.amount / expense) * 100.0).roundToInt()
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(12.dp)
                                        .clip(CircleShape)
                                        .background(slice.color)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = slice.category,
                                    style = MaterialTheme.typography.bodyLarge,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = "$percentage%",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = formatRupiah(slice.amount),
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DonutChart(
    slices: List<CategorySlice>,
    totalExpense: Double
) {
    Box(
        modifier = Modifier.size(190.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokePx = 30.dp.toPx()
            val inset = strokePx / 2f
            val arcSize = Size(size.width - strokePx, size.height - strokePx)
            val gapDegrees = if (slices.size > 1) 2.5f else 0f

            var startAngle = -90f
            slices.forEach { slice ->
                val rawSweep = ((slice.amount / totalExpense) * 360.0).toFloat()
                val drawSweep = (rawSweep - gapDegrees).coerceAtLeast(1f)
                drawArc(
                    color = slice.color,
                    startAngle = startAngle,
                    sweepAngle = drawSweep,
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = arcSize,
                    style = Stroke(width = strokePx, cap = StrokeCap.Butt)
                )
                startAngle += rawSweep
            }
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "Total",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = formatRupiah(totalExpense),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun AnalyticsScreenPreview() {
    val sample = MoneyTrackerDbHelper.initialSeedTransactions()
        .mapIndexed { index, item -> item.copy(id = index + 1L) }
    Task14MoneyTrackerTheme {
        AnalyticsScreen(transactions = sample)
    }
}
