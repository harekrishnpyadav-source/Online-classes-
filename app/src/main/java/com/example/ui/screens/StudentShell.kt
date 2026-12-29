package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.LiveTv
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.CourseEntity
import com.example.data.local.RecordedClassEntity
import com.example.data.local.StudyMaterialEntity
import com.example.data.model.AppLanguage
import com.example.data.model.BiharBoardCurriculum
import com.example.data.model.MaterialCategories
import com.example.data.model.PaymentStatus
import com.example.data.model.tr
import com.example.ui.CoachingUiState
import com.example.ui.CoachingViewModel
import com.example.ui.OverlayScreen
import com.example.ui.components.BundledImage
import com.example.ui.components.EmptyStateBox
import com.example.ui.components.LanguageTogglePill
import com.example.ui.components.LivePulseBadge
import com.example.ui.components.LockedBadge
import com.example.ui.components.PaidBadge
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusBadge
import com.example.ui.components.SubjectCard
import com.example.ui.components.SupportContactDialog
import com.example.ui.components.formatDuration
import com.example.ui.components.formatMillis
import com.example.ui.components.formatTimestamp

private enum class StudentTab(val icon: ImageVector, val labelEn: String, val labelHi: String) {
    HOME(Icons.Rounded.Home, "Home", "होम"),
    CLASSES(Icons.Rounded.VideoLibrary, "Classes", "क्लास"),
    NOTES(Icons.Rounded.MenuBook, "Notes", "नोट्स"),
    COURSES(Icons.Rounded.Payments, "Courses", "कोर्स"),
    PROFILE(Icons.Rounded.Person, "Profile", "प्रोफाइल"),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentShell(
    state: CoachingUiState,
    viewModel: CoachingViewModel,
    isDarkTheme: Boolean,
) {
    val lang = state.language
    var currentTab by rememberSaveable { mutableStateOf(StudentTab.HOME) }
    var showSupport by rememberSaveable { mutableStateOf(false) }

    if (showSupport) {
        SupportContactDialog(language = lang, onDismiss = { showSupport = false })
    }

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
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            BundledImage(
                                resId = R.drawable.ic_launcher_art,
                                contentDescription = "Ideal Path",
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(8.dp)),
                            )
                            Column {
                                Text(
                                    text = "Ideal Path",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.primary,
                                    maxLines = 1,
                                )
                                Text(
                                    text = tr(lang, "Class 10 • Bihar Board", "कक्षा 10 • बिहार बोर्ड"),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                )
                            }
                        }
                    },
                    actions = {
                        LanguageTogglePill(language = lang, onToggle = viewModel::setLanguage)
                        IconButton(
                            onClick = { showSupport = true },
                            modifier = Modifier.testTag("student_support_button"),
                        ) {
                            Icon(Icons.Rounded.SupportAgent, contentDescription = "Support")
                        }
                    },
                )
            },
            bottomBar = {
                if (!useRail) {
                    NavigationBar {
                        StudentTab.entries.forEach { tab ->
                            NavigationBarItem(
                                selected = currentTab == tab,
                                onClick = { currentTab = tab },
                                icon = { Icon(tab.icon, contentDescription = tab.labelEn) },
                                label = {
                                    Text(
                                        tr(lang, tab.labelEn, tab.labelHi),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                },
                                modifier = Modifier.testTag("student_nav_${tab.name.lowercase()}"),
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
                        StudentTab.entries.forEach { tab ->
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
                            .widthIn(max = 880.dp)
                            .fillMaxSize(),
                    ) {
                        when (currentTab) {
                            StudentTab.HOME -> StudentHomeTab(
                                state = state,
                                viewModel = viewModel,
                                onOpenCourses = { currentTab = StudentTab.COURSES },
                                onOpenClasses = { currentTab = StudentTab.CLASSES },
                            )
                            StudentTab.CLASSES -> StudentClassesTab(state = state, viewModel = viewModel)
                            StudentTab.NOTES -> StudentNotesTab(
                                state = state,
                                viewModel = viewModel,
                                onGoCourses = { currentTab = StudentTab.COURSES },
                            )
                            StudentTab.COURSES -> StudentCoursesTab(state = state, viewModel = viewModel)
                            StudentTab.PROFILE -> StudentProfileTab(
                                state = state,
                                viewModel = viewModel,
                                isDarkTheme = isDarkTheme,
                                onOpenSupport = { showSupport = true },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StudentHomeTab(
    state: CoachingUiState,
    viewModel: CoachingViewModel,
    onOpenCourses: () -> Unit,
    onOpenClasses: () -> Unit,
) {
    val lang = state.language
    var query by rememberSaveable { mutableStateOf("") }
    val filteredSubjects = BiharBoardCurriculum.subjects.filter {
        query.isBlank() ||
            it.nameEn.contains(query, ignoreCase = true) ||
            it.nameHi.contains(query, ignoreCase = true) ||
            it.chapters.any { ch -> ch.contains(query, ignoreCase = true) }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Hero banner
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(172.dp),
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    BundledImage(
                        resId = R.drawable.img_hero_banner,
                        contentDescription = "Ideal Path hero banner",
                        modifier = Modifier.fillMaxSize(),
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        Color(0xE6102A52),
                                        Color(0xAA102A52),
                                        Color.Transparent,
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.SpaceBetween,
                    ) {
                        StatusBadge(
                            text = tr(lang, "BIHAR BOARD CLASS 10", "बिहार बोर्ड कक्षा 10"),
                            containerColor = Color(0xFFF59E0B),
                            contentColor = Color(0xFF1E1B4B),
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = tr(
                                    lang,
                                    "Namaste, ${state.currentUser?.fullName?.substringBefore(" ") ?: "Student"}",
                                    "नमस्ते, ${state.currentUser?.fullName?.substringBefore(" ") ?: "छात्र"}",
                                ),
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color.White,
                            )
                            Text(
                                text = tr(
                                    lang,
                                    "Stay consistent. Every chapter brings you closer to 90%+.",
                                    "नियमित पढ़ें। हर अध्याय आपको 90%+ के करीब लाता है।",
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.9f),
                                maxLines = 2,
                            )
                        }
                    }
                }
            }
        }

        // Search
        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = {
                    Text(tr(lang, "Search subjects or chapters...", "विषय या अध्याय खोजें..."))
                },
                leadingIcon = { Icon(Icons.Rounded.Search, null) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("student_search_input"),
            )
        }

        // Live now banner
        if (state.liveNow.isNotEmpty()) {
            item {
                val live = state.liveNow.first()
                val subject = BiharBoardCurriculum.byId(live.subjectId)
                Card(
                    onClick = { viewModel.pushOverlay(OverlayScreen.LiveRoom(live.id)) },
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("join_live_banner"),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Icon(
                            Icons.Rounded.LiveTv,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(32.dp),
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            LivePulseBadge(text = tr(lang, "LIVE NOW", "लाइव जारी"))
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = live.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "${subject.displayName(lang)} • ${live.chapterName}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.85f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Button(onClick = { viewModel.pushOverlay(OverlayScreen.LiveRoom(live.id)) }) {
                            Text(tr(lang, "Join", "जुड़ें"))
                        }
                    }
                }
            }
        }

        // Latest announcements
        if (state.announcements.isNotEmpty()) {
            item {
                SectionHeader(title = tr(lang, "Latest Announcements", "ताज़ा सूचनाएँ"))
                Spacer(Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(state.announcements.take(5), key = { it.id }) { notice ->
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = if (notice.isUrgent) {
                                MaterialTheme.colorScheme.secondaryContainer
                            } else {
                                MaterialTheme.colorScheme.surface
                            },
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.width(270.dp),
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Icon(
                                        Icons.Rounded.Campaign,
                                        null,
                                        modifier = Modifier.size(16.dp),
                                        tint = MaterialTheme.colorScheme.secondary,
                                    )
                                    Text(
                                        text = notice.category,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.secondary,
                                    )
                                }
                                Text(
                                    text = notice.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = notice.body,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            }
        }

        // Subject grid (2 columns per row)
        item {
            SectionHeader(
                title = tr(lang, "Class 10 Subjects", "कक्षा 10 के सभी विषय"),
                actionLabel = tr(lang, "Classes", "क्लास देखें"),
                onAction = onOpenClasses,
            )
        }

        items(filteredSubjects.chunked(2)) { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                pair.forEach { subject ->
                    val recCount = state.recordedClasses.count { it.subjectId == subject.id }
                    val noteCount = state.studyMaterials.count { it.subjectId == subject.id }
                    SubjectCard(
                        subject = subject,
                        language = lang,
                        subtitle = tr(
                            lang,
                            "${subject.chapters.size} chapters • $recCount vid • $noteCount pdf",
                            "${subject.chapters.size} पाठ • $recCount वीडियो • $noteCount PDF",
                        ),
                        onClick = { viewModel.pushOverlay(OverlayScreen.SubjectDetail(subject.id)) },
                        modifier = Modifier.weight(1f),
                    )
                }
                if (pair.size == 1) Spacer(Modifier.weight(1f))
            }
        }

        // Enrolled course status card
        item {
            val paidCount = state.myEnrollments.count { it.paymentStatus == PaymentStatus.PAID }
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenCourses() },
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = if (paidCount > 0) {
                                tr(lang, "$paidCount Course(s) Active", "$paidCount कोर्स सक्रिय हैं")
                            } else {
                                tr(lang, "Explore Class 10 Batches", "कक्षा 10 के बैच देखें")
                            },
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                        Text(
                            text = tr(
                                lang,
                                "Check course fees, payment status & unlock full notes.",
                                "कोर्स फीस, भुगतान स्थिति देखें और पूर्ण नोट्स अनलॉक करें।",
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f),
                        )
                    }
                    OutlinedButton(onClick = onOpenCourses) {
                        Text(tr(lang, "View", "देखें"))
                    }
                }
            }
        }
    }
}

@Composable
private fun StudentClassesTab(
    state: CoachingUiState,
    viewModel: CoachingViewModel,
) {
    val lang = state.language
    var selectedSubject by rememberSaveable { mutableStateOf("all") }

    val filteredLive = state.liveNow.filter { selectedSubject == "all" || it.subjectId == selectedSubject }
    val filteredRecorded = state.recordedClasses.filter { selectedSubject == "all" || it.subjectId == selectedSubject }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = selectedSubject == "all",
                        onClick = { selectedSubject = "all" },
                        label = { Text(tr(lang, "All", "सभी")) },
                    )
                }
                items(BiharBoardCurriculum.subjects, key = { it.id }) { subject ->
                    FilterChip(
                        selected = selectedSubject == subject.id,
                        onClick = { selectedSubject = subject.id },
                        label = { Text(subject.displayName(lang)) },
                    )
                }
            }
        }

        item { SectionHeader(title = tr(lang, "Live Classes", "लाइव क्लासेस")) }

        if (filteredLive.isEmpty()) {
            item {
                EmptyStateBox(
                    icon = Icons.Rounded.LiveTv,
                    title = tr(lang, "No Live Class Right Now", "अभी कोई लाइव क्लास नहीं चल रही है"),
                    description = tr(
                        lang,
                        "When faculty starts a class, it will appear here immediately to join.",
                        "जब शिक्षक लाइव क्लास शुरू करेंगे, तो आप यहाँ से सीधे जुड़ सकेंगे।",
                    ),
                )
            }
        } else {
            items(filteredLive, key = { "live_${it.id}" }) { live ->
                val subject = BiharBoardCurriculum.byId(live.subjectId)
                Card(
                    onClick = { viewModel.pushOverlay(OverlayScreen.LiveRoom(live.id)) },
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(MaterialTheme.colorScheme.errorContainer),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Rounded.LiveTv, null, tint = MaterialTheme.colorScheme.error)
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            LivePulseBadge()
                            Text(live.title, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(
                                "${subject.displayName(lang)} • ${live.chapterName}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Button(onClick = { viewModel.pushOverlay(OverlayScreen.LiveRoom(live.id)) }) {
                            Text(tr(lang, "Join", "जुड़ें"))
                        }
                    }
                }
            }
        }

        item { SectionHeader(title = tr(lang, "Recorded Classes", "रिकॉर्डेड क्लासेस")) }

        if (filteredRecorded.isEmpty()) {
            item {
                EmptyStateBox(
                    icon = Icons.Rounded.VideoLibrary,
                    title = tr(lang, "No Recordings Yet", "अभी कोई रिकॉर्डिंग नहीं है"),
                    description = tr(
                        lang,
                        "Ended live classes and uploaded lectures will automatically appear here.",
                        "समाप्त हुई लाइव क्लासेस और अपलोड वीडियो यहाँ स्वतः दिखाई देंगे।",
                    ),
                )
            }
        } else {
            items(filteredRecorded, key = { "rec_${it.id}" }) { video ->
                val progress = state.myVideoProgress[video.id]
                val unlocked = state.hasPaidAccess(video.courseId)
                RecordedVideoRow(
                    video = video,
                    language = lang,
                    unlocked = unlocked,
                    savedPositionMs = progress?.positionMs ?: 0L,
                    durationMs = progress?.durationMs ?: 0L,
                    onClick = {
                        if (unlocked) {
                            viewModel.pushOverlay(OverlayScreen.VideoPlayer(video))
                        } else {
                            viewModel.showMessage(
                                tr(lang, "Enroll & complete payment to unlock this lecture.", "इस वीडियो के लिए कोर्स में नामांकन करें।")
                            )
                        }
                    },
                )
            }
        }
    }
}

@Composable
fun RecordedVideoRow(
    video: RecordedClassEntity,
    language: AppLanguage,
    unlocked: Boolean,
    savedPositionMs: Long,
    durationMs: Long,
    onClick: () -> Unit,
) {
    val subject = BiharBoardCurriculum.byId(video.subjectId)
    val ratio = if (durationMs > 0L) (savedPositionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f) else 0f

    Card(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(subject.accentColor.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        if (unlocked) Icons.Rounded.PlayCircle else Icons.Rounded.Lock,
                        contentDescription = null,
                        tint = subject.accentColor,
                        modifier = Modifier.size(28.dp),
                    )
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(video.title, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(
                        "${subject.displayName(language)} • ${video.chapterName}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        if (video.durationSec > 0) {
                            Text(
                                formatDuration(video.durationSec),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                        if (!unlocked) LockedBadge(language)
                        if (savedPositionMs > 2000L) {
                            StatusBadge(
                                text = tr(
                                    language,
                                    "Resume ${formatMillis(savedPositionMs)}",
                                    "जारी रखें ${formatMillis(savedPositionMs)}",
                                ),
                                containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                                contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                            )
                        }
                    }
                }
            }
            if (ratio > 0.01f) {
                LinearProgressIndicator(
                    progress = { ratio },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(RoundedCornerShape(50)),
                )
            }
        }
    }
}

@Composable
private fun StudentNotesTab(
    state: CoachingUiState,
    viewModel: CoachingViewModel,
    onGoCourses: () -> Unit,
) {
    val lang = state.language
    var selectedCategory by rememberSaveable { mutableStateOf("ALL") }

    val filteredNotes = state.studyMaterials.filter {
        selectedCategory == "ALL" || it.category == selectedCategory
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item { SectionHeader(title = tr(lang, "PDF Notes & Papers", "पीडीएफ नोट्स एवं पेपर")) }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = selectedCategory == "ALL",
                        onClick = { selectedCategory = "ALL" },
                        label = { Text(tr(lang, "All", "सभी")) },
                    )
                }
                items(MaterialCategories.all) { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        label = { Text(MaterialCategories.label(cat, lang)) },
                    )
                }
            }
        }

        if (filteredNotes.isEmpty()) {
            item {
                EmptyStateBox(
                    icon = Icons.Rounded.Description,
                    title = tr(lang, "No Materials Here", "इस श्रेणी में अभी सामग्री नहीं है"),
                    description = tr(
                        lang,
                        "Admin-uploaded PDF notes, question papers, and model papers will appear here.",
                        "एडमिन द्वारा अपलोड किए गए नोट्स और प्रश्न पत्र यहाँ दिखेंगे।",
                    ),
                )
            }
        } else {
            items(filteredNotes, key = { it.id }) { mat ->
                StudyMaterialRow(
                    material = mat,
                    language = lang,
                    unlocked = mat.isFreePreview || state.hasPaidAccess(mat.courseId),
                    onClick = {
                        if (mat.isFreePreview || state.hasPaidAccess(mat.courseId)) {
                            viewModel.pushOverlay(OverlayScreen.PdfViewer(mat))
                        } else {
                            viewModel.showMessage(
                                tr(lang, "Enroll in the linked course to access this PDF.", "इस PDF को खोलने के लिए कोर्स में नामांकन करें।")
                            )
                            onGoCourses()
                        }
                    },
                )
            }
        }

        item {
            Spacer(Modifier.height(6.dp))
            SectionHeader(title = tr(lang, "Practice Tests by Subject", "विषयवार प्रैक्टिस टेस्ट"))
        }

        items(BiharBoardCurriculum.subjects, key = { "quiz_${it.id}" }) { subject ->
            val count = state.questions.count { it.subjectId == subject.id }
            Card(
                onClick = { viewModel.pushOverlay(OverlayScreen.PracticeQuiz(subject.id, null)) },
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(subject.accentColor.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Rounded.Quiz, null, tint = subject.accentColor)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(subject.displayName(lang), style = MaterialTheme.typography.titleSmall)
                        Text(
                            tr(lang, "$count practice questions", "$count अभ्यास प्रश्न"),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    OutlinedButton(onClick = { viewModel.pushOverlay(OverlayScreen.PracticeQuiz(subject.id, null)) }) {
                        Text(tr(lang, "Start", "शुरू"))
                    }
                }
            }
        }
    }
}

@Composable
fun StudyMaterialRow(
    material: StudyMaterialEntity,
    language: AppLanguage,
    unlocked: Boolean,
    onClick: () -> Unit,
) {
    val subject = BiharBoardCurriculum.byId(material.subjectId)
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    if (unlocked) Icons.Rounded.Description else Icons.Rounded.Lock,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(material.title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    "${subject.displayName(language)} • ${material.chapterName}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    StatusBadge(
                        text = MaterialCategories.label(material.category, language),
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                    )
                    if (material.isFreePreview) {
                        StatusBadge(
                            text = tr(language, "Free", "निःशुल्क"),
                            containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                            contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                        )
                    } else if (!unlocked) {
                        LockedBadge(language)
                    }
                }
            }
        }
    }
}

@Composable
private fun StudentCoursesTab(
    state: CoachingUiState,
    viewModel: CoachingViewModel,
) {
    val lang = state.language
    val studentId = state.currentUser?.id ?: return

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            SectionHeader(title = tr(lang, "Courses & Fees", "कोर्स और फीस विवरण"))
        }

        if (state.courses.isEmpty()) {
            item {
                EmptyStateBox(
                    icon = Icons.Rounded.Payments,
                    title = tr(lang, "No Courses Listed", "अभी कोई कोर्स उपलब्ध नहीं है"),
                    description = tr(lang, "Check back soon for new batches.", "नए बैच जल्द उपलब्ध होंगे।"),
                )
            }
        } else {
            items(state.courses, key = { it.id }) { course ->
                val enrollment = state.myEnrollments.firstOrNull { it.courseId == course.id }
                StudentCourseCard(
                    course = course,
                    paymentStatus = enrollment?.paymentStatus,
                    language = lang,
                    onRequestEnroll = {
                        viewModel.enrollStudent(studentId, course, markPaid = false)
                    },
                )
            }
        }
    }
}

@Composable
private fun StudentCourseCard(
    course: CourseEntity,
    paymentStatus: String?,
    language: AppLanguage,
    onRequestEnroll: () -> Unit,
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = if (language == AppLanguage.HINDI && course.nameHi.isNotBlank()) course.nameHi else course.name,
                        style = MaterialTheme.typography.titleLarge,
                    )
                    Text(
                        text = course.durationLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                Text(
                    text = "₹${course.feeInr}",
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.secondary,
                )
            }
            Text(
                text = course.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                when (paymentStatus) {
                    PaymentStatus.PAID -> PaidBadge(language)
                    PaymentStatus.PENDING -> StatusBadge(
                        text = tr(language, "Payment Pending", "भुगतान लंबित"),
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    )
                    else -> Text(
                        tr(language, "Not enrolled", "नामांकन नहीं हुआ"),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (paymentStatus == null) {
                    Button(onClick = onRequestEnroll) {
                        Text(tr(language, "Request Enroll", "नामांकन करें"))
                    }
                }
            }
        }
    }
}

@Composable
private fun StudentProfileTab(
    state: CoachingUiState,
    viewModel: CoachingViewModel,
    isDarkTheme: Boolean,
    onOpenSupport: () -> Unit,
) {
    val lang = state.language
    val user = state.currentUser ?: return

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = user.fullName.take(1).uppercase(),
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onPrimary,
                        )
                    }
                    Column {
                        Text(user.fullName, style = MaterialTheme.typography.titleLarge)
                        Text("+91 ${user.phone}", style = MaterialTheme.typography.bodyMedium)
                        Text(
                            tr(lang, "Bihar Board Class 10 Student", "बिहार बोर्ड कक्षा 10 छात्र"),
                            style = MaterialTheme.typography.labelSmall,
                        )
                    }
                }
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = { viewModel.toggleDarkMode(isDarkTheme) },
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(if (isDarkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode, null, Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (isDarkTheme) tr(lang, "Light Mode", "लाइट मोड") else tr(lang, "Dark Mode", "डार्क मोड"))
                }
                OutlinedButton(onClick = onOpenSupport, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Rounded.SupportAgent, null, Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(tr(lang, "Support", "सहायता"))
                }
            }
        }

        item { SectionHeader(title = tr(lang, "Recent Practice Scores", "हाल के क्विज़ स्कोर")) }
        if (state.myQuizAttempts.isEmpty()) {
            item {
                Text(
                    tr(lang, "Complete a subject quiz to track your progress here.", "अपना स्कोर देखने के लिए विषय क्विज़ हल करें।"),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else {
            items(state.myQuizAttempts.take(5), key = { it.id }) { attempt ->
                val subj = BiharBoardCurriculum.byId(attempt.subjectId)
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text(subj.displayName(lang), style = MaterialTheme.typography.titleSmall)
                            Text(formatTimestamp(attempt.createdAt), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text(
                            "${attempt.score} / ${attempt.total}",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.tertiary,
                        )
                    }
                }
            }
        }

        item {
            Spacer(Modifier.height(6.dp))
            Button(
                onClick = viewModel::logout,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("student_logout_button"),
            ) {
                Icon(Icons.AutoMirrored.Rounded.Logout, null, Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(tr(lang, "Logout Securely", "सुरक्षित लॉगआउट"))
            }
        }
    }
}
