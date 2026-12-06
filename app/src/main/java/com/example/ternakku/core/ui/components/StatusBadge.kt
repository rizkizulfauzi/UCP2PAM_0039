package com.example.ternakku.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ternakku.ui.theme.AmberContainer
import com.example.ternakku.ui.theme.EarthBrown
import com.example.ternakku.ui.theme.SuccessContainer
import com.example.ternakku.ui.theme.SuccessGreen

@Composable
fun StatusBadge(status: String, modifier: Modifier = Modifier) {
    val isTersedia = status.equals("tersedia", ignoreCase = true)
    val container = if (isTersedia) SuccessContainer else AmberContainer
    val content = if (isTersedia) SuccessGreen else EarthBrown

    Box(
        modifier = modifier
            .background(container, RoundedCornerShape(8.dp))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            text = if (isTersedia) "Tersedia" else "Terjual",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = content
        )
    }
}
