package com.example.task14_moneytracker.utils

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.CardGiftcard
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.LaptopMac
import androidx.compose.material.icons.outlined.MedicalServices
import androidx.compose.material.icons.outlined.Movie
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material.icons.outlined.WorkOutline
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.task14_moneytracker.model.MoneyTransaction
import com.example.task14_moneytracker.model.TransactionType
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import kotlin.math.abs
import kotlin.math.roundToLong

private val shortMonthsId = listOf(
    "Jan", "Feb", "Mar", "Apr", "Mei", "Jun",
    "Jul", "Agu", "Sep", "Okt", "Nov", "Des"
)

private val fullMonthsId = listOf(
    "Januari", "Februari", "Maret", "April", "Mei", "Juni",
    "Juli", "Agustus", "September", "Oktober", "November", "Desember"
)

fun formatRupiah(amount: Double): String {
    val safeAmount = if (amount.isFinite()) amount else 0.0
    val rounded = abs(safeAmount).roundToLong()
    val digits = rounded.toString()
    val builder = StringBuilder()
    for (i in digits.indices) {
        if (i > 0 && (digits.length - i) % 3 == 0) {
            builder.append('.')
        }
        builder.append(digits[i])
    }
    val prefix = if (safeAmount < 0) "-Rp " else "Rp "
    return "$prefix$builder"
}

fun formatSignedRupiah(amount: Double, isIncome: Boolean): String {
    val formatted = formatRupiah(abs(amount))
    return if (isIncome) "+ $formatted" else "- $formatted"
}

fun formatDisplayDate(isoDate: String): String {
    val parts = isoDate.split("-")
    if (parts.size != 3) return isoDate
    val year = parts[0].toIntOrNull() ?: return isoDate
    val month = parts[1].toIntOrNull() ?: return isoDate
    val day = parts[2].toIntOrNull() ?: return isoDate
    if (month !in 1..12) return isoDate
    return String.format(Locale.US, "%02d %s %04d", day, shortMonthsId[month - 1], year)
}

fun formatMonthYear(year: Int, month1Based: Int): String {
    if (month1Based !in 1..12) return "$month1Based/$year"
    return "${fullMonthsId[month1Based - 1]} $year"
}

fun parseYearMonth(isoDate: String): Pair<Int, Int>? {
    val parts = isoDate.split("-")
    if (parts.size < 2) return null
    val year = parts[0].toIntOrNull() ?: return null
    val month = parts[1].toIntOrNull() ?: return null
    if (month !in 1..12) return null
    return year to month
}

fun todayIsoDate(): String {
    val calendar = Calendar.getInstance()
    return String.format(
        Locale.US,
        "%04d-%02d-%02d",
        calendar.get(Calendar.YEAR),
        calendar.get(Calendar.MONTH) + 1,
        calendar.get(Calendar.DAY_OF_MONTH)
    )
}

fun currentYearMonth(): Pair<Int, Int> {
    val calendar = Calendar.getInstance()
    return calendar.get(Calendar.YEAR) to (calendar.get(Calendar.MONTH) + 1)
}

fun epochUtcMillisToIsoDate(millis: Long): String {
    val calendar = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
        timeInMillis = millis
    }
    return String.format(
        Locale.US,
        "%04d-%02d-%02d",
        calendar.get(Calendar.YEAR),
        calendar.get(Calendar.MONTH) + 1,
        calendar.get(Calendar.DAY_OF_MONTH)
    )
}

fun isoDateToEpochUtcMillis(isoDate: String): Long? {
    val parts = isoDate.split("-")
    if (parts.size != 3) return null
    val year = parts[0].toIntOrNull() ?: return null
    val month = parts[1].toIntOrNull() ?: return null
    val day = parts[2].toIntOrNull() ?: return null
    if (month !in 1..12 || day !in 1..31) return null
    val calendar = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
        clear()
        set(year, month - 1, day, 0, 0, 0)
    }
    return calendar.timeInMillis
}

fun calculateTotalIncome(transactions: List<MoneyTransaction>): Double {
    return transactions.asSequence()
        .filter { it.type == TransactionType.INCOME }
        .sumOf { it.amount }
}

fun calculateTotalExpense(transactions: List<MoneyTransaction>): Double {
    return transactions.asSequence()
        .filter { it.type == TransactionType.EXPENSE }
        .sumOf { it.amount }
}

fun calculateBalance(transactions: List<MoneyTransaction>): Double {
    return calculateTotalIncome(transactions) - calculateTotalExpense(transactions)
}

data class TransactionValidationResult(
    val isValid: Boolean,
    val titleError: String? = null,
    val amountError: String? = null,
    val parsedAmount: Double? = null
)

fun validateTransactionInput(
    title: String,
    amountText: String
): TransactionValidationResult {
    val trimmedTitle = title.trim()
    val titleError = if (trimmedTitle.isEmpty()) "Nama transaksi wajib diisi" else null

    val trimmedAmount = amountText.trim().replace(",", ".")
    val parsed = trimmedAmount.toDoubleOrNull()
    val amountError = when {
        trimmedAmount.isEmpty() -> "Nominal wajib diisi"
        parsed == null || !parsed.isFinite() || parsed <= 0.0 ->
            "Nominal harus berupa angka positif (> 0)"
        else -> null
    }

    return TransactionValidationResult(
        isValid = titleError == null && amountError == null,
        titleError = titleError,
        amountError = amountError,
        parsedAmount = if (amountError == null) parsed else null
    )
}

fun categoryIcon(category: String): ImageVector {
    return when (category) {
        "Makanan" -> Icons.Outlined.Restaurant
        "Belanja" -> Icons.Outlined.ShoppingCart
        "Transportasi" -> Icons.Outlined.DirectionsCar
        "Gaji" -> Icons.Outlined.WorkOutline
        "Uang Saku" -> Icons.Outlined.AccountBalanceWallet
        "Freelance" -> Icons.Outlined.LaptopMac
        "Beasiswa", "Pendidikan" -> Icons.Outlined.School
        "Hadiah" -> Icons.Outlined.CardGiftcard
        "Tagihan" -> Icons.AutoMirrored.Outlined.ReceiptLong
        "Hiburan" -> Icons.Outlined.Movie
        "Kesehatan" -> Icons.Outlined.MedicalServices
        else -> Icons.Outlined.Category
    }
}
