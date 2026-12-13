package com.example.task14_moneytracker.database

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import androidx.core.database.sqlite.transaction
import com.example.task14_moneytracker.model.MoneyTransaction
import com.example.task14_moneytracker.model.TransactionType

class MoneyTrackerDbHelper(context: Context) : SQLiteOpenHelper(
    context,
    DATABASE_NAME,
    null,
    DATABASE_VERSION
) {
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE $TABLE_TRANSACTIONS (
                $COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_TITLE TEXT NOT NULL,
                $COL_TYPE TEXT NOT NULL,
                $COL_CATEGORY TEXT NOT NULL,
                $COL_AMOUNT REAL NOT NULL,
                $COL_DATE TEXT NOT NULL,
                $COL_NOTE TEXT NOT NULL DEFAULT ''
            )
            """.trimIndent()
        )
        seedInitialData(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_TRANSACTIONS")
        onCreate(db)
    }

    private fun seedInitialData(db: SQLiteDatabase) {
        initialSeedTransactions().forEach { item ->
            db.insert(TABLE_TRANSACTIONS, null, item.toContentValues())
        }
    }

    fun getAllTransactions(): List<MoneyTransaction> {
        val db = readableDatabase
        val result = mutableListOf<MoneyTransaction>()
        db.query(
            TABLE_TRANSACTIONS,
            null,
            null,
            null,
            null,
            null,
            "$COL_DATE DESC, $COL_ID DESC"
        ).use { cursor ->
            val idIdx = cursor.getColumnIndexOrThrow(COL_ID)
            val titleIdx = cursor.getColumnIndexOrThrow(COL_TITLE)
            val typeIdx = cursor.getColumnIndexOrThrow(COL_TYPE)
            val categoryIdx = cursor.getColumnIndexOrThrow(COL_CATEGORY)
            val amountIdx = cursor.getColumnIndexOrThrow(COL_AMOUNT)
            val dateIdx = cursor.getColumnIndexOrThrow(COL_DATE)
            val noteIdx = cursor.getColumnIndexOrThrow(COL_NOTE)

            while (cursor.moveToNext()) {
                result.add(
                    MoneyTransaction(
                        id = cursor.getLong(idIdx),
                        title = cursor.getString(titleIdx),
                        type = TransactionType.fromDbValue(cursor.getString(typeIdx)),
                        category = cursor.getString(categoryIdx),
                        amount = cursor.getDouble(amountIdx),
                        date = cursor.getString(dateIdx),
                        note = cursor.getString(noteIdx) ?: ""
                    )
                )
            }
        }
        return result
    }

    fun insertTransaction(transaction: MoneyTransaction): Long {
        val db = writableDatabase
        return db.insert(TABLE_TRANSACTIONS, null, transaction.toContentValues())
    }

    fun updateTransaction(transaction: MoneyTransaction): Int {
        val db = writableDatabase
        return db.update(
            TABLE_TRANSACTIONS,
            transaction.toContentValues(),
            "$COL_ID = ?",
            arrayOf(transaction.id.toString())
        )
    }

    fun deleteTransaction(id: Long): Int {
        val db = writableDatabase
        return db.delete(
            TABLE_TRANSACTIONS,
            "$COL_ID = ?",
            arrayOf(id.toString())
        )
    }

    fun resetToSeedData() {
        writableDatabase.transaction {
            delete(TABLE_TRANSACTIONS, null, null)
            seedInitialData(this)
        }
    }

    private fun MoneyTransaction.toContentValues(): ContentValues {
        return ContentValues().apply {
            put(COL_TITLE, title)
            put(COL_TYPE, type.dbValue)
            put(COL_CATEGORY, category)
            put(COL_AMOUNT, amount)
            put(COL_DATE, date)
            put(COL_NOTE, note)
        }
    }

    companion object {
        const val DATABASE_NAME = "money_tracker.db"
        const val DATABASE_VERSION = 1

        const val TABLE_TRANSACTIONS = "transactions"
        const val COL_ID = "id"
        const val COL_TITLE = "title"
        const val COL_TYPE = "type"
        const val COL_CATEGORY = "category"
        const val COL_AMOUNT = "amount"
        const val COL_DATE = "date"
        const val COL_NOTE = "note"

        fun initialSeedTransactions(): List<MoneyTransaction> = listOf(
            MoneyTransaction(
                title = "Uang Saku",
                type = TransactionType.INCOME,
                category = "Pendidikan",
                amount = 2_500_000.0,
                date = "2026-12-01",
                note = "Uang saku bulanan"
            ),
            MoneyTransaction(
                title = "Freelance UI Design",
                type = TransactionType.INCOME,
                category = "Gaji",
                amount = 750_000.0,
                date = "2026-12-05",
                note = "Proyek desain aplikasi mobile"
            ),
            MoneyTransaction(
                title = "Beasiswa Prestasi",
                type = TransactionType.INCOME,
                category = "Beasiswa",
                amount = 1_000_000.0,
                date = "2026-12-08",
                note = "Bantuan dana semester"
            ),
            MoneyTransaction(
                title = "Belanja Bulanan",
                type = TransactionType.EXPENSE,
                category = "Belanja",
                amount = 450_000.0,
                date = "2026-12-09",
                note = "Kebutuhan pokok dan perlengkapan kos"
            ),
            MoneyTransaction(
                title = "Transportasi Kampus",
                type = TransactionType.EXPENSE,
                category = "Transportasi",
                amount = 180_000.0,
                date = "2026-12-10",
                note = "Bensin dan transportasi umum"
            ),
            MoneyTransaction(
                title = "Makan Siang",
                type = TransactionType.EXPENSE,
                category = "Makanan",
                amount = 75_000.0,
                date = "2026-12-11",
                note = "Makan siang di kantin kampus"
            ),
            MoneyTransaction(
                title = "Paket Internet",
                type = TransactionType.EXPENSE,
                category = "Tagihan",
                amount = 120_000.0,
                date = "2026-12-12",
                note = "Tagihan kuota bulanan"
            ),
            MoneyTransaction(
                title = "Buku Pemrograman",
                type = TransactionType.EXPENSE,
                category = "Pendidikan",
                amount = 175_000.0,
                date = "2026-12-13",
                note = "Referensi mata kuliah mobile programming"
            )
        )
    }
}
