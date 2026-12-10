package com.example.ternakku.ui.screens.hewan

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Sell
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.ternakku.core.ui.components.AppTextField
import com.example.ternakku.core.ui.components.ErrorBanner
import com.example.ternakku.core.ui.components.LoadingView
import com.example.ternakku.core.ui.components.PrimaryButton
import com.example.ternakku.ui.viewmodel.HewanFormUiState
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun HewanFormScreen(
    hewanId: Int?,
    state: HewanFormUiState,
    onPrepare: (Int?) -> Unit,
    onNamaChange: (String) -> Unit,
    onJenisChange: (String) -> Unit,
    onTanggalChange: (String) -> Unit,
    onHargaChange: (String) -> Unit,
    onStatusChange: (String) -> Unit,
    onSave: () -> Unit,
    onBack: () -> Unit,
    onSaved: () -> Unit
) {
    var showDatePicker by remember { mutableStateOf(false) }

    LaunchedEffect(hewanId) { onPrepare(hewanId) }
    LaunchedEffect(state.isSaved) { if (state.isSaved) onSaved() }

    Scaffold(containerColor = MaterialTheme.colorScheme.background) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.Rounded.ArrowBack,
                        contentDescription = "Kembali",
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }
                Text(
                    text = state.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            if (state.isLoading) {
                LoadingView(message = "Memuat data ternak...")
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp)
                        .padding(bottom = 28.dp)
                ) {
                    Text(
                        text = if (state.isEditMode) {
                            "Perbarui informasi ternak di bawah ini."
                        } else {
                            "Lengkapi data ternak untuk menambah ke katalog."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(18.dp))

                    AppTextField(
                        value = state.nama,
                        onValueChange = onNamaChange,
                        label = "Nama Ternak",
                        placeholder = "Contoh: Sapi Limosin 01",
                        error = state.namaError,
                        leadingIcon = Icons.Rounded.Pets,
                        imeAction = ImeAction.Next
                    )
                    Spacer(modifier = Modifier.height(14.dp))

                    AppTextField(
                        value = state.jenis,
                        onValueChange = onJenisChange,
                        label = "Jenis",
                        placeholder = "Contoh: Sapi, Kambing, Domba",
                        error = state.jenisError,
                        leadingIcon = Icons.Rounded.Sell,
                        imeAction = ImeAction.Next
                    )
                    Spacer(modifier = Modifier.height(14.dp))

                    Box(modifier = Modifier.clickable { showDatePicker = true }) {
                        AppTextField(
                            value = state.tanggalLahir,
                            onValueChange = {},
                            label = "Tanggal Lahir",
                            placeholder = "Pilih tanggal",
                            error = state.tanggalError,
                            leadingIcon = Icons.Rounded.CalendarMonth,
                            readOnly = true,
                            enabled = false
                        )
                    }
                    Spacer(modifier = Modifier.height(14.dp))

                    AppTextField(
                        value = state.harga,
                        onValueChange = onHargaChange,
                        label = "Harga (Rp)",
                        placeholder = "Contoh: 18500000",
                        error = state.hargaError,
                        leadingIcon = Icons.Rounded.Payments,
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Done
                    )
                    Spacer(modifier = Modifier.height(18.dp))

                    Text(
                        text = "Status",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        listOf("tersedia", "terjual").forEach { status ->
                            FilterChip(
                                selected = state.status == status,
                                onClick = { onStatusChange(status) },
                                label = {
                                    Text(status.replaceFirstChar { it.uppercase() })
                                },
                                shape = RoundedCornerShape(10.dp),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            )
                        }
                    }

                    if (state.errorMessage != null) {
                        Spacer(modifier = Modifier.height(14.dp))
                        ErrorBanner(message = state.errorMessage)
                    }

                    Spacer(modifier = Modifier.height(24.dp))
                    PrimaryButton(
                        text = if (state.isEditMode) "Simpan Perubahan" else "Simpan Ternak",
                        onClick = onSave,
                        loading = state.isSaving,
                        icon = Icons.Rounded.Save
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        TextButton(onClick = onBack) {
                            Text(
                                text = "← Kembali",
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }

    if (showDatePicker) {
        // Tanggal setelah hari ini tidak bisa dipilih
        val datePickerState = rememberDatePickerState(
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean =
                    utcTimeMillis <= System.currentTimeMillis()

                override fun isSelectableYear(year: Int): Boolean =
                    year <= Calendar.getInstance().get(Calendar.YEAR)
            }
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    val selected = datePickerState.selectedDateMillis
                    if (selected != null) {
                        val formatted = SimpleDateFormat("yyyy-MM-dd", Locale.US)
                            .format(Date(selected))
                        onTanggalChange(formatted)
                    }
                    showDatePicker = false
                }) { Text("Pilih") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Batal") }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}
