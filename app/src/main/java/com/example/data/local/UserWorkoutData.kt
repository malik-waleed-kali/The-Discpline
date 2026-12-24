package com.example.data.local

/**
 * Exact 7-day workout schedule imported from the user's WORKOUT SCHEDULE PDF.
 *
 * The source PDF specifies day labels, muscle groups, and exercise names only
 * (no set counts, rep ranges, or rest intervals). Default targets (sets, reps,
 * rest seconds) are provided so sessions can be logged immediately and remain
 * fully editable in the Gym tab.
 */
object UserWorkoutData {
    const val SEED_VERSION_KEY = "user_workout_pdf_v1"

    fun dayPlans(): List<WorkoutDayPlanEntity> = listOf(
        WorkoutDayPlanEntity(
            cycleDay = 1,
            label = "Day 1 (A)",
            title = "Upper Body (A)",
            isRestDay = false,
            recoveryChecklistText = "",
            isConfiguredByUser = true
        ),
        WorkoutDayPlanEntity(
            cycleDay = 2,
            label = "Day 2 (A)",
            title = "Lower Body (A)",
            isRestDay = false,
            recoveryChecklistText = "",
            isConfiguredByUser = true
        ),
        WorkoutDayPlanEntity(
            cycleDay = 3,
            label = "Day 3",
            title = "Complete Rest",
            isRestDay = true,
            recoveryChecklistText = "",
            isConfiguredByUser = true
        ),
        WorkoutDayPlanEntity(
            cycleDay = 4,
            label = "Day 4 (B)",
            title = "Upper Body (B)",
            isRestDay = false,
            recoveryChecklistText = "",
            isConfiguredByUser = true
        ),
        WorkoutDayPlanEntity(
            cycleDay = 5,
            label = "Day 5 (B)",
            title = "Lower Body (B)",
            isRestDay = false,
            recoveryChecklistText = "",
            isConfiguredByUser = true
        ),
        WorkoutDayPlanEntity(
            cycleDay = 6,
            label = "Day 6",
            title = "Complete Rest",
            isRestDay = true,
            recoveryChecklistText = "",
            isConfiguredByUser = true
        ),
        WorkoutDayPlanEntity(
            cycleDay = 7,
            label = "Day 7",
            title = "Complete Rest",
            isRestDay = true,
            recoveryChecklistText = "",
            isConfiguredByUser = true
        )
    )

    fun exercises(): List<ExerciseDefinitionEntity> = listOf(
        // DAY-1 UPPER BODY (A)
        ExerciseDefinitionEntity(
            id = 1,
            cycleDay = 1,
            name = "Incline Dumbbell Press",
            muscleGroup = "Chest",
            targetSets = 3,
            targetRepsMin = 8,
            targetRepsMax = 12,
            restSeconds = 90,
            sortOrder = 1
        ),
        ExerciseDefinitionEntity(
            id = 2,
            cycleDay = 1,
            name = "Flat Bench Press",
            muscleGroup = "Chest",
            targetSets = 3,
            targetRepsMin = 8,
            targetRepsMax = 12,
            restSeconds = 90,
            sortOrder = 2
        ),
        ExerciseDefinitionEntity(
            id = 3,
            cycleDay = 1,
            name = "Lat Pulldown",
            muscleGroup = "Back",
            targetSets = 3,
            targetRepsMin = 8,
            targetRepsMax = 12,
            restSeconds = 90,
            sortOrder = 3
        ),
        ExerciseDefinitionEntity(
            id = 4,
            cycleDay = 1,
            name = "One-arm Dumbbell Row",
            muscleGroup = "Back",
            targetSets = 3,
            targetRepsMin = 8,
            targetRepsMax = 12,
            restSeconds = 90,
            sortOrder = 4
        ),
        ExerciseDefinitionEntity(
            id = 5,
            cycleDay = 1,
            name = "Dumbbell/Barbell Shoulder Press",
            muscleGroup = "Shoulder",
            targetSets = 3,
            targetRepsMin = 8,
            targetRepsMax = 12,
            restSeconds = 90,
            sortOrder = 5
        ),
        ExerciseDefinitionEntity(
            id = 6,
            cycleDay = 1,
            name = "Lateral Raise",
            muscleGroup = "Shoulder",
            targetSets = 3,
            targetRepsMin = 12,
            targetRepsMax = 15,
            restSeconds = 60,
            sortOrder = 6
        ),
        ExerciseDefinitionEntity(
            id = 7,
            cycleDay = 1,
            name = "Dumbbell Curl",
            muscleGroup = "Arms",
            targetSets = 3,
            targetRepsMin = 10,
            targetRepsMax = 12,
            restSeconds = 60,
            sortOrder = 7
        ),
        ExerciseDefinitionEntity(
            id = 8,
            cycleDay = 1,
            name = "Triceps Pushdown",
            muscleGroup = "Arms",
            targetSets = 3,
            targetRepsMin = 10,
            targetRepsMax = 12,
            restSeconds = 60,
            sortOrder = 8
        ),

        // DAY-2 LOWER BODY (A)
        ExerciseDefinitionEntity(
            id = 9,
            cycleDay = 2,
            name = "Squats",
            muscleGroup = "Legs",
            targetSets = 3,
            targetRepsMin = 8,
            targetRepsMax = 12,
            restSeconds = 120,
            sortOrder = 1
        ),
        ExerciseDefinitionEntity(
            id = 10,
            cycleDay = 2,
            name = "Leg Press",
            muscleGroup = "Legs",
            targetSets = 3,
            targetRepsMin = 10,
            targetRepsMax = 12,
            restSeconds = 90,
            sortOrder = 2
        ),
        ExerciseDefinitionEntity(
            id = 11,
            cycleDay = 2,
            name = "Leg Curl",
            muscleGroup = "Hamstrings",
            targetSets = 3,
            targetRepsMin = 10,
            targetRepsMax = 12,
            restSeconds = 60,
            sortOrder = 3
        ),
        ExerciseDefinitionEntity(
            id = 12,
            cycleDay = 2,
            name = "Leg Extension",
            muscleGroup = "Quads",
            targetSets = 3,
            targetRepsMin = 10,
            targetRepsMax = 15,
            restSeconds = 60,
            sortOrder = 4
        ),
        ExerciseDefinitionEntity(
            id = 13,
            cycleDay = 2,
            name = "Standing Calf Raises",
            muscleGroup = "Calves",
            targetSets = 3,
            targetRepsMin = 12,
            targetRepsMax = 15,
            restSeconds = 60,
            sortOrder = 5
        ),
        ExerciseDefinitionEntity(
            id = 14,
            cycleDay = 2,
            name = "Hanging/Lying Leg Raises",
            muscleGroup = "Core",
            targetSets = 3,
            targetRepsMin = 10,
            targetRepsMax = 15,
            restSeconds = 60,
            sortOrder = 6
        ),

        // DAY-3: Complete Rest (no exercises)

        // DAY-4 UPPER BODY (B)
        ExerciseDefinitionEntity(
            id = 15,
            cycleDay = 4,
            name = "Flat Bench Press",
            muscleGroup = "Chest",
            targetSets = 3,
            targetRepsMin = 8,
            targetRepsMax = 12,
            restSeconds = 90,
            sortOrder = 1
        ),
        ExerciseDefinitionEntity(
            id = 16,
            cycleDay = 4,
            name = "Incline Dumbbell Press",
            muscleGroup = "Chest",
            targetSets = 3,
            targetRepsMin = 8,
            targetRepsMax = 12,
            restSeconds = 90,
            sortOrder = 2
        ),
        ExerciseDefinitionEntity(
            id = 17,
            cycleDay = 4,
            name = "Barbell Row",
            muscleGroup = "Back",
            targetSets = 3,
            targetRepsMin = 8,
            targetRepsMax = 12,
            restSeconds = 90,
            sortOrder = 3
        ),
        ExerciseDefinitionEntity(
            id = 18,
            cycleDay = 4,
            name = "Lat Pulldown",
            muscleGroup = "Back",
            targetSets = 3,
            targetRepsMin = 8,
            targetRepsMax = 12,
            restSeconds = 90,
            sortOrder = 4
        ),
        ExerciseDefinitionEntity(
            id = 19,
            cycleDay = 4,
            name = "Dumbbell Shoulder Press",
            muscleGroup = "Shoulder",
            targetSets = 3,
            targetRepsMin = 8,
            targetRepsMax = 12,
            restSeconds = 90,
            sortOrder = 5
        ),
        ExerciseDefinitionEntity(
            id = 20,
            cycleDay = 4,
            name = "Lateral Raise",
            muscleGroup = "Shoulder",
            targetSets = 3,
            targetRepsMin = 12,
            targetRepsMax = 15,
            restSeconds = 60,
            sortOrder = 6
        ),
        ExerciseDefinitionEntity(
            id = 21,
            cycleDay = 4,
            name = "Hammer Curl",
            muscleGroup = "Arms",
            targetSets = 3,
            targetRepsMin = 10,
            targetRepsMax = 12,
            restSeconds = 60,
            sortOrder = 7
        ),
        ExerciseDefinitionEntity(
            id = 22,
            cycleDay = 4,
            name = "Overhead Triceps Extension",
            muscleGroup = "Arms",
            targetSets = 3,
            targetRepsMin = 10,
            targetRepsMax = 12,
            restSeconds = 60,
            sortOrder = 8
        ),

        // DAY-5 LOWER BODY (B)
        ExerciseDefinitionEntity(
            id = 23,
            cycleDay = 5,
            name = "Squat",
            muscleGroup = "Legs",
            targetSets = 3,
            targetRepsMin = 8,
            targetRepsMax = 12,
            restSeconds = 120,
            sortOrder = 1
        ),
        ExerciseDefinitionEntity(
            id = 24,
            cycleDay = 5,
            name = "Romanian Deadlift",
            muscleGroup = "Hamstrings",
            targetSets = 3,
            targetRepsMin = 8,
            targetRepsMax = 12,
            restSeconds = 120,
            sortOrder = 2
        ),
        ExerciseDefinitionEntity(
            id = 25,
            cycleDay = 5,
            name = "Leg Press",
            muscleGroup = "Legs",
            targetSets = 3,
            targetRepsMin = 10,
            targetRepsMax = 12,
            restSeconds = 90,
            sortOrder = 3
        ),
        ExerciseDefinitionEntity(
            id = 26,
            cycleDay = 5,
            name = "Leg Curl",
            muscleGroup = "Hamstrings",
            targetSets = 3,
            targetRepsMin = 10,
            targetRepsMax = 12,
            restSeconds = 60,
            sortOrder = 4
        ),
        ExerciseDefinitionEntity(
            id = 27,
            cycleDay = 5,
            name = "Calf Raises",
            muscleGroup = "Calves",
            targetSets = 3,
            targetRepsMin = 12,
            targetRepsMax = 15,
            restSeconds = 60,
            sortOrder = 5
        ),
        ExerciseDefinitionEntity(
            id = 28,
            cycleDay = 5,
            name = "Plank",
            muscleGroup = "Core",
            targetSets = 3,
            targetRepsMin = 30,
            targetRepsMax = 60,
            restSeconds = 60,
            instructions = "Log hold duration in seconds in the reps field.",
            sortOrder = 6
        )

        // DAY-6 & DAY-7: Complete Rest (no exercises)
    )
}
