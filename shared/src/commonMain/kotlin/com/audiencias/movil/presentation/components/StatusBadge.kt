package com.audiencias.movil.presentation.components

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.audiencias.movil.domain.model.HearingStatus

private data class StatusColors(val container: Color, val content: Color)

@Composable
private fun statusColors(status: String): StatusColors = when (status) {
    HearingStatus.SCHEDULED -> StatusColors(
        container = MaterialTheme.colorScheme.primaryContainer,
        content = MaterialTheme.colorScheme.onPrimaryContainer,
    )
    HearingStatus.IN_PROGRESS -> StatusColors(
        container = Color(0xFFFFE8CC),
        content = Color(0xFF8A4B00),
    )
    HearingStatus.FINISHED -> StatusColors(
        container = Color(0xFFDCF5E3),
        content = Color(0xFF1B6B36),
    )
    HearingStatus.SUSPENDED -> StatusColors(
        container = MaterialTheme.colorScheme.errorContainer,
        content = MaterialTheme.colorScheme.onErrorContainer,
    )
    else -> StatusColors(
        container = MaterialTheme.colorScheme.surfaceVariant,
        content = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Composable
fun StatusBadge(status: String, modifier: Modifier = Modifier) {
    val colors = statusColors(status)
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = colors.container,
        contentColor = colors.content,
    ) {
        Text(
            text = status,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
        )
    }
}
