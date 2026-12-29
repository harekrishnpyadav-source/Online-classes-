package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

@Database(
    entities = [
        UserAccountEntity::class,
        CourseEntity::class,
        EnrollmentEntity::class,
        LiveClassEntity::class,
        LiveCommentEntity::class,
        RecordedClassEntity::class,
        VideoProgressEntity::class,
        StudyMaterialEntity::class,
        AnnouncementEntity::class,
        PracticeQuestionEntity::class,
        QuizAttemptEntity::class,
        PasswordResetOtpEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class IdealPathDatabase : RoomDatabase() {
    abstract fun userAccountDao(): UserAccountDao
    abstract fun courseDao(): CourseDao
    abstract fun enrollmentDao(): EnrollmentDao
    abstract fun liveClassDao(): LiveClassDao
    abstract fun liveCommentDao(): LiveCommentDao
    abstract fun recordedClassDao(): RecordedClassDao
    abstract fun videoProgressDao(): VideoProgressDao
    abstract fun studyMaterialDao(): StudyMaterialDao
    abstract fun announcementDao(): AnnouncementDao
    abstract fun practiceQuestionDao(): PracticeQuestionDao
    abstract fun quizAttemptDao(): QuizAttemptDao
    abstract fun passwordResetOtpDao(): PasswordResetOtpDao

    companion object {
        @Volatile
        private var INSTANCE: IdealPathDatabase? = null

        fun getInstance(context: Context): IdealPathDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    IdealPathDatabase::class.java,
                    "ideal_path_coaching.db",
                )
                    .addCallback(object : Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
                                val database = getInstance(context)
                                seedIfEmpty(database)
                            }
                        }
                    })
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }

        private suspend fun seedIfEmpty(db: IdealPathDatabase) {
            if (db.courseDao().count() == 0) {
                SeedData.defaultCourses.forEach { db.courseDao().insert(it) }
            }
            if (db.announcementDao().count() == 0) {
                SeedData.defaultAnnouncements.forEach { db.announcementDao().insert(it) }
            }
            if (db.practiceQuestionDao().count() == 0) {
                db.practiceQuestionDao().insertAll(SeedData.defaultPracticeQuestions)
            }
            SeedData.defaultSyllabusMaterials.forEach { db.studyMaterialDao().insert(it) }
        }
    }
}
