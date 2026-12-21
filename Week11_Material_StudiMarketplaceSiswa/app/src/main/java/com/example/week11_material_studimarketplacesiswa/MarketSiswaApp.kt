package com.example.week11_material_studimarketplacesiswa

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import com.example.week11_material_studimarketplacesiswa.model.Product
import com.example.week11_material_studimarketplacesiswa.model.Screen
import com.example.week11_material_studimarketplacesiswa.model.UserProfile
import com.example.week11_material_studimarketplacesiswa.ui.*
import kotlinx.coroutines.launch

// ==========================================
// DATA AWAL (dummy)
// ==========================================
private fun initialProducts() = listOf(
    Product(
        id = 1,
        name = "Brownies Lumer",
        price = 15000,
        category = "MAKANAN",
        description = "Cokelat melimpah, cocok untuk camilan sore saat jam istirahat.",
    ),
    Product(
        id = 2,
        name = "Totebag Kanvas Custom",
        price = 85000,
        category = "FASHION",
        description = "Bahan kanvas tebal premium dengan sablon desain karya siswa.",
    ),
    Product(
        id = 3,
        name = "Jasa Desain Poster & PPT",
        price = 25000,
        category = "JASA",
        description = "Bantu bikin slide presentasi dan poster tugas sekolah rapi dan cepat.",
    ),
)

private fun initialProfile() = UserProfile(
    fullName = "John Siswa",
    className = "Kelas XII - Teknik Komputer",
    storeName = "Toko John",
    storeDescription = "Jual produk kreatif karya siswa.",
    phone = "",
)

// ==========================================
// ROOT: state global + navigasi antar layar
// ==========================================
@Composable
fun MarketSiswaApp() {
    MaterialTheme {
        val productList = remember { mutableStateListOf<Product>().apply { addAll(initialProducts()) } }
        var profile by remember { mutableStateOf(initialProfile()) }

        var currentScreen by rememberSaveable { mutableStateOf(Screen.SPLASH) }
        var selectedTab by rememberSaveable { mutableIntStateOf(0) }

        val snackbarHostState = remember { SnackbarHostState() }
        val coroutineScope = rememberCoroutineScope()

        fun showMessage(message: String) {
            coroutineScope.launch {
                snackbarHostState.showSnackbar(message, duration = SnackbarDuration.Short)
            }
        }

        when (currentScreen) {
            Screen.SPLASH -> SplashScreen { currentScreen = Screen.LOGIN }

            Screen.LOGIN -> LoginScreen {
                selectedTab = 0
                currentScreen = Screen.MAIN
                showMessage("Selamat datang, ${profile.fullName}!")
            }

            Screen.ADD_PRODUCT -> AddProductScreen(
                onNavigateBack = { currentScreen = Screen.MAIN },
                onSaveSuccess = { newProduct ->
                    val nextId = (productList.maxOfOrNull { (id) -> id } ?: 0) + 1
                    productList.add(0, newProduct.copy(id = nextId))
                    selectedTab = 0
                    currentScreen = Screen.MAIN
                    showMessage("Sukses! Produk \"${newProduct.name}\" ditambahkan.")
                },
            )

            Screen.STORE_SETTINGS -> StoreSettingsScreen(
                profile = profile,
                onNavigateBack = { currentScreen = Screen.MAIN },
                onSaveSuccess = { updated ->
                    profile = updated
                    selectedTab = 1
                    currentScreen = Screen.MAIN
                    showMessage("Data toko berhasil diperbarui.")
                },
            )

            Screen.MAIN -> MainScaffold(
                selectedTab = selectedTab,
                onTabChange = { selectedTab = it },
                onAddProduct = { currentScreen = Screen.ADD_PRODUCT },
                snackbarHostState = snackbarHostState,
            ) {
                when (selectedTab) {
                    0 -> HomeScreen(
                        userName = profile.fullName,
                        products = productList,
                    )
                    1 -> ProfileScreen(
                        profile = profile,
                        totalProducts = productList.size,
                        onOpenStoreSettings = { currentScreen = Screen.STORE_SETTINGS },
                        onLogout = {
                            selectedTab = 0
                            currentScreen = Screen.LOGIN
                        },
                    )
                }
            }
        }
    }
}

// ==========================================
// SCAFFOLD UTAMA: TopBar + BottomNav + FAB [FR-02, FR-03]
// ==========================================
@Composable
private fun MainScaffold(
    selectedTab: Int,
    onTabChange: (Int) -> Unit,
    onAddProduct: () -> Unit,
    snackbarHostState: SnackbarHostState,
    content: @Composable () -> Unit,
) {
    Scaffold(
        topBar = {
            MarketTopBar(title = if (selectedTab == 0) "MarketSiswa" else "Profil Siswa")
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { onTabChange(0) },
                    icon = { Icon(Icons.Default.Home, contentDescription = "Beranda") },
                    label = { Text("Beranda") },
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { onTabChange(1) },
                    icon = { Icon(Icons.Default.Person, contentDescription = "Profil") },
                    label = { Text("Profil") },
                )
            }
        },
        floatingActionButton = {
            if (selectedTab == 0) {
                FloatingActionButton(
                    onClick = onAddProduct,
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Tambah Produk")
                }
            }
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            content()
        }
    }
}