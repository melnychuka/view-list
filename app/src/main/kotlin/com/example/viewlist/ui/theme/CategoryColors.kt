package com.example.viewlist.ui.theme

import androidx.compose.ui.graphics.Color

private val categoryColorMap = mapOf(
    "Фільм"      to Color(0xFF7B8CDE),
    "Аніме"      to AccentPrimary,
    "Мультфільм" to Color(0xFFE8A47A),
    "Серіал"     to AccentIndigo,
    "Інше"       to AccentEmerald,
)

fun categoryColor(name: String): Color = categoryColorMap[name] ?: AccentPrimary
