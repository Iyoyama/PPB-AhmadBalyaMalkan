package com.example.task14_moneytracker.ui.screens

import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.task14_moneytracker.database.MoneyTrackerDbHelper
import com.example.task14_moneytracker.model.MoneyTransaction
import com.example.task14_moneytracker.ui.components.BalanceCard
import com.example.task14_moneytracker.ui.components.HeaderDashboard
import com.example.task14_moneytracker.ui.components.SummaryCard
import com.example.task14_moneytracker.ui.components.TransactionTile
import com.example.task14_moneytracker.ui.theme.ExpenseRed
import com.example.task14_moneytracker.ui.theme.ExpenseRedBg
import com.example.task14_moneytracker.ui.theme.ExpenseRedBgDark
import com.example.task14_moneytracker.ui.theme.IncomeGreen
import com.example.task14_moneytracker.ui.theme.IncomeGreenBg
import com.example.task14_moneytracker.ui.theme.IncomeGreenBgDark
import com.example.task14_moneytracker.ui.theme.Task14MoneyTrackerTheme
import com.example.task14_moneytracker.utils.calculateBalance
import com.example.task14_moneytracker.utils.calculateTotalExpense
import com.example.task14_moneytracker.utils.calculateTotalIncome

@Composable
fun DashboardScreen(
    transactions: List<MoneyTransaction>,
    totalIncome: Double,
    totalExpense: Double,
    balance: Double,
    onAddTransaction: () -> Unit,
    onSeeAllTransactions: () -> Unit,
    onEditTransaction: (MoneyTransaction) -> Unit,
    onDeleteTransaction: (MoneyTransaction) -> Unit,
    contentPadding: PaddingValues = PaddingValues(0.dp)
) {
    val isDark = isSystemInDarkTheme()
    val incomeCount = transactions.count { it.isIncome }
    val expenseCount = transactions.count { !it.isIncome }
    val recentTransactions = transactions.take(5)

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
                greeting = "Halo, Mahasiswa! 👋",
                subtitle = "Kelola keuanganmu dengan lebih baik",
                badgeText = "Des 2026"
            )
        }

        item {
            Spacer(modifier = Modifier.height(4.dp))
            BalanceCard(
                balance = balance,
                transactionCount = transactions.size
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SummaryCard(
                    title = "Pemasukan",
                    amount = totalIncome,
                    icon = Icons.Filled.ArrowUpward,
                    accentColor = IncomeGreen,
                    backgroundColor = if (isDark) IncomeGreenBgDark else IncomeGreenBg,
                    subtitle = "$incomeCount transaksi",
                    modifier = Modifier.weight(1f)
                )
                SummaryCard(
                    title = "Pengeluaran",
                    amount = totalExpense,
                    icon = Icons.Filled.ArrowDownward,
                    accentColor = ExpenseRed,
                    backgroundColor = if (isDark) ExpenseRedBgDark else ExpenseRedBg,
                    subtitle = "$expenseCount transaksi",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Transaksi Terbaru",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                TextButton(onClick = onSeeAllTransactions) {
                    Text("Lihat Semua")
                }
            }
        }

        if (recentTransactions.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ReceiptLong,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Belum ada transaksi",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Tekan tombol + untuk mencatat pemasukan atau pengeluaran",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            items(recentTransactions, key = { it.id }) { item ->
                TransactionTile(
                    transaction = item,
                    onEdit = { onEditTransaction(item) },
                    onDelete = { onDeleteTransaction(item) }
                )
            }
        }

        item {
            Spacer(modifier = Modifier.height(4.dp))
            OutlinedButton(
                onClick = onAddTransaction,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Tambah Transaksi Baru")
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun DashboardScreenPreview() {
    val sample = MoneyTrackerDbHelper.initialSeedTransactions()
        .mapIndexed { index, item -> item.copy(id = index + 1L) }
    Task14MoneyTrackerTheme {
        DashboardScreen(
            transactions = sample,
            totalIncome = calculateTotalIncome(sample),
            totalExpense = calculateTotalExpense(sample),
            balance = calculateBalance(sample),
            onAddTransaction = {},
            onSeeAllTransactions = {},
            onEditTransaction = {},
            onDeleteTransaction = {}
        )
    }
}
