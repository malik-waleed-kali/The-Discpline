package com.example

import com.example.data.local.DatabaseSeeder
import com.example.data.local.ExerciseDefinitionEntity
import com.example.data.local.HabitDefinitionEntity
import com.example.data.local.HabitLogEntity
import com.example.data.local.TaskOccurrenceEntity
import com.example.data.local.WorkoutSetLogEntity
import com.example.data.model.DisplayTaskState
import com.example.data.model.TaskStatus
import com.example.domain.AnalyticsEngine
import com.example.domain.BackupManager
import com.example.domain.BackupParseResult
import com.example.domain.BackupPayload
import com.example.domain.DateUtil
import com.example.domain.TaskStatusEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DisciplineLogicTest {

    @Test
    fun defaultSeed_matchesExactUserJsonTasksAndRecords() {
        val tasks = DatabaseSeeder.defaultTasks()
        assertEquals(31, tasks.size)

        val wakeUp = tasks.first { it.id == 1L }
        assertEquals("Wake Up", wakeUp.title)
        assertEquals(240, wakeUp.startTimeMinutes) // 04:00
        assertEquals(255, wakeUp.deadlineMinutes)  // 04:15

        val school = tasks.first { it.id == 12L }
        assertEquals("WEEKDAYS", school.repeatType)

        val walnuts = tasks.first { it.id == 27L }
        assertEquals("Walnuts", walnuts.title)
        assertEquals(360, walnuts.startTimeMinutes)
        assertEquals(450, walnuts.deadlineMinutes)

        val sleep = tasks.first { it.id == 26L }
        assertEquals(1275, sleep.startTimeMinutes) // 21:15
        assertEquals(1320, sleep.deadlineMinutes)  // 22:00

        val ishaWazifa = tasks.first { it.id == 28L }
        assertTrue(ishaWazifa.description.contains("رَبِّ إِنِّي لِمَا أَنزَلْتَ إِلَيَّ مِنْ خَيْرٍ فَقِيرٌ"))

        val records = com.example.data.local.UserRoutineData.buildOccurrences()
        assertEquals(62, records.size)
        val nov20Completed = records.count { it.scheduledDate == "2026-11-20" && it.status == "COMPLETED" }
        assertEquals(31, nov20Completed)

        val prayerRecords = com.example.data.local.UserRoutineData.buildPrayerRecords()
        assertTrue(prayerRecords.any { it.prayerType == "FAJR" && it.scheduledDate == "2026-11-20" && it.status == "COMPLETED" })

        val split = DatabaseSeeder.defaultWorkoutPlans()
        assertEquals(7, split.size)
        assertEquals(listOf(3, 6, 7), split.filter { it.isRestDay }.map { it.cycleDay })
        assertEquals("Upper Body (A)", split.first { it.cycleDay == 1 }.title)
        assertEquals("Lower Body (A)", split.first { it.cycleDay == 2 }.title)
        assertEquals("Upper Body (B)", split.first { it.cycleDay == 4 }.title)
        assertEquals("Lower Body (B)", split.first { it.cycleDay == 5 }.title)

        val exercises = DatabaseSeeder.defaultExercises()
        assertEquals(28, exercises.size)
        assertEquals(
            listOf(
                "Incline Dumbbell Press",
                "Flat Bench Press",
                "Lat Pulldown",
                "One-arm Dumbbell Row",
                "Dumbbell/Barbell Shoulder Press",
                "Lateral Raise",
                "Dumbbell Curl",
                "Triceps Pushdown"
            ),
            exercises.filter { it.cycleDay == 1 }.map { it.name }
        )
        assertEquals(
            listOf(
                "Squats",
                "Leg Press",
                "Leg Curl",
                "Leg Extension",
                "Standing Calf Raises",
                "Hanging/Lying Leg Raises"
            ),
            exercises.filter { it.cycleDay == 2 }.map { it.name }
        )
        assertTrue(exercises.none { it.cycleDay in listOf(3, 6, 7) })
        assertEquals(
            listOf(
                "Flat Bench Press",
                "Incline Dumbbell Press",
                "Barbell Row",
                "Lat Pulldown",
                "Dumbbell Shoulder Press",
                "Lateral Raise",
                "Hammer Curl",
                "Overhead Triceps Extension"
            ),
            exercises.filter { it.cycleDay == 4 }.map { it.name }
        )
        assertEquals(
            listOf(
                "Squat",
                "Romanian Deadlift",
                "Leg Press",
                "Leg Curl",
                "Calf Raises",
                "Plank"
            ),
            exercises.filter { it.cycleDay == 5 }.map { it.name }
        )
    }

    @Test
    fun backupManager_parsesLegacyRoutineJsonFormat() {
        val sampleLegacy = """
            {
              "version": 1,
              "tasks": [
                {
                  "id": 5,
                  "title": "Fajr Prayer",
                  "description": "Perform Fajr prayer on time",
                  "category": "PRAYER",
                  "priority": "HIGH",
                  "startTime": "05:30",
                  "deadline": "06:00",
                  "durationMinutes": 30,
                  "repeatType": "DAILY",
                  "sortOrder": 5
                }
              ],
              "records": [
                { "taskId": 5, "date": "2026-11-20", "status": "COMPLETED", "completedAt": 1795196393534 }
              ],
              "settings": {
                "userName": "MALIK WALEED",
                "is24HourFormat": false,
                "fajrTime": "05:30",
                "zuhrTime": "13:30",
                "asrTime": "17:00",
                "maghribTime": "19:30",
                "ishaTime": "20:45"
              }
            }
        """.trimIndent()
        val parsed = BackupManager.validateAndPreview(sampleLegacy, emptySet())
        assertTrue(parsed is BackupParseResult.Valid)
        val preview = (parsed as BackupParseResult.Valid).preview
        assertEquals(1, preview.taskDefCount)
        assertEquals(1, preview.occurrenceCount)
        assertEquals(1, preview.prayerCount)
        assertEquals("MALIK WALEED", preview.payload.settings?.userName)
        assertEquals(330, preview.payload.settings?.prayerFajrTime)
    }

    @Test
    fun statusEngine_handlesUpcomingDueNowOverdueAndImmutability() {
        val occ = TaskOccurrenceEntity(
            occurrenceId = 1,
            taskId = 1,
            scheduledDate = "2026-12-23",
            scheduledTimeMinutes = 600, // 10:00 AM
            deadlineMinutes = 660,      // 11:00 AM
            titleSnapshot = "Study",
            categorySnapshot = "SCHOOL",
            sectionSnapshot = "EARLY_MORNING",
            iconSnapshot = "school",
            prioritySnapshot = "HIGH",
            isMandatorySnapshot = true
        )
        assertEquals(DisplayTaskState.UPCOMING, TaskStatusEngine.computeDisplayState(occ, "2026-12-23", 540, 1410))
        assertEquals(DisplayTaskState.DUE_NOW, TaskStatusEngine.computeDisplayState(occ, "2026-12-23", 615, 1410))
        assertEquals(DisplayTaskState.OVERDUE, TaskStatusEngine.computeDisplayState(occ, "2026-12-23", 700, 1410))

        // Completed and Skipped never transition to Missed even on past dates
        val completed = occ.copy(status = TaskStatus.COMPLETED.name, scheduledDate = "2026-12-20")
        val skipped = occ.copy(status = TaskStatus.SKIPPED.name, scheduledDate = "2026-12-20")
        assertFalse(TaskStatusEngine.shouldAutoMarkMissed(completed, "2026-12-23", 700, 1410))
        assertFalse(TaskStatusEngine.shouldAutoMarkMissed(skipped, "2026-12-23", 700, 1410))
        assertTrue(TaskStatusEngine.shouldAutoMarkMissed(occ.copy(scheduledDate = "2026-12-22"), "2026-12-23", 500, 1410))
    }

    @Test
    fun dateUtil_scheduleMaskRespectsCustomDays() {
        // 2026-12-21 is Monday (bit 0)
        val monBit = DateUtil.dayOfWeekBit("2026-12-21")
        assertTrue(DateUtil.isTaskScheduledForDate("CUSTOM_DAYS", monBit, null, "2026-01-01", null, true, "2026-12-21"))
        assertFalse(DateUtil.isTaskScheduledForDate("CUSTOM_DAYS", monBit, null, "2026-01-01", null, true, "2026-12-22"))
    }

    @Test
    fun streakCalculation_preservesStreakAcrossPausedAndUnscheduledDays() {
        val habit = HabitDefinitionEntity(id = 1, name = "Quran", repeatDaysMask = 0b1111111)
        val logs = listOf(
            HabitLogEntity(habitId = 1, scheduledDate = "2026-12-20", status = "COMPLETED"),
            HabitLogEntity(habitId = 1, scheduledDate = "2026-12-21", status = "PAUSED"),
            HabitLogEntity(habitId = 1, scheduledDate = "2026-12-22", status = "COMPLETED"),
            HabitLogEntity(habitId = 1, scheduledDate = "2026-12-23", status = "COMPLETED")
        )
        val summary = AnalyticsEngine.computeHabitSummary(habit, logs, "2026-12-23", breakOnSkipped = false)
        assertEquals(3, summary.currentStreak)
        assertEquals(3, summary.bestStreak)
    }

    @Test
    fun progressiveOverload_suggestsOnlyWhenTargetRepMaxHitAcrossAllSets() {
        val ex = ExerciseDefinitionEntity(
            id = 5, cycleDay = 1, name = "Pull-Ups", muscleGroup = "Back",
            targetSets = 2, targetRepsMin = 8, targetRepsMax = 12, restSeconds = 90
        )
        val fullSets = listOf(
            WorkoutSetLogEntity(id = 1, sessionId = 10, exerciseId = 5, exerciseNameSnapshot = "Pull-Ups", setNumber = 1, weightKg = 20.0, reps = 12, isCompleted = true),
            WorkoutSetLogEntity(id = 2, sessionId = 10, exerciseId = 5, exerciseNameSnapshot = "Pull-Ups", setNumber = 2, weightKg = 20.0, reps = 12, isCompleted = true)
        )
        val suggestion = AnalyticsEngine.suggestOverload(ex, fullSets, "kg")
        assertNotNull(suggestion)
        assertEquals(22.5, suggestion!!.suggestedWeightKg!!, 0.01)

        val partialSets = listOf(
            WorkoutSetLogEntity(id = 3, sessionId = 11, exerciseId = 5, exerciseNameSnapshot = "Pull-Ups", setNumber = 1, weightKg = 20.0, reps = 7, isCompleted = true),
            WorkoutSetLogEntity(id = 4, sessionId = 11, exerciseId = 5, exerciseNameSnapshot = "Pull-Ups", setNumber = 2, weightKg = 20.0, reps = 6, isCompleted = true)
        )
        assertNull(AnalyticsEngine.suggestOverload(ex, partialSets, "kg"))
    }

    @Test
    fun backupManager_validatesRoundTripDetectsDuplicatesAndRejectsCorruptJson() {
        val payload = BackupPayload(
            taskDefinitions = DatabaseSeeder.defaultTasks().take(3)
        )
        val json = BackupManager.exportToJson(payload)
        val valid = BackupManager.validateAndPreview(json, existingTaskTitles = setOf("Wake Up"))
        assertTrue(valid is BackupParseResult.Valid)
        val preview = (valid as BackupParseResult.Valid).preview
        assertEquals(3, preview.taskDefCount)
        assertEquals(1, preview.duplicateTaskCount)

        val bad = BackupManager.validateAndPreview("{corrupt json", emptySet())
        assertTrue(bad is BackupParseResult.Invalid)
    }

    @Test
    fun workoutStartSchedule_mapsStartWeekdayAndStartDateCorrectly() {
        // 2026-12-21 is Monday (0), 2026-12-22 is Tuesday (1), 2026-12-27 is Sunday (6)
        assertEquals(1, DateUtil.computeWorkoutCycleDay("2026-12-21", null, 0))
        assertEquals(2, DateUtil.computeWorkoutCycleDay("2026-12-22", null, 0))
        assertEquals(7, DateUtil.computeWorkoutCycleDay("2026-12-27", null, 0))
        assertEquals(1, DateUtil.computeWorkoutCycleDay("2026-12-28", null, 0))

        // Exact start date anchor: Wednesday 2026-12-23 is Day 1
        assertEquals(1, DateUtil.computeWorkoutCycleDay("2026-12-23", "2026-12-23", null))
        assertEquals(2, DateUtil.computeWorkoutCycleDay("2026-12-24", "2026-12-23", null))
        assertEquals(7, DateUtil.computeWorkoutCycleDay("2026-12-29", "2026-12-23", null))
        assertEquals(1, DateUtil.computeWorkoutCycleDay("2026-12-30", "2026-12-23", null))

        assertEquals("Mon", DateUtil.scheduledWeekdayShortForCycleDay(1, null, 0))
        assertEquals("Tue", DateUtil.scheduledWeekdayShortForCycleDay(2, null, 0))
        assertEquals("Sun", DateUtil.scheduledWeekdayShortForCycleDay(7, null, 0))
    }

    @Test
    fun lastSessionSummary_andProgressDelta_tracksWeekOverWeekProgress() {
        val ex = ExerciseDefinitionEntity(
            id = 2, cycleDay = 1, name = "Flat Bench Press", muscleGroup = "Chest",
            targetSets = 2, targetRepsMin = 8, targetRepsMax = 12, restSeconds = 90
        )
        val sessions = listOf(
            com.example.data.local.WorkoutSessionEntity(
                id = 10, cycleDay = 1, dayTitleSnapshot = "Day 1 (A): Upper Body (A)",
                scheduledDate = "2026-12-10", startTimestamp = 1000L, isCompleted = true, isRestDay = false
            ),
            com.example.data.local.WorkoutSessionEntity(
                id = 20, cycleDay = 1, dayTitleSnapshot = "Day 1 (A): Upper Body (A)",
                scheduledDate = "2026-12-17", startTimestamp = 2000L, isCompleted = true, isRestDay = false
            )
        )
        val logs = listOf(
            WorkoutSetLogEntity(id = 1, sessionId = 10, exerciseId = 2, exerciseNameSnapshot = "Flat Bench Press", setNumber = 1, weightKg = 50.0, reps = 10, isCompleted = true),
            WorkoutSetLogEntity(id = 2, sessionId = 10, exerciseId = 2, exerciseNameSnapshot = "Flat Bench Press", setNumber = 2, weightKg = 50.0, reps = 8, isCompleted = true),
            WorkoutSetLogEntity(id = 3, sessionId = 20, exerciseId = 2, exerciseNameSnapshot = "Flat Bench Press", setNumber = 1, weightKg = 52.5, reps = 10, isCompleted = true),
            WorkoutSetLogEntity(id = 4, sessionId = 20, exerciseId = 2, exerciseNameSnapshot = "Flat Bench Press", setNumber = 2, weightKg = 52.5, reps = 9, isCompleted = true)
        )

        val last = AnalyticsEngine.getLastSessionSummary(ex, sessions, logs)
        assertNotNull(last)
        assertEquals(20L, last!!.sessionId)
        assertEquals("2026-12-17", last.sessionDateIso)
        assertEquals(2, last.sets.size)
        assertEquals(52.5, last.bestSet.weightKg, 0.01)
        assertEquals(10, last.bestSet.reps)

        val deltaUp = AnalyticsEngine.compareSetProgress(55.0, 10, last.sets[0], "kg")
        assertNotNull(deltaUp)
        assertTrue(deltaUp!!.isImproved)
        assertEquals("+2.5 kg ↑", deltaUp.label)

        val deltaMatched = AnalyticsEngine.compareSetProgress(52.5, 10, last.sets[0], "kg")
        assertNotNull(deltaMatched)
        assertTrue(deltaMatched!!.isMatched)

        val rows = AnalyticsEngine.buildExerciseProgressRows(sessions, logs)
        assertEquals(1, rows.size)
        assertEquals("2026-12-17", rows[0].latestDateIso)
        assertEquals("2026-12-10", rows[0].previousDateIso)
        assertEquals(50.0, rows[0].previousBestWeightKg!!, 0.01)
        assertEquals(52.5, rows[0].latestBestWeightKg, 0.01)
    }
}
