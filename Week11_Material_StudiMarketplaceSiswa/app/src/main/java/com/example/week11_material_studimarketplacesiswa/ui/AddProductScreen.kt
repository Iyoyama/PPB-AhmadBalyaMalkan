package com.example.week11_material_studimarketplacesiswa.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.week11_material_studimarketplacesiswa.model.Product
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val productCategories = listOf("MAKANAN", "FASHION", "JASA")

// [FR-02, FR-04] Tambah produk + feedback sistem
@Composable
fun AddProductScreen(
    onNavigateBack: () -> Unit,
    onSaveSuccess: (Product) -> Unit,
) {
    var name by remember { mutableStateOf("") }
    var priceText by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(productCategories.first()) }

    var nameError by remember { mutableStateOf<String?>(null) }
    var priceError by remember { mutableStateOf<String?>(null) }
    var descError by remember { mutableStateOf<String?>(null) }

    var isLoading by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()

    fun submit() {
        var isValid = true
        if (name.isBlank()) {
            nameError = "Nama produk wajib diisi"
            isValid = false
        }
        val parsedPrice = priceText.toIntOrNull()
        if ((parsedPrice == null) || (parsedPrice <= 0)) {
            priceError = "Masukkan nominal harga yang valid"
            isValid = false
        }
        if (description.isBlank()) {
            descError = "Deskripsi singkat wajib diisi"
            isValid = false
        }
        if (!isValid || (parsedPrice == null)) return

        coroutineScope.launch {
            isLoading = true
            delay(1200) // simulasi proses simpan
            isLoading = false
            onSaveSuccess(
                Product(
                    id = 0, // id akan diassign oleh MarketSiswaApp
                    name = name.trim(),
                    price = parsedPrice,
                    category = selectedCategory,
                    description = description.trim(),
                ),
            )
        }
    }

    Scaffold(
        topBar = {
            MarketBackTopBar(title = "Tambah Produk Baru") {
                if (!isLoading) onNavigateBack()
            }
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Text(
                    text = "Bagikan karyamu ke seluruh sekolah",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    productCategories.forEach { category ->
                        FilterChip(
                            selected = selectedCategory == category,
                            onClick = { selectedCategory = category },
                            label = { Text(category) },
                        )
                    }
                }

                MarketTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        nameError = null
                    },
                    label = "Nama Produk",
                    placeholder = "Contoh: Pisang Goreng Keju",
                    errorText = nameError,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                    enabled = !isLoading,
                )

                MarketTextField(
                    value = priceText,
                    onValueChange = { input ->
                        if (input.all { it.isDigit() }) {
                            priceText = input
                            priceError = null
                        }
                    },
                    label = "Harga Produk (Rp)",
                    placeholder = "Contoh: 15000",
                    errorText = priceError,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Next,
                    ),
                    enabled = !isLoading,
                )

                MarketTextField(
                    value = description,
                    onValueChange = {
                        description = it
                        descError = null
                    },
                    label = "Deskripsi Produk",
                    placeholder = "Ceritakan kelebihan produkmu...",
                    errorText = descError,
                    singleLine = false,
                    minLines = 3,
                    maxLines = 5,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { submit() }),
                    enabled = !isLoading,
                )

                Spacer(modifier = Modifier.height(8.dp))

                Button(
                    onClick = { submit() },
                    enabled = !isLoading,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                ) {
                    Text(
                        text = "Simpan",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }

            if (isLoading) LoadingOverlay(message = "Menyimpan produk...")
        }
    }
}