package com.cse226.hostelfix.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.cse226.hostelfix.data.model.ComplaintStatus

data class TimelineStep(
    val status: ComplaintStatus,
    val title: String,
    val description: String
)

/**
 * Visual vertical timeline depicting the complaint resolution pipeline.
 */
@Composable
fun TimelineView(
    currentStatus: ComplaintStatus,
    modifier: Modifier = Modifier
) {
    if (currentStatus == ComplaintStatus.REJECTED) {
        // Special rejected state layout
        RejectedTimeline(modifier = modifier)
        return
    }

    val standardSteps = listOf(
        TimelineStep(ComplaintStatus.SUBMITTED, "Submitted", "Complaint registered into the hostel system"),
        TimelineStep(ComplaintStatus.UNDER_REVIEW, "Under Review", "Warden/Admin assessing problem details"),
        TimelineStep(ComplaintStatus.ASSIGNED, "Assigned", "Allocated to specialized maintenance staff"),
        TimelineStep(ComplaintStatus.IN_PROGRESS, "In Progress", "Technician actively resolving the issue"),
        TimelineStep(ComplaintStatus.RESOLVED, "Resolved", "Maintenance work verified & completed")
    )

    val currentStepOrder = currentStatus.stepOrder

    Column(modifier = modifier.fillMaxWidth()) {
        standardSteps.forEachIndexed { index, step ->
            val isCompleted = step.status.stepOrder <= currentStepOrder
            val isCurrent = step.status.stepOrder == currentStepOrder
            val isLast = index == standardSteps.lastIndex

            Row(modifier = Modifier.fillMaxWidth()) {
                // Indicator column (circle + vertical line)
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    val circleColor = when {
                        isCompleted -> MaterialTheme.colorScheme.primary
                        else -> MaterialTheme.colorScheme.outlineVariant
                    }

                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(circleColor),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isCompleted) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(Color.White)
                            )
                        }
                    }

                    if (!isLast) {
                        val lineColor = if (step.status.stepOrder < currentStepOrder) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.outlineVariant
                        }

                        Box(
                            modifier = Modifier
                                .width(3.dp)
                                .height(42.dp)
                                .background(lineColor)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(16.dp))

                // Text labels
                Column(modifier = Modifier.padding(bottom = if (isLast) 0.dp else 24.dp)) {
                    Text(
                        text = step.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.SemiBold,
                        color = if (isCompleted) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                    )
                    Text(
                        text = step.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun RejectedTimeline(modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(modifier = Modifier.fillMaxWidth()) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Box(
                    modifier = Modifier
                        .width(3.dp)
                        .height(38.dp)
                        .background(MaterialTheme.colorScheme.error)
                )
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.error),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Cancel,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column {
                Text(
                    text = "Submitted",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "Complaint submitted by student",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(28.dp))

                Text(
                    text = "Rejected",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.error
                )
                Text(
                    text = "Complaint was reviewed and declined by hostel administration.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
