package com.example.task9_kalkulatorsederhana

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                KalkulatorApp()
            }
        }
    }
}

@Composable
fun KalkulatorApp() {
    var angka1 by remember { mutableStateOf("") }
    var angka2 by remember { mutableStateOf("") }
    var hasil by remember { mutableStateOf("") }

    val biruMuda = Color(0xFFEAF8FF)

    fun hitung(operator: String) {
        val num1 = angka1.toDoubleOrNull()
        val num2 = angka2.toDoubleOrNull()

        if (num1 == null || num2 == null) {
            hasil = "Masukkan kedua angka!"
            return
        }

        val result = when (operator) {
            "+" -> num1 + num2
            "-" -> num1 - num2
            "*" -> num1 * num2
            "/" -> {
                if (num2 != 0.0) num1 / num2
                else {
                    hasil = "Tidak bisa dibagi nol!"
                    return
                }
            }
            else -> {
                hasil = "Operator tidak valid!"
                return
            }
        }

        hasil = if (result.isFinite()) {
            result.toString()
        } else {
            "Hasil tidak valid!"
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(biruMuda)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        Text(
            text = "Kalkulator",
            fontSize = 50.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF173B4A)
        )

        Spacer(modifier = Modifier.height(18.dp))

        OutlinedTextField(
            value = angka1,
            onValueChange = { angka1 = it },
            label = { Text("Input Angka 1") },
            placeholder = { Text("Masukkan angka...") },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Decimal
            ),
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = angka2,
            onValueChange = { angka2 = it },
            label = { Text("Input Angka 2") },
            placeholder = { Text("Masukkan angka...") },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Decimal
            ),
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(25.dp))

        Text(
            text = "Hasil Perhitungan",
            fontWeight = FontWeight.SemiBold,
            fontSize = 16.sp,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(65.dp)
                .background(
                    Color(0xFFD3EFFA),
                    RoundedCornerShape(12.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = hasil.ifEmpty { "0" },
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                color = Color(0xFF173B4A)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            TombolOperasi(
                simbol = "+",
                warna = Color(0xFFFF6B6B),
                modifier = Modifier.weight(1f)
            ) { hitung("+") }

            TombolOperasi(
                simbol = "−",
                warna = Color(0xFF48C9A0),
                modifier = Modifier.weight(1f)
            ) { hitung("-") }

            TombolOperasi(
                simbol = "×",
                warna = Color(0xFF3498DB),
                modifier = Modifier.weight(1f)
            ) { hitung("*") }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            TombolOperasi(
                simbol = "÷",
                warna = Color(0xFF9B59D0),
                modifier = Modifier.weight(1f)
            ) { hitung("/") }

            TombolOperasi(
                simbol = "Clear",
                warna = Color(0xFFFF981B),
                modifier = Modifier.weight(2f)
            ) {
                angka1 = ""
                angka2 = ""
                hasil = ""
            }
        }
    }
}

@Composable
fun TombolOperasi(
    simbol: String,
    warna: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = modifier.height(55.dp),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = warna
        ),
        contentPadding = PaddingValues(horizontal = 4.dp)
    ) {
        Text(
            text = simbol,
            fontSize = if (simbol == "Clear") 18.sp else 26.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
    }
}

@Preview(showBackground = true)
@Composable
fun KalkulatorAppPreview() {
    MaterialTheme {
        KalkulatorApp()
    }
}
