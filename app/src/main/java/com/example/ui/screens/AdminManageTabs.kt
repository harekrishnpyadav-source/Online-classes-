package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AttachFile
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.VideoFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.data.local.AnnouncementEntity
import com.example.data.local.RecordedClassEntity
import com.example.data.model.BiharBoardCurriculum
import com.example.data.model.MaterialCategories
import com.example.data.model.PaymentStatus
import com.example.data.model.tr
import com.example.ui.CoachingUiState
import com.example.ui.CoachingViewModel
import com.example.ui.OverlayScreen
import com.example.ui.components.EmptyStateBox
import com.example.ui.components.PaidBadge
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusBadge
import com.example.ui.components.formatTimestamp

@Composable
fun AdminContentTab(
    state: CoachingUiState,
    viewModel: CoachingViewModel,
) {
    val lang = state.language
    val context = LocalContext.current
    var mode by rememberSaveable { mutableStateOf(0) } // 0 = Videos, 1 = PDFs

    var subjectId by rememberSaveable { mutableStateOf("math") }
    val subject = BiharBoardCurriculum.byId(subjectId)
    var chapter by rememberSaveable(subjectId) { mutableStateOf(subject.chapters.first()) }
    var title by rememberSaveable { mutableStateOf("") }
    var description by rememberSaveable { mutableStateOf("") }
    var mediaUri by rememberSaveable { mutableStateOf("") }
    var pdfCategory by rememberSaveable { mutableStateOf(MaterialCategories.NOTES) }
    var isFreePreview by rememberSaveable { mutableStateOf(true) }
    var selectedCourseId by rememberSaveable { mutableStateOf<Long?>(null) }

    var editingVideo by rememberSaveable { mutableStateOf<Long?>(null) }
    var editVideoTitle by rememberSaveable { mutableStateOf("") }

    // Zero-permission Photo Picker for videos (Play Policy compliant)
    val videoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            viewModel.tryPersistUriPermission(context, uri)
            mediaUri = uri.toString()
            viewModel.showMessage(tr(lang, "Video selected!", "वीडियो चुना गया!"))
        }
    }

    // Zero-permission SAF Document Picker for PDFs
    val pdfPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            viewModel.tryPersistUriPermission(context, uri)
            mediaUri = uri.toString()
            viewModel.showMessage(tr(lang, "PDF document attached!", "PDF संलग्न हो गया!"))
        }
    }

    if (editingVideo != null) {
        val target = state.recordedClasses.firstOrNull { it.id == editingVideo }
        if (target != null) {
            AlertDialog(
                onDismissRequest = { editingVideo = null },
                title = { Text(tr(lang, "Edit Video Title", "वीडियो शीर्षक बदलें")) },
                text = {
                    OutlinedTextField(
                        value = editVideoTitle,
                        onValueChange = { editVideoTitle = it },
                        label = { Text(tr(lang, "Title", "शीर्षक")) },
                        modifier = Modifier.fillMaxWidth(),
                    )
                },
                confirmButton = {
                    Button(onClick = {
                        if (editVideoTitle.isNotBlank()) {
                            viewModel.updateRecordedClass(target.copy(title = editVideoTitle.trim()))
                        }
                        editingVideo = null
                    }) { Text(tr(lang, "Save", "सेव करें")) }
                },
                dismissButton = {
                    TextButton(onClick = { editingVideo = null }) { Text(tr(lang, "Cancel", "रद्द")) }
                },
            )
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                SegmentedButton(
                    selected = mode == 0,
                    onClick = { mode = 0; mediaUri = "" },
                    shape = SegmentedButtonDefaults.itemShape(0, 2),
                ) { Text(tr(lang, "Recorded Videos", "रिकॉर्डेड वीडियो")) }
                SegmentedButton(
                    selected = mode == 1,
                    onClick = { mode = 1; mediaUri = "" },
                    shape = SegmentedButtonDefaults.itemShape(1, 2),
                ) { Text(tr(lang, "PDF & Notes", "पीडीएफ और नोट्स")) }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        if (mode == 0) tr(lang, "Upload Recorded Lecture", "रिकॉर्डेड वीडियो जोड़ें")
                        else tr(lang, "Upload PDF / Paper", "PDF / प्रश्न पत्र अपलोड करें"),
                        style = MaterialTheme.typography.titleLarge,
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(BiharBoardCurriculum.subjects, key = { it.id }) { s ->
                            FilterChip(
                                selected = subjectId == s.id,
                                onClick = { subjectId = s.id },
                                label = { Text(s.displayName(lang)) },
                            )
                        }
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(subject.chapters) { ch ->
                            FilterChip(
                                selected = chapter == ch,
                                onClick = { chapter = ch },
                                label = { Text(ch, maxLines = 1) },
                            )
                        }
                    }

                    if (mode == 1) {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(MaterialCategories.all) { cat ->
                                FilterChip(
                                    selected = pdfCategory == cat,
                                    onClick = { pdfCategory = cat },
                                    label = { Text(MaterialCategories.label(cat, lang)) },
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text(tr(lang, "Title", "शीर्षक")) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    if (mode == 0) {
                        OutlinedTextField(
                            value = description,
                            onValueChange = { description = it },
                            label = { Text(tr(lang, "Short description", "संक्षिप्त विवरण")) },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    OutlinedTextField(
                        value = mediaUri,
                        onValueChange = { mediaUri = it },
                        label = {
                            Text(
                                if (mode == 0) tr(lang, "Video URI or HTTPS URL", "वीडियो लिंक या चयनित फ़ाइल")
                                else tr(lang, "PDF URI or HTTPS URL", "PDF फ़ाइल या लिंक")
                            )
                        },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedButton(
                        onClick = {
                            if (mode == 0) {
                                videoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly))
                            } else {
                                pdfPicker.launch(arrayOf("application/pdf"))
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Icon(if (mode == 0) Icons.Rounded.VideoFile else Icons.Rounded.AttachFile, null, Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            if (mode == 0) tr(lang, "Pick Video from Device", "डिवाइस से वीडियो चुनें")
                            else tr(lang, "Pick PDF from Device", "डिवाइस से PDF चुनें")
                        )
                    }

                    if (mode == 1) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Checkbox(
                                checked = isFreePreview,
                                onCheckedChange = { isFreePreview = it },
                            )
                            Text(
                                tr(lang, "Free preview (visible to all students)", "निःशुल्क पूर्वावलोकन (सभी छात्रों हेतु)"),
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                    }

                    if (state.courses.isNotEmpty() && (mode == 0 || !isFreePreview)) {
                        Text(tr(lang, "Restrict to course (optional):", "कोर्स से जोड़ें (वैकल्पिक):"), style = MaterialTheme.typography.labelSmall)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            item {
                                FilterChip(
                                    selected = selectedCourseId == null,
                                    onClick = { selectedCourseId = null },
                                    label = { Text(tr(lang, "All / Open", "खुला")) },
                                )
                            }
                            items(state.courses, key = { it.id }) { c ->
                                FilterChip(
                                    selected = selectedCourseId == c.id,
                                    onClick = { selectedCourseId = c.id },
                                    label = { Text(c.name, maxLines = 1) },
                                )
                            }
                        }
                    }

                    Button(
                        onClick = {
                            if (mode == 0) {
                                viewModel.addRecordedClass(subjectId, chapter, title, description, mediaUri, selectedCourseId)
                            } else {
                                viewModel.addStudyMaterial(
                                    subjectId, chapter, title, pdfCategory, mediaUri,
                                    if (mediaUri.startsWith("content://")) "Local PDF" else "PDF",
                                    isFreePreview,
                                    if (isFreePreview) null else selectedCourseId,
                                )
                            }
                            title = ""
                            description = ""
                            mediaUri = ""
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("admin_upload_content_button"),
                    ) {
                        Icon(Icons.Rounded.Add, null, Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            if (mode == 0) tr(lang, "Publish Video", "वीडियो प्रकाशित करें")
                            else tr(lang, "Publish PDF", "PDF प्रकाशित करें")
                        )
                    }
                }
            }
        }

        if (mode == 0) {
            item { SectionHeader(title = tr(lang, "Uploaded Videos (${state.recordedClasses.size})", "अपलोड वीडियो")) }
            items(state.recordedClasses, key = { it.id }) { video: RecordedClassEntity ->
                val subj = BiharBoardCurriculum.byId(video.subjectId)
                Card(
                    onClick = { viewModel.pushOverlay(OverlayScreen.VideoPlayer(video)) },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(video.title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("${subj.displayName(lang)} • ${video.chapterName}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                        }
                        IconButton(onClick = {
                            editVideoTitle = video.title
                            editingVideo = video.id
                        }) {
                            Icon(Icons.Rounded.Edit, contentDescription = "Edit title")
                        }
                        IconButton(onClick = { viewModel.deleteRecordedClass(video) }) {
                            Icon(Icons.Rounded.Delete, contentDescription = "Delete video", tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        } else {
            item { SectionHeader(title = tr(lang, "Uploaded PDFs (${state.studyMaterials.size})", "अपलोड नोट्स")) }
            items(state.studyMaterials, key = { it.id }) { mat ->
                val subj = BiharBoardCurriculum.byId(mat.subjectId)
                Card(
                    onClick = { viewModel.pushOverlay(OverlayScreen.PdfViewer(mat)) },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Rounded.Description, null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(mat.title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("${subj.displayName(lang)} • ${MaterialCategories.label(mat.category, lang)}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        IconButton(onClick = { viewModel.deleteStudyMaterial(mat) }) {
                            Icon(Icons.Rounded.Delete, contentDescription = "Delete PDF", tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdminFeesTab(
    state: CoachingUiState,
    viewModel: CoachingViewModel,
) {
    val lang = state.language
    var courseName by rememberSaveable { mutableStateOf("") }
    var courseNameHi by rememberSaveable { mutableStateOf("") }
    var courseDesc by rememberSaveable { mutableStateOf("") }
    var courseFee by rememberSaveable { mutableStateOf("") }
    var durationLabel by rememberSaveable { mutableStateOf("Full Session 2026-27") }

    val totalPaid = state.allEnrollments.filter { it.paymentStatus == PaymentStatus.PAID }.sumOf { it.amountPaidInr }
    val pendingCount = state.allEnrollments.count { it.paymentStatus == PaymentStatus.PENDING }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.tertiaryContainer,
                    modifier = Modifier.weight(1f),
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(tr(lang, "Paid Collected", "प्राप्त कुल फीस"), style = MaterialTheme.typography.labelMedium)
                        Text("₹$totalPaid", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                    }
                }
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    modifier = Modifier.weight(1f),
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(tr(lang, "Pending Requests", "लंबित भुगतान"), style = MaterialTheme.typography.labelMedium)
                        Text("$pendingCount", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Wait: use local variable totalPaid cleanly
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(tr(lang, "Add Course & Fee", "नया कोर्स व फीस जोड़ें"), style = MaterialTheme.typography.titleLarge)
                    OutlinedTextField(
                        value = courseName,
                        onValueChange = { courseName = it },
                        label = { Text(tr(lang, "Course Name (English)", "कोर्स का नाम (अंग्रेज़ी)")) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = courseNameHi,
                        onValueChange = { courseNameHi = it },
                        label = { Text(tr(lang, "Course Name (Hindi, optional)", "कोर्स का नाम (हिन्दी)")) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = courseFee,
                        onValueChange = { courseFee = it.filter(Char::isDigit) },
                        label = { Text(tr(lang, "Fee Amount (INR ₹)", "फीस राशि (₹)")) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = durationLabel,
                        onValueChange = { durationLabel = it },
                        label = { Text(tr(lang, "Duration / Session", "अवधि")) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = courseDesc,
                        onValueChange = { courseDesc = it },
                        label = { Text(tr(lang, "Course Details", "कोर्स विवरण")) },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Button(
                        onClick = {
                            val fee = courseFee.toIntOrNull() ?: 0
                            viewModel.addCourse(
                                courseName, courseNameHi, courseDesc,
                                "math,science,social,hindi,english,sanskrit,urdu,optional",
                                fee, durationLabel,
                            )
                            courseName = ""
                            courseNameHi = ""
                            courseDesc = ""
                            courseFee = ""
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                    ) {
                        Text(tr(lang, "Save Course Plan", "कोर्स सेव करें"))
                    }
                }
            }
        }

        item { SectionHeader(title = tr(lang, "Courses (${state.courses.size})", "कोर्स सूची")) }
        items(state.courses, key = { it.id }) { c ->
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(c.name, style = MaterialTheme.typography.titleSmall)
                        Text("₹${c.feeInr} • ${c.durationLabel}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
                    }
                    IconButton(onClick = { viewModel.deleteCourse(c) }) {
                        Icon(Icons.Rounded.Delete, "Delete course", tint = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }

        item { SectionHeader(title = tr(lang, "Student Enrollments & Payments", "छात्र नामांकन और भुगतान")) }
        if (state.allEnrollments.isEmpty()) {
            item {
                EmptyStateBox(
                    icon = Icons.Rounded.Payments,
                    title = tr(lang, "No Enrollments Yet", "अभी कोई नामांकन नहीं"),
                    description = tr(
                        lang,
                        "When students request a course, toggle Paid / Pending right here.",
                        "छात्रों द्वारा कोर्स चुनने पर यहाँ से भुगतान स्थिति बदलें।",
                    ),
                )
            }
        } else {
            items(state.allEnrollments, key = { it.id }) { enroll ->
                val student = state.students.firstOrNull { it.id == enroll.studentId }
                val course = state.courses.firstOrNull { it.id == enroll.courseId }
                val isPaid = enroll.paymentStatus == PaymentStatus.PAID
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(student?.fullName ?: "Student #${enroll.studentId}", style = MaterialTheme.typography.titleSmall)
                            Text(course?.name ?: "Course #${enroll.courseId}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(Modifier.height(4.dp))
                            if (isPaid) PaidBadge(lang)
                            else StatusBadge(
                                text = tr(lang, "PENDING", "लंबित"),
                                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                            )
                        }
                        OutlinedButton(onClick = { viewModel.toggleEnrollmentPayment(enroll, course?.feeInr ?: 0) }) {
                            Text(if (isPaid) tr(lang, "Set Pending", "लंबित") else tr(lang, "Mark Paid", "भुगतान पूर्ण"))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdminPeopleAndNoticesTab(
    state: CoachingUiState,
    viewModel: CoachingViewModel,
) {
    val lang = state.language
    val context = LocalContext.current
    var section by rememberSaveable { mutableStateOf(0) } // 0 = Students, 1 = Announcements
    var search by rememberSaveable { mutableStateOf("") }

    var editNoticeId by rememberSaveable { mutableStateOf<Long?>(null) }
    var noticeTitle by rememberSaveable { mutableStateOf("") }
    var noticeBody by rememberSaveable { mutableStateOf("") }
    var noticeUrgent by rememberSaveable { mutableStateOf(false) }
    var sendPush by rememberSaveable { mutableStateOf(true) }

    val notifPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { }

    val filteredStudents = state.students.filter {
        search.isBlank() ||
            it.fullName.contains(search, ignoreCase = true) ||
            it.phone.contains(search)
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                SegmentedButton(
                    selected = section == 0,
                    onClick = { section = 0 },
                    shape = SegmentedButtonDefaults.itemShape(0, 2),
                ) { Text(tr(lang, "Students (${state.students.size})", "छात्र")) }
                SegmentedButton(
                    selected = section == 1,
                    onClick = { section = 1 },
                    shape = SegmentedButtonDefaults.itemShape(1, 2),
                ) { Text(tr(lang, "Announcements", "सूचनाएँ")) }
            }
        }

        if (section == 0) {
            item {
                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    placeholder = { Text(tr(lang, "Search by name or phone...", "नाम या मोबाइल से खोजें...")) },
                    leadingIcon = { Icon(Icons.Rounded.Search, null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            if (filteredStudents.isEmpty()) {
                item {
                    EmptyStateBox(
                        icon = Icons.Rounded.Search,
                        title = tr(lang, "No Students Found", "कोई छात्र नहीं मिला"),
                        description = tr(
                            lang,
                            "Students who register in the Student Portal will appear here for management.",
                            "रजिस्टर करने वाले छात्र यहाँ दिखाई देंगे।",
                        ),
                    )
                }
            } else {
                items(filteredStudents, key = { it.id }) { student ->
                    val enrollments = state.allEnrollments.count { it.studentId == student.id && it.paymentStatus == PaymentStatus.PAID }
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(student.fullName, style = MaterialTheme.typography.titleMedium)
                                Text("+91 ${student.phone}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(
                                    tr(lang, "$enrollments paid course(s)", "$enrollments सक्रिय कोर्स"),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    if (student.isActive) tr(lang, "Active", "सक्रिय") else tr(lang, "Off", "बंद"),
                                    style = MaterialTheme.typography.labelSmall,
                                )
                                Switch(
                                    checked = student.isActive,
                                    onCheckedChange = { viewModel.toggleStudentActive(student) },
                                )
                            }
                        }
                    }
                }
            }
        } else {
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            if (editNoticeId == null) tr(lang, "Create Announcement", "नई सूचना बनाएँ")
                            else tr(lang, "Edit Announcement", "सूचना संपादित करें"),
                            style = MaterialTheme.typography.titleLarge,
                        )
                        OutlinedTextField(
                            value = noticeTitle,
                            onValueChange = { noticeTitle = it },
                            label = { Text(tr(lang, "Title", "शीर्षक")) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        OutlinedTextField(
                            value = noticeBody,
                            onValueChange = { noticeBody = it },
                            label = { Text(tr(lang, "Message", "संदेश")) },
                            minLines = 2,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = noticeUrgent, onCheckedChange = { noticeUrgent = it })
                            Text(tr(lang, "Mark as Urgent / Highlight", "अत्यावश्यक चिन्हित करें"), style = MaterialTheme.typography.bodySmall)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = sendPush, onCheckedChange = { sendPush = it })
                            Text(tr(lang, "Send Android notification alert", "मोबाइल नोटिफिकेशन भेजें"), style = MaterialTheme.typography.bodySmall)
                        }
                        Button(
                            onClick = {
                                if (sendPush && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                    val granted = ContextCompat.checkSelfPermission(
                                        context, Manifest.permission.POST_NOTIFICATIONS
                                    ) == PackageManager.PERMISSION_GRANTED
                                    if (!granted) notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                }
                                viewModel.saveAnnouncement(
                                    editNoticeId, noticeTitle, noticeBody,
                                    if (noticeUrgent) "Urgent" else "General",
                                    noticeUrgent, sendPush,
                                )
                                editNoticeId = null
                                noticeTitle = ""
                                noticeBody = ""
                                noticeUrgent = false
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp),
                        ) {
                            Icon(Icons.Rounded.NotificationsActive, null, Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(tr(lang, "Publish Announcement", "सूचना प्रकाशित करें"))
                        }
                    }
                }
            }

            items(state.announcements, key = { it.id }) { notice: AnnouncementEntity ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(notice.title, style = MaterialTheme.typography.titleSmall)
                                Text(formatTimestamp(notice.updatedAt), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            IconButton(onClick = {
                                editNoticeId = notice.id
                                noticeTitle = notice.title
                                noticeBody = notice.body
                                noticeUrgent = notice.isUrgent
                            }) { Icon(Icons.Rounded.Edit, "Edit announcement") }
                            IconButton(onClick = { viewModel.deleteAnnouncement(notice) }) {
                                Icon(Icons.Rounded.Delete, "Delete announcement", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                        Text(notice.body, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}
