package com.healytics.app.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// Base Palette Colors
val DarkBackground = Color(0xFF090D16)
val LightBackground = Color(0xFFF8FAFC)
val CardSurface = Color(0xFF111827)

// Vibrant Accents
val PrimaryBlue = Color(0xFF0284C7)
val PrimaryBlueDark = Color(0xFF0369A1)
val CyanAccentDark = Color(0xFF38BDF8)
val CyanAccentLight = Color(0xFF0284C7)
val ElectricCyan = Color(0xFF06B6D4)
val EmeraldGreen = Color(0xFF10B981)
val EmeraldLight = Color(0xFF34D399)
val AmberYellow = Color(0xFFF59E0B)
val RoseRed = Color(0xFFF43F5E)
val PurpleAccent = Color(0xFF8B5CF6)
val IndigoAccent = Color(0xFF6366F1)

// Typography Constants
val TextPrimary = Color(0xFFF8FAFC)
val TextSecondary = Color(0xFF94A3B8)
val TextDark = Color(0xFF0F172A)
val TextDarkSecondary = Color(0xFF475569)

// Gradients
val PrimaryGradient = Brush.horizontalGradient(
    colors = listOf(Color(0xFF0284C7), Color(0xFF06B6D4))
)

val EmeraldGradient = Brush.horizontalGradient(
    colors = listOf(Color(0xFF059669), Color(0xFF10B981))
)

val CardGradient = Brush.verticalGradient(
    colors = listOf(Color(0xFF152033), Color(0xFF0F1728))
)

val HeroBannerGradient = Brush.linearGradient(
    colors = listOf(Color(0xFF0F264A), Color(0xFF0A162B), Color(0xFF090D16))
)
