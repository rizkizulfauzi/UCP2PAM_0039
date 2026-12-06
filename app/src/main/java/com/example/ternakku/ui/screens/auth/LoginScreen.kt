package com.example.ternakku.ui.screens.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.ternakku.core.ui.components.AppTextField
import com.example.ternakku.core.ui.components.BrandHeader
import com.example.ternakku.core.ui.components.ErrorBanner
import com.example.ternakku.core.ui.components.InfoBanner
import com.example.ternakku.core.ui.components.PrimaryButton
import com.example.ternakku.ui.viewmodel.LoginUiState

@Composable
fun LoginScreen(
    state: LoginUiState,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onNavigateRegister: () -> Unit,
    onLoggedIn: () -> Unit
) {
    LaunchedEffect(state.isLoggedIn) {
        if (state.isLoggedIn) onLoggedIn()
    }

    Scaffold(containerColor = MaterialTheme.colorScheme.background) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 28.dp)
        ) {
            BrandHeader(subtitle = "Sistem Manajemen Peternakan")
            Spacer(modifier = Modifier.height(36.dp))
            Text(
                text = "Masuk ke akun",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Gunakan email dan password yang terdaftar untuk mengelola data ternak.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(24.dp))

            AppTextField(
                value = state.email,
                onValueChange = onEmailChange,
                label = "Email",
                placeholder = "nama@email.com",
                error = state.emailError,
                leadingIcon = Icons.Rounded.Email,
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Next
            )
            Spacer(modifier = Modifier.height(14.dp))

            AppTextField(
                value = state.password,
                onValueChange = onPasswordChange,
                label = "Password",
                placeholder = "Minimal 8 karakter",
                error = state.passwordError,
                leadingIcon = Icons.Rounded.Lock,
                isPassword = true,
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Done
            )

            if (state.errorMessage != null) {
                Spacer(modifier = Modifier.height(14.dp))
                ErrorBanner(message = state.errorMessage)
            }

            Spacer(modifier = Modifier.height(22.dp))
            PrimaryButton(
                text = "Masuk",
                onClick = onSubmit,
                loading = state.isLoading
            )

            Spacer(modifier = Modifier.height(18.dp))
            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Belum punya akun?",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                TextButton(onClick = onNavigateRegister) {
                    Text(text = "Daftar sekarang", style = MaterialTheme.typography.labelLarge)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            InfoBanner(message = "Akun demo — admin@ternakku.local / Admin12345")
        }
    }
}
