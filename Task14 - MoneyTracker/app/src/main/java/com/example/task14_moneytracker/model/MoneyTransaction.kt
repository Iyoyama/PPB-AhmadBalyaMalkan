package com.example.task14_moneytracker.model

enum class TransactionType(val dbValue: String, val label: String) {
    INCOME("income", "Pemasukan"),
    EXPENSE("expense", "Pengeluaran");

    companion object {
        fun fromDbValue(value: String): TransactionType {
            return entries.firstOrNull { it.dbValue.equals(value, ignoreCase = true) } ?: EXPENSE
        }
    }
}

data class MoneyTransaction(
    val id: Long = 0L,
    val title: String,
    val type: TransactionType,
    val category: String,
    val amount: Double,
    val date: String,
    val note: String = ""
) {
    val isIncome: Boolean
        get() = type == TransactionType.INCOME
}

object TransactionCategories {
    val incomeCategories = listOf(
        "Gaji",
        "Uang Saku",
        "Freelance",
        "Beasiswa",
        "Pendidikan",
        "Hadiah",
        "Lainnya"
    )

    val expenseCategories = listOf(
        "Makanan",
        "Belanja",
        "Transportasi",
        "Tagihan",
        "Pendidikan",
        "Hiburan",
        "Kesehatan",
        "Lainnya"
    )

    fun forType(type: TransactionType): List<String> {
        return when (type) {
            TransactionType.INCOME -> incomeCategories
            TransactionType.EXPENSE -> expenseCategories
        }
    }
}
