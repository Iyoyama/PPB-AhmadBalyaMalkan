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
import com.example.week11_material_studimarketplacesiswa.model.UserProfile
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// Pengaturan Toko: edit data diri & data toko
@Composable
fun StoreSettingsScreen(
    profile: UserProfile,
    onNavigateBack: () -> Unit,
    onSaveSuccess: (UserProfile) -> Unit,
) {
    // Field diisi dengan data saat ini, lalu bisa diedit
    var fullName by remember { mutableStateOf(profile.fullName) }
    var className by remember { mutableStateOf(profile.className) }
    var storeName by remember { mutableStateOf(profile.storeName) }
    var storeDescription by remember { mutableStateOf(profile.storeDescription) }
    var phone by remember { mutableStateOf(profile.phone) }

    var fullNameError by remember { mutableStateOf<String?>(null) }
    var classNameError by remember { mutableStateOf<String?>(null) }
    var storeNameError by remember { mutableStateOf<String?>(null) }
    var phoneError by remember { mutableStateOf<String?>(null) }

    var isLoading by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()

    fun submit() {
        var isValid = true
        if (fullName.isBlank()) {
            fullNameError = "Nama lengkap wajib diisi"
            isValid = false
        }
        if (className.isBlank()) {
            classNameError = "Kelas wajib diisi"
            isValid = false
        }
        if (storeName.isBlank()) {
            storeNameError = "Nama toko wajib diisi"
            isValid = false
        }
        if (phone.isNotEmpty() && (phone.length < 9 || phone.length > 15)) {
            phoneError = "Nomor harus 9-15 digit"
            isValid = false
        }
        if (!isValid) return

        coroutineScope.launch {
            isLoading = true
            delay(800) // simulasi proses simpan
            isLoading = false
            onSaveSuccess(
                UserProfile(
                    fullName = fullName.trim(),
                    className = className.trim(),
                    storeName = storeName.trim(),
                    storeDescription = storeDescription.trim(),
                    phone = phone,
                ),
            )
        }
    }

    Scaffold(
        topBar = {
            MarketBackTopBar(title = "Pengaturan Toko") {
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
                // ---- Data Diri ----
                SectionTitle("Data Diri")

                MarketTextField(
                    value = fullName,
                    onValueChange = {
                        fullName = it
                        fullNameError = null
                    },
                    label = "Nama Lengkap",
                    errorText = fullNameError,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                    enabled = !isLoading,
                )

                MarketTextField(
                    value = className,
                    onValueChange = {
                        className = it
                        classNameError = null
                    },
                    label = "Kelas / Jurusan",
                    placeholder = "Contoh: Kelas XII - Teknik Komputer",
                    errorText = classNameError,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                    enabled = !isLoading,
                )

                HorizontalDivider()

                // ---- Data Toko ----
                SectionTitle("Data Toko")

                MarketTextField(
                    value = storeName,
                    onValueChange = {
                        storeName = it
                        storeNameError = null
                    },
                    label = "Nama Toko",
                    errorText = storeNameError,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                    enabled = !isLoading,
                )

                MarketTextField(
                    value = storeDescription,
                    onValueChange = { storeDescription = it },
                    label = "Deskripsi Toko",
                    placeholder = "Ceritakan tentang tokomu...",
                    singleLine = false,
                    minLines = 3,
                    maxLines = 5,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                    enabled = !isLoading,
                )

                MarketTextField(
                    value = phone,
                    onValueChange = { input ->
                        if (input.all { it.isDigit() }) {
                            phone = input
                            phoneError = null
                        }
                    },
                    label = "No. WhatsApp (opsional)",
                    placeholder = "Contoh: 081234567890",
                    errorText = phoneError,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Phone,
                        imeAction = ImeAction.Done,
                    ),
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
                        text = "Simpan Perubahan",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }

            if (isLoading) LoadingOverlay(message = "Menyimpan perubahan...")
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
    )
}