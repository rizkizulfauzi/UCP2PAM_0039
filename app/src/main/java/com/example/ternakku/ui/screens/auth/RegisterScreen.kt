package com.example.ternakku.ui.screens.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import com.example.ternakku.core.ui.components.PrimaryButton
import com.example.ternakku.ui.viewmodel.RegisterUiState

@Composable
fun RegisterScreen(
    state: RegisterUiState,
    onUsernameChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onConfirmPasswordChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onBack: () -> Unit,
    onRegistered: (String) -> Unit
) {
    LaunchedEffect(state.successMessage) {
        state.successMessage?.let { onRegistered(state.email.trim()) }
    }

    Scaffold(containerColor = MaterialTheme.colorScheme.background) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 20.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.Rounded.ArrowBack,
                        contentDescription = "Kembali",
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }
                Spacer(modifier = Modifier.weight(1f))
            }
            Spacer(modifier = Modifier.height(4.dp))
            BrandHeader(subtitle = "Buat akun pengelola ternak")
            Spacer(modifier = Modifier.height(28.dp))
            Text(
                text = "Daftar akun baru",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Isi data di bawah ini, lalu masuk menggunakan akun yang baru dibuat.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(22.dp))

            AppTextField(
                value = state.username,
                onValueChange = onUsernameChange,
                label = "Username",
                placeholder = "tanpa spasi, min. 3 karakter",
                error = state.usernameError,
                leadingIcon = Icons.Rounded.Person,
                imeAction = ImeAction.Next
            )
            Spacer(modifier = Modifier.height(14.dp))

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
                imeAction = ImeAction.Next
            )
            Spacer(modifier = Modifier.height(14.dp))

            AppTextField(
                value = state.confirmPassword,
                onValueChange = onConfirmPasswordChange,
                label = "Konfirmasi Password",
                placeholder = "Ulangi password",
                error = state.confirmPasswordError,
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
                text = "Daftar",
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
                    text = "Sudah punya akun?",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                TextButton(onClick = onBack) {
                    Text(text = "Masuk", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}
