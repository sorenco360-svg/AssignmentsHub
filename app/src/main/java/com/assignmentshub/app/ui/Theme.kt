package com.assignmentshub.app.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Indigo = Color(0xFF4F46E5)
val Gray = Color(0xFF5B6472)
val Border = Color(0xFFE5E7EB)
val Tint = Color(0xFFEEF2FF)

@Composable
fun AssignmentsHubTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Indigo,
            onPrimary = Color.White,
            primaryContainer = Tint,
            onPrimaryContainer = Color(0xFF3730A3),
            background = Color(0xFFF7F7FB),
            surface = Color.White,
            onBackground = Color(0xFF111827),
            onSurface = Color(0xFF111827),
        ),
        content = content,
    )
}
