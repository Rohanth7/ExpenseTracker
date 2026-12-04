package com.example.expensetracker.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.unit.sp

// Kept out of Type.kt on purpose: if Type.kt's file initialiser built this from AppType, touching
// AppType first would start that initialiser mid-way through AppType's own and read null styles.
//
// Material components (text fields, dialogs, menus, snackbars, date pickers) read these roles.
val Typography = Typography(
    displayLarge = AppType.Money,
    displayMedium = AppType.Money.copy(fontSize = 42.sp, lineHeight = 48.sp),
    displaySmall = AppType.Money.copy(fontSize = 34.sp, lineHeight = 40.sp),
    headlineLarge = AppType.PageTitle.copy(fontSize = 30.sp, lineHeight = 36.sp),
    headlineMedium = AppType.PageTitle,
    headlineSmall = AppType.SheetTitle,
    titleLarge = AppType.SheetTitle,
    titleMedium = AppType.Item,
    titleSmall = AppType.Label,
    bodyLarge = AppType.Body.copy(fontSize = 16.sp),
    bodyMedium = AppType.Body,
    bodySmall = AppType.Meta,
    labelLarge = AppType.Action,
    labelMedium = AppType.Label,
    labelSmall = AppType.Caption,
)
