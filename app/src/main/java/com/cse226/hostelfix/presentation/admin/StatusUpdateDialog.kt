package com.cse226.hostelfix.presentation.admin

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Update
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.cse226.hostelfix.data.model.ComplaintStatus
import com.cse226.hostelfix.presentation.components.HostelFixButton
import com.cse226.hostelfix.presentation.components.HostelFixDropdown

@Composable
fun StatusUpdateDialog(
    currentStatus: ComplaintStatus,
    onDismiss: () -> Unit,
    onStatusSelected: (ComplaintStatus) -> Unit
) {
    val statuses = ComplaintStatus.entries.map { it.displayName }
    var selectedStatusStr by remember { mutableStateOf(currentStatus.displayName) }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(20.dp),
        icon = {
            Icon(
                imageVector = Icons.Default.Update,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
        },
        title = {
            Text(
                text = "Update Resolution Status",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Advancing the status automatically sends a progress push notification to the resident.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(16.dp))

                HostelFixDropdown(
                    label = "Complaint Status",
                    options = statuses,
                    selectedOption = selectedStatusStr,
                    onOptionSelected = { selectedStatusStr = it }
                )
            }
        },
        confirmButton = {
            HostelFixButton(
                text = "Update Status",
                onClick = {
                    onStatusSelected(ComplaintStatus.fromString(selectedStatusStr))
                },
                modifier = Modifier.fillMaxWidth(0.6f)
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
