package com.dgmltn.clipit.design

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

/** Every icon the app draws, from the design's own 24 x 24 outlines. */
enum class ClipItIcon(private val vector: ImageVector) {
    Add(stroked("M12 5v14M5 12h14")),
    Back(stroked("M19 12H5M11 6l-6 6 6 6")),
    Check(stroked("M5 12.5l4.5 4.5L19 7.5", width = 3f)),
    Close(stroked("M6 6l12 12M18 6L6 18")),
    Delete(
        stroked("M4 7h16M10 11v6M14 11v6M6 7l1 12a2 2 0 0 0 2 2h6a2 2 0 0 0 2-2l1-12M9 7V4h6v3")
    ),
    Duplicate(
        stroked(
            "M11 9h7a2 2 0 0 1 2 2v7a2 2 0 0 1-2 2h-7a2 2 0 0 1-2-2v-7a2 2 0 0 1 2-2z" +
                "M5 15V6a2 2 0 0 1 2-2h8"
        )
    ),
    Edit(stroked("M4 20h4L19 9l-4-4L4 16v4z")),
    Microphone(
        stroked("M12 3a3 3 0 0 1 3 3v5a3 3 0 0 1-6 0V6a3 3 0 0 1 3-3zM5 11a7 7 0 0 0 14 0M12 18v3")
    ),
    Pause(
        filled(
            "M7 5h2a1 1 0 0 1 1 1v12a1 1 0 0 1-1 1H7a1 1 0 0 1-1-1V6a1 1 0 0 1 1-1z" +
                "M15 5h2a1 1 0 0 1 1 1v12a1 1 0 0 1-1 1h-2a1 1 0 0 1-1-1V6a1 1 0 0 1 1-1z"
        )
    ),
    Play(filled("M8 5.5v13a1 1 0 0 0 1.5.86l11-6.5a1 1 0 0 0 0-1.72l-11-6.5A1 1 0 0 0 8 5.5z")),
    Speaker(stroked("M4 9v6h4l5 4V5L8 9H4zM16.5 9a4 4 0 0 1 0 6M19 6.5a8 8 0 0 1 0 11")),
    Stop(filled("M8 5h8a3 3 0 0 1 3 3v8a3 3 0 0 1-3 3H8a3 3 0 0 1-3-3V8a3 3 0 0 1 3-3z")),
    Trim(
        stroked(
            "M9 6a3 3 0 1 1-6 0a3 3 0 1 1 6 0zM9 18a3 3 0 1 1-6 0a3 3 0 1 1 6 0zM8.5 8l11 9M8.5 16l11-9"
        )
    );

    val painter: Painter
        @Composable get() = rememberVectorPainter(vector)

    @Composable
    operator fun invoke(
        modifier: Modifier = Modifier,
        contentDescription: String? = null,
        tint: Color = LocalContentColor.current,
    ) {
        ClipItIcon(
            icon = this,
            contentDescription = contentDescription,
            modifier = modifier,
            tint = tint,
        )
    }
}

/** Renders a [ClipItIcon] via Material 3 [Icon]. */
@Composable
fun ClipItIcon(
    icon: ClipItIcon,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    tint: Color = LocalContentColor.current,
) {
    Icon(
        painter = icon.painter,
        contentDescription = contentDescription,
        modifier = modifier,
        tint = tint,
    )
}

private fun builder(): ImageVector.Builder =
    ImageVector.Builder(
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    )

private fun stroked(
    path: String,
    width: Float = 2f,
): ImageVector =
    builder()
        .addPath(
            pathData = addPathNodes(path),
            stroke = SolidColor(Color.Black),
            strokeLineWidth = width,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        )
        .build()

private fun filled(path: String): ImageVector =
    builder().addPath(pathData = addPathNodes(path), fill = SolidColor(Color.Black)).build()

@Preview
@Composable
private fun Preview_ClipItIconGallery() {
    ClipItPreview {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            ClipItIcon.entries.forEach { icon ->
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    icon(modifier = Modifier.size(24.dp))
                    Text(icon.name)
                }
            }
        }
    }
}
