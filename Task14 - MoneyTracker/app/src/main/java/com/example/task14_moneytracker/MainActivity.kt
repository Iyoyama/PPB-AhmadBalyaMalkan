package com.example.task14_moneytracker

import android.graphics.Color as AndroidColor
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.task14_moneytracker.database.MoneyTrackerDbHelper
import com.example.task14_moneytracker.model.MoneyTransaction
import com.example.task14_moneytracker.model.TransactionType
import com.example.task14_moneytracker.repository.SqliteTransactionRepository
import com.example.task14_moneytracker.ui.screens.AnalyticsScreen
import com.example.task14_moneytracker.ui.screens.DashboardScreen
import com.example.task14_moneytracker.ui.screens.ProfileScreen
import com.example.task14_moneytracker.ui.screens.TransactionFormScreen
import com.example.task14_moneytracker.ui.screens.TransactionsScreen
import com.example.task14_moneytracker.ui.theme.ExpenseRed
import com.example.task14_moneytracker.ui.theme.PrimaryBlue
import com.example.task14_moneytracker.ui.theme.PrimaryBlueContainer
import com.example.task14_moneytracker.ui.theme.Task14MoneyTrackerTheme
import com.example.task14_moneytracker.utils.calculateBalance
import com.example.task14_moneytracker.utils.calculateTotalExpense
import com.example.task14_moneytracker.utils.calculateTotalIncome
import com.example.task14_moneytracker.utils.formatRupiah
import com.example.task14_moneytracker.viewmodel.MoneyTrackerUiState
import com.example.task14_moneytracker.viewmodel.MoneyTrackerViewModel
import kotlinx.coroutines.launch

enum class MainTab(
    val label: String,
    val unselectedIcon: ImageVector,
    val selectedIcon: ImageVector
) {
    BERANDA("Beranda", Icons.Outlined.Home, Icons.Filled.Home),
    TRANSAKSI("Transaksi", Icons.AutoMirrored.Outlined.ReceiptLong, Icons.AutoMirrored.Filled.ReceiptLong),
    ANALITIK("Analitik", Icons.Outlined.BarChart, Icons.Filled.BarChart),
    PROFIL("Profil", Icons.Outlined.Person, Icons.Filled.Person)
}

class MainActivity : ComponentActivity() {

    private val repository by lazy {
        SqliteTransactionRepository(MoneyTrackerDbHelper(applicationContext))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT)
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced = false
        }

        setContent {
            Task14MoneyTrackerTheme {
                val viewModel: MoneyTrackerViewModel = viewModel(
                    factory = MoneyTrackerViewModel.factory(repository)
                )
                val uiState by viewModel.uiState.collectAsState()

                MoneyTrackerApp(
                    uiState = uiState,
                    onSaveTransaction = { existingId, title, type, category, amount, date, note, onSaved ->
                        viewModel.saveTransaction(
                            existingId = existingId,
                            title = title,
                            type = type,
                            category = category,
                            amount = amount,
                            date = date,
                            note = note,
                            onSaved = onSaved
                        )
                    },
                    onDeleteTransaction = viewModel::deleteTransaction,
                    onResetSampleData = viewModel::resetToSampleData,
                    onClearStatusMessage = viewModel::clearStatusMessage
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MoneyTrackerApp(
    uiState: MoneyTrackerUiState,
    onSaveTransaction: (
        existingId: Long,
        title: String,
        type: TransactionType,
        category: String,
        amount: Double,
        date: String,
        note: String,
        onSaved: () -> Unit
    ) -> Unit,
    onDeleteTransaction: (MoneyTransaction) -> Unit,
    onResetSampleData: () -> Unit,
    onClearStatusMessage: () -> Unit
) {
    var currentTab by rememberSaveable { mutableStateOf(MainTab.BERANDA) }
    var showFormScreen by rememberSaveable { mutableStateOf(false) }
    var editingTransactionId by rememberSaveable { mutableStateOf<Long?>(null) }
    var deleteCandidateId by rememberSaveable { mutableStateOf<Long?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(uiState.statusMessage) {
        val message = uiState.statusMessage
        if (!message.isNullOrBlank()) {
            snackbarHostState.showSnackbar(message)
            onClearStatusMessage()
        }
    }

    val editingTransaction = remember(editingTransactionId, uiState.transactions) {
        editingTransactionId?.let { id -> uiState.transactions.firstOrNull { it.id == id } }
    }
    val deleteCandidate = remember(deleteCandidateId, uiState.transactions) {
        deleteCandidateId?.let { id -> uiState.transactions.firstOrNull { it.id == id } }
    }

    if (deleteCandidate != null) {
        AlertDialog(
            onDismissRequest = { deleteCandidateId = null },
            title = { Text("Hapus Transaksi?") },
            text = {
                Text("Yakin ingin menghapus \"${deleteCandidate.title}\" (${formatRupiah(deleteCandidate.amount)})?")
            },
            dismissButton = {
                TextButton(onClick = { deleteCandidateId = null }) {
                    Text("Batal")
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val target = deleteCandidate
                        deleteCandidateId = null
                        onDeleteTransaction(target)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ExpenseRed)
                ) {
                    Text("Hapus")
                }
            }
        )
    }

    if (showFormScreen) {
        BackHandler {
            showFormScreen = false
            editingTransactionId = null
        }

        TransactionFormScreen(
            existingTransaction = editingTransaction,
            isSaving = uiState.isSaving,
            onNavigateBack = {
                showFormScreen = false
                editingTransactionId = null
            },
            onSave = { existingId, title, type, category, amount, date, note ->
                onSaveTransaction(existingId, title, type, category, amount, date, note) {
                    showFormScreen = false
                    editingTransactionId = null
                }
            }
        )
        return
    }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Money Tracker",
                        fontWeight = FontWeight.ExtraBold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { currentTab = MainTab.BERANDA }) {
                        Icon(
                            imageVector = Icons.Filled.AccountBalanceWallet,
                            contentDescription = "Beranda"
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            coroutineScope.launch {
                                snackbarHostState.showSnackbar(
                                    "Saldo saat ini ${formatRupiah(uiState.balance)} • ${uiState.transactions.size} transaksi"
                                )
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Notifications,
                            contentDescription = "Ringkasan Notifikasi"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = PrimaryBlue,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White,
                    actionIconContentColor = Color.White
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingTransactionId = null
                    showFormScreen = true
                },
                shape = CircleShape,
                containerColor = PrimaryBlue,
                contentColor = Color.White
            ) {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = "Tambah Transaksi"
                )
            }
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface
            ) {
                MainTab.entries.forEach { tab ->
                    val selected = currentTab == tab
                    NavigationBarItem(
                        selected = selected,
                        onClick = { currentTab = tab },
                        icon = {
                            Icon(
                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                contentDescription = tab.label
                            )
                        },
                        label = {
                            Text(
                                text = tab.label,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = PrimaryBlue,
                            selectedTextColor = PrimaryBlue,
                            indicatorColor = PrimaryBlueContainer,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        if (uiState.isLoading && uiState.transactions.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            val contentPadding = PaddingValues(
                top = innerPadding.calculateTopPadding(),
                bottom = innerPadding.calculateBottomPadding()
            )
            when (currentTab) {
                MainTab.BERANDA -> DashboardScreen(
                    transactions = uiState.transactions,
                    totalIncome = uiState.totalIncome,
                    totalExpense = uiState.totalExpense,
                    balance = uiState.balance,
                    onAddTransaction = {
                        editingTransactionId = null
                        showFormScreen = true
                    },
                    onSeeAllTransactions = { currentTab = MainTab.TRANSAKSI },
                    onEditTransaction = { item ->
                        editingTransactionId = item.id
                        showFormScreen = true
                    },
                    onDeleteTransaction = { item ->
                        deleteCandidateId = item.id
                    },
                    contentPadding = contentPadding
                )

                MainTab.TRANSAKSI -> TransactionsScreen(
                    transactions = uiState.transactions,
                    onEditTransaction = { item ->
                        editingTransactionId = item.id
                        showFormScreen = true
                    },
                    onDeleteTransaction = { item ->
                        deleteCandidateId = item.id
                    },
                    contentPadding = contentPadding
                )

                MainTab.ANALITIK -> AnalyticsScreen(
                    transactions = uiState.transactions,
                    contentPadding = contentPadding
                )

                MainTab.PROFIL -> ProfileScreen(
                    transactionCount = uiState.transactions.size,
                    onResetSampleData = onResetSampleData,
                    contentPadding = contentPadding
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun MoneyTrackerAppPreview() {
    val sample = MoneyTrackerDbHelper.initialSeedTransactions()
        .mapIndexed { index, item -> item.copy(id = index + 1L) }
    Task14MoneyTrackerTheme {
        MoneyTrackerApp(
            uiState = MoneyTrackerUiState(
                isLoading = false,
                transactions = sample,
                totalIncome = calculateTotalIncome(sample),
                totalExpense = calculateTotalExpense(sample),
                balance = calculateBalance(sample)
            ),
            onSaveTransaction = { _, _, _, _, _, _, _, _ -> },
            onDeleteTransaction = {},
            onResetSampleData = {},
            onClearStatusMessage = {}
        )
    }
}
