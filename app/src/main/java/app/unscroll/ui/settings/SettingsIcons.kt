package app.unscroll.ui.settings

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.core.graphics.drawable.toBitmap
import app.unscroll.ui.theme.UnscrollDimensions

@Composable
internal fun SettingsIconTile(
    name: String,
    background: Color,
    foreground: Color,
    size: Dp
) {
    Box(
        Modifier.size(size).clip(RoundedCornerShape(UnscrollDimensions.IconContainerCornerRadius)).background(background),
        contentAlignment = Alignment.Center
    ) {
        SettingsGlyph(name, foreground, Modifier.size(minOf(size * .54f, UnscrollDimensions.StandardIconSize)))
    }
}

@Composable
internal fun SettingsAppIconTile(name: String, key: String, tint: Color, size: Dp) {
    Box(
        Modifier.size(size).clip(RoundedCornerShape(UnscrollDimensions.IconContainerCornerRadius)).background(tint.copy(alpha = .10f)),
        contentAlignment = Alignment.Center
    ) {
        SettingsAppGlyph(name, key, tint, Modifier.size(size * .84f))
    }
}

@Composable
internal fun SettingsAppGlyph(name: String, key: String, tint: Color, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val packages = when (key) {
        "tiktok" -> listOf("com.zhiliaoapp.musically", "com.zhiliaoapp.musically.go", "com.ss.android.ugc.trill")
        "instagram" -> listOf("com.instagram.android", "com.instagram.lite")
        else -> listOf("com.facebook.katana", "com.facebook.lite")
    }
    val icon = remember(key) {
        packages.firstNotNullOfOrNull { packageName ->
            runCatching { context.packageManager.getApplicationIcon(packageName).toBitmap().asImageBitmap() }.getOrNull()
        }
    }
    if (icon != null) Image(icon, contentDescription = "$name app icon", modifier = modifier)
    else SettingsGlyph(key, tint, modifier)
}

@Composable
internal fun SettingsGlyph(name: String, color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val sw = size.minDimension * .085f
        fun line(x1: Float, y1: Float, x2: Float, y2: Float) =
            drawLine(color, androidx.compose.ui.geometry.Offset(x1 * size.width, y1 * size.height),
                androidx.compose.ui.geometry.Offset(x2 * size.width, y2 * size.height), sw,
                cap = StrokeCap.Round)
        fun path(vararg points: Pair<Float, Float>) {
            val p = Path().apply {
                moveTo(points.first().first * size.width, points.first().second * size.height)
                points.drop(1).forEach { lineTo(it.first * size.width, it.second * size.height) }
            }
            drawPath(p, color, style = Stroke(sw, cap = StrokeCap.Round, join = StrokeJoin.Round))
        }
        fun circle(x: Float, y: Float, r: Float, fill: Boolean = false) {
            drawCircle(color, size.minDimension * r, androidx.compose.ui.geometry.Offset(x * size.width, y * size.height),
                style = if (fill) androidx.compose.ui.graphics.drawscope.Fill else Stroke(sw))
        }
        when (name) {
            "brand" -> {
                path(.27f to .12f, .73f to .12f, .69f to .31f, .55f to .48f, .69f to .66f, .73f to .88f)
                path(.27f to .12f, .73f to .12f)
                path(.27f to .88f, .73f to .88f)
                path(.31f to .31f, .69f to .31f)
                path(.31f to .66f, .69f to .66f)
                line(.5f, .48f, .5f, .64f)
                circle(.5f, .72f, .045f, true)
            }
            "advanced" -> {
                line(.18f, .28f, .82f, .28f); line(.18f, .5f, .82f, .5f); line(.18f, .72f, .82f, .72f)
                circle(.39f, .28f, .085f, true); circle(.66f, .5f, .085f, true); circle(.3f, .72f, .085f, true)
            }
            "warning" -> {
                path(.5f to .12f, .89f to .82f, .11f to .82f, .5f to .12f)
                line(.5f, .36f, .5f, .59f)
                circle(.5f, .71f, .035f, true)
            }
            "monitoring" -> {
                path(.5f to .08f, .83f to .2f, .8f to .59f, .68f to .78f, .5f to .9f, .32f to .78f, .2f to .59f, .17f to .2f, .5f to .08f)
                path(.34f to .49f, .46f to .61f, .68f to .38f)
            }
            "usage" -> {
                path(.15f to .83f, .15f to .18f)
                path(.15f to .83f, .86f to .83f)
                path(.25f to .68f, .43f to .51f, .58f to .59f, .78f to .3f)
                circle(.25f, .68f, .055f, true); circle(.43f, .51f, .055f, true)
                circle(.58f, .59f, .055f, true); circle(.78f, .3f, .055f, true)
            }
            "notification", "bell" -> {
                path(.2f to .73f, .3f to .62f, .3f to .42f, .38f to .22f, .5f to .16f, .62f to .22f, .7f to .42f, .7f to .62f, .8f to .73f)
                line(.2f, .73f, .8f, .73f); path(.43f to .84f, .5f to .89f, .57f to .84f)
            }
            "background" -> {
                path(.73f to .3f, .72f to .13f, .88f to .22f)
                drawArc(color, 210f, 220f, false,
                    androidx.compose.ui.geometry.Offset(size.width * .15f, size.height * .15f),
                    androidx.compose.ui.geometry.Size(size.width * .7f, size.height * .7f),
                    style = Stroke(sw, cap = StrokeCap.Round))
                path(.27f to .7f, .28f to .87f, .12f to .78f)
            }
            "battery" -> {
                drawRoundRect(color, androidx.compose.ui.geometry.Offset(size.width * .2f, size.height * .22f),
                    androidx.compose.ui.geometry.Size(size.width * .6f, size.height * .68f),
                    androidx.compose.ui.geometry.CornerRadius(sw), style = Stroke(sw))
                line(.4f, .12f, .6f, .12f); line(.4f, .12f, .4f, .22f); line(.6f, .12f, .6f, .22f)
                path(.55f to .33f, .42f to .56f, .53f to .56f, .44f to .77f)
            }
            "tiktok" -> {
                line(.56f, .16f, .56f, .66f); line(.56f, .2f, .76f, .33f)
                circle(.39f, .69f, .16f); line(.55f, .61f, .46f, .68f)
            }
            "instagram" -> {
                drawRoundRect(color, androidx.compose.ui.geometry.Offset(size.width * .16f, size.height * .16f),
                    androidx.compose.ui.geometry.Size(size.width * .68f, size.height * .68f),
                    androidx.compose.ui.geometry.CornerRadius(size.minDimension * .18f), style = Stroke(sw))
                circle(.5f, .5f, .2f); circle(.72f, .29f, .045f, true)
            }
            "facebook" -> {
                path(.61f to .88f, .61f to .5f, .75f to .5f)
                path(.61f to .5f, .61f to .3f, .71f to .19f, .84f to .19f)
                line(.43f, .48f, .72f, .48f)
            }
            "gentle" -> {
                path(.12f to .51f, .3f to .35f, .5f to .3f, .7f to .35f, .88f to .51f, .7f to .66f, .5f to .71f, .3f to .66f, .12f to .51f)
                circle(.5f, .51f, .13f)
            }
            "friction" -> {
                line(.5f, .12f, .5f, .88f); line(.39f, .18f, .39f, .82f); line(.61f, .18f, .61f, .82f)
                path(.25f to .29f, .13f to .4f, .25f to .5f)
                path(.75f to .29f, .87f to .4f, .75f to .5f)
                path(.25f to .5f, .13f to .61f, .25f to .71f)
                path(.75f to .5f, .87f to .61f, .75f to .71f)
            }
            "break" -> {
                path(.18f to .3f, .38f to .3f, .5f to .44f, .78f to .44f)
                path(.22f to .58f, .48f to .58f, .62f to .71f, .82f to .71f)
                circle(.2f, .3f, .06f, true); circle(.2f, .58f, .06f, true)
            }
            "privacy" -> {
                path(.5f to .12f, .77f to .24f, .77f to .49f, .68f to .68f, .5f to .83f, .32f to .68f, .23f to .49f, .23f to .24f, .5f to .12f)
                drawRoundRect(color, androidx.compose.ui.geometry.Offset(size.width * .37f, size.height * .43f),
                    androidx.compose.ui.geometry.Size(size.width * .26f, size.height * .24f),
                    androidx.compose.ui.geometry.CornerRadius(sw), style = Stroke(sw))
                drawArc(color, 180f, 180f, false, androidx.compose.ui.geometry.Offset(size.width * .4f, size.height * .28f),
                    androidx.compose.ui.geometry.Size(size.width * .2f, size.height * .3f), style = Stroke(sw))
            }
            "profile" -> {
                circle(.5f, .31f, .17f)
                drawArc(color, 200f, 140f, false,
                    androidx.compose.ui.geometry.Offset(size.width * .17f, size.height * .42f),
                    androidx.compose.ui.geometry.Size(size.width * .66f, size.height * .48f),
                    style = Stroke(sw, cap = StrokeCap.Round))
            }
            "pause" -> { line(.36f, .24f, .36f, .76f); line(.64f, .24f, .64f, .76f) }
            "play" -> path(.34f to .2f, .75f to .5f, .34f to .8f, .34f to .2f)
            "external" -> {
                line(.45f, .25f, .79f, .25f); line(.79f, .25f, .79f, .59f)
                line(.78f, .26f, .47f, .57f); path(.67f to .52f, .67f to .77f, .23f to .77f, .23f to .32f, .47f to .32f)
            }
            "expand" -> path(.25f to .39f, .5f to .64f, .75f to .39f)
            "collapse" -> path(.25f to .61f, .5f to .36f, .75f to .61f)
            "wifi" -> {
                fun arc(left: Float, top: Float, right: Float, bottom: Float) {
                    val p = Path().apply {
                        moveTo(left * size.width, bottom * size.height)
                        quadraticTo(size.width * .5f, top * size.height, right * size.width, bottom * size.height)
                    }
                    drawPath(p, color, style = Stroke(sw, cap = StrokeCap.Round))
                }
                arc(.12f, .12f, .88f, .48f)
                arc(.28f, .36f, .72f, .65f)
                arc(.42f, .58f, .58f, .77f)
                circle(.5f, .84f, .045f, true)
            }
            "cellular" -> {
                val heights = listOf(.24f, .4f, .58f, .76f)
                heights.forEachIndexed { index, height ->
                    val left = .18f + index * .18f
                    drawRoundRect(
                        color,
                        androidx.compose.ui.geometry.Offset(size.width * left, size.height * (.84f - height)),
                        androidx.compose.ui.geometry.Size(size.width * .12f, size.height * height),
                        androidx.compose.ui.geometry.CornerRadius(sw)
                    )
                }
            }
            "information" -> {
                circle(.5f, .5f, .4f)
                line(.5f, .44f, .5f, .72f)
                circle(.5f, .29f, .035f, true)
            }
            "edit" -> {
                line(.28f, .72f, .68f, .32f)
                line(.68f, .32f, .78f, .42f)
                line(.78f, .42f, .38f, .82f)
                line(.28f, .72f, .24f, .86f)
                line(.24f, .86f, .38f, .82f)
            }
            "refresh" -> {
                drawArc(color, 45f, 285f, false,
                    androidx.compose.ui.geometry.Offset(size.width * .16f, size.height * .16f),
                    androidx.compose.ui.geometry.Size(size.width * .68f, size.height * .68f),
                    style = Stroke(sw, cap = StrokeCap.Round))
                path(.68f to .13f, .84f to .16f, .81f to .33f)
            }
            "home" -> {
                val tile = .32f
                listOf(0f to 0f, .44f to 0f, 0f to .44f, .44f to .44f).forEach { (x, y) ->
                    drawRoundRect(color,
                        androidx.compose.ui.geometry.Offset(size.width * (.12f + x), size.height * (.12f + y)),
                        androidx.compose.ui.geometry.Size(size.width * tile, size.height * tile),
                        androidx.compose.ui.geometry.CornerRadius(sw))
                }
            }
            "budget" -> {
                drawRoundRect(color, androidx.compose.ui.geometry.Offset(size.width * .15f, size.height * .2f),
                    androidx.compose.ui.geometry.Size(size.width * .7f, size.height * .62f),
                    androidx.compose.ui.geometry.CornerRadius(sw), style = Stroke(sw))
                line(.28f, .43f, .72f, .43f)
                line(.28f, .59f, .56f, .59f)
            }
            "settings" -> {
                line(.15f, .27f, .85f, .27f); line(.15f, .5f, .85f, .5f); line(.15f, .73f, .85f, .73f)
                circle(.36f, .27f, .09f, true); circle(.67f, .5f, .09f, true); circle(.46f, .73f, .09f, true)
            }
            "custom" -> circle(.5f, .5f, .3f)
            else -> circle(.5f, .5f, .28f)
        }
    }
}
