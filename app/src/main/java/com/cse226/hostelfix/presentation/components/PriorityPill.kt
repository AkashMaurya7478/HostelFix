package com.cse226.hostelfix.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cse226.hostelfix.data.model.ComplaintPriority

/**
 * Visual pill indicating complaint urgency level (Low, Medium, High).
 */
@Composable
fun PriorityPill(
    priority: ComplaintPriority,
    modifier: Modifier = Modifier
) {
    val backgroundColor = priority.color.copy(alpha = 0.15f)
    val contentColor = priority.color

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(backgroundColor)
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        Text(
            text = "${priority.displayName} Priority",
            color = contentColor,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold
            )
        )
    }
}
