package com.example.ternakku.ui.screens.hewan

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.example.ternakku.app.navigation.Routes
import com.example.ternakku.core.ui.components.AppTextField
import com.example.ternakku.core.ui.components.BrandHeader
import com.example.ternakku.core.ui.components.EmptyView
import com.example.ternakku.core.ui.components.ErrorView
import com.example.ternakku.core.ui.components.LoadingView
import com.example.ternakku.core.ui.components.StatusBadge
import com.example.ternakku.core.ui.components.TernakKuBottomBar
import com.example.ternakku.core.util.toReadableDate
import com.example.ternakku.core.util.toRupiah
import com.example.ternakku.ui.viewmodel.HewanListUiState
import com.example.ternakku.ui.viewmodel.StatusFilter

@Composable
fun HewanListScreen(
    state: HewanListUiState,
    onQueryChange: (String) -> Unit,
    onFilterChange: (StatusFilter) -> Unit,
    onRefresh: () -> Unit,
    onOpenDetail: (Int) -> Unit,
    onAddHewan: () -> Unit,
    onNavigate: (String) -> Unit,
    onSessionExpired: () -> Unit
) {
    LaunchedEffect(Unit) { onRefresh() }

    LaunchedEffect(state.sessionExpired) {
        if (state.sessionExpired) onSessionExpired()
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = { TernakKuBottomBar(currentRoute = Routes.HEWAN_LIST, onNavigate = onNavigate) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onAddHewan,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                text = { Text("Tambah") }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp)
        ) {
            Spacer(modifier = Modifier.height(20.dp))
            BrandHeader(
                subtitle = "Daftar katalog hewan",
                trailing = {
                    IconButton(onClick = onRefresh) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "Muat ulang",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            )
            Spacer(modifier = Modifier.height(16.dp))

            AppTextField(
                value = state.query,
                onValueChange = onQueryChange,
                label = "Cari ternak",
                placeholder = "Nama atau jenis hewan",
                leadingIcon = Icons.Rounded.Search,
                imeAction = ImeAction.Search
            )

            Spacer(modifier = Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatusFilter.entries.forEach { filter ->
                    FilterChip(
                        selected = state.filter == filter,
                        onClick = { onFilterChange(filter) },
                        label = { Text(filter.label) },
                        shape = RoundedCornerShape(10.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "${state.filteredItems.size} ternak ditemukan",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            when {
                state.isLoading -> LoadingView()
                state.errorMessage != null -> ErrorView(
                    message = state.errorMessage,
                    onRetry = onRefresh
                )
                state.filteredItems.isEmpty() -> EmptyView(
                    title = if (state.items.isEmpty()) "Belum ada data ternak" else "Tidak ada hasil",
                    description = if (state.items.isEmpty()) {
                        "Tambahkan data ternak untuk mulai mengelola katalog peternakan."
                    } else {
                        "Coba ubah kata kunci pencarian atau filter status."
                    },
                    icon = Icons.Rounded.Pets,
                    actionLabel = if (state.items.isEmpty()) "Tambah Ternak" else null,
                    onAction = if (state.items.isEmpty()) onAddHewan else null
                )
                else -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(top = 8.dp, bottom = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(state.filteredItems, key = { it.id }) { hewan ->
                        HewanCard(
                            nama = hewan.nama,
                            jenis = hewan.jenis,
                            tanggalLahir = hewan.tanggalLahir,
                            harga = hewan.harga,
                            status = hewan.status,
                            onClick = { onOpenDetail(hewan.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HewanCard(
    nama: String,
    jenis: String,
    tanggalLahir: String?,
    harga: Int,
    status: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(52.dp)
                .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(14.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Pets,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.size(26.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = nama,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f, fill = false)
                )
                Spacer(modifier = Modifier.width(8.dp))
                StatusBadge(status = status)
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = jenis,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.CalendarMonth,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = tanggalLahir.toReadableDate(),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = harga.toRupiah(),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
        Icon(
            imageVector = Icons.Rounded.ChevronRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
