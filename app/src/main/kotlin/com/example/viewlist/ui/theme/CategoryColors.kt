package com.example.viewlist.ui.theme

import androidx.compose.ui.graphics.Color

private val categoryColorMap = mapOf(
    "Фільм"      to Color(0xFF7B8CDE),
    "Аніме"      to AccentPrimary,
    "Мультфільм" to Saffron,
    "Серіал"     to AccentIndigo,
    "Інше"       to AccentEmerald,
)

fun categoryColor(name: String): Color = categoryColorMap[name] ?: AccentPrimary
