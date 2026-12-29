package com.example.ui

import android.app.Application
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AnnouncementEntity
import com.example.data.local.CourseEntity
import com.example.data.local.EnrollmentEntity
import com.example.data.local.IdealPathDatabase
import com.example.data.local.LiveClassEntity
import com.example.data.local.LiveCommentEntity
import com.example.data.local.PracticeQuestionEntity
import com.example.data.local.QuizAttemptEntity
import com.example.data.local.RecordedClassEntity
import com.example.data.local.SessionStore
import com.example.data.local.StudyMaterialEntity
import com.example.data.local.UserAccountEntity
import com.example.data.local.VideoProgressEntity
import com.example.data.model.AppLanguage
import com.example.data.model.PaymentStatus
import com.example.data.model.Roles
import com.example.data.repository.CoachingRepository
import com.example.util.NotificationHelper
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface OverlayScreen {
    data class SubjectDetail(val subjectId: String) : OverlayScreen
    data class LiveRoom(val liveClassId: Long) : OverlayScreen
    data class VideoPlayer(val recordedClass: RecordedClassEntity) : OverlayScreen
    data class PdfViewer(val material: StudyMaterialEntity) : OverlayScreen
    data class PracticeQuiz(val subjectId: String, val chapterName: String?) : OverlayScreen
}

data class CoachingUiState(
    val isReady: Boolean = false,
    val currentUser: UserAccountEntity? = null,
    val isAdminConfigured: Boolean = false,
    val language: AppLanguage = AppLanguage.ENGLISH,
    val darkModeOverride: Boolean? = null,
    val students: List<UserAccountEntity> = emptyList(),
    val courses: List<CourseEntity> = emptyList(),
    val allEnrollments: List<EnrollmentEntity> = emptyList(),
    val myEnrollments: List<EnrollmentEntity> = emptyList(),
    val liveClasses: List<LiveClassEntity> = emptyList(),
    val recordedClasses: List<RecordedClassEntity> = emptyList(),
    val studyMaterials: List<StudyMaterialEntity> = emptyList(),
    val announcements: List<AnnouncementEntity> = emptyList(),
    val questions: List<PracticeQuestionEntity> = emptyList(),
    val myVideoProgress: Map<Long, VideoProgressEntity> = emptyMap(),
    val myQuizAttempts: List<QuizAttemptEntity> = emptyList(),
    val overlayStack: List<OverlayScreen> = emptyList(),
    val authError: String? = null,
    val authLoading: Boolean = false,
    val activeOtpHint: String? = null,
) {
    val activeOverlay: OverlayScreen? get() = overlayStack.lastOrNull()
    val isAdmin: Boolean get() = currentUser?.role == Roles.ADMIN
    val liveNow: List<LiveClassEntity> get() = liveClasses.filter { it.status == "LIVE" }

    fun hasPaidAccess(courseId: Long?): Boolean {
        if (isAdmin) return true
        if (courseId == null) return true
        return myEnrollments.any { it.courseId == courseId && it.paymentStatus == PaymentStatus.PAID }
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class CoachingViewModel(application: Application) : AndroidViewModel(application) {
    private val db = IdealPathDatabase.getInstance(application)
    private val repository = CoachingRepository(db)
    private val sessionStore = SessionStore(application)

    private val _overlayStack = MutableStateFlow<List<OverlayScreen>>(emptyList())
    private val _authError = MutableStateFlow<String?>(null)
    private val _authLoading = MutableStateFlow(false)
    private val _activeOtpHint = MutableStateFlow<String?>(null)
    private val _isAdminConfigured = MutableStateFlow(false)
    private val _snackbar = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val snackbar: SharedFlow<String> = _snackbar.asSharedFlow()

    private val currentUserFlow = sessionStore.sessionPrefs.flatMapLatest { prefs ->
        val uid = prefs.userId
        if (uid == null) flowOf(null) else repository.observeUser(uid)
    }

    private val studentEnrollmentsFlow = currentUserFlow.flatMapLatest { user ->
        if (user == null) flowOf(emptyList()) else repository.observeEnrollmentsForStudent(user.id)
    }

    private val studentProgressFlow = currentUserFlow.flatMapLatest { user ->
        if (user == null) flowOf(emptyList()) else repository.observeVideoProgress(user.id)
    }

    private val studentQuizFlow = currentUserFlow.flatMapLatest { user ->
        if (user == null) flowOf(emptyList()) else repository.observeQuizAttempts(user.id)
    }

    private val coreDataFlow = combine(
        repository.allStudents,
        repository.allCourses,
        repository.allEnrollments,
        repository.allLiveClasses,
        repository.allRecordedClasses,
    ) { students, courses, enrollments, live, recorded ->
        CoreBundle(students, courses, enrollments, live, recorded)
    }

    private val contentDataFlow = combine(
        repository.allStudyMaterials,
        repository.allAnnouncements,
        repository.allQuestions,
        studentEnrollmentsFlow,
        studentProgressFlow,
    ) { materials, announcements, questions, myEnroll, progress ->
        ContentBundle(materials, announcements, questions, myEnroll, progress.associateBy { it.videoId })
    }

    private val sessionUiFlow = combine(
        sessionStore.sessionPrefs,
        currentUserFlow,
        _isAdminConfigured,
        _overlayStack,
        _authError,
    ) { prefs, user, adminConfigured, stack, error ->
        SessionBundle(prefs, user, adminConfigured, stack, error)
    }

    val uiState: StateFlow<CoachingUiState> = combine(
        sessionUiFlow,
        coreDataFlow,
        contentDataFlow,
        studentQuizFlow,
        combine(_authLoading, _activeOtpHint) { loading, otp -> loading to otp },
    ) { session, core, content, quizzes, authPair ->
        val activeUser = session.user?.takeIf { it.isActive }
        CoachingUiState(
            isReady = true,
            currentUser = activeUser,
            isAdminConfigured = session.adminConfigured,
            language = session.prefs.language,
            darkModeOverride = session.prefs.darkMode,
            students = core.students,
            courses = core.courses,
            allEnrollments = core.enrollments,
            myEnrollments = content.myEnrollments,
            liveClasses = core.live,
            recordedClasses = core.recorded,
            studyMaterials = content.materials,
            announcements = content.announcements,
            questions = content.questions,
            myVideoProgress = content.progressMap,
            myQuizAttempts = quizzes,
            overlayStack = session.stack,
            authError = session.error,
            authLoading = authPair.first,
            activeOtpHint = authPair.second,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = CoachingUiState(),
    )

    init {
        refreshAdminConfigured()
    }

    private fun refreshAdminConfigured() {
        viewModelScope.launch {
            _isAdminConfigured.value = repository.isAdminConfigured()
        }
    }

    // Navigation helpers
    fun pushOverlay(screen: OverlayScreen) {
        _overlayStack.value = _overlayStack.value + screen
    }

    fun popOverlay() {
        val current = _overlayStack.value
        if (current.isNotEmpty()) {
            _overlayStack.value = current.dropLast(1)
        }
    }

    fun clearOverlays() {
        _overlayStack.value = emptyList()
    }

    // Preferences
    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch { sessionStore.setLanguage(language) }
    }

    fun toggleDarkMode(currentlyDark: Boolean) {
        viewModelScope.launch { sessionStore.setDarkMode(!currentlyDark) }
    }

    fun clearAuthError() {
        _authError.value = null
    }

    fun clearOtpHint() {
        _activeOtpHint.value = null
    }

    fun showMessage(msg: String) {
        _snackbar.tryEmit(msg)
    }

    // Auth Actions
    fun adminSubmit(email: String, password: String, confirmPassword: String) {
        viewModelScope.launch {
            _authLoading.value = true
            _authError.value = null
            repository.setupOrLoginAdmin(email, password, confirmPassword)
                .onSuccess { admin ->
                    _isAdminConfigured.value = true
                    sessionStore.setLoggedInUser(admin.id)
                    _overlayStack.value = emptyList()
                    _snackbar.tryEmit("Welcome, Admin (${admin.email})")
                }
                .onFailure { _authError.value = it.message ?: "Admin login failed." }
            _authLoading.value = false
        }
    }

    fun studentLogin(phone: String, password: String) {
        viewModelScope.launch {
            _authLoading.value = true
            _authError.value = null
            repository.loginStudent(phone, password)
                .onSuccess { student ->
                    sessionStore.setLoggedInUser(student.id)
                    _overlayStack.value = emptyList()
                    _snackbar.tryEmit("Welcome back, ${student.fullName}!")
                }
                .onFailure { _authError.value = it.message ?: "Login failed." }
            _authLoading.value = false
        }
    }

    fun studentRegister(name: String, phone: String, password: String, confirm: String) {
        viewModelScope.launch {
            _authLoading.value = true
            _authError.value = null
            repository.registerStudent(name, phone, password, confirm)
                .onSuccess { student ->
                    sessionStore.setLoggedInUser(student.id)
                    _overlayStack.value = emptyList()
                    _snackbar.tryEmit("Account created! Welcome, ${student.fullName}.")
                }
                .onFailure { _authError.value = it.message ?: "Registration failed." }
            _authLoading.value = false
        }
    }

    fun requestResetOtp(phone: String) {
        viewModelScope.launch {
            _authLoading.value = true
            _authError.value = null
            repository.requestPasswordResetOtp(phone)
                .onSuccess { otp ->
                    _activeOtpHint.value = otp
                    _snackbar.tryEmit("Local OTP generated (expires in 5 min).")
                }
                .onFailure { _authError.value = it.message ?: "Could not generate OTP." }
            _authLoading.value = false
        }
    }

    fun resetPassword(phone: String, otp: String, newPass: String, confirmPass: String, onDone: () -> Unit) {
        viewModelScope.launch {
            _authLoading.value = true
            _authError.value = null
            repository.resetPasswordWithOtp(phone, otp, newPass, confirmPass)
                .onSuccess {
                    _activeOtpHint.value = null
                    _snackbar.tryEmit("Password updated successfully! Please login.")
                    onDone()
                }
                .onFailure { _authError.value = it.message ?: "Reset failed." }
            _authLoading.value = false
        }
    }

    fun logout() {
        viewModelScope.launch {
            sessionStore.clearSession()
            _overlayStack.value = emptyList()
            _authError.value = null
            _snackbar.tryEmit("Logged out securely.")
        }
    }

    // Live Class Streams & Actions
    fun observeLiveClass(id: Long) = repository.observeLiveClass(id)
    fun observeComments(id: Long) = repository.observeLiveComments(id)

    fun startLiveClass(subjectId: String, chapter: String, title: String, streamUrl: String, openRoom: Boolean = true) {
        viewModelScope.launch {
            repository.startLiveClass(subjectId, chapter, title, streamUrl)
                .onSuccess { id ->
                    _snackbar.tryEmit("Live class started!")
                    if (openRoom) pushOverlay(OverlayScreen.LiveRoom(id))
                }
                .onFailure { _snackbar.tryEmit(it.message ?: "Could not start live class.") }
        }
    }

    fun endLiveAndPublish(liveClassId: Long, recordingUri: String, closeRoom: Boolean = false) {
        viewModelScope.launch {
            repository.endLiveClassAndPublishRecording(liveClassId, recordingUri)
                .onSuccess {
                    _snackbar.tryEmit("Live class ended & published to Recorded Classes!")
                    if (closeRoom) popOverlay()
                }
                .onFailure { _snackbar.tryEmit(it.message ?: "Could not end class.") }
        }
    }

    fun postComment(liveClassId: Long, text: String) {
        val author = uiState.value.currentUser ?: return
        viewModelScope.launch {
            repository.postLiveComment(liveClassId, author, text)
                .onFailure { _snackbar.tryEmit(it.message ?: "Comment error.") }
        }
    }

    fun replyToComment(commentId: Long, reply: String) {
        viewModelScope.launch {
            repository.replyToComment(commentId, reply)
            _snackbar.tryEmit("Reply sent.")
        }
    }

    fun toggleCommentHidden(commentId: Long, hidden: Boolean) {
        viewModelScope.launch { repository.toggleCommentHidden(commentId, hidden) }
    }

    fun deleteComment(commentId: Long) {
        viewModelScope.launch { repository.deleteComment(commentId) }
    }

    // Recorded Classes
    fun addRecordedClass(
        subjectId: String,
        chapter: String,
        title: String,
        description: String,
        videoUri: String,
        courseId: Long?,
    ) {
        viewModelScope.launch {
            repository.addRecordedClass(subjectId, chapter, title, description, videoUri, courseId)
                .onSuccess { _snackbar.tryEmit("Recorded class added.") }
                .onFailure { _snackbar.tryEmit(it.message ?: "Failed to add video.") }
        }
    }

    fun updateRecordedClass(recorded: RecordedClassEntity) {
        viewModelScope.launch {
            repository.updateRecordedClass(recorded)
            _snackbar.tryEmit("Video updated.")
        }
    }

    fun deleteRecordedClass(recorded: RecordedClassEntity) {
        viewModelScope.launch {
            repository.deleteRecordedClass(recorded)
            _snackbar.tryEmit("Video deleted.")
        }
    }

    fun saveVideoPosition(videoId: Long, positionMs: Long, durationMs: Long) {
        val uid = uiState.value.currentUser?.id ?: return
        viewModelScope.launch {
            repository.saveVideoProgress(uid, videoId, positionMs, durationMs)
        }
    }

    suspend fun getSavedVideoPosition(videoId: Long): Long {
        val uid = uiState.value.currentUser?.id ?: return 0L
        return repository.getVideoProgress(uid, videoId)?.positionMs ?: 0L
    }

    // PDFs & Notes
    fun addStudyMaterial(
        subjectId: String,
        chapter: String,
        title: String,
        category: String,
        fileUri: String,
        fileSizeLabel: String,
        isFreePreview: Boolean,
        courseId: Long?,
    ) {
        viewModelScope.launch {
            repository.addStudyMaterial(
                subjectId, chapter, title, category, fileUri, fileSizeLabel, isFreePreview, courseId
            )
                .onSuccess { _snackbar.tryEmit("Study material uploaded.") }
                .onFailure { _snackbar.tryEmit(it.message ?: "Upload failed.") }
        }
    }

    fun deleteStudyMaterial(material: StudyMaterialEntity) {
        viewModelScope.launch {
            repository.deleteStudyMaterial(material)
            _snackbar.tryEmit("Material removed.")
        }
    }

    // Announcements + System Notification
    fun saveAnnouncement(
        existingId: Long?,
        title: String,
        body: String,
        category: String,
        isUrgent: Boolean,
        sendPushNotification: Boolean,
    ) {
        viewModelScope.launch {
            repository.saveAnnouncement(existingId, title, body, category, isUrgent)
                .onSuccess { id ->
                    if (sendPushNotification) {
                        val sent = NotificationHelper.showAnnouncementNotification(
                            getApplication(),
                            id.toInt(),
                            title,
                            body,
                        )
                        _snackbar.tryEmit(
                            if (sent) "Announcement saved & notification sent!"
                            else "Announcement saved (enable notification permission for alerts)."
                        )
                    } else {
                        _snackbar.tryEmit("Announcement saved.")
                    }
                }
                .onFailure { _snackbar.tryEmit(it.message ?: "Error saving announcement.") }
        }
    }

    fun deleteAnnouncement(announcement: AnnouncementEntity) {
        viewModelScope.launch {
            repository.deleteAnnouncement(announcement)
            _snackbar.tryEmit("Announcement deleted.")
        }
    }

    // Courses & Fees
    fun addCourse(
        name: String,
        nameHi: String,
        description: String,
        subjectIdsCsv: String,
        feeInr: Int,
        durationLabel: String,
    ) {
        viewModelScope.launch {
            repository.addCourse(name, nameHi, description, subjectIdsCsv, feeInr, durationLabel)
                .onSuccess { _snackbar.tryEmit("Course saved.") }
                .onFailure { _snackbar.tryEmit(it.message ?: "Could not save course.") }
        }
    }

    fun deleteCourse(course: CourseEntity) {
        viewModelScope.launch {
            repository.deleteCourse(course)
            _snackbar.tryEmit("Course removed.")
        }
    }

    fun enrollStudent(studentId: Long, course: CourseEntity, markPaid: Boolean) {
        viewModelScope.launch {
            repository.enrollStudent(studentId, course, markPaid)
            _snackbar.tryEmit(if (markPaid) "Enrolled & marked Paid." else "Enrollment requested (Pending).")
        }
    }

    fun toggleEnrollmentPayment(enrollment: EnrollmentEntity, feeInr: Int) {
        viewModelScope.launch {
            val markPaid = enrollment.paymentStatus != PaymentStatus.PAID
            repository.updateEnrollmentStatus(enrollment.id, markPaid, feeInr)
            _snackbar.tryEmit(if (markPaid) "Marked as PAID." else "Marked as PENDING.")
        }
    }

    fun toggleStudentActive(student: UserAccountEntity) {
        viewModelScope.launch {
            val newState = !student.isActive
            repository.setStudentActive(student.id, newState)
            _snackbar.tryEmit(if (newState) "${student.fullName} activated." else "${student.fullName} deactivated.")
        }
    }

    // Quiz
    fun saveQuizAttempt(subjectId: String, chapterName: String, score: Int, total: Int) {
        val uid = uiState.value.currentUser?.id ?: return
        viewModelScope.launch {
            repository.recordQuizAttempt(uid, subjectId, chapterName, score, total)
        }
    }

    // Safe Uri persist helper
    fun tryPersistUriPermission(context: Context, uri: Uri) {
        try {
            val flags = Intent.FLAG_GRANT_READ_URI_PERMISSION
            context.contentResolver.takePersistableUriPermission(uri, flags)
        } catch (_: SecurityException) {
            // Some pickers provide temporary-only read grants
        }
    }
}

private data class CoreBundle(
    val students: List<UserAccountEntity>,
    val courses: List<CourseEntity>,
    val enrollments: List<EnrollmentEntity>,
    val live: List<LiveClassEntity>,
    val recorded: List<RecordedClassEntity>,
)

private data class ContentBundle(
    val materials: List<StudyMaterialEntity>,
    val announcements: List<AnnouncementEntity>,
    val questions: List<PracticeQuestionEntity>,
    val myEnrollments: List<EnrollmentEntity>,
    val progressMap: Map<Long, VideoProgressEntity>,
)

private data class SessionBundle(
    val prefs: com.example.data.local.SessionPrefs,
    val user: UserAccountEntity?,
    val adminConfigured: Boolean,
    val stack: List<OverlayScreen>,
    val error: String?,
)
