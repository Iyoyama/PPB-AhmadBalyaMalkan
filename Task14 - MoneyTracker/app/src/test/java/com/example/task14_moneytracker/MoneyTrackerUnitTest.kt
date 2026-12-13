package com.example.task14_moneytracker

import com.example.task14_moneytracker.database.MoneyTrackerDbHelper
import com.example.task14_moneytracker.model.MoneyTransaction
import com.example.task14_moneytracker.model.TransactionType
import com.example.task14_moneytracker.repository.TransactionRepository
import com.example.task14_moneytracker.utils.calculateBalance
import com.example.task14_moneytracker.utils.calculateTotalExpense
import com.example.task14_moneytracker.utils.calculateTotalIncome
import com.example.task14_moneytracker.utils.epochUtcMillisToIsoDate
import com.example.task14_moneytracker.utils.formatDisplayDate
import com.example.task14_moneytracker.utils.formatMonthYear
import com.example.task14_moneytracker.utils.formatRupiah
import com.example.task14_moneytracker.utils.formatSignedRupiah
import com.example.task14_moneytracker.utils.isoDateToEpochUtcMillis
import com.example.task14_moneytracker.utils.parseYearMonth
import com.example.task14_moneytracker.utils.validateTransactionInput
import com.example.task14_moneytracker.viewmodel.MoneyTrackerViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MoneyTrackerUnitTest {

    private val testDispatcher = UnconfinedTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun formatRupiah_formatsPositiveNegativeAndZero() {
        assertEquals("Rp 0", formatRupiah(0.0))
        assertEquals("Rp 50.000", formatRupiah(50_000.0))
        assertEquals("Rp 2.000.000", formatRupiah(2_000_000.0))
        assertEquals("-Rp 150.000", formatRupiah(-150_000.0))
    }

    @Test
    fun formatSignedRupiah_formatsIncomeAndExpense() {
        assertEquals("+ Rp 500.000", formatSignedRupiah(500_000.0, isIncome = true))
        assertEquals("- Rp 300.000", formatSignedRupiah(300_000.0, isIncome = false))
    }

    @Test
    fun dateFormattingAndRoundTripUtcConversion_workCorrectly() {
        assertEquals("21 Nov 2026", formatDisplayDate("2026-11-21"))
        assertEquals("Desember 2026", formatMonthYear(2026, 12))
        assertEquals(2026 to 11, parseYearMonth("2026-11-21"))

        val millis = isoDateToEpochUtcMillis("2026-12-13")
        assertNotNull(millis)
        assertEquals("2026-12-13", epochUtcMillisToIsoDate(millis!!))
    }

    @Test
    fun calculations_matchModul2AndSeedTotals() {
        val modul2Data = listOf(
            MoneyTransaction(1, "Belanja Bulanan", TransactionType.EXPENSE, "Belanja", 300_000.0, "2026-11-21"),
            MoneyTransaction(2, "Makan Siang", TransactionType.EXPENSE, "Makanan", 50_000.0, "2026-11-21"),
            MoneyTransaction(3, "Freelance", TransactionType.INCOME, "Gaji", 500_000.0, "2026-11-20"),
            MoneyTransaction(4, "Transportasi", TransactionType.EXPENSE, "Transportasi", 150_000.0, "2026-11-19"),
            MoneyTransaction(5, "Uang Saku", TransactionType.INCOME, "Pendidikan", 2_000_000.0, "2026-11-18")
        )
        assertEquals(2_500_000.0, calculateTotalIncome(modul2Data), 0.001)
        assertEquals(500_000.0, calculateTotalExpense(modul2Data), 0.001)
        assertEquals(2_000_000.0, calculateBalance(modul2Data), 0.001)

        val seeded = MoneyTrackerDbHelper.initialSeedTransactions()
        assertTrue(seeded.size >= 8)
        assertEquals(4_250_000.0, calculateTotalIncome(seeded), 0.001)
        assertEquals(1_000_000.0, calculateTotalExpense(seeded), 0.001)
        assertEquals(3_250_000.0, calculateBalance(seeded), 0.001)
    }

    @Test
    fun validateTransactionInput_rejectsEmptyNegativeAndInvalidValues() {
        val emptyTitle = validateTransactionInput("   ", "25000")
        assertFalse(emptyTitle.isValid)
        assertNotNull(emptyTitle.titleError)
        assertNull(emptyTitle.amountError)

        val emptyAmount = validateTransactionInput("Makan", "")
        assertFalse(emptyAmount.isValid)
        assertNull(emptyAmount.titleError)
        assertNotNull(emptyAmount.amountError)

        val negativeAmount = validateTransactionInput("Makan", "-5000")
        assertFalse(negativeAmount.isValid)
        assertNotNull(negativeAmount.amountError)

        val zeroAmount = validateTransactionInput("Makan", "0")
        assertFalse(zeroAmount.isValid)
        assertNotNull(zeroAmount.amountError)

        val nonNumeric = validateTransactionInput("Makan", "abc")
        assertFalse(nonNumeric.isValid)
        assertNotNull(nonNumeric.amountError)

        val valid = validateTransactionInput("Gaji", "1500000")
        assertTrue(valid.isValid)
        assertNull(valid.titleError)
        assertNull(valid.amountError)
        assertEquals(1_500_000.0, valid.parsedAmount!!, 0.001)
    }

    @Test
    fun viewModel_crudOperationsUpdateStateAndSummaryCorrectly() = runTest {
        val fakeRepo = FakeTransactionRepository()
        val viewModel = MoneyTrackerViewModel(fakeRepo)

        // TC-01: Initial state
        assertFalse(viewModel.uiState.value.isLoading)
        assertEquals(2, viewModel.uiState.value.transactions.size)
        assertEquals(1_000_000.0, viewModel.uiState.value.totalIncome, 0.001)
        assertEquals(250_000.0, viewModel.uiState.value.totalExpense, 0.001)
        assertEquals(750_000.0, viewModel.uiState.value.balance, 0.001)

        // TC-02: Add income
        var savedCalled = false
        viewModel.saveTransaction(
            title = "Bonus",
            type = TransactionType.INCOME,
            category = "Gaji",
            amount = 500_000.0,
            date = "2026-12-13",
            note = "Bonus project",
            onSaved = { savedCalled = true }
        )
        assertTrue(savedCalled)
        assertEquals(1_500_000.0, viewModel.uiState.value.totalIncome, 0.001)
        assertEquals(1_250_000.0, viewModel.uiState.value.balance, 0.001)

        // TC-03: Add expense
        viewModel.saveTransaction(
            title = "Kopi",
            type = TransactionType.EXPENSE,
            category = "Makanan",
            amount = 50_000.0,
            date = "2026-12-13",
            note = "",
            onSaved = {}
        )
        assertEquals(300_000.0, viewModel.uiState.value.totalExpense, 0.001)
        assertEquals(1_200_000.0, viewModel.uiState.value.balance, 0.001)

        // TC-06: Edit existing transaction
        val toEdit = viewModel.uiState.value.transactions.first { it.title == "Kopi" }
        viewModel.saveTransaction(
            existingId = toEdit.id,
            title = "Kopi & Snack",
            type = TransactionType.EXPENSE,
            category = "Makanan",
            amount = 100_000.0,
            date = toEdit.date,
            note = "Updated",
            onSaved = {}
        )
        assertEquals(350_000.0, viewModel.uiState.value.totalExpense, 0.001)
        assertEquals(1_150_000.0, viewModel.uiState.value.balance, 0.001)

        // TC-07: Delete transaction
        val toDelete = viewModel.uiState.value.transactions.first { it.title == "Kopi & Snack" }
        viewModel.deleteTransaction(toDelete)
        assertEquals(250_000.0, viewModel.uiState.value.totalExpense, 0.001)
        assertEquals(1_250_000.0, viewModel.uiState.value.balance, 0.001)
    }

    private class FakeTransactionRepository : TransactionRepository {
        private var nextId = 3L
        private val items = mutableListOf(
            MoneyTransaction(1L, "Uang Saku", TransactionType.INCOME, "Uang Saku", 1_000_000.0, "2026-12-01"),
            MoneyTransaction(2L, "Belanja", TransactionType.EXPENSE, "Belanja", 250_000.0, "2026-12-02")
        )

        override suspend fun getAllTransactions(): List<MoneyTransaction> {
            return items.sortedWith(compareByDescending<MoneyTransaction> { it.date }.thenByDescending { it.id })
        }

        override suspend fun saveTransaction(transaction: MoneyTransaction) {
            if (transaction.id <= 0L) {
                items.add(transaction.copy(id = nextId++))
            } else {
                val index = items.indexOfFirst { it.id == transaction.id }
                if (index >= 0) items[index] = transaction
            }
        }

        override suspend fun deleteTransaction(id: Long) {
            items.removeAll { it.id == id }
        }

        override suspend fun resetSeedData() {
            items.clear()
            items.addAll(MoneyTrackerDbHelper.initialSeedTransactions())
        }
    }
}
