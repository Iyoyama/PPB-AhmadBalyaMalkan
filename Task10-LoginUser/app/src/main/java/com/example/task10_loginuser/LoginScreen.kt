package com.example.task10_loginuser

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Blue = Color(0xFF1976D2)

@Composable
fun LoginScreen(vm: LoginViewModel) {

    var showPassword by remember {
        mutableStateOf(false)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .verticalScroll(rememberScrollState())
    ) {
        Surface(
            color = Blue,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                "Login App",
                modifier = Modifier.padding(20.dp),
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 35.sp
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(26.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(45.dp))

            Surface(
                shape = RoundedCornerShape(50),
                color = Blue
            ) {
                Text(
                    "🔒",
                    fontSize = 34.sp,
                    modifier = Modifier.padding(18.dp)
                )
            }

            Spacer(Modifier.height(16.dp))

            Text(
                "User Login",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(8.dp))

            Text(
                "Silakan masukkan username dan password",
                color = Color.Gray,
                fontSize = 14.sp
            )

            Spacer(Modifier.height(32.dp))

            OutlinedTextField(
                value = vm.username,
                onValueChange = vm::updateUsername,
                label = { Text("Username") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(Modifier.height(14.dp))

            OutlinedTextField(
                value = vm.password,
                onValueChange = vm::updatePassword,
                label = { Text("Password") },
                singleLine = true,
                visualTransformation =
                    if (showPassword)
                        VisualTransformation.None
                    else
                        PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password
                ),
                trailingIcon = {
                    TextButton(
                        onClick = {
                            showPassword = !showPassword
                        }
                    ) {
                        Text(
                            if (showPassword) "Sembunyi"
                            else "Lihat"
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(Modifier.height(24.dp))

            Button(
                onClick = { vm.login() },
                enabled = !vm.loading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Blue
                ),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(
                    if (vm.loading) "MEMPROSES..."
                    else "LOGIN"
                )
            }

            if (vm.pesan.isNotEmpty()) {
                Spacer(Modifier.height(20.dp))

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = if (vm.berhasil)
                        Color(0xFFE1F5E5)
                    else
                        Color(0xFFFFE5E5),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            if (vm.berhasil) "✓" else "✕",
                            color = if (vm.berhasil)
                                Color(0xFF20853B)
                            else
                                Color(0xFFD32F2F),
                            fontSize = 24.sp
                        )

                        Spacer(Modifier.width(12.dp))

                        Text(
                            vm.pesan,
                            color = if (vm.berhasil)
                                Color(0xFF20853B)
                            else
                                Color(0xFFD32F2F),
                            fontSize = 14.sp
                        )
                    }
                }
            }

            Spacer(Modifier.height(30.dp))

            Text(
                "Akun dummy untuk testing",
                color = Color.Gray,
                fontSize = 13.sp
            )

            Text(
                "admin / 12345",
                fontWeight = FontWeight.Bold,
                color = Blue
            )
        }
    }
}
