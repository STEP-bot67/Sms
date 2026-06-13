package com.example.ui

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.*
import com.example.ui.theme.*
import kotlinx.coroutines.delay

@Composable
fun SectionDetailScreen(
    viewModel: SmsViewModel,
    sectionId: Int,
    modifier: Modifier = Modifier
) {
    val sections by viewModel.sectionsState.collectAsState()
    val section = sections.find { it.id == sectionId } ?: return

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            DetailTopAppBar(
                section = section,
                onBackClick = { viewModel.selectSection(null) }
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Section Policy Statement Panel
            item {
                PolicyStatementCard(section = section)
            }

            // If section is Administration & Control (Section 1), insert the PDF handbook link
            if (section.id == 1) {
                item {
                    SmsPdfManualCard()
                }
            }

            // Subsection details
            items(section.lists) { sub ->
                SubsectionItem(sub = sub)
            }

            // Interactive Widgets Insertion
            item {
                InteractiveWidgetsSpacer(sectionId = section.id, viewModel = viewModel)
            }

            // Standard Quick Checklist if present
            if (section.quickChecklists.isNotEmpty() && section.id != 5 && section.id != 8) {
                item {
                    QuickChecklistCard(checklist = section.quickChecklists)
                }
            }

            // Organization Footer Info
            item {
                FooterInfo()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailTopAppBar(
    section: SmsSection,
    onBackClick: () -> Unit
) {
    CenterAlignedTopAppBar(
        title = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "SMS MANUAL SECTION ${section.number}",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = AtsSky,
                        letterSpacing = 1.sp
                    )
                )
                Text(
                    text = section.title,
                    maxLines = 1,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                )
            }
        },
        navigationIcon = {
            IconButton(
                onClick = onBackClick,
                modifier = Modifier.testTag("back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Return to Dashboard",
                    tint = Color.White
                )
            }
        },
        actions = {
            // Brand Accent Stamp
            Box(
                modifier = Modifier
                    .padding(end = 12.dp)
                    .size(30.dp)
                    .background(Color.White.copy(alpha = 0.15f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = section.icon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
            }
        },
        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
            containerColor = AtsNavy
        )
    )
}

@Composable
fun PolicyStatementCard(section: SmsSection) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = AtsNavy),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.VerifiedUser,
                    contentDescription = "Policy",
                    tint = AtsSky,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = "OFFICIAL SMS POLICY DIRECTIVE",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = AtsSky,
                    letterSpacing = 1.sp
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = section.policyStatement,
                fontSize = 14.sp,
                lineHeight = 22.sp,
                fontWeight = FontWeight.Medium,
                color = Color.White
            )
        }
    }
}

@Composable
fun SmsPdfManualCard(modifier: Modifier = Modifier) {
    val uriHandler = LocalUriHandler.current
    val pdfUrl = "https://drive.google.com/file/d/13_21hTnFw-8QAFzNhoZzQMeZPJN15TaW/view?usp=drivesdk"

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("section_one_pdf_manual_card"),
        colors = CardDefaults.cardColors(containerColor = AtsNavy),
        border = BorderStroke(1.2.dp, AtsSky.copy(alpha = 0.5f)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .clickable { uriHandler.openUri(pdfUrl) }
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // PDF Visual Icon Badge
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(Color.White.copy(alpha = 0.12f), RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.PictureAsPdf,
                    contentDescription = "PDF Document Logo",
                    tint = AtsWarning,
                    modifier = Modifier.size(28.dp)
                )
            }

            // Document Details
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "MANUAL REVISION 4.2",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = AtsSky,
                        letterSpacing = 1.sp
                    )
                    // Verified Badge
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(AtsSuccess.copy(alpha = 0.2f))
                            .padding(horizontal = 4.dp, vertical = 1.dp)
                    ) {
                        Text(
                            text = "OFFICIAL",
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            color = AtsSuccess
                        )
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "ATSL-SMS-MAN-2026.pdf",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Tap to open complete authorized handbook directly from Google Drive.",
                    fontSize = 11.sp,
                    color = Color.LightGray,
                    lineHeight = 15.sp
                )
            }

            // Open Action Arrow
            Icon(
                imageVector = Icons.Default.OpenInNew,
                contentDescription = "Open Document Link",
                tint = AtsSky,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
fun SubsectionItem(sub: SmsSubSection) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = AtsCardSurface),
        border = BorderStroke(1.dp, AtsGrey),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = sub.title,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = AtsNavy
                )
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = sub.content,
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = AtsCharcoal,
                    lineHeight = 22.sp
                )
            )
        }
    }
}

@Composable
fun QuickChecklistCard(checklist: List<String>) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = AtsLightBg),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, AtsGrey)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Checklist,
                    contentDescription = null,
                    tint = AtsBlue,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = "STANDBY ACTIONS CHECKLIST",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = AtsBlue,
                    letterSpacing = 1.sp
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            checklist.forEachIndexed { i, item ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .padding(top = 4.dp)
                            .size(16.dp)
                            .background(AtsBlue, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${i + 1}",
                            fontSize = 9.sp,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    Text(
                        text = item,
                        fontSize = 13.sp,
                        color = AtsCharcoal,
                        lineHeight = 18.sp
                    )
                }
            }
        }
    }
}

@Composable
fun FooterInfo() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        HorizontalDivider(color = AtsGrey)
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "Aviation Technical Services Limited | Quality & Safety Office",
            fontSize = 11.sp,
            color = Color.Gray,
            fontWeight = FontWeight.Medium
        )
        Text(
            text = "Strict Corporate Privacy - Level 2 Compliant Document",
            fontSize = 9.sp,
            color = Color.Gray.copy(alpha = 0.7f),
            modifier = Modifier.padding(top = 2.dp)
        )
    }
}

@Composable
fun InteractiveWidgetsSpacer(
    sectionId: Int,
    viewModel: SmsViewModel
) {
    when (sectionId) {
        1 -> InteractiveAdminAndControlWidget(viewModel = viewModel)
        3 -> InteractiveReportingLog(viewModel = viewModel)
        5 -> InteractiveAuditChecksheet(viewModel = viewModel)
        6 -> InteractiveSafetyQuiz(viewModel = viewModel)
        7 -> InteractiveRiskAssessmentMatrix()
        8 -> InteractiveEmergencyResponseWidget()
        12 -> InteractiveAnnualPlanKpiAdjuster(viewModel = viewModel)
    }
}

// ==========================================
// INTERACTIVE WIDGET 1: SAFETY REPORT ENGINE (SEC 3)
// ==========================================
@Composable
fun InteractiveReportingLog(viewModel: SmsViewModel) {
    val reports by viewModel.reportsState.collectAsState()

    var showForm by remember { mutableStateOf(false) }
    var selectedCategory by remember { mutableStateOf("Hangar Operations") }
    val categories = listOf("Hangar Operations", "Flight Line", "Workshop Tools", "Avionics Unit", "Ground GSE", "Confidential Office")

    var reportTitle by remember { mutableStateOf("") }
    var reportDesc by remember { mutableStateOf("") }
    var reportAction by remember { mutableStateOf("") }
    var reporterName by remember { mutableStateOf("") }
    var selectedSeverity by remember { mutableStateOf("Medium") }
    val severities = listOf("Low", "Medium", "High", "Critical")

    var successMessageVisible by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = AtsCardSurface),
        border = BorderStroke(1.2.dp, AtsBlue),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.PostAdd, contentDescription = null, tint = AtsBlue)
                    Text("SMS INTERACTIVE REPORTING LOG", fontWeight = FontWeight.Bold, color = AtsNavy, fontSize = 14.sp)
                }

                TextButton(onClick = { showForm = !showForm }) {
                    Text(if (showForm) "View Active Logs" else "File New Incident", fontWeight = FontWeight.ExtraBold, color = AtsBlue, fontSize = 11.sp)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (successMessageVisible) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    colors = CardDefaults.cardColors(containerColor = AtsSuccess.copy(alpha = 0.15f))
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = "Success", tint = AtsSuccess)
                        Text(
                            text = "Safety report lodged successfully in ATS Database!",
                            color = AtsSuccess,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                LaunchedEffect(Unit) {
                    delay(3500)
                    successMessageVisible = false
                }
            }

            if (showForm) {
                // LODGING FORM
                Text("Technical Category", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = AtsNavy, modifier = Modifier.padding(bottom = 4.dp))
                // Simple Grid Selector for Categories instead of tricky dropdown
                Row(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val half = categories.size / 2
                    Column(modifier = Modifier.weight(1f)) {
                        categories.take(half).forEach { cat ->
                            CategoryPill(text = cat, isSelected = selectedCategory == cat, onClick = { selectedCategory = cat })
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        categories.drop(half).forEach { cat ->
                            CategoryPill(text = cat, isSelected = selectedCategory == cat, onClick = { selectedCategory = cat })
                        }
                    }
                }

                OutlinedTextField(
                    value = reportTitle,
                    onValueChange = { reportTitle = it },
                    label = { Text("Short Occurrence Title (e.g. Broken Lanyard)") },
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp).testTag("form_title"),
                    singleLine = true
                )

                OutlinedTextField(
                    value = reportDesc,
                    onValueChange = { reportDesc = it },
                    label = { Text("Comprehensive Hazard Description Details") },
                    modifier = Modifier.fillMaxWidth().height(90.dp).padding(bottom = 8.dp).testTag("form_desc"),
                    maxLines = 3
                )

                Row(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Severity Assessment", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = AtsNavy, modifier = Modifier.padding(bottom = 2.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            severities.forEach { sev ->
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(if (selectedSeverity == sev) AtsNavy else AtsLightBg)
                                        .clickable { selectedSeverity = sev }
                                        .padding(vertical = 6.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(sev, fontSize = 10.sp, color = if (selectedSeverity == sev) Color.White else AtsCharcoal, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = reportAction,
                    onValueChange = { reportAction = it },
                    label = { Text("Action taken immediately to recover safety") },
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp).testTag("form_action"),
                    singleLine = true
                )

                OutlinedTextField(
                    value = reporterName,
                    onValueChange = { reporterName = it },
                    label = { Text("Your Name & Surname (Leave empty to submit confidentially)") },
                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp).testTag("form_reporter"),
                    singleLine = true
                )

                Button(
                    onClick = {
                        if (reportTitle.isNotBlank() && reportDesc.isNotBlank()) {
                            viewModel.submitReport(
                                category = selectedCategory,
                                title = reportTitle,
                                description = reportDesc,
                                severity = selectedSeverity,
                                immediateAction = reportAction,
                                reporter = reporterName
                            )
                            // reset inputs
                            reportTitle = ""
                            reportDesc = ""
                            reportAction = ""
                            reporterName = ""
                            showForm = false
                            successMessageVisible = true
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(42.dp).testTag("submit_report_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = AtsBlue),
                    shape = RoundedCornerShape(8.dp),
                    enabled = reportTitle.isNotBlank() && reportDesc.isNotBlank()
                ) {
                    Text("SUBMIT COMPLIANT LOG", fontWeight = FontWeight.Bold)
                }

            } else {
                // HISTORY LOG TIMELINE
                Text(
                    text = "Historical submissions in local databases:",
                    fontSize = 11.sp,
                    color = Color.Gray,
                    modifier = Modifier.padding(bottom = 6.dp)
                )

                reports.forEach { rep ->
                    ReportItemRow(report = rep, onToggleResolve = { viewModel.toggleReport(rep.id) })
                }
            }
        }
    }
}

@Composable
fun CategoryPill(text: String, isSelected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(if (isSelected) AtsActivePill else AtsLightBg)
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp, horizontal = 8.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .background(if (isSelected) AtsBlue else Color.Gray, CircleShape)
            )
            Text(text, fontSize = 10.sp, color = if (isSelected) AtsNavy else AtsCharcoal, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal)
        }
    }
}

@Composable
fun ReportItemRow(report: SafetyReport, onToggleResolve: () -> Unit) {
    val severityColor = when (report.severity) {
        "Critical" -> AtsWarning
        "High" -> Color(0xFFE65F2B)
        "Medium" -> AtsBlue
        else -> Color(0xFF72849A)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(containerColor = AtsLightBg),
        border = BorderStroke(1.dp, AtsGrey)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("[${report.id}] ${report.title}", fontWeight = FontWeight.Bold, color = AtsNavy, fontSize = 13.sp)
                    Text("Location: ${report.category} | ${report.dateString}", fontSize = 11.sp, color = Color.Gray)
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(severityColor.copy(alpha = 0.15f))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(report.severity.uppercase(), fontSize = 9.sp, fontWeight = FontWeight.Bold, color = severityColor)
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(report.description, fontSize = 12.sp, color = AtsCharcoal, lineHeight = 16.sp)

            if (report.immediateAction.isNotEmpty()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Immediate Correction: ${report.immediateAction}",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = AtsSuccess
                )
            }

            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "By: ${report.reporterName}",
                    fontSize = 11.sp,
                    color = Color.Gray
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .clickable(onClick = onToggleResolve)
                        .background(if (report.isResolved) AtsSuccess.copy(alpha = 0.12f) else Color.LightGray.copy(alpha = 0.4f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Icon(
                        imageVector = if (report.isResolved) Icons.Default.Check else Icons.Default.Pending,
                        contentDescription = null,
                        tint = if (report.isResolved) AtsSuccess else Color.Gray,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (report.isResolved) "RESOLVED" else "MARK COMPLIANT",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (report.isResolved) AtsSuccess else Color.Gray
                    )
                }
            }
        }
    }
}

// ==========================================
// INTERACTIVE WIDGET 2: INSPECTOR AUDIT CHECKSHEETS (SEC 5)
// ==========================================
@Composable
fun InteractiveAuditChecksheet(viewModel: SmsViewModel) {
    val auditStates by viewModel.auditStates.collectAsState()
    val totalCount = SmsDataProvider.auditChecklistTemplates.size
    val compliantCount = auditStates.values.count { it == true }
    val nonCompliantCount = auditStates.values.count { it == false }
    val evaluatedCount = auditStates.values.count { it != null }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = AtsCardSurface),
        border = BorderStroke(1.dp, AtsBlue),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.Verified, contentDescription = null, tint = AtsBlue)
                    Text("HANGAR OPERATION SAFETY AUDIT", fontWeight = FontWeight.Bold, color = AtsNavy, fontSize = 14.sp)
                }

                IconButton(onClick = { viewModel.resetAudits() }) {
                    Icon(Icons.Default.RestartAlt, contentDescription = "Reset checklist", tint = Color.Gray, modifier = Modifier.size(18.dp))
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Scorecard Progress
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(AtsLightBg, RoundedCornerShape(8.dp))
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("Audit Completion", fontSize = 11.sp, color = Color.Gray)
                    Text("$evaluatedCount / $totalCount Items Evaluated", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = AtsNavy)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("Result Tally", fontSize = 11.sp, color = Color.Gray)
                    Text("$compliantCount Pass / $nonCompliantCount Fail", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = if (nonCompliantCount > 0) AtsWarning else AtsSuccess)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Items List
            SmsDataProvider.auditChecklistTemplates.forEach { item ->
                val state = auditStates[item.id]
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 6.dp)) {
                        Box(
                            modifier = Modifier
                                .background(AtsActivePill, RoundedCornerShape(4.dp))
                                .padding(horizontal = 4.dp, vertical = 2.dp)
                        ) {
                            Text(item.category.uppercase(), fontSize = 8.sp, fontWeight = FontWeight.Bold, color = AtsNavy)
                        }
                        Text(item.checkText, fontSize = 12.sp, color = AtsCharcoal, modifier = Modifier.padding(top = 2.dp), lineHeight = 16.sp)
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        // Pass Button
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(if (state == true) AtsSuccess else AtsGrey)
                                .clickable { viewModel.setAuditStatus(item.id, true) },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Check, contentDescription = "Pass", tint = if (state == true) Color.White else Color.Gray, modifier = Modifier.size(14.dp))
                        }

                        // Fail Button
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(if (state == false) AtsWarning else AtsGrey)
                                .clickable { viewModel.setAuditStatus(item.id, false) },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Close, contentDescription = "Fail", tint = if (state == false) Color.White else Color.Gray, modifier = Modifier.size(14.dp))
                        }
                    }
                }
                HorizontalDivider(color = AtsGrey.copy(alpha = 0.5f), thickness = 0.5.dp)
            }
        }
    }
}

// ==========================================
// INTERACTIVE WIDGET 3: RECURRENT TRAINING EVALUATOR (SEC 6)
// ==========================================
@Composable
fun InteractiveSafetyQuiz(viewModel: SmsViewModel) {
    val quizHighScore by viewModel.quizHighScore.collectAsState()
    val quizTakenCount by viewModel.quizTakenCount.collectAsState()
    val currentIndex by viewModel.currentQuizIndex.collectAsState()
    val answers by viewModel.quizAnswers.collectAsState()
    val quizFinished by viewModel.quizFinished.collectAsState()
    val lastScore by viewModel.lastQuizScore.collectAsState()

    val currentQuestion = SmsDataProvider.safetyQuiz[currentIndex]
    val selectedOption = answers[currentIndex]

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = AtsCardSurface),
        border = BorderStroke(1.dp, AtsBlue),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.Campaign, contentDescription = null, tint = AtsBlue)
                    Text("RECURRENT SMS TRAINING QUIZ", fontWeight = FontWeight.Bold, color = AtsNavy, fontSize = 14.sp)
                }

                Box(
                    modifier = Modifier
                        .background(AtsNavy, RoundedCornerShape(6.dp))
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text("BEST: $quizHighScore/${SmsDataProvider.safetyQuiz.size}", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (quizFinished) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(Icons.Default.EmojiEvents, contentDescription = "Winner", tint = AtsSky, modifier = Modifier.size(56.dp))
                    Text("QUIZ COMPLETED", fontWeight = FontWeight.Bold, color = AtsNavy, fontSize = 16.sp, modifier = Modifier.padding(top = 8.dp))
                    Text(
                        text = "Score this round: $lastScore / ${SmsDataProvider.safetyQuiz.size}",
                        fontWeight = FontWeight.ExtraBold,
                        color = if (lastScore >= 4) AtsSuccess else AtsWarning,
                        fontSize = 20.sp,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                    Text(
                        text = "Total training sessions completed by you: $quizTakenCount",
                        fontSize = 11.sp,
                        color = Color.Gray,
                        modifier = Modifier.padding(top = 2.dp)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = { viewModel.resetQuizState() },
                        colors = ButtonDefaults.buttonColors(containerColor = AtsBlue),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Retake Training Quiz", fontWeight = FontWeight.Bold)
                    }
                }
            } else {
                // Active Quiz Status Bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Question ${currentIndex + 1} of ${SmsDataProvider.safetyQuiz.size}", fontSize = 11.sp, color = Color.Gray)
                    LinearProgressIndicator(
                        progress = (currentIndex + 1).toFloat() / SmsDataProvider.safetyQuiz.size,
                        color = AtsBlue,
                        trackColor = AtsGrey,
                        modifier = Modifier
                            .width(110.dp)
                            .height(6.dp)
                            .clip(CircleShape)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Question Box
                Text(
                    text = currentQuestion.question,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = AtsNavy,
                    lineHeight = 20.sp,
                    modifier = Modifier.padding(vertical = 4.dp)
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Alternatives
                currentQuestion.options.forEachIndexed { optIndex, optionText ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (selectedOption == optIndex) AtsActivePill else AtsLightBg)
                            .clickable { viewModel.selectQuizAnswer(currentIndex, optIndex) }
                            .padding(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(18.dp)
                                    .background(if (selectedOption == optIndex) AtsBlue else Color.LightGray.copy(alpha = 0.5f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                if (selectedOption == optIndex) {
                                    Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(11.dp))
                                }
                            }
                            Text(optionText, fontSize = 12.sp, color = AtsCharcoal, lineHeight = 16.sp)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Correct Answer Explanation Display (Show only if chosen something)
                if (selectedOption != null) {
                    val isCorrect = selectedOption == currentQuestion.correctAnswerIndex
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp),
                        colors = CardDefaults.cardColors(containerColor = if (isCorrect) AtsSuccess.copy(alpha = 0.12f) else AtsWarning.copy(alpha = 0.12f)),
                        border = BorderStroke(1.dp, if (isCorrect) AtsSuccess.copy(alpha = 0.3f) else AtsWarning.copy(alpha = 0.3f))
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(
                                text = if (isCorrect) "✓ Correct Explanation" else "✗ Incorrect Evaluation",
                                fontWeight = FontWeight.Bold,
                                color = if (isCorrect) AtsSuccess else AtsWarning,
                                fontSize = 11.sp
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(currentQuestion.explanation, fontSize = 11.sp, color = AtsCharcoal, lineHeight = 15.sp)
                        }
                    }
                }

                // Controls Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    OutlinedButton(
                        onClick = { viewModel.previousQuiz() },
                        enabled = currentIndex > 0,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, AtsBlue),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = AtsBlue)
                    ) {
                        Text("PREV", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = { viewModel.advanceQuiz() },
                        enabled = selectedOption != null,
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = AtsBlue)
                    ) {
                        Text(
                            text = if (currentIndex == SmsDataProvider.safetyQuiz.size - 1) "FINISH OUT" else "NEXT",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

// ==========================================
// INTERACTIVE WIDGET 4: 5X5 ICAO RISK ASSESSMENT MATRIX (SEC 7)
// ==========================================
@Composable
fun InteractiveRiskAssessmentMatrix() {
    var severityByNum by remember { mutableStateOf(3) } // 1-5
    var likelihoodByLetter by remember { mutableStateOf("C") } // A-E

    val severitiesNames = listOf(
        "1 - Negligible (Min damage)",
        "2 - Minor (Minor injury/equipment)",
        "3 - Moderate (Serious system incident)",
        "4 - Major (Severe hull asset damage)",
        "5 - Catastrophic (Loss of aircraft)"
    )

    val likelihoodsNames = listOf(
        "A - Frequent (Repeatedly occurs)",
        "B - Occasional (Occurs sometimes)",
        "C - Remote (Unlikely to occur)",
        "D - Improbable (Very rare event)",
        "E - Extremely Improbable (Unbelievable)"
    )

    // Calculate ICAO Index & Color
    // Typical Safety matrix weights: High risk (Red), Med Risk (Orange), Low Risk (Green)
    // Red cases: 5A, 5B, 5C, 4A, 4B, 3A
    // Orange cases: 5D, 4C, 4D, 3B, 3C, 2A, 2B, 1A
    // Green cases: 5E, 4E, 3D, 3E, 2C, 2D, 2E, 1B, 1C, 1D, 1E
    val riskIndex = "${severityByNum}$likelihoodByLetter"
    val (riskClass, riskColor, actionAdvice) = when (riskIndex) {
        "5A", "5B", "5C", "4A", "4B", "3A" -> Triple(
            "HIGH (UNACCEPTABLE)",
            AtsWarning,
            "CRITICAL: Ground operations immediately! Stop aircraft/system. Lodge report into main Civil Aviation Authority loop. Require written Accountable Manager recovery clearance."
        )
        "5D", "4C", "4D", "3B", "3C", "2A", "2B", "1A" -> Triple(
            "MEDIUM (MITIGATION REQUIRED)",
            Color(0xFFE65F2B),
            "WARNING: Establish guarding procedures before continuing. Provide mandatory toolbox briefings and on-scene inspector visual validation sheets."
        )
        else -> Triple(
            "LOW (ACCEPTABLE)",
            AtsSuccess,
            "COMPLIANT: Standard operations authorized. Maintain ongoing visual checking. Catalog parameters in routine shift logs."
        )
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = AtsCardSurface),
        border = BorderStroke(1.dp, AtsBlue),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.Grid4x4, contentDescription = null, tint = AtsBlue)
                Text("ICAO 5X5 SAFETY RISK MATRIX CALCULATOR", fontWeight = FontWeight.Bold, color = AtsNavy, fontSize = 14.sp)
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Selection Controls
            Text("1. Identify Siting Severity", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = AtsNavy)
            ScrollableSelectionRow(
                currentValue = severityByNum,
                values = (1..5).toList(),
                onValueSelected = { severityByNum = it },
                labelGenerator = { "S$it" }
            )
            Text(
                text = severitiesNames[severityByNum - 1],
                fontSize = 11.sp,
                color = Color.Gray,
                modifier = Modifier.padding(bottom = 12.dp, start = 4.dp)
            )

            Text("2. Estimate Likelihood Probability", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = AtsNavy)
            ScrollableSelectionRow(
                currentValue = likelihoodByLetter,
                values = listOf("A", "B", "C", "D", "E"),
                onValueSelected = { likelihoodByLetter = it },
                labelGenerator = { "P-$it" }
            )
            val likelihoodIndex = when (likelihoodByLetter) {
                "A" -> 0; "B" -> 1; "C" -> 2; "D" -> 3; else -> 4
            }
            Text(
                text = likelihoodsNames[likelihoodIndex],
                fontSize = 11.sp,
                color = Color.Gray,
                modifier = Modifier.padding(bottom = 14.dp, start = 4.dp)
            )

            // Result Display Module
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = AtsLightBg),
                border = BorderStroke(1.5.dp, riskColor)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Risk Index Code:", fontSize = 12.sp, color = AtsNavy, fontWeight = FontWeight.SemiBold)
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(riskColor)
                                .padding(horizontal = 12.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "INDEX $riskIndex",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Acceptability Classification:", fontSize = 12.sp, color = AtsNavy, fontWeight = FontWeight.SemiBold)
                        Text(
                            text = riskClass,
                            fontWeight = FontWeight.ExtraBold,
                            color = riskColor,
                            fontSize = 13.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = actionAdvice,
                        fontSize = 12.sp,
                        lineHeight = 18.sp,
                        color = AtsCharcoal,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

@Composable
fun <T> ScrollableSelectionRow(
    currentValue: T,
    values: List<T>,
    onValueSelected: (T) -> Unit,
    labelGenerator: (T) -> String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        values.forEach { valItem ->
            val isSelected = currentValue == valItem
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (isSelected) AtsNavy else AtsGrey)
                    .clickable { onValueSelected(valItem) }
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = labelGenerator(valItem),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isSelected) Color.White else AtsCharcoal
                )
            }
        }
    }
}


// ==========================================
// INTERACTIVE WIDGET 5: EMERGENCY TELEPHONY PROTOCOLS (SEC 8)
// ==========================================
@Composable
fun InteractiveEmergencyResponseWidget() {
    var simulateAlarm by remember { mutableStateOf(false) }
    var alarmBlinkState by remember { mutableStateOf(false) }

    LaunchedEffect(simulateAlarm) {
        if (simulateAlarm) {
            while (simulateAlarm) {
                alarmBlinkState = !alarmBlinkState
                delay(600)
            }
        } else {
            alarmBlinkState = false
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = AtsCardSurface),
        border = BorderStroke(1.2.dp, if (alarmBlinkState) AtsWarning else AtsBlue),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = null,
                        tint = if (alarmBlinkState) AtsWarning else AtsBlue
                    )
                    Text("ERP SIMULATION & CONTACT DECK", fontWeight = FontWeight.Bold, color = AtsNavy, fontSize = 14.sp)
                }

                Switch(
                    checked = simulateAlarm,
                    onCheckedChange = { simulateAlarm = it },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = AtsWarning,
                        uncheckedThumbColor = Color.Gray,
                        uncheckedTrackColor = AtsGrey
                    ),
                    modifier = Modifier.scale(0.8f)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            AnimatedVisibility(
                visible = simulateAlarm,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (alarmBlinkState) AtsWarning.copy(alpha = 0.22f) else AtsWarning.copy(alpha = 0.08f)
                    ),
                    border = BorderStroke(1.5.dp, AtsWarning)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Default.Emergency, contentDescription = "Alarm", tint = AtsWarning)
                            Text("SIMULATED HANGAR EMERGENCY ALARM ACTIVE", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = AtsWarning)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Sirens triggered in Assembly Hangar Bay A and Hangar B. Immediately execute emergency evacuation sequence and call Civil Aviation Response teams.",
                            fontSize = 11.sp,
                            color = AtsCharcoal,
                            lineHeight = 15.sp
                        )
                    }
                }
            }

            // Checklist
            Text("Immediate ERP Airside Actions:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = AtsNavy, modifier = Modifier.padding(bottom = 4.dp))
            val erpChecklist = listOf(
                "Verify evacuation pathways are clear of heavy vehicle GSE",
                "Disconnect auxiliary power items and active high pressure rigs",
                "Escort visiting contractors to North Apron Assembly Area"
            )
            erpChecklist.forEachIndexed { idx, rule ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Default.ArrowRight, contentDescription = null, tint = AtsBlue, modifier = Modifier.size(16.dp))
                    Text(rule, fontSize = 12.sp, color = AtsCharcoal, lineHeight = 16.sp)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Quick dial roster
            Text("ATSL Urgent Safety Telephone Directory:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = AtsNavy, modifier = Modifier.padding(bottom = 6.dp))
            val directories = listOf(
                "Safety Commander (Captain Vance)" to "+44 207 946 0122",
                "Hangar A Duty Desk" to "+44 207 946 0451",
                "Civil Airport Tower ATC" to "+44 207 946 0911",
                "Regulatory Quality QA Office" to "+44 207 946 0884"
            )

            directories.forEach { dir ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .background(AtsLightBg, RoundedCornerShape(6.dp))
                        .padding(vertical = 6.dp, horizontal = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(dir.first, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = AtsNavy)
                        Text(dir.second, fontSize = 11.sp, color = Color.Gray)
                    }

                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .background(AtsBlue, CircleShape)
                            .clickable { /* Simulate telephone outbound dial */ },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Call, contentDescription = "Dial", tint = Color.White, modifier = Modifier.size(12.dp))
                    }
                }
            }
        }
    }
}

// ==========================================
// INTERACTIVE WIDGET 6: YEAR 2026 KPI ADJUSTMENT COCKPIT (SEC 12)
// ==========================================
@Composable
fun InteractiveAnnualPlanKpiAdjuster(viewModel: SmsViewModel) {
    val kpis by viewModel.kpiState.collectAsState()

    val currentIncidents = kpis["ground_incidents"] ?: 0
    val currentQA = kpis["qa_score"] ?: 96
    val currentTraining = kpis["training_pct"] ?: 90
    val currentResolution = kpis["resolution_days"] ?: 5

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = AtsCardSurface),
        border = BorderStroke(1.dp, AtsBlue),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.TrendingUp, contentDescription = null, tint = AtsBlue)
                Text("SMS KPI COCKPIT & PERFORMANCE GOALS", fontWeight = FontWeight.Bold, color = AtsNavy, fontSize = 14.sp)
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Tweak values of annual KPIs manually as reports are filed or resolved to visualize instant effects on General Compliance scores.",
                fontSize = 12.sp,
                color = Color.Gray,
                lineHeight = 16.sp,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            // KPI 1: Ground incidents
            KpiControlSlider(
                label = "Annual Ground Incidents (Target: 0)",
                value = currentIncidents.toFloat(),
                range = 0f..5f,
                steps = 4,
                valueDisplay = "$currentIncidents occurrences",
                onValueChange = { viewModel.updateKpi("ground_incidents", it.toInt()) },
                trackColor = if (currentIncidents == 0) AtsSuccess else AtsWarning
            )

            Spacer(modifier = Modifier.height(8.dp))

            // KPI 2: Hangar Compliance
            KpiControlSlider(
                label = "Hangar Quality Audit Rank (Target: >95%)",
                value = currentQA.toFloat(),
                range = 80f..100f,
                steps = 19,
                valueDisplay = "$currentQA% compliance score",
                onValueChange = { viewModel.updateKpi("qa_score", it.toInt()) },
                trackColor = if (currentQA >= 95) AtsSuccess else AtsWarning
            )

            Spacer(modifier = Modifier.height(8.dp))

            // KPI 3: Training compliance
            KpiControlSlider(
                label = "Recurrent Training Compliance (Target: 100%)",
                value = currentTraining.toFloat(),
                range = 50f..100f,
                steps = 49,
                valueDisplay = "$currentTraining% employees briefs",
                onValueChange = { viewModel.updateKpi("training_pct", it.toInt()) },
                trackColor = if (currentTraining == 100) AtsSuccess else AtsBlue
            )

            Spacer(modifier = Modifier.height(8.dp))

            // KPI 4: Mean resolution days
            KpiControlSlider(
                label = "Mean Resolution Delay (Target: <7 days)",
                value = currentResolution.toFloat(),
                range = 1f..15f,
                steps = 13,
                valueDisplay = "$currentResolution working days",
                onValueChange = { viewModel.updateKpi("resolution_days", it.toInt()) },
                trackColor = if (currentResolution < 7) AtsSuccess else AtsWarning
            )
        }
    }
}

@Composable
fun KpiControlSlider(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    steps: Int,
    valueDisplay: String,
    onValueChange: (Float) -> Unit,
    trackColor: Color
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(label, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = AtsNavy)
            Text(valueDisplay, fontSize = 11.sp, color = trackColor, fontWeight = FontWeight.Bold)
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = range,
            steps = steps,
            colors = SliderDefaults.colors(
                thumbColor = AtsBlue,
                activeTrackColor = trackColor,
                inactiveTrackColor = AtsGrey
            ),
            modifier = Modifier.height(28.dp)
        )
    }
}

// ==========================================
// INTERACTIVE WIDGET 7: ADMIN & DOCUMENT CONTROL COCKPIT (SEC 1)
// ==========================================
@Composable
fun InteractiveAdminAndControlWidget(viewModel: SmsViewModel) {
    val revisions by viewModel.revisionRequests.collectAsState()
    val copyholders by viewModel.copyholderStatuses.collectAsState()

    var showForm by remember { mutableStateOf(false) }
    var proposerName by remember { mutableStateOf("") }
    var affectedSection by remember { mutableStateOf("Section 1.3 - Controlled Distribution") }
    var descText by remember { mutableStateOf("") }
    var reasonText by remember { mutableStateOf("") }

    var selectedTab by remember { mutableStateOf(0) } // 0: Revision Requests, 1: Controlled Distribution

    var isAccountableManagerView by remember { mutableStateOf(false) }
    var successMessage by remember { mutableStateOf("") }

    Card(
        modifier = Modifier.fillMaxWidth().testTag("admin_control_widget"),
        colors = CardDefaults.cardColors(containerColor = AtsCardSurface),
        border = BorderStroke(1.2.dp, AtsBlue),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Widget Title Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = "Admin Control",
                        tint = AtsBlue,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "ADMIN REVISION COCKPIT",
                        fontWeight = FontWeight.Bold,
                        color = AtsNavy,
                        fontSize = 13.sp,
                        letterSpacing = 0.5.sp
                    )
                }

                // Role Switcher
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (isAccountableManagerView) AtsWarning.copy(alpha = 0.15f) else AtsGrey)
                        .clickable { isAccountableManagerView = !isAccountableManagerView }
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Icon(
                        imageVector = if (isAccountableManagerView) Icons.Default.SupervisorAccount else Icons.Default.Person,
                        contentDescription = null,
                        tint = if (isAccountableManagerView) AtsWarning else AtsNavy,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = if (isAccountableManagerView) "MGMT VIEW" else "TECH VIEW",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isAccountableManagerView) AtsWarning else AtsNavy
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Sub-Navigation Tabs
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = AtsLightBg,
                contentColor = AtsBlue,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(38.dp)
                    .clip(RoundedCornerShape(8.dp))
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0; showForm = false },
                    text = { Text("AMENDMENT LOGS", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1; showForm = false },
                    text = { Text("COPYHOLDERS", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            if (successMessage.isNotEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                    colors = CardDefaults.cardColors(containerColor = AtsSuccess.copy(alpha = 0.12f)),
                    border = BorderStroke(1.dp, AtsSuccess.copy(alpha = 0.3f))
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = "Success", tint = AtsSuccess, modifier = Modifier.size(16.dp))
                        Text(successMessage, color = AtsSuccess, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
                LaunchedEffect(successMessage) {
                    delay(3000)
                    successMessage = ""
                }
            }

            if (selectedTab == 0) {
                // TAB 0: AMENDMENT REVISION LOG
                if (showForm) {
                    // amendment request form
                    Text("Propose System Revision", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = AtsNavy)
                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = proposerName,
                        onValueChange = { proposerName = it },
                        label = { Text("Proposer Name & Department", fontSize = 11.sp) },
                        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = affectedSection,
                        onValueChange = { affectedSection = it },
                        label = { Text("Affected Manual Section", fontSize = 11.sp) },
                        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = descText,
                        onValueChange = { descText = it },
                        label = { Text("Proposed amendment description...", fontSize = 11.sp) },
                        modifier = Modifier.fillMaxWidth().height(80.dp).padding(bottom = 8.dp),
                        maxLines = 3
                    )

                    OutlinedTextField(
                        value = reasonText,
                        onValueChange = { reasonText = it },
                        label = { Text("Safety/QA objective reason...", fontSize = 11.sp) },
                        modifier = Modifier.fillMaxWidth().height(60.dp).padding(bottom = 12.dp),
                        maxLines = 2
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { showForm = false },
                            modifier = Modifier.weight(1f).height(38.dp),
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, AtsBlue)
                        ) {
                            Text("Cancel", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = AtsBlue)
                        }

                        Button(
                            onClick = {
                                if (descText.isNotBlank()) {
                                    viewModel.submitRevisionRequest(
                                        proposer = proposerName,
                                        affectedSection = affectedSection,
                                        description = descText,
                                        reason = reasonText
                                    )
                                    proposerName = ""
                                    affectedSection = "Section 1.3 - Controlled Distribution"
                                    descText = ""
                                    reasonText = ""
                                    showForm = false
                                    successMessage = "Revision Request logged! Pending executive review."
                                }
                            },
                            enabled = descText.isNotBlank(),
                            modifier = Modifier.weight(1f).height(38.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = AtsBlue),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Log Request", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                } else {
                    // List revisions
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Revision Proposal Queue",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Gray
                        )
                        TextButton(
                            onClick = { showForm = true },
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Propose Amendment", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    revisions.forEach { rev ->
                        Card(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            colors = CardDefaults.cardColors(containerColor = AtsLightBg),
                            border = BorderStroke(1.dp, AtsGrey)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(rev.affectedSection, fontWeight = FontWeight.Bold, color = AtsNavy, fontSize = 12.sp)
                                        Text("By ${rev.proposer} | Proposed: ${rev.dateString}", fontSize = 10.sp, color = Color.Gray)
                                    }

                                    // Status Badge
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(
                                                when (rev.isApproved) {
                                                    true -> AtsSuccess.copy(alpha = 0.15f)
                                                    false -> AtsWarning.copy(alpha = 0.15f)
                                                    else -> Color.Gray.copy(alpha = 0.15f)
                                                }
                                            )
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = when (rev.isApproved) {
                                                true -> "COMMITTED"
                                                false -> "REJECTED"
                                                else -> "PENDING QA"
                                            },
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = when (rev.isApproved) {
                                                true -> AtsSuccess
                                                false -> AtsWarning
                                                else -> Color.Gray
                                            }
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(6.dp))
                                Text(rev.description, fontSize = 11.sp, color = AtsCharcoal, lineHeight = 16.sp)

                                if (rev.reason.isNotEmpty()) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text("Safety Objective: ${rev.reason}", fontSize = 10.sp, color = AtsBlue, fontWeight = FontWeight.Medium)
                                }

                                // If user is Accountable Manager, show Approve/Reject controls
                                if (isAccountableManagerView && rev.isApproved == null) {
                                    Spacer(modifier = Modifier.height(10.dp))
                                    HorizontalDivider(color = AtsGrey)
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Button(
                                            onClick = {
                                                viewModel.setRevisionApprovalStatus(rev.id, true)
                                                successMessage = "Revision ${rev.id} signed off & approved!"
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = AtsSuccess),
                                            shape = RoundedCornerShape(6.dp),
                                            modifier = Modifier.weight(1f).height(30.dp),
                                            contentPadding = PaddingValues(0.dp)
                                        ) {
                                            Icon(Icons.Default.Edit, contentDescription = null, tint = Color.White, modifier = Modifier.size(12.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Approve & Commit", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                        }

                                        OutlinedButton(
                                            onClick = {
                                                viewModel.setRevisionApprovalStatus(rev.id, false)
                                                successMessage = "Revision ${rev.id} declined."
                                            },
                                            shape = RoundedCornerShape(6.dp),
                                            border = BorderStroke(1.dp, AtsWarning),
                                            modifier = Modifier.weight(0.4f).height(30.dp),
                                            contentPadding = PaddingValues(0.dp)
                                        ) {
                                            Text("Reject", fontSize = 10.sp, color = AtsWarning, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                // TAB 1: CONTROLLED COPY REGISTER & ACKNOWLEDGEMENTS
                Text(
                    text = "Controlled Document Distributees",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Gray,
                    modifier = Modifier.padding(bottom = 6.dp)
                )

                // List Distributees
                copyholders.forEach { status ->
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        colors = CardDefaults.cardColors(containerColor = AtsLightBg),
                        border = BorderStroke(1.dp, AtsGrey)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp).fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(status.name, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = AtsNavy)
                                Text(status.role, fontSize = 10.sp, color = Color.Gray)
                                if (status.acknowledged && status.timestamp.isNotEmpty()) {
                                    Text("Received: ${status.timestamp}", fontSize = 9.sp, color = AtsSuccess, fontWeight = FontWeight.Medium)
                                } else {
                                    Text("Awaiting verification for Revision 4.2", fontSize = 9.sp, color = AtsWarning, fontWeight = FontWeight.Medium)
                                }
                            }

                            // Acknowledge Toggle Button
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (status.acknowledged) AtsSuccess.copy(alpha = 0.12f) else Color.LightGray.copy(alpha = 0.4f))
                                    .clickable {
                                        viewModel.toggleCopyholderAcknowledgement(status.name)
                                        successMessage = if (!status.acknowledged) "${status.name} has validated document receipt!" else "${status.name} status reset."
                                    }
                                    .padding(horizontal = 8.dp, vertical = 6.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = if (status.acknowledged) Icons.Default.CheckCircle else Icons.Default.Info,
                                        contentDescription = null,
                                        tint = if (status.acknowledged) AtsSuccess else Color.Gray,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = if (status.acknowledged) "VERIFIED" else "SIGN RECEIPT",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (status.acknowledged) AtsSuccess else AtsNavy
                                    )
                                }
                            }
                        }
                    }
                }

                val allAcknowledged = copyholders.all { it.acknowledged }
                Spacer(modifier = Modifier.height(10.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = if (allAcknowledged) AtsSuccess.copy(alpha = 0.1f) else AtsWarning.copy(alpha = 0.1f)),
                    border = BorderStroke(1.dp, if (allAcknowledged) AtsSuccess.copy(alpha = 0.3f) else AtsWarning.copy(alpha = 0.3f))
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = if (allAcknowledged) Icons.Default.AssignmentTurnedIn else Icons.Default.Info,
                            contentDescription = null,
                            tint = if (allAcknowledged) AtsSuccess else AtsWarning
                        )
                        Column {
                            Text(
                                text = if (allAcknowledged) "DISTRIBUTION STATUS: FULLY SYNCHRONIZED" else "DISTRIBUTION STATUS: OUTSTANDING RECEIPTS",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (allAcknowledged) AtsSuccess else AtsWarning
                            )
                            Text(
                                text = if (allAcknowledged) "All 4 critical controlled copyholders are confirmed working on revision 4.2." else "Wait for Helen Croft or Harold Holt to mark copyholder acceptance.",
                                fontSize = 10.sp,
                                color = AtsCharcoal,
                                lineHeight = 14.sp
                            )
                        }
                    }
                }
            }
        }
    }
}
