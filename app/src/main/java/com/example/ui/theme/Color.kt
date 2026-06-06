package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// SEVA Editorial Brand Palette

// Brand & Accent
val InkPrimary = Color(0xFF292524)
val InkPrimaryActive = Color(0xFF0C0A09)
val Ink = Color(0xFF0C0A09)

// Surface
val Canvas = Color(0xFFF5F5F5)
val CanvasSoft = Color(0xFFFAFAFA)
val CanvasDeep = Color(0xFF0C0A09)
val SurfaceCard = Color(0xFFFFFFFF)
val SurfaceStrong = Color(0xFFF0EFED)
val SurfaceDark = Color(0xFF0C0A09)
val SurfaceDarkElevated = Color(0xFF1C1917)

// Hairlines
val Hairline = Color(0xFFE7E5E4)
val HairlineSoft = Color(0xFFF0EFED)
val HairlineStrong = Color(0xFFD6D3D1)

// Text
val TextBody = Color(0xFF4E4E4E)
val TextBodyStrong = Color(0xFF292524)
val TextMuted = Color(0xFF777169)
val TextMutedSoft = Color(0xFFA8A29E)
val OnPrimary = Color(0xFFFFFFFF)
val OnDark = Color(0xFFFFFFFF)
val OnDarkSoft = Color(0xFFA8A29E)

// Atmospheric Gradient Stops (signature)
val GradientMint = Color(0xFFA7E5D3)
val GradientPeach = Color(0xFFF4C5A8)
val GradientLavender = Color(0xFFC8B8E0)
val GradientSky = Color(0xFFA8C8E8)
val GradientRose = Color(0xFFE8B8C4)

// Semantic
val SemanticSuccess = Color(0xFF16A34A)
val SemanticError = Color(0xFFDC2626)

// Legacy compatibility aliases for un-refactored screen files (HomeScreen, SettingsScreen)
// Mapped directly to the new editorial aesthetic.
val ElectricOrange = InkPrimary
val TextPrimaryDark = InkPrimary
val TextSecondaryDark = TextMuted
val DeepSurface = SurfaceCard
val DarkBackground = Canvas
val CyberCyan = TextMuted
val BorderColorDark = Hairline
val ErrorRed = SemanticError
val SuccessGreen = SemanticSuccess
val ActiveYellow = Ink
