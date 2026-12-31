package com.example.viewlist.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// Philosopher everywhere — including labels, so chips, buttons, menus and the FAB
// no longer fall back to Roboto.
val Typography = Typography(
    displaySmall   = TextStyle(fontFamily = PhilosopherFamily, fontWeight = FontWeight.Bold,     fontSize = 32.sp),
    headlineLarge  = TextStyle(fontFamily = PhilosopherFamily, fontWeight = FontWeight.Bold,     fontSize = 26.sp, letterSpacing = 0.sp),
    headlineMedium = TextStyle(fontFamily = PhilosopherFamily, fontWeight = FontWeight.SemiBold, fontSize = 22.sp, letterSpacing = (-0.3).sp),
    headlineSmall  = TextStyle(fontFamily = PhilosopherFamily, fontWeight = FontWeight.SemiBold, fontSize = 20.sp),
    titleLarge     = TextStyle(fontFamily = PhilosopherFamily, fontWeight = FontWeight.SemiBold, fontSize = 18.sp, letterSpacing = (-0.2).sp),
    titleMedium    = TextStyle(fontFamily = PhilosopherFamily, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, letterSpacing = (-0.1).sp),
    titleSmall     = TextStyle(fontFamily = PhilosopherFamily, fontWeight = FontWeight.SemiBold, fontSize = 14.sp),
    bodyLarge      = TextStyle(fontFamily = PhilosopherFamily, fontSize = 16.sp, lineHeight = 24.sp),
    bodyMedium     = TextStyle(fontFamily = PhilosopherFamily, fontSize = 14.sp, lineHeight = 20.sp),
    bodySmall      = TextStyle(fontFamily = PhilosopherFamily, fontSize = 12.sp, lineHeight = 16.sp),
    labelLarge     = TextStyle(fontFamily = PhilosopherFamily, fontSize = 14.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.2.sp),
    labelMedium    = TextStyle(fontFamily = PhilosopherFamily, fontSize = 13.sp, fontWeight = FontWeight.Medium, letterSpacing = 0.3.sp),
    labelSmall     = TextStyle(fontFamily = PhilosopherFamily, fontSize = 11.sp, fontWeight = FontWeight.Medium, letterSpacing = 0.4.sp),
)
