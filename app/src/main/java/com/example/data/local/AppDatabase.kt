package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        TaskDefinitionEntity::class,
        TaskOccurrenceEntity::class,
        PrayerRecordEntity::class,
        DailyReviewEntity::class,
        DailyModeOverrideEntity::class,
        WorkoutDayPlanEntity::class,
        ExerciseDefinitionEntity::class,
        WorkoutSessionEntity::class,
        WorkoutSetLogEntity::class,
        WaterLogEntity::class,
        ProteinLogEntity::class,
        BodyWeightLogEntity::class,
        HabitDefinitionEntity::class,
        HabitLogEntity::class,
        FocusSessionEntity::class,
        WeeklyReportEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun taskDao(): TaskDao
    abstract fun prayerDao(): PrayerDao
    abstract fun reviewDao(): ReviewDao
    abstract fun workoutDao(): WorkoutDao
    abstract fun nutritionDao(): NutritionDao
    abstract fun habitAndFocusDao(): HabitAndFocusDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        // Ready for future schema upgrades without losing historical records
        val MIGRATION_1_2: Migration = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // Reserved for future versions
            }
        }

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "personal_discipline_db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .addCallback(object : Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            CoroutineScope(Dispatchers.IO).launch {
                                INSTANCE?.let { DatabaseSeeder.seedIfEmpty(it) }
                            }
                        }
                    })
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}

object DatabaseSeeder {
    /**
     * Pre-seeds the user's exact 31 routine tasks, descriptions, schedules,
     * and 62 historical records from the provided JSON configuration.
     */
    fun defaultTasks(): List<TaskDefinitionEntity> = UserRoutineData.tasks()

    fun defaultHabits(): List<HabitDefinitionEntity> = listOf(
        HabitDefinitionEntity(name = "Quran", iconName = "menu_book", linkedMetric = "QURAN", sortOrder = 1),
        HabitDefinitionEntity(name = "Prayers", iconName = "mosque", linkedMetric = "PRAYERS", sortOrder = 2),
        HabitDefinitionEntity(name = "Gym", iconName = "fitness_center", linkedMetric = "GYM", sortOrder = 3),
        HabitDefinitionEntity(name = "Meditation", iconName = "self_improvement", linkedMetric = "MEDITATION", sortOrder = 4),
        HabitDefinitionEntity(name = "Water", iconName = "water_drop", linkedMetric = "WATER", sortOrder = 5),
        HabitDefinitionEntity(name = "Sleep", iconName = "bedtime", linkedMetric = "SLEEP", sortOrder = 6)
    )

    /**
     * Exact 7-day training split and 28 exercises from the user's WORKOUT SCHEDULE PDF.
     */
    fun defaultWorkoutPlans(): List<WorkoutDayPlanEntity> = UserWorkoutData.dayPlans()

    fun defaultExercises(): List<ExerciseDefinitionEntity> = UserWorkoutData.exercises()

    suspend fun seedIfEmpty(db: AppDatabase) {
        if (db.taskDao().countDefinitions() == 0) {
            val tasks = defaultTasks()
            db.taskDao().insertDefinitions(tasks)
            val taskMap = tasks.associateBy { it.id }
            db.taskDao().insertOccurrencesIgnore(UserRoutineData.buildOccurrences(taskMap))
            UserRoutineData.buildPrayerRecords(taskMap).forEach {
                db.prayerDao().insertIgnore(it)
            }
        }
        if (db.habitAndFocusDao().countHabits() == 0) {
            db.habitAndFocusDao().insertHabitsIgnore(defaultHabits())
        }
        if (db.workoutDao().getAllDayPlansOnce().isEmpty()) {
            db.workoutDao().insertDayPlansIgnore(defaultWorkoutPlans())
        }
        if (db.workoutDao().getAllExercisesOnce().isEmpty()) {
            defaultExercises().forEach { db.workoutDao().insertExercise(it) }
        }
    }
}
