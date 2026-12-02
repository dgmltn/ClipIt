package com.dgmltn.clipit.design

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.dgmltn.clipit.design.resources.Res
import com.dgmltn.clipit.design.resources.inter
import com.dgmltn.clipit.design.resources.space_grotesk
import org.jetbrains.compose.resources.Font

/**
 * Every text style in the app. Inter carries the text in Regular and [Emphasis]; Space Grotesk
 * carries the two headings and the timers. A `Strong` style is its namesake in the emphasis weight.
 */
@Immutable
class ClipItTypography(
    val display: TextStyle,
    val title: TextStyle,
    val body: TextStyle,
    val bodyStrong: TextStyle,
    val label: TextStyle,
    val labelStrong: TextStyle,
    val caption: TextStyle,
    val captionStrong: TextStyle,
    val timer: TextStyle,
    val pillTimer: TextStyle,
)

val LocalClipItTypography = staticCompositionLocalOf<ClipItTypography> { error("No ClipItTheme") }

private const val TabularNumerals = "tnum"

private val Emphasis = FontWeight.SemiBold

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
    lineHeight: Int,
    weight: FontWeight = FontWeight.Normal,
): TextStyle =
    TextStyle(
        fontFamily = inter(size, weight),
        fontWeight = weight,
        fontSize = size.sp,
        lineHeight = lineHeight.sp,
    )

@Composable
internal fun clipItTypography(): ClipItTypography {
    val grotesk600 = spaceGrotesk(Emphasis)
    val grotesk500 = spaceGrotesk(FontWeight.Medium)
    return ClipItTypography(
        display =
            TextStyle(
                fontFamily = grotesk600,
                fontWeight = Emphasis,
                fontSize = 32.sp,
                lineHeight = 40.sp,
                letterSpacing = (-0.02).em,
            ),
        title =
            TextStyle(
                fontFamily = grotesk600,
                fontWeight = Emphasis,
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
                fontSize = 16.sp,
                fontFeatureSettings = TabularNumerals,
            ),
        body = interStyle(16, lineHeight = 24),
        bodyStrong = interStyle(16, lineHeight = 24, weight = Emphasis),
        label = interStyle(14, lineHeight = 20),
        labelStrong =
            interStyle(14, lineHeight = 20, weight = Emphasis)
                .copy(fontFeatureSettings = TabularNumerals),
        caption = interStyle(12, lineHeight = 16),
        captionStrong = interStyle(12, lineHeight = 16, weight = Emphasis),
    )
}

@Preview
@Composable
private fun Preview_TypeRamp() {
    ClipItPreview {
        val t = ClipItTheme.typography
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(
                    "display" to t.display,
                    "title" to t.title,
                    "body" to t.body,
                    "bodyStrong" to t.bodyStrong,
                    "label" to t.label,
                    "labelStrong" to t.labelStrong,
                    "caption" to t.caption,
                    "captionStrong" to t.captionStrong,
                    "pillTimer" to t.pillTimer,
                    "timer" to t.timer,
                )
                .forEach { (name, style) ->
                    Text(
                        text = "$name · ${style.fontSize.value.toInt()}",
                        style = style,
                        color = ClipItColors.Text,
                    )
                }
        }
    }
}
