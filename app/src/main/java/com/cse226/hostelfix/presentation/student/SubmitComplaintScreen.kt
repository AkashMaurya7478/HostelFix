package com.cse226.hostelfix.presentation.student

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.cse226.hostelfix.data.model.ComplaintPriority
import com.cse226.hostelfix.data.model.User
import com.cse226.hostelfix.presentation.components.HostelFixButton
import com.cse226.hostelfix.presentation.components.HostelFixDropdown
import com.cse226.hostelfix.presentation.components.HostelFixTextField
import com.cse226.hostelfix.utils.Constants

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubmitComplaintScreen(
    user: User?,
    viewModel: StudentViewModel,
    onNavigateBack: () -> Unit,
    onSubmitSuccess: (String) -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(Constants.COMPLAINT_CATEGORIES.first()) }
    var priority by remember { mutableStateOf(ComplaintPriority.MEDIUM.displayName) }
    var department by remember { mutableStateOf(Constants.MAINTENANCE_DEPARTMENTS.first()) }
    var hostelName by remember { mutableStateOf(user?.hostelName ?: Constants.HOSTEL_NAMES.first()) }
    var blockNumber by remember { mutableStateOf(user?.blockNumber ?: Constants.HOSTEL_BLOCKS.first()) }
    var roomNumber by remember { mutableStateOf(user?.roomNumber ?: "") }
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }

    var aiSummary by remember { mutableStateOf("") }
    var aiRecommendation by remember { mutableStateOf("") }
    var aiAppliedMessage by remember { mutableStateOf<String?>(null) }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        selectedImageUri = uri
    }

    LaunchedEffect(uiState.submissionSuccessComplaint) {
        uiState.submissionSuccessComplaint?.let { complaint ->
            onSubmitSuccess(complaint.complaintId)
            viewModel.clearSubmissionState()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Submit Complaint", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Error Banner
            if (!uiState.errorMessage.isNullOrBlank()) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = "Error",
                            tint = MaterialTheme.colorScheme.error
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = uiState.errorMessage ?: "",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                }
            }

            // Section 1: Complaint Details
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Problem Details",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    HostelFixTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = "Complaint Title (e.g., Leaking bathroom water pipe)"
                    )

                    HostelFixTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = "Detailed Problem Description",
                        singleLine = false,
                        maxLines = 5
                    )

                    // Genuine Google Gemini AI Analysis Trigger
                    OutlinedButton(
                        onClick = {
                            viewModel.analyzeWithGemini(title = title, description = description)
                        },
                        enabled = !uiState.isAiAnalyzing && description.isNotBlank(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = Color(0xFF6A1B9A)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        if (uiState.isAiAnalyzing) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                color = Color(0xFF6A1B9A),
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Gemini AI Analyzing Incident...")
                        } else {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = Color(0xFF6A1B9A)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Analyze with Gemini AI",
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // AI Error Feedback (if any)
                    if (!uiState.aiErrorMessage.isNullOrBlank()) {
                        Text(
                            text = uiState.aiErrorMessage ?: "",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.padding(horizontal = 4.dp)
                        )
                    }

                    // Genuine AI Result Presentation Card
                    if (uiState.aiAnalysisResult != null) {
                        val aiResult = uiState.aiAnalysisResult!!
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFF3E5F5)),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Default.AutoAwesome,
                                            contentDescription = null,
                                            tint = Color(0xFF6A1B9A),
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "Gemini AI Diagnostics",
                                            fontWeight = FontWeight.Bold,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = Color(0xFF6A1B9A)
                                        )
                                    }

                                    // Quick Apply All Action
                                    TextButton(
                                        onClick = {
                                            category = aiResult.category
                                            priority = aiResult.priority.displayName
                                            department = aiResult.department
                                            aiSummary = aiResult.summary
                                            aiRecommendation = aiResult.recommendation
                                            description = "${aiResult.summary}\n\nRecommended Action:\n${aiResult.recommendation}"
                                            aiAppliedMessage = "Applied AI categorization & enhanced description!"
                                        }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.AutoFixHigh,
                                            contentDescription = null,
                                            tint = Color(0xFF4A148C),
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "Apply All",
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF4A148C),
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(6.dp))

                                Text(
                                    text = "• Category: ${aiResult.category}\n• Urgency: ${aiResult.priority.displayName}\n• Department: ${aiResult.department}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFF311B92)
                                )

                                Spacer(modifier = Modifier.height(6.dp))

                                Text(
                                    text = "Summary: ${aiResult.summary}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFF4A148C),
                                    fontWeight = FontWeight.Medium
                                )

                                Spacer(modifier = Modifier.height(4.dp))

                                Text(
                                    text = "Recommendation: ${aiResult.recommendation}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFF6A1B9A)
                                )

                                // Interactive Action Buttons: Replace Sections & Better Description
                                Spacer(modifier = Modifier.height(10.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    androidx.compose.material3.Button(
                                        onClick = {
                                            category = aiResult.category
                                            priority = aiResult.priority.displayName
                                            department = aiResult.department
                                            aiSummary = aiResult.summary
                                            aiRecommendation = aiResult.recommendation
                                            aiAppliedMessage = "Replaced Category, Priority & Department with AI suggestions!"
                                        },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = Color(0xFF6A1B9A),
                                            contentColor = Color.White
                                        ),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.DoneAll,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "Replace Sections",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }

                                    androidx.compose.material3.OutlinedButton(
                                        onClick = {
                                            description = "${aiResult.summary}\n\nRecommended Action:\n${aiResult.recommendation}"
                                            aiAppliedMessage = "Description upgraded with AI enhanced summary!"
                                        },
                                        colors = ButtonDefaults.outlinedButtonColors(
                                            contentColor = Color(0xFF4A148C)
                                        ),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.EditNote,
                                            contentDescription = null,
                                            tint = Color(0xFF4A148C),
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "Better Description",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }

                                // Status indicator when suggestions are applied
                                if (!aiAppliedMessage.isNullOrBlank()) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(Color(0xFFE8F5E9), shape = RoundedCornerShape(6.dp))
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.CheckCircle,
                                            contentDescription = null,
                                            tint = Color(0xFF2E7D32),
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = aiAppliedMessage ?: "",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color(0xFF2E7D32),
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }

                                // Initial Troubleshooting Steps
                                if (aiResult.troubleshootingSteps.isNotEmpty()) {
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Default.HealthAndSafety,
                                            contentDescription = null,
                                            tint = Color(0xFF4A148C),
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "Initial Safety & Troubleshooting Steps:",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF4A148C)
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(4.dp))

                                    aiResult.troubleshootingSteps.forEachIndexed { idx, step ->
                                        Text(
                                            text = "${idx + 1}. $step",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color(0xFF311B92),
                                            modifier = Modifier.padding(start = 6.dp, top = 2.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    HostelFixDropdown(
                        label = "Complaint Category",
                        options = Constants.COMPLAINT_CATEGORIES,
                        selectedOption = category,
                        onOptionSelected = { category = it }
                    )

                    HostelFixDropdown(
                        label = "Urgency / Priority",
                        options = listOf(
                            ComplaintPriority.LOW.displayName,
                            ComplaintPriority.MEDIUM.displayName,
                            ComplaintPriority.HIGH.displayName
                        ),
                        selectedOption = priority,
                        onOptionSelected = { priority = it }
                    )

                    HostelFixDropdown(
                        label = "Maintenance Department",
                        options = Constants.MAINTENANCE_DEPARTMENTS,
                        selectedOption = department,
                        onOptionSelected = { department = it }
                    )
                }
            }

            // Section 2: Room Location Details
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Incident Location",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    HostelFixDropdown(
                        label = "Hostel Residence",
                        options = Constants.HOSTEL_NAMES,
                        selectedOption = hostelName,
                        onOptionSelected = { hostelName = it }
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(modifier = Modifier.weight(1f)) {
                            HostelFixDropdown(
                                label = "Block",
                                options = Constants.HOSTEL_BLOCKS,
                                selectedOption = blockNumber,
                                onOptionSelected = { blockNumber = it }
                            )
                        }
                        Box(modifier = Modifier.weight(1f)) {
                            HostelFixTextField(
                                value = roomNumber,
                                onValueChange = { roomNumber = it },
                                label = "Room No"
                            )
                        }
                    }
                }
            }

            // Section 3: Attachment Photo
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Text(
                        text = "Evidence / Photo Attachment (Optional)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Upload a clear photo to help maintenance diagnose the issue faster.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    if (selectedImageUri != null) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(180.dp)
                                .clip(RoundedCornerShape(12.dp))
                        ) {
                            AsyncImage(
                                model = selectedImageUri,
                                contentDescription = "Attached photo preview",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )

                            IconButton(
                                onClick = { selectedImageUri = null },
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(8.dp)
                                    .background(Color.Black.copy(alpha = 0.6f), shape = RoundedCornerShape(8.dp))
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Remove photo",
                                    tint = Color.White
                                )
                            }
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(120.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .border(
                                    width = 1.5.dp,
                                    color = MaterialTheme.colorScheme.outlineVariant,
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                                .clickable { imagePickerLauncher.launch("image/*") },
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    imageVector = Icons.Default.AddPhotoAlternate,
                                    contentDescription = "Add Photo",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(36.dp)
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Tap to attach photo from gallery",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Submit Button
            HostelFixButton(
                text = "Submit Complaint",
                onClick = {
                    user?.let { resident ->
                        viewModel.submitComplaint(
                            currentUser = resident,
                            title = title,
                            description = description,
                            category = category,
                            priority = priority,
                            department = department,
                            hostel = hostelName,
                            block = blockNumber,
                            room = roomNumber,
                            imageUri = selectedImageUri,
                            aiSummary = aiSummary,
                            aiRecommendation = aiRecommendation
                        )
                    }
                },
                isLoading = uiState.isSubmitting
            )

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}
