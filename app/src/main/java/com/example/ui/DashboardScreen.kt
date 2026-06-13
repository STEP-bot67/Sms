package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.SmsSection
import com.example.ui.theme.*

@Composable
fun DashboardScreen(
    viewModel: SmsViewModel,
    modifier: Modifier = Modifier
) {
    val sections by viewModel.sectionsState.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val reports by viewModel.reportsState.collectAsState()
    val kpis by viewModel.kpiState.collectAsState()

    val pendingReportsCount = reports.count { !it.isResolved }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.statusBars)
    ) {
        // Prestige Aviation Brand Header
        HeaderSection()

        // Core Safety Status & Overview Hub
        StatsSection(
            pendingReportsCount = pendingReportsCount,
            kpis = kpis,
            onQuickReportClick = { viewModel.selectSection(3) },
            onQuickMatrixClick = { viewModel.selectSection(7) }
        )

        // Live Search Bar
        SearchSection(
            query = searchQuery,
            onQueryChange = { viewModel.updateSearchQuery(it) }
        )

        // 12 SMS Manual Sections Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "SYSTEM MANUAL SECTIONS",
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    letterSpacing = 1.2.sp
                )
            )
            if (searchQuery.isNotEmpty()) {
                Text(
                    text = "Found ${sections.size} matching",
                    style = MaterialTheme.typography.bodySmall,
                    color = AtsBlue
                )
            }
        }

        if (sections.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.SearchOff,
                        contentDescription = "No results",
                        tint = AtsBlue.copy(alpha = 0.5f),
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "No manual sections found",
                        fontWeight = FontWeight.SemiBold,
                        color = AtsCharcoal
                    )
                    Text(
                        text = "Try adjusting your search criteria",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray
                    )
                }
            }
        } else {
            // Dynamic Grid for the 12 Manual Buttons / Cards
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 165.dp),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .testTag("manual_grid")
            ) {
                items(sections, key = { it.id }) { section ->
                    ManualSectionCard(
                        section = section,
                        onClick = { viewModel.selectSection(section.id) }
                    )
                }
            }
        }
    }
}

@Composable
fun HeaderSection() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.horizontalGradient(
                    colors = listOf(AtsNavy, AtsBlue)
                )
            )
            .padding(vertical = 18.dp, horizontal = 20.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Custom Adaptive Shield Logo
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .background(Color.White, RoundedCornerShape(10.dp))
                    .padding(2.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Shield,
                    contentDescription = "Shield Logo",
                    tint = AtsNavy,
                    modifier = Modifier.size(38.dp)
                )
                Icon(
                    imageVector = Icons.Default.FlightTakeoff,
                    contentDescription = "Plane",
                    tint = AtsSky,
                    modifier = Modifier.size(20.dp)
                )
            }

            Column {
                Text(
                    text = "AVIATION TECHNICAL SERVICES LTD",
                    style = MaterialTheme.typography.titleSmall.copy(
                        color = AtsSky,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                )
                Text(
                    text = "SAFETY MANAGEMENT SYSTEM",
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.5.sp
                    )
                )
            }
        }
    }
}

@Composable
fun StatsSection(
    pendingReportsCount: Int,
    kpis: Map<String, Int>,
    onQuickReportClick: () -> Unit,
    onQuickMatrixClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        colors = CardDefaults.cardColors(containerColor = AtsCardSurface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = BorderStroke(1.dp, AtsGrey)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .background(AtsSuccess, CircleShape)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "ORGANIZATION SAFETY STATE: COMPLIANT",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = AtsSuccess
                    )
                }

                Text(
                    text = "VER. 4.2",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = AtsBlue
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Progress Indicators Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Ground Incidents State
                StatGauge(
                    label = "Incidents '26",
                    value = "${kpis["ground_incidents"] ?: 0}",
                    color = if ((kpis["ground_incidents"] ?: 0) == 0) AtsSuccess else AtsWarning
                )

                DividerVertical()

                // QA Audit Score
                StatGauge(
                    label = "Last Hangar Audit",
                    value = "${kpis["qa_score"] ?: 96}%",
                    color = if ((kpis["qa_score"] ?: 96) >= 95) AtsSuccess else AtsWarning
                )

                DividerVertical()

                // Training Course Complete
                StatGauge(
                    label = "SMS Training",
                    value = "${kpis["training_pct"] ?: 90}%",
                    color = AtsBlue
                )

                DividerVertical()

                // Hazard Queue
                StatGauge(
                    label = "Open Reports",
                    value = "$pendingReportsCount",
                    color = if (pendingReportsCount == 0) AtsSuccess else AtsWarning
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Quick Operations Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onQuickReportClick,
                    modifier = Modifier.weight(1f).height(38.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AtsBlue),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Lodge",
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("File Hazard Report", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }

                OutlinedButton(
                    onClick = onQuickMatrixClick,
                    modifier = Modifier.weight(1f).height(38.dp),
                    border = BorderStroke(1.dp, AtsBlue),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = AtsBlue),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.GridOn,
                        contentDescription = "Matrix",
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("ICAO Risk Calculator", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun DividerVertical() {
    Box(
        modifier = Modifier
            .width(1.dp)
            .height(34.dp)
            .background(AtsGrey)
    )
}

@Composable
fun StatGauge(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = value, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = color)
        Text(text = label, fontSize = 10.sp, color = Color.Gray, fontWeight = FontWeight.Medium)
    }
}

@Composable
fun SearchSection(
    query: String,
    onQueryChange: (String) -> Unit
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .testTag("search_bar"),
        placeholder = { Text("Search manual sections, policies, forms...", fontSize = 14.sp) },
        leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search", tint = AtsBlue) },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(Icons.Default.Clear, contentDescription = "Clear search", tint = Color.Gray)
                }
            }
        },
        singleLine = true,
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White,
            focusedBorderColor = AtsBlue,
            unfocusedBorderColor = AtsGrey
        ),
        shape = RoundedCornerShape(12.dp)
    )
}

@Composable
fun ManualSectionCard(
    section: SmsSection,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag("manual_card_${section.id}"),
        colors = CardDefaults.cardColors(containerColor = AtsCardSurface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        border = BorderStroke(1.dp, AtsGrey)
    ) {
        Column(
            modifier = Modifier
                .padding(14.dp)
                .fillMaxWidth()
        ) {
            // Number and Icon Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Section Index Badge
                Box(
                    modifier = Modifier
                        .background(AtsActivePill, RoundedCornerShape(6.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "SEC ${section.number}",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = AtsNavy
                    )
                }

                // Section Action Icon with background glow
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .background(AtsLightBg, RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = section.icon,
                        contentDescription = section.title,
                        tint = AtsBlue,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Section Title
            Text(
                text = section.title,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = AtsNavy,
                    lineHeight = 20.sp
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            // Short dynamic helper description
            Text(
                text = section.subtitle,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontWeight = FontWeight.Normal,
                    color = AtsBlue,
                    fontSize = 11.sp
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 2.dp)
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Action Affordance at Card Bottom
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.End
            ) {
                Text(
                    text = "Open Chapter",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = AtsBlue
                )
                Spacer(modifier = Modifier.width(2.dp))
                Icon(
                    imageVector = Icons.Default.ArrowForward,
                    contentDescription = null,
                    tint = AtsBlue,
                    modifier = Modifier.size(12.dp)
                )
            }
        }
    }
}
