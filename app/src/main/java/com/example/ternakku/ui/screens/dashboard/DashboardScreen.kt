package com.example.ternakku.ui.screens.dashboard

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Sell
import androidx.compose.material3.ExtendedFloatingActionButton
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ternakku.app.navigation.Routes
import com.example.ternakku.core.ui.components.BrandHeader
import com.example.ternakku.core.ui.components.EmptyView
import com.example.ternakku.core.ui.components.ErrorView
import com.example.ternakku.core.ui.components.KpiCard
import com.example.ternakku.core.ui.components.LoadingView
import com.example.ternakku.core.ui.components.StatusBadge
import com.example.ternakku.core.ui.components.TernakKuBottomBar
import com.example.ternakku.core.util.toCompactRupiah
import com.example.ternakku.core.util.toRupiah
import com.example.ternakku.ui.theme.AmberWarn
import com.example.ternakku.ui.theme.EarthBrown
import com.example.ternakku.ui.theme.GreenAccent
import com.example.ternakku.ui.theme.GreenPrimary
import com.example.ternakku.ui.theme.GreenPrimaryVariant
import com.example.ternakku.ui.theme.GreenSecondary
import com.example.ternakku.ui.viewmodel.DashboardUiState

@Composable
fun DashboardScreen(
    username: String,
    state: DashboardUiState,
    onRefresh: () -> Unit,
    onOpenList: () -> Unit,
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
        bottomBar = { TernakKuBottomBar(currentRoute = Routes.DASHBOARD, onNavigate = onNavigate) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onAddHewan,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                text = { Text("Tambah Ternak") }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(top = 20.dp, bottom = 96.dp)
        ) {
            BrandHeader(
                subtitle = "Halo, $username",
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

            Spacer(modifier = Modifier.height(20.dp))

            HeroSummary(
                totalTernak = state.totalTernak,
                nilaiTersedia = state.nilaiTersedia,
                totalTersedia = state.totalTersedia,
                totalTerjual = state.totalTerjual
            )

            Spacer(modifier = Modifier.height(22.dp))

            when {
                state.isLoading -> LoadingView(message = "Memuat ringkasan ternak...")
                state.errorMessage != null -> ErrorView(
                    message = state.errorMessage,
                    onRetry = onRefresh
                )
                else -> {
                    Text(
                        text = "Ringkasan Data",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        KpiCard(
                            label = "Total Ternak",
                            value = state.totalTernak.toString(),
                            icon = Icons.Rounded.Pets,
                            accent = GreenPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        KpiCard(
                            label = "Nilai Tersedia",
                            value = "Rp" + state.nilaiTersedia.toCompactRupiah(),
                            icon = Icons.Rounded.Payments,
                            accent = GreenSecondary,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        KpiCard(
                            label = "Siap Jual",
                            value = state.totalTersedia.toString(),
                            icon = Icons.Rounded.Inventory2,
                            accent = GreenAccent,
                            modifier = Modifier.weight(1f)
                        )
                        KpiCard(
                            label = "Sudah Terjual",
                            value = state.totalTerjual.toString(),
                            icon = Icons.Rounded.Sell,
                            accent = AmberWarn,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Ternak Terbaru",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = onOpenList) { Text("Lihat semua") }
                    }

                    if (state.recentItems.isEmpty()) {
                        EmptyView(
                            title = "Belum ada data ternak",
                            description = "Tambahkan data ternak pertama untuk melihat ringkasan di sini.",
                            icon = Icons.Rounded.Pets,
                            actionLabel = "Tambah Ternak",
                            onAction = onAddHewan
                        )
                    } else {
                        state.recentItems.forEach { hewan ->
                            RecentHewanRow(
                                nama = hewan.nama,
                                jenis = hewan.jenis,
                                harga = hewan.harga,
                                status = hewan.status,
                                onClick = { onOpenDetail(hewan.id) }
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroSummary(
    totalTernak: Int,
    nilaiTersedia: Int,
    totalTersedia: Int,
    totalTerjual: Int
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.linearGradient(listOf(GreenPrimary, GreenPrimaryVariant)),
                RoundedCornerShape(24.dp)
            )
            .padding(20.dp)
    ) {
        Column {
            Text(
                text = "Nilai Ternak Siap Jual",
                style = MaterialTheme.typography.bodyMedium,
                color = GreenAccent
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = nilaiTersedia.toRupiah(),
                style = MaterialTheme.typography.headlineMedium,
                color = Color.White
            )
            Spacer(modifier = Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                HeroChip(label = "$totalTernak ekor terdata")
                HeroChip(label = "$totalTersedia tersedia")
                HeroChip(label = "$totalTerjual terjual")
            }
        }
    }
}

@Composable
private fun HeroChip(label: String) {
    Box(
        modifier = Modifier
            .background(Color.White.copy(alpha = 0.16f), RoundedCornerShape(10.dp))
            .padding(horizontal = 10.dp, vertical = 5.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun RecentHewanRow(
    nama: String,
    jenis: String,
    harga: Int,
    status: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Pets,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.size(24.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = nama,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "$jenis • ${harga.toRupiah()}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Column(horizontalAlignment = Alignment.End) {
            StatusBadge(status = status)
            Spacer(modifier = Modifier.height(4.dp))
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
