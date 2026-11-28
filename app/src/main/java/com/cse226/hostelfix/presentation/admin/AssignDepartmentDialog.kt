package com.cse226.hostelfix.presentation.admin

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Engineering
import androidx.compose.material.icons.filled.Person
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
import com.cse226.hostelfix.data.model.ComplaintPriority
import com.cse226.hostelfix.presentation.components.HostelFixButton
import com.cse226.hostelfix.presentation.components.HostelFixDropdown
import com.cse226.hostelfix.presentation.components.HostelFixTextField
import com.cse226.hostelfix.utils.Constants

@Composable
fun AssignDepartmentDialog(
    currentDepartment: String,
    currentStaff: String,
    currentPriority: ComplaintPriority,
    onDismiss: () -> Unit,
    onAssign: (department: String, staff: String, priority: ComplaintPriority) -> Unit
) {
    var selectedDept by remember {
        mutableStateOf(currentDepartment.ifBlank { Constants.MAINTENANCE_DEPARTMENTS.first() })
    }
    var staffName by remember { mutableStateOf(currentStaff.ifBlank { "" }) }
    var selectedPriority by remember { mutableStateOf(currentPriority.displayName) }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(20.dp),
        icon = {
            Icon(
                imageVector = Icons.Default.Engineering,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
        },
        title = {
            Text(
                text = "Assign Department & Staff",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Select maintenance wing and dispatch technician to resolve the issue.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(16.dp))

                HostelFixDropdown(
                    label = "Department",
                    options = Constants.MAINTENANCE_DEPARTMENTS,
                    selectedOption = selectedDept,
                    onOptionSelected = { selectedDept = it }
                )

                Spacer(modifier = Modifier.height(12.dp))

                HostelFixTextField(
                    value = staffName,
                    onValueChange = { staffName = it },
                    label = "Assigned Technician Name",
                    leadingIcon = Icons.Default.Person
                )

                Spacer(modifier = Modifier.height(12.dp))

                HostelFixDropdown(
                    label = "Urgency / Priority",
                    options = listOf(
                        ComplaintPriority.LOW.displayName,
                        ComplaintPriority.MEDIUM.displayName,
                        ComplaintPriority.HIGH.displayName
                    ),
                    selectedOption = selectedPriority,
                    onOptionSelected = { selectedPriority = it }
                )
            }
        },
        confirmButton = {
            HostelFixButton(
                text = "Confirm Assignment",
                onClick = {
                    onAssign(
                        selectedDept,
                        staffName.ifBlank { "Duty Technician" },
                        ComplaintPriority.fromString(selectedPriority)
                    )
                },
                modifier = Modifier.fillMaxWidth(0.65f)
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
