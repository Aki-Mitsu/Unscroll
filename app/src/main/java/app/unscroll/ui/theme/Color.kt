package app.unscroll.ui.theme

import androidx.compose.ui.graphics.Color

// Light design-system palette.
val Teal = Color(0xFF005C55)
val OnPrimary = Color(0xFFFFFFFF)
val PrimaryContainer = Color(0xFF0F766E)
val OnPrimaryContainer = Color(0xFFA3FAEF)
val Secondary = Color(0xFF466460)
val OnSecondary = Color(0xFFFFFFFF)
val GreenContainer = Color(0xFFC5E6E1)
val OnGreenContainer = Color(0xFF4A6864)
val Tertiary = Color(0xFF7F4025)
val OnTertiary = Color(0xFFFFFFFF)
val TertiaryContainer = Color(0xFF9C573A)
val OnTertiaryContainer = Color(0xFFFFE5DB)
val Error = Color(0xFFBF0715)
val OnError = Color(0xFFFFFFFF)
val ErrorContainer = Color(0xFFFFDAD6)
val OnErrorContainer = Color(0xFF93000B)
val Canvas = Color(0xFFF8F9FF)
val Ink = Color(0xFF0B1C30)
val Card = Color(0xFFFFFFFF)
val SurfaceDim = Color(0xFFCBDBF5)
val SurfaceBright = Color(0xFFF8F9FF)
val SurfaceContainerLow = Color(0xFFEFF4FF)
val Soft = SurfaceContainerLow
val Track = Color(0xFFE5EEFF)
val SurfaceContainerHigh = Color(0xFFDCE9FF)
val SurfaceContainerHighest = Color(0xFFD3E4FE)
val SurfaceVariant = Color(0xFFD9E5E2)
val Muted = Color(0xFF3E4947)
val OutlineStrong = Color(0xFF6E7977)
val Outline = Color(0xFFBDC9C6)
val InverseSurface = Color(0xFF213145)
val InverseOnSurface = Color(0xFFEAF1FF)
val InversePrimary = Color(0xFF80D5CB)
val Amber = Color(0xFF904D00)
val OnAmber = Color(0xFFFFFFFF)
val AmberContainer = Color(0xFFFFDCC3)
val OnAmberContainer = Color(0xFF2F1500)
val Success = Color(0xFF006E2D)
val OnSuccess = Color(0xFFFFFFFF)
val SuccessContainer = Color(0xFF7FFC97)
val OnSuccessContainer = Color(0xFF002109)

// Shared light-surface aliases for screen-level UI. These reuse the established
// Unscroll palette; screen composables can adopt them incrementally.
val AppBackground = Canvas
val CardSurface = Card
val PrimaryText = Ink
val SecondaryText = Muted
val PrimaryActionBlue = Color(0xFF2563EB)
val PrimaryActionBlueTint = Color(0xFFE8EDFF)
val PositiveStatus = Teal
val PositiveStatusTint = GreenContainer
val WarningStatus = Amber
val WarningStatusTint = AmberContainer
val SubtleBorder = Outline.copy(alpha = 0.45f)
val SubtleDivider = Outline.copy(alpha = 0.30f)

// Dark design-system palette.
val DarkPrimary = Color(0xFF80D5CB)
val DarkOnPrimary = Color(0xFF003733)
val DarkSecondary = Color(0xFFACCDC8)
val DarkOnSecondary = Color(0xFF173532)
val DarkSecondaryContainer = Color(0xFF304E4B)
val DarkOnSecondaryContainer = Color(0xFF9EBFBA)
val DarkTertiary = Color(0xFFFFB598)
val DarkOnTertiary = Color(0xFF552007)
val DarkTertiaryContainer = Color(0xFF9C573A)
val DarkOnTertiaryContainer = Color(0xFFFFE5DB)
val DarkError = Color(0xFFFFB4AB)
val DarkOnError = Color(0xFF690005)
val DarkErrorContainer = Color(0xFF93000B)
val DarkOnErrorContainer = Color(0xFFFFDAD6)
val DarkCanvas = Color(0xFF031427)
val DarkInk = Color(0xFFD3E4FE)
val DarkSurfaceBright = Color(0xFF2A3A4F)
val DarkSurfaceLowest = Color(0xFF000F21)
val DarkSurfaceLow = Color(0xFF0B1C30)
val DarkSurface = Color(0xFF102034)
val DarkSurfaceHigh = Color(0xFF1B2B3F)
val DarkSurfaceHighest = Color(0xFF26364A)
val DarkSurfaceVariant = Color(0xFF3E4947)
val DarkMuted = Color(0xFFBDC9C6)
val DarkOutline = Color(0xFF889391)
val DarkInverseSurface = Color(0xFFD3E4FE)
val DarkInverseOnSurface = Color(0xFF213145)
val DarkInversePrimary = Color(0xFF006A63)
val DarkAmber = Color(0xFFFFB77D)
val DarkOnAmber = Color(0xFF4D2600)
val DarkAmberContainer = Color(0xFF6E3900)
val DarkOnAmberContainer = Color(0xFFFFDCC3)
val DarkSuccess = Color(0xFF62DF7D)
val DarkOnSuccess = Color(0xFF003914)
val DarkSuccessContainer = Color(0xFF005320)
val DarkOnSuccessContainer = Color(0xFF7FFC97)
