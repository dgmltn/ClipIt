package com.dgmltn.clipit.design

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.dgmltn.clipit.design.resources.Res
import com.dgmltn.clipit.design.resources.inter
import com.dgmltn.clipit.design.resources.space_grotesk
import org.jetbrains.compose.resources.Font

@Immutable
class ClipItTypography(
    val title: TextStyle,
    val dialogTitle: TextStyle,
    val timer: TextStyle,
    val pillTimer: TextStyle,
    val padName: TextStyle,
    val field: TextStyle,
    val button: TextStyle,
    val buttonSmall: TextStyle,
    val rowTitle: TextStyle,
    val body: TextStyle,
    val bodyStrong: TextStyle,
    val label: TextStyle,
    val caption: TextStyle,
    val captionStrong: TextStyle,
)

val LocalClipItTypography = staticCompositionLocalOf<ClipItTypography> { error("No ClipItTheme") }

private const val TabularNumerals = "tnum"

/**
 * Inter is a variable font whose optical size a browser matches to the text size. Compose would use
 * the file's smallest cut everywhere, so each size gets a family pinned to its own.
 */
@Composable
private fun inter(
    size: Int,
    weight: FontWeight,
): FontFamily =
    FontFamily(
        Font(
            Res.font.inter,
            weight = weight,
            variationSettings =
                FontVariation.Settings(
                    FontVariation.weight(weight.weight),
                    FontVariation.Setting("opsz", size.coerceIn(14, 32).toFloat()),
                ),
        )
    )

@Composable
private fun spaceGrotesk(weight: FontWeight): FontFamily =
    FontFamily(
        Font(
            Res.font.space_grotesk,
            weight = weight,
            variationSettings = FontVariation.Settings(FontVariation.weight(weight.weight)),
        )
    )

@Composable
private fun interStyle(
    size: Int,
    weight: FontWeight,
    lineHeight: Int? = null,
): TextStyle =
    TextStyle(
        fontFamily = inter(size, weight),
        fontWeight = weight,
        fontSize = size.sp,
        lineHeight = (lineHeight ?: (size * 1.4f).toInt()).sp,
    )

@Composable
internal fun clipItTypography(): ClipItTypography {
    val grotesk600 = spaceGrotesk(FontWeight.SemiBold)
    val grotesk500 = spaceGrotesk(FontWeight.Medium)
    return ClipItTypography(
        title =
            TextStyle(
                fontFamily = grotesk600,
                fontWeight = FontWeight.SemiBold,
                fontSize = 32.sp,
                lineHeight = 40.sp,
                letterSpacing = (-0.02).em,
            ),
        dialogTitle =
            TextStyle(
                fontFamily = grotesk600,
                fontWeight = FontWeight.SemiBold,
                fontSize = 24.sp,
                lineHeight = 32.sp,
                letterSpacing = (-0.01).em,
            ),
        timer =
            TextStyle(
                fontFamily = grotesk500,
                fontWeight = FontWeight.Medium,
                fontSize = 64.sp,
                lineHeight = 72.sp,
                letterSpacing = (-0.02).em,
                fontFeatureSettings = TabularNumerals,
            ),
        pillTimer =
            TextStyle(
                fontFamily = grotesk500,
                fontWeight = FontWeight.Medium,
                fontSize = 18.sp,
                fontFeatureSettings = TabularNumerals,
            ),
        padName = interStyle(17, FontWeight.SemiBold, lineHeight = 22),
        field = interStyle(17, FontWeight.Medium),
        button = interStyle(16, FontWeight.SemiBold),
        buttonSmall = interStyle(15, FontWeight.SemiBold),
        rowTitle = interStyle(16, FontWeight.Medium),
        body = interStyle(14, FontWeight.Normal, lineHeight = 20),
        bodyStrong =
            interStyle(14, FontWeight.SemiBold, lineHeight = 20)
                .copy(fontFeatureSettings = TabularNumerals),
        label = interStyle(14, FontWeight.Medium),
        caption = interStyle(13, FontWeight.Normal, lineHeight = 18),
        captionStrong = interStyle(13, FontWeight.Medium, lineHeight = 18),
    )
}
