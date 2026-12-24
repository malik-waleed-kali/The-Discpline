package com.example.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material.icons.outlined.Mosque
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.Mosque
import androidx.compose.ui.graphics.vector.ImageVector

enum class BottomTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    TODAY("today", "Today", Icons.Rounded.CheckCircle, Icons.Outlined.CheckCircle),
    PRAYERS("prayers", "Prayers", Icons.Rounded.Mosque, Icons.Outlined.Mosque),
    GYM("gym", "Gym", Icons.Rounded.FitnessCenter, Icons.Outlined.FitnessCenter),
    INSIGHTS("insights", "Insights", Icons.Rounded.Insights, Icons.Outlined.Insights),
    CALENDAR("calendar", "Calendar", Icons.Rounded.CalendarMonth, Icons.Outlined.CalendarMonth)
}

object Routes {
    const val ONBOARDING = "onboarding"
    const val SETTINGS = "settings"
    const val FOCUS = "focus"
    const val HABITS = "habits"
    const val PLANNING = "planning"
}
