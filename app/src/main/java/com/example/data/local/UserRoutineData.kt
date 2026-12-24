package com.example.data.local

import com.example.data.model.PrayerType
import com.example.data.model.TaskStatus

/**
 * Exact routine, historical records, and settings imported from the user's JSON configuration.
 */
object UserRoutineData {
    const val SEED_VERSION_KEY = "user_json_seed_v1"

    data class RawRecord(
        val taskId: Long,
        val date: String,
        val status: String,
        val completedAt: Long
    )

    fun tasks(): List<TaskDefinitionEntity> = listOf(
        TaskDefinitionEntity(
            id = 1,
            title = "Wake Up",
            description = "Wake up energized and ready for a disciplined day",
            category = "ROUTINE",
            section = "EARLY_MORNING",
            iconName = "alarm",
            startTimeMinutes = 240, // 04:00
            deadlineMinutes = 255,  // 04:15
            durationMinutes = 15,
            priority = "HIGH",
            repeatType = "DAILY",
            isMandatory = true,
            sortOrder = 1,
            validFromDate = "2026-01-01",
            isDefaultSeeded = true
        ),
        TaskDefinitionEntity(
            id = 2,
            title = "Water + Garlic",
            description = "Drink water and eat fresh garlic for immunity and health",
            category = "NUTRITION",
            section = "EARLY_MORNING",
            iconName = "water_drop",
            startTimeMinutes = 255, // 04:15
            deadlineMinutes = 270,  // 04:30
            durationMinutes = 15,
            priority = "MEDIUM",
            repeatType = "DAILY",
            sortOrder = 2,
            validFromDate = "2026-01-01",
            isDefaultSeeded = true
        ),
        TaskDefinitionEntity(
            id = 3,
            title = "Tahajjud + Stretching",
            description = "Perform Tahajjud prayer and complete light physical stretching",
            category = "SPIRITUAL",
            section = "EARLY_MORNING",
            iconName = "mosque",
            startTimeMinutes = 270, // 04:30
            deadlineMinutes = 300,  // 05:00
            durationMinutes = 30,
            priority = "HIGH",
            repeatType = "DAILY",
            isMandatory = true,
            linkedPrayerType = PrayerType.TAHAJJUD.name,
            sortOrder = 3,
            validFromDate = "2026-01-01",
            isDefaultSeeded = true
        ),
        TaskDefinitionEntity(
            id = 4,
            title = "Holy Quran Recitation",
            description = "Recite Holy Quran with contemplation and reflection",
            category = "SPIRITUAL",
            section = "EARLY_MORNING",
            iconName = "menu_book",
            startTimeMinutes = 300, // 05:00
            deadlineMinutes = 330,  // 05:30
            durationMinutes = 30,
            priority = "HIGH",
            repeatType = "DAILY",
            isMandatory = true,
            sortOrder = 4,
            validFromDate = "2026-01-01",
            isDefaultSeeded = true
        ),
        TaskDefinitionEntity(
            id = 5,
            title = "Fajr Prayer",
            description = "Perform Fajr prayer on time with dedication",
            category = "SPIRITUAL",
            section = "EARLY_MORNING",
            iconName = "mosque",
            startTimeMinutes = 330, // 05:30
            deadlineMinutes = 360,  // 06:00
            durationMinutes = 30,
            priority = "HIGH",
            repeatType = "DAILY",
            isMandatory = true,
            linkedPrayerType = PrayerType.FAJR.name,
            sortOrder = 5,
            validFromDate = "2026-01-01",
            isDefaultSeeded = true
        ),
        TaskDefinitionEntity(
            id = 6,
            title = "Healthy Milkshake",
            description = "Prepare and drink nutrient-dense healthy milkshake",
            category = "NUTRITION",
            section = "EARLY_MORNING",
            iconName = "local_drink",
            startTimeMinutes = 360, // 06:00
            deadlineMinutes = 380,  // 06:20
            durationMinutes = 20,
            priority = "MEDIUM",
            repeatType = "DAILY",
            sortOrder = 6,
            validFromDate = "2026-01-01",
            isDefaultSeeded = true
        ),
        TaskDefinitionEntity(
            id = 7,
            title = "Meditation",
            description = "Complete mindful breathing and mental clarity meditation",
            category = "MINDFULNESS",
            section = "EARLY_MORNING",
            iconName = "self_improvement",
            startTimeMinutes = 380, // 06:20
            deadlineMinutes = 400,  // 06:40
            durationMinutes = 20,
            priority = "MEDIUM",
            repeatType = "DAILY",
            sortOrder = 7,
            validFromDate = "2026-01-01",
            isDefaultSeeded = true
        ),
        TaskDefinitionEntity(
            id = 27,
            title = "Walnuts",
            description = "Eating 2 Walnuts",
            category = "NUTRITION",
            section = "EARLY_MORNING",
            iconName = "restaurant",
            startTimeMinutes = 360, // 06:00
            deadlineMinutes = 450,  // 07:30
            durationMinutes = 30,
            priority = "HIGH",
            repeatType = "DAILY",
            isMandatory = true,
            sortOrder = 8,
            validFromDate = "2026-01-01",
            isDefaultSeeded = true
        ),
        TaskDefinitionEntity(
            id = 8,
            title = "Brush Teeth",
            description = "Dental hygiene and refreshing clean",
            category = "ROUTINE",
            section = "EARLY_MORNING",
            iconName = "clean_hands",
            startTimeMinutes = 400, // 06:40
            deadlineMinutes = 420,  // 07:00
            durationMinutes = 20,
            priority = "LOW",
            repeatType = "DAILY",
            sortOrder = 9,
            validFromDate = "2026-01-01",
            isDefaultSeeded = true
        ),
        TaskDefinitionEntity(
            id = 9,
            title = "Morning Wazaif",
            description = "Complete morning Dhikr, Adhkar, and Wazaif",
            category = "SPIRITUAL",
            section = "EARLY_MORNING",
            iconName = "auto_awesome",
            startTimeMinutes = 420, // 07:00
            deadlineMinutes = 440,  // 07:20
            durationMinutes = 20,
            priority = "MEDIUM",
            repeatType = "DAILY",
            sortOrder = 10,
            validFromDate = "2026-01-01",
            isDefaultSeeded = true
        ),
        TaskDefinitionEntity(
            id = 10,
            title = "Breakfast",
            description = "Eat wholesome, nourishing morning breakfast",
            category = "NUTRITION",
            section = "EARLY_MORNING",
            iconName = "restaurant",
            startTimeMinutes = 440, // 07:20
            deadlineMinutes = 465,  // 07:45
            durationMinutes = 25,
            priority = "MEDIUM",
            repeatType = "DAILY",
            sortOrder = 11,
            validFromDate = "2026-01-01",
            isDefaultSeeded = true
        ),
        TaskDefinitionEntity(
            id = 11,
            title = "Face Wash + Miswak",
            description = "Wash face thoroughly and use Sunnah Miswak",
            category = "ROUTINE",
            section = "EARLY_MORNING",
            iconName = "spa",
            startTimeMinutes = 465, // 07:45
            deadlineMinutes = 480,  // 08:00
            durationMinutes = 15,
            priority = "LOW",
            repeatType = "DAILY",
            sortOrder = 12,
            validFromDate = "2026-01-01",
            isDefaultSeeded = true
        ),
        TaskDefinitionEntity(
            id = 12,
            title = "Get Ready for School",
            description = "Pack bag, wear clean uniform, and head to school",
            category = "SCHOOL",
            section = "EARLY_MORNING",
            iconName = "school",
            startTimeMinutes = 480, // 08:00
            deadlineMinutes = 510,  // 08:30
            durationMinutes = 30,
            priority = "HIGH",
            repeatType = "WEEKDAYS",
            isMandatory = true,
            sortOrder = 13,
            validFromDate = "2026-01-01",
            isDefaultSeeded = true
        ),
        TaskDefinitionEntity(
            id = 13,
            title = "Zuhr Prayer",
            description = "Perform Zuhr prayer",
            category = "SPIRITUAL",
            section = "AFTER_SCHOOL",
            iconName = "mosque",
            startTimeMinutes = 810, // 13:30
            deadlineMinutes = 840,  // 14:00
            durationMinutes = 30,
            priority = "HIGH",
            repeatType = "DAILY",
            isMandatory = true,
            linkedPrayerType = PrayerType.ZUHR.name,
            sortOrder = 14,
            validFromDate = "2026-01-01",
            isDefaultSeeded = true
        ),
        TaskDefinitionEntity(
            id = 14,
            title = "Lunch",
            description = "Eat balanced afternoon lunch meal",
            category = "NUTRITION",
            section = "AFTER_SCHOOL",
            iconName = "restaurant",
            startTimeMinutes = 840, // 14:00
            deadlineMinutes = 885,  // 14:45
            durationMinutes = 45,
            priority = "MEDIUM",
            repeatType = "DAILY",
            sortOrder = 15,
            validFromDate = "2026-01-01",
            isDefaultSeeded = true
        ),
        TaskDefinitionEntity(
            id = 15,
            title = "Surah Al-Fath",
            description = "Recite Surah Al-Fath for victory and peace of mind",
            category = "SPIRITUAL",
            section = "AFTER_SCHOOL",
            iconName = "menu_book",
            startTimeMinutes = 885, // 14:45
            deadlineMinutes = 915,  // 15:15
            durationMinutes = 30,
            priority = "MEDIUM",
            repeatType = "DAILY",
            sortOrder = 16,
            validFromDate = "2026-01-01",
            isDefaultSeeded = true
        ),
        TaskDefinitionEntity(
            id = 16,
            title = "Afternoon Sleep",
            description = "Sleep/rest for at least 1.5 hours (Sunnah Qaylulah)",
            category = "SLEEP",
            section = "AFTER_SCHOOL",
            iconName = "bedtime",
            startTimeMinutes = 915,  // 15:15
            deadlineMinutes = 1005,  // 16:45
            durationMinutes = 90,
            priority = "MEDIUM",
            repeatType = "DAILY",
            sortOrder = 17,
            validFromDate = "2026-01-01",
            isDefaultSeeded = true
        ),
        TaskDefinitionEntity(
            id = 17,
            title = "Asr Prayer + Evening Wazaif",
            description = "Perform Asr prayer and complete evening Wazaif",
            category = "SPIRITUAL",
            section = "EVENING",
            iconName = "mosque",
            startTimeMinutes = 1020, // 17:00
            deadlineMinutes = 1065,  // 17:45
            durationMinutes = 45,
            priority = "HIGH",
            repeatType = "DAILY",
            isMandatory = true,
            linkedPrayerType = PrayerType.ASR.name,
            sortOrder = 18,
            validFromDate = "2026-01-01",
            isDefaultSeeded = true
        ),
        TaskDefinitionEntity(
            id = 18,
            title = "Prepare for Gym + Pre-Workout Shake",
            description = "Get gym clothes and shaker ready, drink pre-workout shake",
            category = "FITNESS",
            section = "EVENING",
            iconName = "local_drink",
            startTimeMinutes = 1065, // 17:45
            deadlineMinutes = 1095,  // 18:15
            durationMinutes = 30,
            priority = "MEDIUM",
            repeatType = "DAILY",
            sortOrder = 19,
            validFromDate = "2026-01-01",
            isDefaultSeeded = true
        ),
        TaskDefinitionEntity(
            id = 19,
            title = "Gym Workout",
            description = "Complete focused gym training session with discipline",
            category = "FITNESS",
            section = "EVENING",
            iconName = "fitness_center",
            startTimeMinutes = 1095, // 18:15
            deadlineMinutes = 1155,  // 19:15
            durationMinutes = 60,
            priority = "HIGH",
            repeatType = "DAILY",
            isMandatory = true,
            isGymTask = true,
            sortOrder = 20,
            validFromDate = "2026-01-01",
            isDefaultSeeded = true
        ),
        TaskDefinitionEntity(
            id = 20,
            title = "Maghrib Prayer",
            description = "Perform Maghrib prayer immediately upon sunset",
            category = "SPIRITUAL",
            section = "EVENING",
            iconName = "mosque",
            startTimeMinutes = 1170, // 19:30
            deadlineMinutes = 1200,  // 20:00
            durationMinutes = 30,
            priority = "HIGH",
            repeatType = "DAILY",
            isMandatory = true,
            linkedPrayerType = PrayerType.MAGHRIB.name,
            sortOrder = 21,
            validFromDate = "2026-01-01",
            isDefaultSeeded = true
        ),
        TaskDefinitionEntity(
            id = 21,
            title = "Surah Al-Waqiah",
            description = "Recite Surah Al-Waqiah for sustenance and barakah",
            category = "SPIRITUAL",
            section = "EVENING",
            iconName = "menu_book",
            startTimeMinutes = 1200, // 20:00
            deadlineMinutes = 1215,  // 20:15
            durationMinutes = 15,
            priority = "MEDIUM",
            repeatType = "DAILY",
            sortOrder = 22,
            validFromDate = "2026-01-01",
            isDefaultSeeded = true
        ),
        TaskDefinitionEntity(
            id = 22,
            title = "Post-Workout Meal",
            description = "Eat 2 boiled eggs for muscle recovery and protein",
            category = "NUTRITION",
            section = "EVENING",
            iconName = "restaurant",
            startTimeMinutes = 1215, // 20:15
            deadlineMinutes = 1230,  // 20:30
            durationMinutes = 15,
            priority = "MEDIUM",
            repeatType = "DAILY",
            sortOrder = 23,
            validFromDate = "2026-01-01",
            isDefaultSeeded = true
        ),
        TaskDefinitionEntity(
            id = 23,
            title = "Healthy Meal",
            description = "Eat planned wholesome dinner meal",
            category = "NUTRITION",
            section = "EVENING",
            iconName = "restaurant",
            startTimeMinutes = 1230, // 20:30
            deadlineMinutes = 1245,  // 20:45
            durationMinutes = 15,
            priority = "MEDIUM",
            repeatType = "DAILY",
            sortOrder = 24,
            validFromDate = "2026-01-01",
            isDefaultSeeded = true
        ),
        TaskDefinitionEntity(
            id = 24,
            title = "Isha Prayer",
            description = "Perform Isha prayer with concentration",
            category = "SPIRITUAL",
            section = "NIGHT",
            iconName = "mosque",
            startTimeMinutes = 1245, // 20:45
            deadlineMinutes = 1260,  // 21:00
            durationMinutes = 15,
            priority = "HIGH",
            repeatType = "DAILY",
            isMandatory = true,
            linkedPrayerType = PrayerType.ISHA.name,
            sortOrder = 25,
            validFromDate = "2026-01-01",
            isDefaultSeeded = true
        ),
        TaskDefinitionEntity(
            id = 25,
            title = "Surah Al-Mulk",
            description = "Recite Surah Al-Mulk before sleeping for protection in the grave",
            category = "SPIRITUAL",
            section = "NIGHT",
            iconName = "menu_book",
            startTimeMinutes = 1260, // 21:00
            deadlineMinutes = 1275,  // 21:15
            durationMinutes = 15,
            priority = "HIGH",
            repeatType = "DAILY",
            isMandatory = true,
            sortOrder = 26,
            validFromDate = "2026-01-01",
            isDefaultSeeded = true
        ),
        TaskDefinitionEntity(
            id = 26,
            title = "Sleep",
            description = "Go to sleep by 9:15 PM for restful recovery and early morning wake up",
            category = "SLEEP",
            section = "NIGHT",
            iconName = "bedtime",
            startTimeMinutes = 1275, // 21:15
            deadlineMinutes = 1320,  // 22:00
            durationMinutes = 45,
            priority = "HIGH",
            repeatType = "DAILY",
            isMandatory = true,
            sortOrder = 27,
            validFromDate = "2026-01-01",
            isDefaultSeeded = true
        ),
        TaskDefinitionEntity(
            id = 28,
            title = "Wazaif after ISHA",
            description = "100 times\n رَبِّ إِنِّي لِمَا أَنزَلْتَ إِلَيَّ مِنْ خَيْرٍ فَقِيرٌ",
            category = "SPIRITUAL",
            section = "EVENING",
            iconName = "auto_awesome",
            startTimeMinutes = 1170, // 19:30
            deadlineMinutes = 1230,  // 20:30
            durationMinutes = 30,
            priority = "HIGH",
            repeatType = "DAILY",
            isMandatory = true,
            sortOrder = 99,
            validFromDate = "2026-01-01",
            isDefaultSeeded = true
        ),
        TaskDefinitionEntity(
            id = 29,
            title = "BETWEEN FAJIR PRAYER",
            description = "3 time Surah e Yasin par ka phir is ka swab Hazarat Bibi Fatima (R.A)",
            category = "SPIRITUAL",
            section = "EARLY_MORNING",
            iconName = "menu_book",
            startTimeMinutes = 480, // 08:00
            deadlineMinutes = 510,  // 08:30
            durationMinutes = 30,
            priority = "HIGH",
            repeatType = "DAILY",
            isMandatory = true,
            sortOrder = 99,
            validFromDate = "2026-01-01",
            isDefaultSeeded = true
        ),
        TaskDefinitionEntity(
            id = 30,
            title = "DAILY SURAH E MUZAMIL",
            description = "Daily 10 times",
            category = "SPIRITUAL",
            section = "EARLY_MORNING",
            iconName = "menu_book",
            startTimeMinutes = 480, // 08:00
            deadlineMinutes = 510,  // 08:30
            durationMinutes = 30,
            priority = "HIGH",
            repeatType = "DAILY",
            isMandatory = true,
            sortOrder = 99,
            validFromDate = "2026-01-01",
            isDefaultSeeded = true
        ),
        TaskDefinitionEntity(
            id = 31,
            title = "AFTER Magrib Prayer wazifa",
            description = "41 time يَا مُعِزُّ",
            category = "SPIRITUAL",
            section = "EARLY_MORNING",
            iconName = "auto_awesome",
            startTimeMinutes = 480, // 08:00
            deadlineMinutes = 510,  // 08:30
            durationMinutes = 30,
            priority = "HIGH",
            repeatType = "DAILY",
            isMandatory = true,
            sortOrder = 99,
            validFromDate = "2026-01-01",
            isDefaultSeeded = true
        )
    )

    fun records(): List<RawRecord> = listOf(
        RawRecord(2, "2026-10-13", "COMPLETED", 1791868200831L),
        RawRecord(8, "2026-10-13", "COMPLETED", 1791868212146L),
        RawRecord(11, "2026-10-13", "COMPLETED", 1791868218663L),
        RawRecord(12, "2026-10-13", "COMPLETED", 1791868220790L),
        RawRecord(10, "2026-10-13", "COMPLETED", 1791868225483L),
        RawRecord(1, "2026-10-13", "MISSED", 1791884243713L),
        RawRecord(3, "2026-10-13", "MISSED", 1791884261127L),
        RawRecord(5, "2026-10-13", "MISSED", 1791884277285L),
        RawRecord(6, "2026-10-13", "MISSED", 1791884288801L),
        RawRecord(9, "2026-10-13", "COMPLETED", 1791884334548L),
        RawRecord(13, "2026-10-13", "MISSED", 0L),
        RawRecord(14, "2026-10-13", "COMPLETED", 1791884357182L),
        RawRecord(19, "2026-10-13", "COMPLETED", 1791900734498L),
        RawRecord(22, "2026-10-13", "COMPLETED", 1791900745368L),
        RawRecord(28, "2026-10-15", "PENDING", 1792076038895L),
        RawRecord(19, "2026-10-15", "PENDING", 0L),
        RawRecord(1, "2026-10-16", "COMPLETED", 1792076139465L),
        RawRecord(28, "2026-10-16", "COMPLETED", 1792076141489L),
        RawRecord(26, "2026-10-16", "COMPLETED", 1792076141708L),
        RawRecord(1, "2026-10-22", "MISSED", 1792669166516L),
        RawRecord(2, "2026-10-22", "MISSED", 1792669174322L),
        RawRecord(3, "2026-10-22", "MISSED", 1792669177266L),
        RawRecord(18, "2026-11-02", "COMPLETED", 1793627364777L),
        RawRecord(18, "2026-11-03", "COMPLETED", 1793727269779L),
        RawRecord(18, "2026-11-05", "COMPLETED", 1793895072127L),
        RawRecord(18, "2026-11-09", "COMPLETED", 1794230182795L),
        RawRecord(1, "2026-11-20", "COMPLETED", 1795196360831L),
        RawRecord(2, "2026-11-20", "COMPLETED", 1795196362220L),
        RawRecord(3, "2026-11-20", "COMPLETED", 1795196363282L),
        RawRecord(4, "2026-11-20", "COMPLETED", 1795196392686L),
        RawRecord(5, "2026-11-20", "COMPLETED", 1795196393534L),
        RawRecord(6, "2026-11-20", "COMPLETED", 1795196394933L),
        RawRecord(7, "2026-11-20", "COMPLETED", 1795196405834L),
        RawRecord(27, "2026-11-20", "COMPLETED", 1795196406682L),
        RawRecord(8, "2026-11-20", "COMPLETED", 1795196408378L),
        RawRecord(9, "2026-11-20", "COMPLETED", 1795196416421L),
        RawRecord(10, "2026-11-20", "COMPLETED", 1795196417335L),
        RawRecord(11, "2026-11-20", "COMPLETED", 1795196418781L),
        RawRecord(12, "2026-11-20", "COMPLETED", 1795196431598L),
        RawRecord(13, "2026-11-20", "COMPLETED", 1795196432443L),
        RawRecord(14, "2026-11-20", "COMPLETED", 1795196435632L),
        RawRecord(15, "2026-11-20", "COMPLETED", 1795196453207L),
        RawRecord(16, "2026-11-20", "COMPLETED", 1795196454335L),
        RawRecord(17, "2026-11-20", "COMPLETED", 1795196455633L),
        RawRecord(18, "2026-11-20", "COMPLETED", 1795196481095L),
        RawRecord(19, "2026-11-20", "COMPLETED", 1795196482092L),
        RawRecord(20, "2026-11-20", "COMPLETED", 1795196483812L),
        RawRecord(21, "2026-11-20", "COMPLETED", 1795196493979L),
        RawRecord(22, "2026-11-20", "COMPLETED", 1795196494957L),
        RawRecord(23, "2026-11-20", "COMPLETED", 1795196496088L),
        RawRecord(24, "2026-11-20", "COMPLETED", 1795196501789L),
        RawRecord(25, "2026-11-20", "COMPLETED", 1795196502618L),
        RawRecord(26, "2026-11-20", "COMPLETED", 1795196503469L),
        RawRecord(29, "2026-11-20", "COMPLETED", 1795196511513L),
        RawRecord(30, "2026-11-20", "COMPLETED", 1795196514138L),
        RawRecord(31, "2026-11-20", "COMPLETED", 1795196517578L),
        RawRecord(28, "2026-11-20", "COMPLETED", 1795196524791L),
        RawRecord(1, "2026-11-21", "MISSED", 1795257778909L),
        RawRecord(31, "2026-11-21", "PENDING", 1795265433816L),
        RawRecord(13, "2026-12-10", "COMPLETED", 1796884502878L),
        RawRecord(17, "2026-12-10", "COMPLETED", 1796884503499L),
        RawRecord(18, "2026-12-21", "COMPLETED", 1797859489108L)
    )

    fun buildOccurrences(taskMap: Map<Long, TaskDefinitionEntity> = tasks().associateBy { it.id }): List<TaskOccurrenceEntity> {
        return records().mapNotNull { r ->
            val def = taskMap[r.taskId] ?: return@mapNotNull null
            val ts = r.completedAt.takeIf { it > 0L }
            TaskOccurrenceEntity(
                taskId = def.id,
                scheduledDate = r.date,
                scheduledTimeMinutes = def.startTimeMinutes,
                deadlineMinutes = def.deadlineMinutes,
                durationMinutes = def.durationMinutes,
                titleSnapshot = def.title,
                descriptionSnapshot = def.description,
                categorySnapshot = def.category,
                sectionSnapshot = def.section,
                iconSnapshot = def.iconName,
                prioritySnapshot = def.priority,
                isMandatorySnapshot = def.isMandatory,
                linkedPrayerTypeSnapshot = def.linkedPrayerType,
                isGymTaskSnapshot = def.isGymTask,
                status = r.status,
                completionTimestamp = if (r.status == TaskStatus.COMPLETED.name) ts else null,
                statusChangedAt = ts,
                sortOrderSnapshot = def.sortOrder
            )
        }
    }

    fun buildPrayerRecords(taskMap: Map<Long, TaskDefinitionEntity> = tasks().associateBy { it.id }): List<PrayerRecordEntity> {
        return records().mapNotNull { r ->
            val def = taskMap[r.taskId] ?: return@mapNotNull null
            val prayerType = def.linkedPrayerType ?: return@mapNotNull null
            val ts = r.completedAt.takeIf { it > 0L }
            PrayerRecordEntity(
                prayerType = prayerType,
                scheduledDate = r.date,
                scheduledTimeMinutes = def.startTimeMinutes,
                status = r.status,
                completionTimestamp = if (r.status == TaskStatus.COMPLETED.name) ts else null
            )
        }
    }

    fun applyUserSettings(existing: com.example.data.model.UserSettings): com.example.data.model.UserSettings =
        existing.copy(
            userName = "MALIK WALEED",
            onboardingCompleted = true,
            use24HourFormat = false,
            prayerTahajjudTime = 270, // 04:30
            prayerFajrTime = 330,     // 05:30
            prayerZuhrTime = 810,     // 13:30
            prayerAsrTime = 1020,     // 17:00
            prayerMaghribTime = 1170, // 19:30
            prayerIshaTime = 1245     // 20:45
        )
}
