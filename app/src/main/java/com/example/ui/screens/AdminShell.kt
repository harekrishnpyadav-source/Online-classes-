package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.FolderCopy
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.LiveTv
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.StopCircle
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.BiharBoardCurriculum
import com.example.data.model.PaymentStatus
import com.example.data.model.Roles
import com.example.data.model.tr
import com.example.ui.CoachingUiState
import com.example.ui.CoachingViewModel
import com.example.ui.OverlayScreen
import com.example.ui.components.EmptyStateBox
import com.example.ui.components.LanguageTogglePill
import com.example.ui.components.LivePulseBadge
import com.example.ui.components.MetricTile
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusBadge
import com.example.ui.components.formatTimestamp

private enum class AdminTab(val icon: ImageVector, val labelEn: String, val labelHi: String) {
    OVERVIEW(Icons.Rounded.Dashboard, "Overview", "डैशबोर्ड"),
    LIVE(Icons.Rounded.LiveTv, "Live", "लाइव"),
    CONTENT(Icons.Rounded.FolderCopy, "Content", "सामग्री"),
    FEES(Icons.Rounded.Payments, "Fees", "फीस"),
    MANAGE(Icons.Rounded.Groups, "People", "छात्र"),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminShell(
    state: CoachingUiState,
    viewModel: CoachingViewModel,
    isDarkTheme: Boolean,
) {
    val lang = state.language
    var currentTab by rememberSaveable { mutableStateOf(AdminTab.OVERVIEW) }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 720.dp

        Scaffold(
            contentWindowInsets = WindowInsets.navigationBars,
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background,
                    ),
                    title = {
                        Column {
                            Text(
                                text = tr(lang, "Admin Console", "एडमिन कंसोल"),
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.primary,
                            )
                            Text(
                                text = Roles.AUTHORIZED_ADMIN_EMAIL,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    },
                    actions = {
                        LanguageTogglePill(language = lang, onToggle = viewModel::setLanguage)
                        IconButton(onClick = { viewModel.toggleDarkMode(isDarkTheme) }) {
                            Icon(
                                if (isDarkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                                contentDescription = "Toggle theme",
                            )
                        }
                        IconButton(
                            onClick = viewModel::logout,
                            modifier = Modifier.testTag("admin_logout_button"),
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = "Logout")
                        }
                    },
                )
            },
            bottomBar = {
                if (!useRail) {
                    NavigationBar {
                        AdminTab.entries.forEach { tab ->
                            NavigationBarItem(
                                selected = currentTab == tab,
                                onClick = { currentTab = tab },
                                icon = { Icon(tab.icon, contentDescription = tab.labelEn) },
                                label = { Text(tr(lang, tab.labelEn, tab.labelHi), maxLines = 1) },
                                modifier = Modifier.testTag("admin_nav_${tab.name.lowercase()}"),
                            )
                        }
                    }
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (useRail) {
                    NavigationRail(modifier = Modifier.fillMaxHeight()) {
                        Spacer(Modifier.height(12.dp))
                        AdminTab.entries.forEach { tab ->
                            NavigationRailItem(
                                selected = currentTab == tab,
                                onClick = { currentTab = tab },
                                icon = { Icon(tab.icon, contentDescription = tab.labelEn) },
                                label = { Text(tr(lang, tab.labelEn, tab.labelHi)) },
                            )
                        }
                    }
                }
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    Box(
                        modifier = Modifier
                            .widthIn(max = 920.dp)
                            .fillMaxSize(),
                    ) {
                        when (currentTab) {
                            AdminTab.OVERVIEW -> AdminOverviewTab(
                                state = state,
                                viewModel = viewModel,
                                onNavigate = { currentTab = it },
                            )
                            AdminTab.LIVE -> AdminLiveTab(state = state, viewModel = viewModel)
                            AdminTab.CONTENT -> AdminContentTab(state = state, viewModel = viewModel)
                            AdminTab.FEES -> AdminFeesTab(state = state, viewModel = viewModel)
                            AdminTab.MANAGE -> AdminPeopleAndNoticesTab(state = state, viewModel = viewModel)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminOverviewTab(
    state: CoachingUiState,
    viewModel: CoachingViewModel,
    onNavigate: (AdminTab) -> Unit,
) {
    val lang = state.language
    val paidEnrollments = state.allEnrollments.filter { it.paymentStatus == PaymentStatus.PAID }
    val pendingEnrollments = state.allEnrollments.filter { it.paymentStatus == PaymentStatus.PENDING }
    val totalCollected = paidEnrollments.sumOf { it.amountPaidInr }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Icon(
                        Icons.Rounded.AdminPanelSettings,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(34.dp),
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            tr(lang, "Ideal Path Control Center", "आइडियल पाथ नियंत्रण केंद्र"),
                            style = MaterialTheme.typography.titleLarge,
                        )
                        Text(
                            tr(
                                lang,
                                "Authorized Owner Session • Full management enabled",
                                "अधिकृत एडमिन सत्र • पूर्ण नियंत्रण सक्रिय",
                            ),
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }
            }
        }

        // KPI Grid
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricTile(
                    label = tr(lang, "Live Now", "लाइव क्लास"),
                    value = "${state.liveNow.size}",
                    icon = Icons.Rounded.LiveTv,
                    accent = MaterialTheme.colorScheme.error,
                    modifier = Modifier.weight(1f),
                )
                MetricTile(
                    label = tr(lang, "Recorded", "रिकॉर्डेड"),
                    value = "${state.recordedClasses.size}",
                    icon = Icons.Rounded.VideoLibrary,
                    accent = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f),
                )
                MetricTile(
                    label = tr(lang, "PDFs", "नोट्स"),
                    value = "${state.studyMaterials.size}",
                    icon = Icons.Rounded.Description,
                    accent = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.weight(1f),
                )
            }
        }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricTile(
                    label = tr(lang, "Students", "कुल छात्र"),
                    value = "${state.students.size}",
                    icon = Icons.Rounded.Groups,
                    accent = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.weight(1f),
                )
                MetricTile(
                    label = tr(lang, "Fees Paid", "प्राप्त फीस"),
                    value = "₹$totalCollected",
                    icon = Icons.Rounded.Payments,
                    accent = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.weight(1f),
                )
                MetricTile(
                    label = tr(lang, "Pending", "लंबित"),
                    value = "${pendingEnrollments.size}",
                    icon = Icons.Rounded.Campaign,
                    accent = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.weight(1f),
                )
            }
        }

        item { SectionHeader(title = tr(lang, "Quick Actions", "त्वरित कार्य")) }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = { onNavigate(AdminTab.LIVE) },
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("quick_start_live"),
                ) {
                    Icon(Icons.Rounded.LiveTv, null, Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(tr(lang, "Start Live", "लाइव शुरू"))
                }
                OutlinedButton(
                    onClick = { onNavigate(AdminTab.CONTENT) },
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp),
                ) {
                    Icon(Icons.Rounded.FolderCopy, null, Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(tr(lang, "Add Content", "सामग्री जोड़ें"))
                }
            }
        }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = { onNavigate(AdminTab.FEES) },
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp),
                ) {
                    Icon(Icons.Rounded.Payments, null, Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(tr(lang, "Manage Fees", "फीस प्रबंध"))
                }
                OutlinedButton(
                    onClick = { onNavigate(AdminTab.MANAGE) },
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp),
                ) {
                    Icon(Icons.Rounded.Campaign, null, Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(tr(lang, "Notices", "सूचनाएँ"))
                }
            }
        }

        if (state.liveNow.isNotEmpty()) {
            item {
                val active = state.liveNow.first()
                Card(
                    onClick = { viewModel.pushOverlay(OverlayScreen.LiveRoom(active.id)) },
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            LivePulseBadge()
                            Spacer(Modifier.height(4.dp))
                            Text(active.title, style = MaterialTheme.typography.titleMedium)
                            Text(active.chapterName, style = MaterialTheme.typography.bodySmall)
                        }
                        Button(onClick = { viewModel.pushOverlay(OverlayScreen.LiveRoom(active.id)) }) {
                            Text(tr(lang, "Open Room", "कक्ष खोलें"))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminLiveTab(
    state: CoachingUiState,
    viewModel: CoachingViewModel,
) {
    val lang = state.language
    var selectedSubjectId by rememberSaveable { mutableStateOf("math") }
    val selectedSubject = BiharBoardCurriculum.byId(selectedSubjectId)
    var selectedChapter by rememberSaveable(selectedSubjectId) {
        mutableStateOf(selectedSubject.chapters.first())
    }
    var title by rememberSaveable { mutableStateOf("") }
    var streamUrl by rememberSaveable { mutableStateOf("") }
    var endingLiveId by rememberSaveable { mutableStateOf<Long?>(null) }
    var recordingAttachUri by rememberSaveable { mutableStateOf("") }

    if (endingLiveId != null) {
        AlertDialog(
            onDismissRequest = { endingLiveId = null },
            title = { Text(tr(lang, "End Live & Publish Recording", "लाइव समाप्त करें व रिकॉर्डिंग प्रकाशित करें")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        tr(
                            lang,
                            "This stops the live session and automatically saves it under Recorded Classes in the same Subject & Chapter.",
                            "यह लाइव क्लास समाप्त करके इसे स्वतः रिकॉर्डेड क्लास अनुभाग में प्रकाशित कर देगा।",
                        ),
                        style = MaterialTheme.typography.bodySmall,
                    )
                    OutlinedTextField(
                        value = recordingAttachUri,
                        onValueChange = { recordingAttachUri = it },
                        label = { Text(tr(lang, "Optional Recording Video URL", "वैकल्पिक रिकॉर्डिंग वीडियो लिंक")) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    onClick = {
                        val id = endingLiveId ?: return@Button
                        viewModel.endLiveAndPublish(id, recordingAttachUri, closeRoom = false)
                        endingLiveId = null
                        recordingAttachUri = ""
                    },
                ) {
                    Text(tr(lang, "End & Publish", "समाप्त व सेव करें"))
                }
            },
            dismissButton = {
                TextButton(onClick = { endingLiveId = null }) {
                    Text(tr(lang, "Cancel", "रद्द करें"))
                }
            },
        )
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        tr(lang, "Start a New Live Class", "नई लाइव क्लास शुरू करें"),
                        style = MaterialTheme.typography.titleLarge,
                    )
                    Text(
                        tr(lang, "Select Subject", "विषय चुनें"),
                        style = MaterialTheme.typography.labelLarge,
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(BiharBoardCurriculum.subjects, key = { it.id }) { subject ->
                            FilterChip(
                                selected = selectedSubjectId == subject.id,
                                onClick = { selectedSubjectId = subject.id },
                                label = { Text(subject.displayName(lang)) },
                            )
                        }
                    }
                    Text(
                        tr(lang, "Select Chapter", "अध्याय चुनें"),
                        style = MaterialTheme.typography.labelLarge,
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(selectedSubject.chapters) { chapter ->
                            FilterChip(
                                selected = selectedChapter == chapter,
                                onClick = { selectedChapter = chapter },
                                label = { Text(chapter, maxLines = 1) },
                            )
                        }
                    }
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text(tr(lang, "Live Class Title", "लाइव क्लास का शीर्षक")) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_live_title_input"),
                    )
                    OutlinedTextField(
                        value = streamUrl,
                        onValueChange = { streamUrl = it },
                        label = { Text(tr(lang, "Optional HLS / YouTube Live Stream URL", "वैकल्पिक लाइव स्ट्रीम URL")) },
                        placeholder = { Text("https://...") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Button(
                        onClick = {
                            viewModel.startLiveClass(selectedSubjectId, selectedChapter, title, streamUrl, openRoom = true)
                            title = ""
                            streamUrl = ""
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("admin_start_live_button"),
                    ) {
                        Icon(Icons.Rounded.PlayCircle, null, Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(tr(lang, "Go Live Now", "अभी लाइव जाएँ"))
                    }
                }
            }
        }

        item { SectionHeader(title = tr(lang, "Active & Recent Sessions", "सक्रिय एवं पिछली कक्षाएँ")) }

        if (state.liveClasses.isEmpty()) {
            item {
                EmptyStateBox(
                    icon = Icons.Rounded.LiveTv,
                    title = tr(lang, "No Live Sessions Yet", "अभी कोई लाइव सत्र नहीं"),
                    description = tr(
                        lang,
                        "Start a class above to engage students with real-time comments and auto-record archiving.",
                        "छात्रों के साथ लाइव बातचीत के लिए ऊपर से कक्षा शुरू करें।",
                    ),
                )
            }
        } else {
            items(state.liveClasses, key = { it.id }) { session ->
                val isLive = session.status == "LIVE"
                val subject = BiharBoardCurriculum.byId(session.subjectId)
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(
                        1.dp,
                        if (isLive) MaterialTheme.colorScheme.error.copy(alpha = 0.5f)
                        else MaterialTheme.colorScheme.outlineVariant,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            if (isLive) LivePulseBadge()
                            else StatusBadge(
                                text = tr(lang, "Archived to Recorded", "रिकॉर्डेड में सहेजा गया"),
                                containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                                contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                            )
                            Text(
                                formatTimestamp(session.startedAt),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Text(session.title, style = MaterialTheme.typography.titleMedium)
                        Text(
                            "${subject.displayName(lang)} • ${session.chapterName}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = { viewModel.pushOverlay(OverlayScreen.LiveRoom(session.id)) },
                                modifier = Modifier.weight(1f),
                            ) {
                                Text(tr(lang, if (isLive) "Moderate Room" else "View Comments", "कक्ष खोलें"))
                            }
                            if (isLive) {
                                Button(
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                                    onClick = {
                                        recordingAttachUri = session.streamUrl
                                        endingLiveId = session.id
                                    },
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Icon(Icons.Rounded.StopCircle, null, Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(tr(lang, "End & Save", "समाप्त करें"))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
