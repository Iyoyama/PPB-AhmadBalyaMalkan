package com.example.task14_moneytracker.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.Notes
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.task14_moneytracker.model.MoneyTransaction
import com.example.task14_moneytracker.model.TransactionCategories
import com.example.task14_moneytracker.model.TransactionType
import com.example.task14_moneytracker.ui.theme.ExpenseRed
import com.example.task14_moneytracker.ui.theme.IncomeGreen
import com.example.task14_moneytracker.ui.theme.PrimaryBlue
import com.example.task14_moneytracker.ui.theme.Task14MoneyTrackerTheme
import com.example.task14_moneytracker.utils.epochUtcMillisToIsoDate
import com.example.task14_moneytracker.utils.formatDisplayDate
import com.example.task14_moneytracker.utils.isoDateToEpochUtcMillis
import com.example.task14_moneytracker.utils.todayIsoDate
import com.example.task14_moneytracker.utils.validateTransactionInput
import kotlin.math.roundToLong

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionFormScreen(
    existingTransaction: MoneyTransaction?,
    isSaving: Boolean,
    onNavigateBack: () -> Unit,
    onSave: (
        existingId: Long,
        title: String,
        type: TransactionType,
        category: String,
        amount: Double,
        date: String,
        note: String
    ) -> Unit
) {
    val isEditMode = existingTransaction != null

    var type by rememberSaveable(existingTransaction?.id) {
        mutableStateOf(existingTransaction?.type ?: TransactionType.EXPENSE)
    }
    var title by rememberSaveable(existingTransaction?.id) {
        mutableStateOf(existingTransaction?.title ?: "")
    }
    var category by rememberSaveable(existingTransaction?.id) {
        mutableStateOf(
            existingTransaction?.category
                ?: TransactionCategories.forType(type).first()
        )
    }
    var amountText by rememberSaveable(existingTransaction?.id) {
        mutableStateOf(
            existingTransaction?.let {
                if (it.amount % 1.0 == 0.0) {
                    it.amount.roundToLong().toString()
                } else {
                    it.amount.toString()
                }
            } ?: ""
        )
    }
    var selectedDate by rememberSaveable(existingTransaction?.id) {
        mutableStateOf(existingTransaction?.date ?: todayIsoDate())
    }
    var note by rememberSaveable(existingTransaction?.id) {
        mutableStateOf(existingTransaction?.note ?: "")
    }

    var titleError by remember { mutableStateOf<String?>(null) }
    var amountError by remember { mutableStateOf<String?>(null) }
    var categoryDropdownExpanded by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }

    val availableCategories = remember(type, category) {
        val base = TransactionCategories.forType(type)
        if (category in base) base else listOf(category) + base
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = isoDateToEpochUtcMillis(selectedDate)
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            selectedDate = epochUtcMillisToIsoDate(millis)
                        }
                        showDatePicker = false
                    }
                ) {
                    Text("Pilih")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Batal")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (isEditMode) "Edit Transaksi" else "Tambah Transaksi",
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Kembali"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = PrimaryBlue,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "Jenis Transaksi",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                TypeSelectorCard(
                    label = "Pemasukan",
                    icon = Icons.Filled.ArrowUpward,
                    selected = type == TransactionType.INCOME,
                    accentColor = IncomeGreen,
                    onClick = {
                        type = TransactionType.INCOME
                        if (category !in TransactionCategories.incomeCategories) {
                            category = TransactionCategories.incomeCategories.first()
                        }
                    },
                    modifier = Modifier.weight(1f)
                )
                TypeSelectorCard(
                    label = "Pengeluaran",
                    icon = Icons.Filled.ArrowDownward,
                    selected = type == TransactionType.EXPENSE,
                    accentColor = ExpenseRed,
                    onClick = {
                        type = TransactionType.EXPENSE
                        if (category !in TransactionCategories.expenseCategories) {
                            category = TransactionCategories.expenseCategories.first()
                        }
                    },
                    modifier = Modifier.weight(1f)
                )
            }

            OutlinedTextField(
                value = title,
                onValueChange = {
                    title = it
                    if (titleError != null) titleError = null
                },
                label = { Text("Nama Transaksi *") },
                placeholder = { Text("Contoh: Makan Siang / Gaji Bulanan") },
                leadingIcon = { Icon(Icons.Outlined.Edit, contentDescription = null) },
                isError = titleError != null,
                supportingText = titleError?.let { error -> { Text(error) } },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            ExposedDropdownMenuBox(
                expanded = categoryDropdownExpanded,
                onExpandedChange = { categoryDropdownExpanded = !categoryDropdownExpanded }
            ) {
                OutlinedTextField(
                    value = category,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Kategori *") },
                    leadingIcon = { Icon(Icons.Outlined.Category, contentDescription = null) },
                    trailingIcon = {
                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryDropdownExpanded)
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                        .fillMaxWidth()
                )
                ExposedDropdownMenu(
                    expanded = categoryDropdownExpanded,
                    onDismissRequest = { categoryDropdownExpanded = false }
                ) {
                    availableCategories.forEach { option ->
                        DropdownMenuItem(
                            text = { Text(option) },
                            onClick = {
                                category = option
                                categoryDropdownExpanded = false
                            }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = amountText,
                onValueChange = {
                    amountText = it
                    if (amountError != null) amountError = null
                },
                label = { Text("Nominal (Rp) *") },
                placeholder = { Text("Contoh: 50000") },
                leadingIcon = { Icon(Icons.Outlined.Payments, contentDescription = null) },
                isError = amountError != null,
                supportingText = amountError?.let { error -> { Text(error) } },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Box(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = formatDisplayDate(selectedDate),
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Tanggal *") },
                    leadingIcon = {
                        Icon(Icons.Outlined.CalendarMonth, contentDescription = null)
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .clickable { showDatePicker = true }
                )
            }

            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text("Catatan (opsional)") },
                placeholder = { Text("Tambahkan detail transaksi...") },
                leadingIcon = {
                    Icon(Icons.AutoMirrored.Outlined.Notes, contentDescription = null)
                },
                minLines = 2,
                maxLines = 4,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(6.dp))

            Button(
                onClick = {
                    val validation = validateTransactionInput(title, amountText)
                    titleError = validation.titleError
                    amountError = validation.amountError
                    if (validation.isValid && validation.parsedAmount != null) {
                        onSave(
                            existingTransaction?.id ?: 0L,
                            title,
                            type,
                            category,
                            validation.parsedAmount,
                            selectedDate,
                            note
                        )
                    }
                },
                enabled = !isSaving,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Save,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = when {
                        isSaving -> "Menyimpan..."
                        isEditMode -> "Simpan Perubahan"
                        else -> "Simpan Transaksi"
                    },
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun TypeSelectorCard(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = if (selected) accentColor else MaterialTheme.colorScheme.surface,
        border = if (selected) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 14.dp, horizontal = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun TransactionFormPreview() {
    Task14MoneyTrackerTheme {
        TransactionFormScreen(
            existingTransaction = null,
            isSaving = false,
            onNavigateBack = {},
            onSave = { _, _, _, _, _, _, _ -> }
        )
    }
}
