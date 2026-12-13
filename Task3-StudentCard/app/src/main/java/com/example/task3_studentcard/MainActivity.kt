package com.example.task3_studentcard

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage

private val ItsBlue = Color(0xFF0B3B91)
private val ItsLightBlue = Color(0xFF8AC7EB)
private val BadgeYellow = Color(0xFFFFF1B8)

private val itsProdiList = listOf(
    "Rekayasa Perangkat Lunak",
    "Teknik Informatika",
    "Sistem Informasi",
    "Teknologi Informasi",
    "Rekayasa Kecerdasan Artifisial",
    "Teknik Elektro",
    "Teknik Komputer",
    "Teknik Biomedik",
    "Teknik Telekomunikasi",
    "Teknik Mesin",
    "Teknik Industri",
    "Teknik Kimia",
    "Teknik Sipil",
    "Arsitektur",
    "Desain Komunikasi Visual",
    "Manajemen Bisnis",
    "Statistika",
    "Sains Data"
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = Color(0xFFF4F6FA)) {
                    ProfileApp()
                }
            }
        }
    }
}

@Composable
fun ProfileApp() {
    var photoUri by remember { mutableStateOf<Uri?>(null) }
    var nama by remember { mutableStateOf("") }
    var nrp by remember { mutableStateOf("") }
    var selectedProdi by remember { mutableStateOf(itsProdiList.first()) }
    var showCardScreen by remember { mutableStateOf(false) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri -> if (uri != null) photoUri = uri }

    if (!showCardScreen) {
        InputDataScreen(
            photoUri = photoUri,
            nama = nama,
            onNamaChange = { nama = it },
            nrp = nrp,
            onNrpChange = { if (it.all(Char::isDigit)) nrp = it },
            selectedProdi = selectedProdi,
            onProdiChange = { selectedProdi = it },
            onPickPhoto = {
                photoPicker.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                )
            },
            onSubmit = { showCardScreen = true }
        )
    } else {
        BackHandler { showCardScreen = false }
        ProfileCardScreen(
            photoUri = photoUri,
            nama = nama.ifBlank { "-" },
            nrp = nrp.ifBlank { "-" },
            prodi = selectedProdi,
            onBack = { showCardScreen = false }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InputDataScreen(
    photoUri: Uri?,
    nama: String,
    onNamaChange: (String) -> Unit,
    nrp: String,
    onNrpChange: (String) -> Unit,
    selectedProdi: String,
    onProdiChange: (String) -> Unit,
    onPickPhoto: () -> Unit,
    onSubmit: () -> Unit
) {
    var dropdownExpanded by remember { mutableStateOf(false) }
    val isFormValid = nama.isNotBlank() && nrp.isNotBlank()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Spacer(Modifier.height(8.dp))

        Text(
            text = "Data Diri Mahasiswa ITS",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = ItsBlue
        )

        // Preview & Pilih Foto
        Box(
            modifier = Modifier
                .size(120.dp)
                .clip(CircleShape)
                .background(Color.White)
                .border(3.dp, ItsBlue, CircleShape)
                .clickable { onPickPhoto() },
            contentAlignment = Alignment.Center
        ) {
            if (photoUri != null) {
                AsyncImage(
                    model = photoUri,
                    contentDescription = "Foto Terpilih",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.AddAPhoto,
                        contentDescription = "Pilih Foto",
                        tint = ItsBlue,
                        modifier = Modifier.size(32.dp)
                    )
                    Spacer(Modifier.height(4.dp))
                    Text("Pilih Foto", fontSize = 12.sp, color = ItsBlue)
                }
            }
        }

        // Input Nama
        OutlinedTextField(
            value = nama,
            onValueChange = onNamaChange,
            label = { Text("Nama Lengkap") },
            placeholder = { Text("Masukkan nama lengkap") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        // Input NRP
        OutlinedTextField(
            value = nrp,
            onValueChange = onNrpChange,
            label = { Text("NRP") },
            placeholder = { Text("Contoh: 5053251003") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )

        // Dropdown Program Studi ITS
        ExposedDropdownMenuBox(
            expanded = dropdownExpanded,
            onExpandedChange = { dropdownExpanded = !dropdownExpanded }
        ) {
            OutlinedTextField(
                value = selectedProdi,
                onValueChange = {},
                readOnly = true,
                label = { Text("Program Studi ITS") },
                trailingIcon = {
                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = dropdownExpanded)
                },
                modifier = Modifier
                    .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                    .fillMaxWidth()
            )

            ExposedDropdownMenu(
                expanded = dropdownExpanded,
                onDismissRequest = { dropdownExpanded = false }
            ) {
                itsProdiList.forEach { prodi ->
                    DropdownMenuItem(
                        text = { Text(prodi) },
                        onClick = {
                            onProdiChange(prodi)
                            dropdownExpanded = false
                        }
                    )
                }
            }
        }

        Spacer(Modifier.height(8.dp))

        Button(
            onClick = onSubmit,
            enabled = isFormValid,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = ItsBlue)
        ) {
            Text("Buat Kartu Mahasiswa", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun ProfileCardScreen(
    photoUri: Uri?,
    nama: String,
    nrp: String,
    prodi: String,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Kembali",
                    tint = ItsBlue
                )
                Spacer(Modifier.width(6.dp))
                Text("Edit Data", color = ItsBlue, fontWeight = FontWeight.SemiBold)
            }
        }

        Spacer(Modifier.height(8.dp))

        ItsProfileCard(
            photoUri = photoUri,
            nama = nama,
            nrp = nrp,
            prodi = prodi
        )
    }
}

@Composable
fun ItsProfileCard(
    photoUri: Uri?,
    nama: String,
    nrp: String,
    prodi: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            // Header Biru ITS
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(145.dp)
                    .background(ItsBlue)
                    .padding(horizontal = 20.dp, vertical = 22.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.School,
                        contentDescription = "Logo ITS",
                        tint = Color.White,
                        modifier = Modifier.size(56.dp)
                    )
                    Spacer(Modifier.width(14.dp))
                    Column {
                        Text(
                            text = "INSTITUT TEKNOLOGI\nSEPULUH NOPEMBER",
                            color = Color.White,
                            fontSize = 14.sp,
                            lineHeight = 18.sp
                        )
                        Text(
                            text = "ITS",
                            color = Color.White,
                            fontSize = 26.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }

            // Aksen Biru Muda Melengkung
            Box(
                modifier = Modifier
                    .padding(top = 122.dp)
                    .fillMaxWidth()
                    .height(32.dp)
                    .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                    .background(ItsLightBlue)
            )

            // Konten Putih Kartu
            Column(
                modifier = Modifier
                    .padding(top = 134.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                    .background(Color.White)
                    .padding(horizontal = 20.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(140.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFF0F2F5))
                        .border(4.dp, ItsBlue, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    if (photoUri != null) {
                        AsyncImage(
                            model = photoUri,
                            contentDescription = "Foto Profil",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "Placeholder Foto",
                            tint = ItsBlue.copy(alpha = 0.4f),
                            modifier = Modifier.size(64.dp)
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))

                Text(
                    text = "PROFIL MAHASISWA",
                    color = ItsBlue,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.5.sp
                )

                Spacer(Modifier.height(18.dp))

                ProfileInfoRow(icon = Icons.Default.Person, label = "Nama", value = nama)
                Spacer(Modifier.height(14.dp))
                ProfileInfoRow(icon = Icons.Default.School, label = "NRP", value = nrp)
                Spacer(Modifier.height(14.dp))
                ProfileInfoRow(icon = Icons.AutoMirrored.Filled.MenuBook, label = "Program Studi", value = prodi)

                Spacer(Modifier.height(18.dp))
                HorizontalDivider(color = Color(0xFFE5E7EB))
                Spacer(Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FooterBadge(
                        icon = Icons.Default.Groups,
                        text = "Mahasiswa",
                        modifier = Modifier.weight(1f)
                    )
                    VerticalDivider(
                        modifier = Modifier.height(20.dp),
                        color = Color(0xFFE5E7EB)
                    )
                    FooterBadge(
                        icon = Icons.Default.CalendarMonth,
                        text = "Semester 3",
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun ProfileInfoRow(icon: ImageVector, label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(BadgeYellow),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = ItsBlue, modifier = Modifier.size(22.dp))
        }
        Spacer(Modifier.width(14.dp))
        Column {
            Text(text = label, color = Color.Gray, fontSize = 12.sp)
            Text(
                text = value,
                color = ItsBlue,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                lineHeight = 20.sp
            )
        }
    }
}

@Composable
private fun FooterBadge(icon: ImageVector, text: String, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = ItsBlue, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(6.dp))
        Text(text = text, color = ItsBlue, fontSize = 13.sp, fontWeight = FontWeight.Bold)
    }
}

@Preview(showBackground = true)
@Composable
fun ProfileCardPreview() {
    MaterialTheme {
        Box(modifier = Modifier.padding(16.dp)) {
            ItsProfileCard(
                photoUri = null,
                nama = "Aurelia Pradnyaswari Sanjaya Erawan",
                nrp = "5053251003",
                prodi = "Rekayasa Perangkat Lunak"
            )
        }
    }
}
