package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface UserAccountDao {
    @Query("SELECT * FROM user_accounts WHERE role = 'ADMIN' AND LOWER(email) = LOWER(:email) LIMIT 1")
    suspend fun findAdminByEmail(email: String): UserAccountEntity?

    @Query("SELECT COUNT(*) FROM user_accounts WHERE role = 'ADMIN'")
    suspend fun countAdmins(): Int

    @Query("SELECT * FROM user_accounts WHERE role = 'STUDENT' AND phone = :phone LIMIT 1")
    suspend fun findStudentByPhone(phone: String): UserAccountEntity?

    @Query("SELECT * FROM user_accounts WHERE id = :id LIMIT 1")
    suspend fun findById(id: Long): UserAccountEntity?

    @Query("SELECT * FROM user_accounts WHERE id = :id LIMIT 1")
    fun observeById(id: Long): Flow<UserAccountEntity?>

    @Query("SELECT * FROM user_accounts WHERE role = 'STUDENT' ORDER BY createdAt DESC")
    fun observeAllStudents(): Flow<List<UserAccountEntity>>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(user: UserAccountEntity): Long

    @Update
    suspend fun update(user: UserAccountEntity)

    @Query("UPDATE user_accounts SET isActive = :active WHERE id = :studentId")
    suspend fun setActiveStatus(studentId: Long, active: Boolean)

    @Query("UPDATE user_accounts SET passwordHash = :hash, passwordSalt = :salt WHERE phone = :phone AND role = 'STUDENT'")
    suspend fun updateStudentPassword(phone: String, hash: String, salt: String)
}

@Dao
interface CourseDao {
    @Query("SELECT * FROM courses ORDER BY createdAt DESC")
    fun observeAllCourses(): Flow<List<CourseEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(course: CourseEntity): Long

    @Update
    suspend fun update(course: CourseEntity)

    @Delete
    suspend fun delete(course: CourseEntity)

    @Query("SELECT COUNT(*) FROM courses")
    suspend fun count(): Int
}

@Dao
interface EnrollmentDao {
    @Query("SELECT * FROM enrollments ORDER BY updatedAt DESC")
    fun observeAllEnrollments(): Flow<List<EnrollmentEntity>>

    @Query("SELECT * FROM enrollments WHERE studentId = :studentId ORDER BY updatedAt DESC")
    fun observeEnrollmentsForStudent(studentId: Long): Flow<List<EnrollmentEntity>>

    @Query("SELECT * FROM enrollments WHERE studentId = :studentId AND courseId = :courseId LIMIT 1")
    suspend fun find(studentId: Long, courseId: Long): EnrollmentEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(enrollment: EnrollmentEntity): Long

    @Query("UPDATE enrollments SET paymentStatus = :status, amountPaidInr = :amountPaid, updatedAt = :updatedAt WHERE id = :id")
    suspend fun updatePayment(id: Long, status: String, amountPaid: Int, updatedAt: Long)

    @Delete
    suspend fun delete(enrollment: EnrollmentEntity)
}

@Dao
interface LiveClassDao {
    @Query("SELECT * FROM live_classes ORDER BY startedAt DESC")
    fun observeAll(): Flow<List<LiveClassEntity>>

    @Query("SELECT * FROM live_classes WHERE status = 'LIVE' ORDER BY startedAt DESC")
    fun observeActiveLive(): Flow<List<LiveClassEntity>>

    @Query("SELECT * FROM live_classes WHERE id = :id LIMIT 1")
    fun observeById(id: Long): Flow<LiveClassEntity?>

    @Query("SELECT * FROM live_classes WHERE id = :id LIMIT 1")
    suspend fun findById(id: Long): LiveClassEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(liveClass: LiveClassEntity): Long

    @Update
    suspend fun update(liveClass: LiveClassEntity)
}

@Dao
interface LiveCommentDao {
    @Query("SELECT * FROM live_comments WHERE liveClassId = :liveClassId ORDER BY createdAt ASC")
    fun observeAllComments(liveClassId: Long): Flow<List<LiveCommentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(comment: LiveCommentEntity): Long

    @Query("UPDATE live_comments SET adminReply = :reply WHERE id = :commentId")
    suspend fun setReply(commentId: Long, reply: String)

    @Query("UPDATE live_comments SET isHidden = :hidden WHERE id = :commentId")
    suspend fun setHidden(commentId: Long, hidden: Boolean)

    @Query("DELETE FROM live_comments WHERE id = :commentId")
    suspend fun deleteById(commentId: Long)
}

@Dao
interface RecordedClassDao {
    @Query("SELECT * FROM recorded_classes ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<RecordedClassEntity>>

    @Query("SELECT * FROM recorded_classes WHERE id = :id LIMIT 1")
    suspend fun findById(id: Long): RecordedClassEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(recorded: RecordedClassEntity): Long

    @Update
    suspend fun update(recorded: RecordedClassEntity)

    @Delete
    suspend fun delete(recorded: RecordedClassEntity)
}

@Dao
interface VideoProgressDao {
    @Query("SELECT * FROM video_progress WHERE studentId = :studentId")
    fun observeForStudent(studentId: Long): Flow<List<VideoProgressEntity>>

    @Query("SELECT * FROM video_progress WHERE studentId = :studentId AND videoId = :videoId LIMIT 1")
    suspend fun getProgress(studentId: Long, videoId: Long): VideoProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(progress: VideoProgressEntity)
}

@Dao
interface StudyMaterialDao {
    @Query("SELECT * FROM study_materials ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<StudyMaterialEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(material: StudyMaterialEntity): Long

    @Update
    suspend fun update(material: StudyMaterialEntity)

    @Delete
    suspend fun delete(material: StudyMaterialEntity)
}

@Dao
interface AnnouncementDao {
    @Query("SELECT * FROM announcements ORDER BY isUrgent DESC, updatedAt DESC")
    fun observeAll(): Flow<List<AnnouncementEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(announcement: AnnouncementEntity): Long

    @Update
    suspend fun update(announcement: AnnouncementEntity)

    @Delete
    suspend fun delete(announcement: AnnouncementEntity)

    @Query("SELECT COUNT(*) FROM announcements")
    suspend fun count(): Int
}

@Dao
interface PracticeQuestionDao {
    @Query("SELECT * FROM practice_questions")
    fun observeAll(): Flow<List<PracticeQuestionEntity>>

    @Query("SELECT * FROM practice_questions WHERE subjectId = :subjectId")
    fun observeBySubject(subjectId: String): Flow<List<PracticeQuestionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(questions: List<PracticeQuestionEntity>)

    @Query("SELECT COUNT(*) FROM practice_questions")
    suspend fun count(): Int
}

@Dao
interface QuizAttemptDao {
    @Query("SELECT * FROM quiz_attempts WHERE studentId = :studentId ORDER BY createdAt DESC")
    fun observeForStudent(studentId: Long): Flow<List<QuizAttemptEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(attempt: QuizAttemptEntity): Long
}

@Dao
interface PasswordResetOtpDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(otp: PasswordResetOtpEntity)

    @Query("SELECT * FROM password_reset_otps WHERE phone = :phone LIMIT 1")
    suspend fun findByPhone(phone: String): PasswordResetOtpEntity?

    @Query("DELETE FROM password_reset_otps WHERE phone = :phone")
    suspend fun deleteByPhone(phone: String)
}
