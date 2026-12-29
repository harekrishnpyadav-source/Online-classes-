package com.example.data.repository

import com.example.data.local.AnnouncementEntity
import com.example.data.local.CourseEntity
import com.example.data.local.EnrollmentEntity
import com.example.data.local.IdealPathDatabase
import com.example.data.local.LiveClassEntity
import com.example.data.local.LiveCommentEntity
import com.example.data.local.PasswordResetOtpEntity
import com.example.data.local.PracticeQuestionEntity
import com.example.data.local.QuizAttemptEntity
import com.example.data.local.RecordedClassEntity
import com.example.data.local.StudyMaterialEntity
import com.example.data.local.UserAccountEntity
import com.example.data.local.VideoProgressEntity
import com.example.data.model.LiveStatus
import com.example.data.model.PaymentStatus
import com.example.data.model.Roles
import com.example.data.security.PasswordHasher
import kotlinx.coroutines.flow.Flow

class CoachingRepository(private val db: IdealPathDatabase) {

    private val userDao = db.userAccountDao()
    private val courseDao = db.courseDao()
    private val enrollmentDao = db.enrollmentDao()
    private val liveDao = db.liveClassDao()
    private val commentDao = db.liveCommentDao()
    private val recordedDao = db.recordedClassDao()
    private val progressDao = db.videoProgressDao()
    private val materialDao = db.studyMaterialDao()
    private val announcementDao = db.announcementDao()
    private val questionDao = db.practiceQuestionDao()
    private val quizDao = db.quizAttemptDao()
    private val otpDao = db.passwordResetOtpDao()

    // Reactive streams
    val allStudents: Flow<List<UserAccountEntity>> = userDao.observeAllStudents()
    val allCourses: Flow<List<CourseEntity>> = courseDao.observeAllCourses()
    val allEnrollments: Flow<List<EnrollmentEntity>> = enrollmentDao.observeAllEnrollments()
    val allLiveClasses: Flow<List<LiveClassEntity>> = liveDao.observeAll()
    val activeLiveClasses: Flow<List<LiveClassEntity>> = liveDao.observeActiveLive()
    val allRecordedClasses: Flow<List<RecordedClassEntity>> = recordedDao.observeAll()
    val allStudyMaterials: Flow<List<StudyMaterialEntity>> = materialDao.observeAll()
    val allAnnouncements: Flow<List<AnnouncementEntity>> = announcementDao.observeAll()
    val allQuestions: Flow<List<PracticeQuestionEntity>> = questionDao.observeAll()

    fun observeUser(userId: Long): Flow<UserAccountEntity?> = userDao.observeById(userId)
    fun observeEnrollmentsForStudent(studentId: Long): Flow<List<EnrollmentEntity>> =
        enrollmentDao.observeEnrollmentsForStudent(studentId)
    fun observeLiveClass(liveClassId: Long): Flow<LiveClassEntity?> = liveDao.observeById(liveClassId)
    fun observeLiveComments(liveClassId: Long): Flow<List<LiveCommentEntity>> =
        commentDao.observeAllComments(liveClassId)
    fun observeVideoProgress(studentId: Long): Flow<List<VideoProgressEntity>> =
        progressDao.observeForStudent(studentId)
    fun observeQuizAttempts(studentId: Long): Flow<List<QuizAttemptEntity>> =
        quizDao.observeForStudent(studentId)

    suspend fun getUserById(userId: Long): UserAccountEntity? = userDao.findById(userId)
    suspend fun isAdminConfigured(): Boolean = userDao.countAdmins() > 0

    // --- Authentication ---
    suspend fun setupOrLoginAdmin(
        emailInput: String,
        password: String,
        confirmPassword: String,
    ): Result<UserAccountEntity> {
        val email = emailInput.trim().lowercase()
        if (email != Roles.AUTHORIZED_ADMIN_EMAIL.lowercase()) {
            return Result.failure(
                IllegalArgumentException(
                    "Access denied. Admin login is strictly restricted to ${Roles.AUTHORIZED_ADMIN_EMAIL}."
                )
            )
        }
        if (password.length < 6) {
            return Result.failure(IllegalArgumentException("Password must be at least 6 characters."))
        }

        val existing = userDao.findAdminByEmail(email)
        return if (existing == null) {
            if (password != confirmPassword) {
                return Result.failure(IllegalArgumentException("Passwords do not match."))
            }
            val hashed = PasswordHasher.hashPassword(password)
            val entity = UserAccountEntity(
                role = Roles.ADMIN,
                fullName = "Harekrishna Yadav (Admin)",
                email = Roles.AUTHORIZED_ADMIN_EMAIL,
                phone = "",
                passwordHash = hashed.hashBase64,
                passwordSalt = hashed.saltBase64,
                isActive = true,
            )
            val id = userDao.insert(entity)
            Result.success(entity.copy(id = id))
        } else {
            val valid = PasswordHasher.verifyPassword(password, existing.passwordHash, existing.passwordSalt)
            if (!valid) {
                Result.failure(IllegalArgumentException("Incorrect admin password."))
            } else {
                Result.success(existing)
            }
        }
    }

    suspend fun registerStudent(
        fullName: String,
        phoneInput: String,
        password: String,
        confirmPassword: String,
    ): Result<UserAccountEntity> {
        val name = fullName.trim()
        val phone = phoneInput.filter { it.isDigit() }
        if (name.length < 2) {
            return Result.failure(IllegalArgumentException("Please enter your full name."))
        }
        if (phone.length != 10) {
            return Result.failure(IllegalArgumentException("Please enter a valid 10-digit phone number."))
        }
        if (password.length < 6) {
            return Result.failure(IllegalArgumentException("Password must be at least 6 characters."))
        }
        if (password != confirmPassword) {
            return Result.failure(IllegalArgumentException("Passwords do not match."))
        }
        if (userDao.findStudentByPhone(phone) != null) {
            return Result.failure(IllegalArgumentException("An account with this phone number already exists."))
        }
        val hashed = PasswordHasher.hashPassword(password)
        val student = UserAccountEntity(
            role = Roles.STUDENT,
            fullName = name,
            email = "",
            phone = phone,
            passwordHash = hashed.hashBase64,
            passwordSalt = hashed.saltBase64,
            isActive = true,
        )
        val id = userDao.insert(student)
        return Result.success(student.copy(id = id))
    }

    suspend fun loginStudent(phoneInput: String, password: String): Result<UserAccountEntity> {
        val phone = phoneInput.filter { it.isDigit() }
        if (phone.length != 10) {
            return Result.failure(IllegalArgumentException("Enter a valid 10-digit phone number."))
        }
        val user = userDao.findStudentByPhone(phone)
            ?: return Result.failure(IllegalArgumentException("No student account found for this phone number."))
        if (!user.isActive) {
            return Result.failure(IllegalArgumentException("Your account is deactivated. Please contact Ideal Path support."))
        }
        val valid = PasswordHasher.verifyPassword(password, user.passwordHash, user.passwordSalt)
        if (!valid) {
            return Result.failure(IllegalArgumentException("Incorrect phone number or password."))
        }
        return Result.success(user)
    }

    suspend fun requestPasswordResetOtp(phoneInput: String): Result<String> {
        val phone = phoneInput.filter { it.isDigit() }
        if (phone.length != 10) {
            return Result.failure(IllegalArgumentException("Enter a valid 10-digit phone number."))
        }
        val user = userDao.findStudentByPhone(phone)
            ?: return Result.failure(IllegalArgumentException("Phone number not registered."))
        if (!user.isActive) {
            return Result.failure(IllegalArgumentException("Account is deactivated. Contact Admin."))
        }
        val otp = PasswordHasher.generateSixDigitOtp()
        val expiresAt = System.currentTimeMillis() + 5 * 60 * 1000L
        otpDao.upsert(PasswordResetOtpEntity(phone = phone, otpCode = otp, expiresAt = expiresAt))
        return Result.success(otp)
    }

    suspend fun resetPasswordWithOtp(
        phoneInput: String,
        otpInput: String,
        newPassword: String,
        confirmPassword: String,
    ): Result<Unit> {
        val phone = phoneInput.filter { it.isDigit() }
        val otpRecord = otpDao.findByPhone(phone)
            ?: return Result.failure(IllegalArgumentException("Please request a verification OTP first."))
        if (System.currentTimeMillis() > otpRecord.expiresAt) {
            otpDao.deleteByPhone(phone)
            return Result.failure(IllegalArgumentException("OTP expired. Please generate a new OTP."))
        }
        if (otpInput.trim() != otpRecord.otpCode) {
            return Result.failure(IllegalArgumentException("Invalid OTP code."))
        }
        if (newPassword.length < 6) {
            return Result.failure(IllegalArgumentException("New password must be at least 6 characters."))
        }
        if (newPassword != confirmPassword) {
            return Result.failure(IllegalArgumentException("Passwords do not match."))
        }
        val hashed = PasswordHasher.hashPassword(newPassword)
        userDao.updateStudentPassword(phone, hashed.hashBase64, hashed.saltBase64)
        otpDao.deleteByPhone(phone)
        return Result.success(Unit)
    }

    // --- Live Classes & Auto-Publish Recording ---
    suspend fun startLiveClass(
        subjectId: String,
        chapterName: String,
        title: String,
        streamUrl: String,
    ): Result<Long> {
        if (title.isBlank()) {
            return Result.failure(IllegalArgumentException("Live class title is required."))
        }
        val live = LiveClassEntity(
            subjectId = subjectId,
            chapterName = chapterName,
            title = title.trim(),
            streamUrl = streamUrl.trim(),
            status = LiveStatus.LIVE,
            startedAt = System.currentTimeMillis(),
        )
        return Result.success(liveDao.insert(live))
    }

    suspend fun endLiveClassAndPublishRecording(
        liveClassId: Long,
        recordingUri: String,
    ): Result<Long> {
        val live = liveDao.findById(liveClassId)
            ?: return Result.failure(IllegalArgumentException("Live class not found."))
        val now = System.currentTimeMillis()
        val durationSec = ((now - live.startedAt) / 1000L).toInt().coerceAtLeast(1)
        val finalRecordingUri = recordingUri.trim().ifBlank { live.streamUrl.trim() }

        liveDao.update(
            live.copy(
                status = LiveStatus.ENDED,
                endedAt = now,
                recordingUri = finalRecordingUri,
                recordingDurationSec = durationSec,
            )
        )

        val recordedId = recordedDao.insert(
            RecordedClassEntity(
                subjectId = live.subjectId,
                chapterName = live.chapterName,
                title = "${live.title} (Live Recording)",
                description = "Automatically archived from live class session.",
                videoUri = finalRecordingUri,
                durationSec = durationSec,
                sourceLiveClassId = live.id,
                createdAt = now,
            )
        )
        return Result.success(recordedId)
    }

    suspend fun postLiveComment(
        liveClassId: Long,
        author: UserAccountEntity,
        message: String,
    ): Result<Unit> {
        val trimmed = message.trim()
        if (trimmed.isEmpty()) {
            return Result.failure(IllegalArgumentException("Comment cannot be empty."))
        }
        commentDao.insert(
            LiveCommentEntity(
                liveClassId = liveClassId,
                authorId = author.id,
                authorName = author.fullName,
                authorRole = author.role,
                message = trimmed,
            )
        )
        return Result.success(Unit)
    }

    suspend fun replyToComment(commentId: Long, reply: String) {
        commentDao.setReply(commentId, reply.trim())
    }

    suspend fun toggleCommentHidden(commentId: Long, hidden: Boolean) {
        commentDao.setHidden(commentId, hidden)
    }

    suspend fun deleteComment(commentId: Long) {
        commentDao.deleteById(commentId)
    }

    // --- Recorded Classes ---
    suspend fun addRecordedClass(
        subjectId: String,
        chapterName: String,
        title: String,
        description: String,
        videoUri: String,
        courseId: Long?,
    ): Result<Long> {
        if (title.isBlank()) {
            return Result.failure(IllegalArgumentException("Video title is required."))
        }
        return Result.success(
            recordedDao.insert(
                RecordedClassEntity(
                    subjectId = subjectId,
                    chapterName = chapterName,
                    title = title.trim(),
                    description = description.trim(),
                    videoUri = videoUri.trim(),
                    courseId = courseId,
                )
            )
        )
    }

    suspend fun updateRecordedClass(recorded: RecordedClassEntity) = recordedDao.update(recorded)
    suspend fun deleteRecordedClass(recorded: RecordedClassEntity) = recordedDao.delete(recorded)

    suspend fun saveVideoProgress(studentId: Long, videoId: Long, positionMs: Long, durationMs: Long) {
        progressDao.upsert(
            VideoProgressEntity(
                studentId = studentId,
                videoId = videoId,
                positionMs = positionMs.coerceAtLeast(0L),
                durationMs = durationMs.coerceAtLeast(0L),
                updatedAt = System.currentTimeMillis(),
            )
        )
    }

    suspend fun getVideoProgress(studentId: Long, videoId: Long): VideoProgressEntity? =
        progressDao.getProgress(studentId, videoId)

    // --- PDF & Study Materials ---
    suspend fun addStudyMaterial(
        subjectId: String,
        chapterName: String,
        title: String,
        category: String,
        fileUri: String,
        fileSizeLabel: String,
        isFreePreview: Boolean,
        courseId: Long?,
    ): Result<Long> {
        if (title.isBlank()) {
            return Result.failure(IllegalArgumentException("Title is required."))
        }
        return Result.success(
            materialDao.insert(
                StudyMaterialEntity(
                    subjectId = subjectId,
                    chapterName = chapterName,
                    title = title.trim(),
                    category = category,
                    fileUri = fileUri.trim(),
                    fileSizeLabel = fileSizeLabel.ifBlank { "PDF" },
                    isFreePreview = isFreePreview,
                    courseId = courseId,
                )
            )
        )
    }

    suspend fun deleteStudyMaterial(material: StudyMaterialEntity) = materialDao.delete(material)

    // --- Announcements ---
    suspend fun saveAnnouncement(
        existingId: Long?,
        title: String,
        body: String,
        category: String,
        isUrgent: Boolean,
    ): Result<Long> {
        if (title.isBlank() || body.isBlank()) {
            return Result.failure(IllegalArgumentException("Title and message are required."))
        }
        val now = System.currentTimeMillis()
        return if (existingId == null || existingId == 0L) {
            Result.success(
                announcementDao.insert(
                    AnnouncementEntity(
                        title = title.trim(),
                        body = body.trim(),
                        category = category.ifBlank { "General" },
                        isUrgent = isUrgent,
                        createdAt = now,
                        updatedAt = now,
                    )
                )
            )
        } else {
            announcementDao.update(
                AnnouncementEntity(
                    id = existingId,
                    title = title.trim(),
                    body = body.trim(),
                    category = category.ifBlank { "General" },
                    isUrgent = isUrgent,
                    updatedAt = now,
                )
            )
            Result.success(existingId)
        }
    }

    suspend fun deleteAnnouncement(announcement: AnnouncementEntity) = announcementDao.delete(announcement)

    // --- Courses & Enrollments ---
    suspend fun addCourse(
        name: String,
        nameHi: String,
        description: String,
        subjectIdsCsv: String,
        feeInr: Int,
        durationLabel: String,
    ): Result<Long> {
        if (name.isBlank() || feeInr < 0) {
            return Result.failure(IllegalArgumentException("Valid course name and fee are required."))
        }
        return Result.success(
            courseDao.insert(
                CourseEntity(
                    name = name.trim(),
                    nameHi = nameHi.trim(),
                    description = description.trim(),
                    subjectIdsCsv = subjectIdsCsv.ifBlank { "math,science,social,hindi,english,sanskrit,urdu,optional" },
                    feeInr = feeInr,
                    durationLabel = durationLabel.ifBlank { "Full Session 2026-27" },
                )
            )
        )
    }

    suspend fun deleteCourse(course: CourseEntity) = courseDao.delete(course)

    suspend fun enrollStudent(studentId: Long, course: CourseEntity, markPaid: Boolean) {
        val existing = enrollmentDao.find(studentId, course.id)
        val status = if (markPaid) PaymentStatus.PAID else PaymentStatus.PENDING
        val paidAmount = if (markPaid) course.feeInr else 0
        if (existing == null) {
            enrollmentDao.upsert(
                EnrollmentEntity(
                    studentId = studentId,
                    courseId = course.id,
                    paymentStatus = status,
                    amountPaidInr = paidAmount,
                    updatedAt = System.currentTimeMillis(),
                )
            )
        } else {
            enrollmentDao.updatePayment(existing.id, status, paidAmount, System.currentTimeMillis())
        }
    }

    suspend fun updateEnrollmentStatus(enrollmentId: Long, markPaid: Boolean, feeInr: Int) {
        enrollmentDao.updatePayment(
            id = enrollmentId,
            status = if (markPaid) PaymentStatus.PAID else PaymentStatus.PENDING,
            amountPaid = if (markPaid) feeInr else 0,
            updatedAt = System.currentTimeMillis(),
        )
    }

    suspend fun setStudentActive(studentId: Long, active: Boolean) {
        userDao.setActiveStatus(studentId, active)
    }

    // --- Quiz Attempts ---
    suspend fun recordQuizAttempt(studentId: Long, subjectId: String, chapterName: String, score: Int, total: Int) {
        quizDao.insert(
            QuizAttemptEntity(
                studentId = studentId,
                subjectId = subjectId,
                chapterName = chapterName,
                score = score,
                total = total,
            )
        )
    }
}
