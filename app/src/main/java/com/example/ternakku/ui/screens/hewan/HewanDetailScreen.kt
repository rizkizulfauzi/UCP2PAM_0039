package com.example.ternakku.ui.screens.hewan

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Tag
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ternakku.core.ui.components.ConfirmDialog
import com.example.ternakku.core.ui.components.ErrorBanner
import com.example.ternakku.core.ui.components.ErrorView
import com.example.ternakku.core.ui.components.LoadingView
import com.example.ternakku.core.ui.components.PrimaryButton
import com.example.ternakku.core.ui.components.SecondaryButton
import com.example.ternakku.core.ui.components.StatusBadge
import com.example.ternakku.core.util.toAgeInMonths
import com.example.ternakku.core.util.toReadableDate
import com.example.ternakku.core.util.toRupiah
import com.example.ternakku.ui.viewmodel.HewanDetailUiState

@Composable
fun HewanDetailScreen(
    hewanId: Int,
    state: HewanDetailUiState,
    onBack: () -> Unit,
    onEdit: (Int) -> Unit,
    onDelete: () -> Unit,
    onDeleted: () -> Unit,
    onReload: () -> Unit,
    onSessionExpired: () -> Unit
) {
    var showDeleteDialog by remember { mutableStateOf(false) }

    LaunchedEffect(hewanId) { onReload() }
    LaunchedEffect(state.isDeleted) { if (state.isDeleted) onDeleted() }
    LaunchedEffect(state.sessionExpired) { if (state.sessionExpired) onSessionExpired() }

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
                    text = "Detail Ternak",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = { state.hewan?.let { onEdit(it.id) } },
                    enabled = state.hewan != null
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = "Ubah data",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }

            when {
                state.isLoading -> LoadingView(message = "Memuat detail ternak...")
                state.errorMessage != null -> ErrorView(
                    message = state.errorMessage,
                    onRetry = onReload
                )
                state.hewan != null -> {
                    val hewan = state.hewan
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 20.dp)
                            .padding(bottom = 28.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    MaterialTheme.colorScheme.surface,
                                    RoundedCornerShape(22.dp)
                                )
                                .padding(20.dp)
                        ) {
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(56.dp)
                                            .background(
                                                MaterialTheme.colorScheme.primaryContainer,
                                                RoundedCornerShape(16.dp)
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Pets,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                            modifier = Modifier.size(28.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = hewan.nama,
                                            style = MaterialTheme.typography.titleLarge,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = hewan.jenis,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    StatusBadge(status = hewan.status)
                                }
                                Spacer(modifier = Modifier.height(18.dp))
                                Text(
                                    text = "Harga",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = hewan.harga.toRupiah(),
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    MaterialTheme.colorScheme.surface,
                                    RoundedCornerShape(18.dp)
                                )
                                .padding(18.dp)
                        ) {
                            Text(
                                text = "Informasi Ternak",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            DetailRow(
                                icon = Icons.Rounded.Tag,
                                label = "ID Katalog",
                                value = "#${hewan.id}"
                            )
                            HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))
                            DetailRow(
                                icon = Icons.Rounded.CalendarMonth,
                                label = "Tanggal Lahir",
                                value = hewan.tanggalLahir.toReadableDate()
                            )
                            HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))
                            DetailRow(
                                icon = Icons.Rounded.Schedule,
                                label = "Umur",
                                value = hewan.tanggalLahir.toAgeInMonths()?.let { "$it bulan" } ?: "-"
                            )
                        }

                        if (state.deleteError != null) {
                            Spacer(modifier = Modifier.height(14.dp))
                            ErrorBanner(message = state.deleteError)
                        }

                        Spacer(modifier = Modifier.height(22.dp))
                        SecondaryButton(
                            text = "Ubah Data",
                            onClick = { onEdit(hewan.id) },
                            icon = Icons.Rounded.Edit
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        PrimaryButton(
                            text = if (state.isDeleting) "Menghapus..." else "Hapus Ternak",
                            onClick = { showDeleteDialog = true },
                            loading = state.isDeleting
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center
                        ) {
                            TextButton(onClick = onBack) {
                                Text(
                                    text = "← Kembali ke daftar",
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDeleteDialog) {
        ConfirmDialog(
            title = "Hapus data ternak?",
            message = "Data \"${state.hewan?.nama.orEmpty()}\" akan dihapus permanen dari katalog.",
            confirmLabel = "Hapus",
            destructive = true,
            onConfirm = {
                showDeleteDialog = false
                onDelete()
            },
            onDismiss = { showDeleteDialog = false }
        )
    }
}

@Composable
private fun DetailRow(icon: ImageVector, label: String, value: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
