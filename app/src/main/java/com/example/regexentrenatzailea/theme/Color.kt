package com.example.regexentrenatzailea.theme

import androidx.compose.ui.graphics.Color

data class AppColors(
    val isDark: Boolean,
    val bg: Color,
    val surface: Color,
    val surfaceElevated: Color,
    val border: Color,
    val topBar: Color,
    val topBarText: Color,
    val accentBlue: Color,
    val accentCyan: Color,
    val matchGreen: Color,
    val matchGreenBg: Color,
    val errorRed: Color,
    val errorRedBg: Color,
    val groupPurple: Color,
    val warnAmber: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val codePink: Color,
    val matchHighlightA: Color,
    val matchHighlightB: Color,
    val matchHighlightGreen: Color,
    val matchHighlightRed: Color,
    // Regex syntax colors
    val synAnchor: Color,
    val synClass: Color,
    val synQuantifier: Color,
    val synGroup: Color,
    val synOperator: Color,
    val synLiteral: Color
)

val DarkAppColors = AppColors(
    isDark = true,
    bg = Color(0xFF0E141B),
    surface = Color(0xFF161E29),
    surfaceElevated = Color(0xFF1F2A38),
    border = Color(0xFF2D3B4E),
    topBar = Color(0xFF1A365D),
    topBarText = Color(0xFFF1F5F9),
    accentBlue = Color(0xFF58A6FF),
    accentCyan = Color(0xFF38BDF8),
    matchGreen = Color(0xFF22C55E),
    matchGreenBg = Color(0xFF132E22),
    errorRed = Color(0xFFF85149),
    errorRedBg = Color(0xFF35181C),
    groupPurple = Color(0xFFC084FC),
    warnAmber = Color(0xFFF59E0B),
    textPrimary = Color(0xFFF1F5F9),
    textSecondary = Color(0xFF94A3B8),
    codePink = Color(0xFFF472B6),
    matchHighlightA = Color(0x6638BDF8),
    matchHighlightB = Color(0x66818CF8),
    matchHighlightGreen = Color(0x5522C55E),
    matchHighlightRed = Color(0x55EF4444),
    synAnchor = Color(0xFFF87171),      // Coral Red (^ $ \b)
    synClass = Color(0xFF60A5FA),       // Sky Blue (\d \w [...])
    synQuantifier = Color(0xFF4ADE80),  // Mint Green (+ * ? {n,m})
    synGroup = Color(0xFFC084FC),       // Violet ((...) (?=...))
    synOperator = Color(0xFFFBBF24),    // Amber (| \. \+)
    synLiteral = Color(0xFFF1F5F9)      // Crisp White
)

val LightAppColors = AppColors(
    isDark = false,
    bg = Color(0xFFF1F5F9),
    surface = Color(0xFFFFFFFF),
    surfaceElevated = Color(0xFFE2E8F0),
    border = Color(0xFFCBD5E1),
    topBar = Color(0xFF1E3A8A),
    topBarText = Color(0xFFFFFFFF),
    accentBlue = Color(0xFF2563EB),
    accentCyan = Color(0xFF0284C7),
    matchGreen = Color(0xFF15803D),
    matchGreenBg = Color(0xFFDCFCE7),
    errorRed = Color(0xFFDC2626),
    errorRedBg = Color(0xFFFEE2E2),
    groupPurple = Color(0xFF7C3AED),
    warnAmber = Color(0xFFB45309),
    textPrimary = Color(0xFF0F172A),
    textSecondary = Color(0xFF475569),
    codePink = Color(0xFFBE185D),
    matchHighlightA = Color(0x5538BDF8),
    matchHighlightB = Color(0x55A855F7),
    matchHighlightGreen = Color(0x5522C55E),
    matchHighlightRed = Color(0x55EF4444),
    synAnchor = Color(0xFFDC2626),      // Strong Red (^ $ \b)
    synClass = Color(0xFF1D4ED8),       // Deep Blue (\d \w [...])
    synQuantifier = Color(0xFF15803D),  // Forest Green (+ * ? {n,m})
    synGroup = Color(0xFF7C3AED),       // Rich Purple ((...) (?=...))
    synOperator = Color(0xFFD97706),    // Deep Amber (| \. \+)
    synLiteral = Color(0xFF0F172A)      // Slate Black
)
