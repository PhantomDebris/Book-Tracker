package com.example.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

/**
 * AppThemeMode enum representing all supported reading display modes.
 */
enum class AppThemeMode(
    val title: String,
    val subtitle: String,
    val badgeLabel: String
) {
    SYSTEM(
        title = "System Default",
        subtitle = "Automatically match your Android device theme",
        badgeLabel = "System"
    ),
    LIGHT(
        title = "Parchment Light",
        subtitle = "Warm ivory pages with terracotta & rich leather accents",
        badgeLabel = "Light"
    ),
    MIDNIGHT_INDIGO(
        title = "Midnight & Gilded Amber",
        subtitle = "Deep academic navy with luminous gold & slate teal accents",
        badgeLabel = "Indigo"
    ),
    BORDEAUX_VELVET(
        title = "Bordeaux & Rose Velvet",
        subtitle = "Rich wine burgundy with antique gold & dusty rose",
        badgeLabel = "Bordeaux"
    ),
    DARK(
        title = "Midnight Study",
        subtitle = "Deep cozy obsidian study with glowing amber & sage",
        badgeLabel = "Dark"
    ),
    SEPIA(
        title = "Vintage Sepia",
        subtitle = "Gentle antique paper tone for long, eye-safe reading",
        badgeLabel = "Sepia"
    )
}

// -------------------------------------------------------------
// 1. LIGHT SCHEME (Warm Parchment & Rich Leather Aesthetic)
// -------------------------------------------------------------
val PrimaryLight = Color(0xFF803823)           // Terracotta leather
val OnPrimaryLight = Color(0xFFFFFFFF)
val PrimaryContainerLight = Color(0xFFFFDBD1)  // Soft terracotta cream
val OnPrimaryContainerLight = Color(0xFF3B0901)

val SecondaryLight = Color(0xFF705249)         // Warm Walnut
val OnSecondaryLight = Color(0xFFFFFFFF)
val SecondaryContainerLight = Color(0xFFFFECE6)
val OnSecondaryContainerLight = Color(0xFF2B140D)

val TertiaryLight = Color(0xFF2C5E43)          // Forest Sage
val OnTertiaryLight = Color(0xFFFFFFFF)
val TertiaryContainerLight = Color(0xFFCCEAD6)
val OnTertiaryContainerLight = Color(0xFF002111)

val BackgroundLight = Color(0xFFFAF7F2)         // Warm Parchment / Ivory Canvas
val OnBackgroundLight = Color(0xFF1F1A18)
val SurfaceLight = Color(0xFFFFFFFF)            // Elevated crisp card
val OnSurfaceLight = Color(0xFF1F1A18)
val SurfaceVariantLight = Color(0xFFF3ECE2)     // Soft warm tint
val OnSurfaceVariantLight = Color(0xFF564540)
val OutlineLight = Color(0xFF8D7B75)
val OutlineVariantLight = Color(0xFFDDCFC8)

val ErrorLight = Color(0xFFBA1A1A)
val OnErrorLight = Color(0xFFFFFFFF)
val ErrorContainerLight = Color(0xFFFFDAD6)
val OnErrorContainerLight = Color(0xFF410002)

// -------------------------------------------------------------
// 2. MIDNIGHT INDIGO & GILDED AMBER (Option 2)
// -------------------------------------------------------------
val PrimaryMidnight = Color(0xFFE9C46A)          // Gilded Star Amber
val OnPrimaryMidnight = Color(0xFF2A1F00)
val PrimaryContainerMidnight = Color(0xFF443818) // Deep warm amber
val OnPrimaryContainerMidnight = Color(0xFFFFE08A)

val SecondaryMidnight = Color(0xFFA8DADC)        // Muted Slate Teal
val OnSecondaryMidnight = Color(0xFF0A3338)
val SecondaryContainerMidnight = Color(0xFF1E3F4C)
val OnSecondaryContainerMidnight = Color(0xFFCEEEF0)

val TertiaryMidnight = Color(0xFFF4A261)         // Warm Topaz
val OnTertiaryMidnight = Color(0xFF421E00)
val TertiaryContainerMidnight = Color(0xFF5A2F08)
val OnTertiaryContainerMidnight = Color(0xFFFFDCC2)

val BackgroundMidnight = Color(0xFF0A0E17)        // Deep Obsidian Navy
val OnBackgroundMidnight = Color(0xFFE3E9F2)
val SurfaceMidnight = Color(0xFF131926)           // Midnight Card Surface
val OnSurfaceMidnight = Color(0xFFE3E9F2)
val SurfaceVariantMidnight = Color(0xFF1C2536)    // Elevated Slate Tint
val OnSurfaceVariantMidnight = Color(0xFFB0BDD0)
val OutlineMidnight = Color(0xFF38465C)
val OutlineVariantMidnight = Color(0xFF232D3E)

val ErrorMidnight = Color(0xFFFFB4AB)
val OnErrorMidnight = Color(0xFF690005)
val ErrorContainerMidnight = Color(0xFF93000A)
val OnErrorContainerMidnight = Color(0xFFFFDAD6)

// -------------------------------------------------------------
// 3. BORDEAUX CRIMSON & ROSE VELVET (Option 4)
// -------------------------------------------------------------
val PrimaryBordeaux = Color(0xFFF28B99)          // Luminous Rose Velvet
val OnPrimaryBordeaux = Color(0xFF561D27)
val PrimaryContainerBordeaux = Color(0xFF6E2333) // Deep Wine Burgundy
val OnPrimaryContainerBordeaux = Color(0xFFFFD9DE)

val SecondaryBordeaux = Color(0xFFE5C378)        // Antique Gilded Gold
val OnSecondaryBordeaux = Color(0xFF3C2E00)
val SecondaryContainerBordeaux = Color(0xFF544208)
val OnSecondaryContainerBordeaux = Color(0xFFFFE19E)

val TertiaryBordeaux = Color(0xFFDABECD)         // Dusty Mauve Rose
val OnTertiaryBordeaux = Color(0xFF3C2634)
val TertiaryContainerBordeaux = Color(0xFF533B4A)
val OnTertiaryContainerBordeaux = Color(0xFFF7D9E9)

val BackgroundBordeaux = Color(0xFF140D10)        // Black Cherry Velvet Canvas
val OnBackgroundBordeaux = Color(0xFFEDE0E3)
val SurfaceBordeaux = Color(0xFF1E1418)           // Elevated Wine Plum Card
val OnSurfaceBordeaux = Color(0xFFEDE0E3)
val SurfaceVariantBordeaux = Color(0xFF2B1C22)    // Vintage Mahogany tint
val OnSurfaceVariantBordeaux = Color(0xFFD6C0C6)
val OutlineBordeaux = Color(0xFF573E47)
val OutlineVariantBordeaux = Color(0xFF38272E)

val ErrorBordeaux = Color(0xFFFFB4AB)
val OnErrorBordeaux = Color(0xFF690005)
val ErrorContainerBordeaux = Color(0xFF93000A)
val OnErrorContainerBordeaux = Color(0xFFFFDAD6)

// -------------------------------------------------------------
// 4. DARK SCHEME (Cozy Midnight Study & Warm Mahogany)
// -------------------------------------------------------------
val PrimaryDark = Color(0xFFFFB5A0)            // Luminous glowing terracotta
val OnPrimaryDark = Color(0xFF541F10)
val PrimaryContainerDark = Color(0xFF6F2C1B)   // Deep mahogany container
val OnPrimaryContainerDark = Color(0xFFFFDBD1)

val SecondaryDark = Color(0xFFE5BDB2)          // Soft rose leather
val OnSecondaryDark = Color(0xFF422820)
val SecondaryContainerDark = Color(0xFF553D35)
val OnSecondaryContainerDark = Color(0xFFFFDBD1)

val TertiaryDark = Color(0xFFA1D8B9)           // Soothing mint sage
val OnTertiaryDark = Color(0xFF033722)
val TertiaryContainerDark = Color(0xFF1E4C36)
val OnTertiaryContainerDark = Color(0xFFCCEAD6)

val BackgroundDark = Color(0xFF12100F)         // Deep Obsidian Wood
val OnBackgroundDark = Color(0xFFEDE1DC)
val SurfaceDark = Color(0xFF1D1816)            // Elevated dark study card
val OnSurfaceDark = Color(0xFFEDE1DC)
val SurfaceVariantDark = Color(0xFF2A2320)     // Muted wood tint
val OnSurfaceVariantDark = Color(0xFFD7C7C1)
val OutlineDark = Color(0xFF9E8C86)
val OutlineVariantDark = Color(0xFF4E403B)

val ErrorDark = Color(0xFFFFB4AB)
val OnErrorDark = Color(0xFF690005)
val ErrorContainerDark = Color(0xFF93000A)
val OnErrorContainerDark = Color(0xFFFFDAD6)

// -------------------------------------------------------------
// 5. SEPIA SCHEME (Vintage Reading Paper & Antique Library)
// -------------------------------------------------------------
val PrimarySepia = Color(0xFF7A4518)           // Warm amber ochre
val OnPrimarySepia = Color(0xFFFFFFFF)
val PrimaryContainerSepia = Color(0xFFF5DEC4)  // Honey parchment
val OnPrimaryContainerSepia = Color(0xFF2D1500)

val SecondarySepia = Color(0xFF6B5846)         // Aged walnut
val OnSecondarySepia = Color(0xFFFFFFFF)
val SecondaryContainerSepia = Color(0xFFEFE2D1)
val OnSecondaryContainerSepia = Color(0xFF25190A)

val TertiarySepia = Color(0xFF4B623B)          // Muted antique olive
val OnTertiarySepia = Color(0xFFFFFFFF)
val TertiaryContainerSepia = Color(0xFFD4E7C3)
val OnTertiaryContainerSepia = Color(0xFF0D1E03)

val BackgroundSepia = Color(0xFFF3EBDB)        // Antique book page canvas
val OnBackgroundSepia = Color(0xFF262017)
val SurfaceSepia = Color(0xFFFAF4E8)           // Cream page surface
val OnSurfaceSepia = Color(0xFF262017)
val SurfaceVariantSepia = Color(0xFFE6DDC8)    // Soft aged paper tint
val OnSurfaceVariantSepia = Color(0xFF584C3C)
val OutlineSepia = Color(0xFF8B7E6B)
val OutlineVariantSepia = Color(0xFFD4C7B3)

val ErrorSepia = Color(0xFFBA1A1A)
val OnErrorSepia = Color(0xFFFFFFFF)
val ErrorContainerSepia = Color(0xFFFFDAD6)
val OnErrorContainerSepia = Color(0xFF410002)

// -------------------------------------------------------------
// Book Spine Gradients for rich book covers
// -------------------------------------------------------------
val BookSpineGradients = listOf(
    // 0: Warm Terracotta
    listOf(Color(0xFF8F3924), Color(0xFFBA543B)),
    // 1: Forest Sage
    listOf(Color(0xFF2B573F), Color(0xFF447C5D)),
    // 2: Deep Midnight Navy
    listOf(Color(0xFF1D3557), Color(0xFF3B568F)),
    // 3: Royal Bordeaux Plum
    listOf(Color(0xFF6B2032), Color(0xFF9E3A50)),
    // 4: Antique Ochre / Gold
    listOf(Color(0xFF8A5916), Color(0xFFB57C2A)),
    // 5: Gilded Topaz
    listOf(Color(0xFFC89D3C), Color(0xFFE5C378)),
    // 6: Crimson Mahogany
    listOf(Color(0xFF6B221A), Color(0xFF94382E)),
    // 7: Slate Charcoal
    listOf(Color(0xFF1E2838), Color(0xFF364459))
)

fun getBookBrush(colorIndex: Int): Brush {
    val colors = BookSpineGradients[colorIndex.coerceIn(0, BookSpineGradients.lastIndex)]
    return Brush.verticalGradient(colors)
}
