package com.example.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "user_accounts",
    indices = [Index(value = ["phone"]), Index(value = ["email"])],
)
data class UserAccountEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val role: String,
    val fullName: String,
    val email: String = "",
    val phone: String = "",
    val passwordHash: String,
    val passwordSalt: String,
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "courses")
data class CourseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val nameHi: String = "",
    val description: String,
    val subjectIdsCsv: String,
    val feeInr: Int,
    val durationLabel: String = "Full Session 2026-27",
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "enrollments",
    indices = [Index(value = ["studentId", "courseId"], unique = true)],
)
data class EnrollmentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val studentId: Long,
    val courseId: Long,
    val paymentStatus: String,
    val amountPaidInr: Int = 0,
    val updatedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "live_classes")
data class LiveClassEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val subjectId: String,
    val chapterName: String,
    val title: String,
    val instructorName: String = "Ideal Path Faculty",
    val streamUrl: String = "",
    val status: String,
    val startedAt: Long = System.currentTimeMillis(),
    val endedAt: Long? = null,
    val recordingUri: String = "",
    val recordingDurationSec: Int = 0,
)

@Entity(
    tableName = "live_comments",
    indices = [Index(value = ["liveClassId"])],
)
data class LiveCommentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val liveClassId: Long,
    val authorId: Long,
    val authorName: String,
    val authorRole: String,
    val message: String,
    val adminReply: String = "",
    val isHidden: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "recorded_classes")
data class RecordedClassEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val subjectId: String,
    val chapterName: String,
    val title: String,
    val description: String = "",
    val videoUri: String = "",
    val durationSec: Int = 0,
    val sourceLiveClassId: Long? = null,
    val courseId: Long? = null,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "video_progress",
    primaryKeys = ["studentId", "videoId"],
)
data class VideoProgressEntity(
    val studentId: Long,
    val videoId: Long,
    val positionMs: Long,
    val durationMs: Long,
    val updatedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "study_materials")
data class StudyMaterialEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val subjectId: String,
    val chapterName: String,
    val title: String,
    val category: String,
    val fileUri: String = "",
    val fileSizeLabel: String = "PDF",
    val isFreePreview: Boolean = true,
    val courseId: Long? = null,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "announcements")
data class AnnouncementEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val body: String,
    val category: String = "General",
    val isUrgent: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "practice_questions")
data class PracticeQuestionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val subjectId: String,
    val chapterName: String,
    val questionEn: String,
    val questionHi: String,
    val optionsCsv: String,
    val correctIndex: Int,
    val explanationEn: String,
    val explanationHi: String,
    val isImportantQuestion: Boolean = false,
    val answerEn: String = "",
    val answerHi: String = "",
)

@Entity(tableName = "quiz_attempts")
data class QuizAttemptEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val studentId: Long,
    val subjectId: String,
    val chapterName: String,
    val score: Int,
    val total: Int,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "password_reset_otps")
data class PasswordResetOtpEntity(
    @PrimaryKey val phone: String,
    val otpCode: String,
    val expiresAt: Long,
    val createdAt: Long = System.currentTimeMillis(),
)
