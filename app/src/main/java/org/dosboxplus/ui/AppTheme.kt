package org.dosboxplus.ui

import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.absoluteValue

/** Phosphor teal on deep ink: one tonal family for every surface, so no Material default tint leaks through. */
private val AppColors = darkColorScheme(
    primary = Color(0xff7ee6d0), onPrimary = Color(0xff00382f),
    primaryContainer = Color(0xff124b41), onPrimaryContainer = Color(0xffb5f5e6),
    inversePrimary = Color(0xff006b5b),
    secondary = Color(0xffa9c7fa), onSecondary = Color(0xff123059),
    secondaryContainer = Color(0xff23395a), onSecondaryContainer = Color(0xffd7e6ff),
    tertiary = Color(0xfff6c97f), onTertiary = Color(0xff432c00),
    tertiaryContainer = Color(0xff5a3f06), onTertiaryContainer = Color(0xffffdea8),
    background = Color(0xff0b1017), onBackground = Color(0xffe9eef5),
    surface = Color(0xff0f151e), onSurface = Color(0xffe9eef5),
    surfaceVariant = Color(0xff27323f), onSurfaceVariant = Color(0xffb9c6d6),
    surfaceTint = Color(0xff7ee6d0),
    surfaceDim = Color(0xff0b1017), surfaceBright = Color(0xff2b3644),
    surfaceContainerLowest = Color(0xff080c12), surfaceContainerLow = Color(0xff121922),
    surfaceContainer = Color(0xff17202b), surfaceContainerHigh = Color(0xff1e2834),
    surfaceContainerHighest = Color(0xff27323f),
    inverseSurface = Color(0xffdfe6f0), inverseOnSurface = Color(0xff1b222c),
    outline = Color(0xff7f8fa3), outlineVariant = Color(0xff2e3a49),
    error = Color(0xffffb4ab), onError = Color(0xff690005),
    errorContainer = Color(0xff7a1d24), onErrorContainer = Color(0xffffdad6),
    scrim = Color.Black
)

private val BaseType = Typography()
private val AppTypography = Typography(
    displaySmall = BaseType.displaySmall.copy(fontWeight = FontWeight.Bold, letterSpacing = (-0.5).sp),
    headlineLarge = TextStyle(fontSize = 32.sp, lineHeight = 38.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.5).sp),
    headlineMedium = TextStyle(fontSize = 28.sp, lineHeight = 34.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.25).sp),
    headlineSmall = TextStyle(fontSize = 24.sp, lineHeight = 30.sp, fontWeight = FontWeight.SemiBold),
    titleLarge = TextStyle(fontSize = 22.sp, lineHeight = 28.sp, fontWeight = FontWeight.SemiBold),
    titleMedium = TextStyle(fontSize = 18.sp, lineHeight = 24.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.1.sp),
    titleSmall = BaseType.titleSmall.copy(fontWeight = FontWeight.SemiBold),
    bodyLarge = BaseType.bodyLarge.copy(lineHeight = 25.sp),
    bodyMedium = BaseType.bodyMedium.copy(lineHeight = 21.sp),
    bodySmall = BaseType.bodySmall,
    labelLarge = BaseType.labelLarge.copy(fontWeight = FontWeight.SemiBold, letterSpacing = 0.2.sp),
    labelMedium = BaseType.labelMedium.copy(fontWeight = FontWeight.SemiBold),
    labelSmall = BaseType.labelSmall.copy(fontWeight = FontWeight.Medium)
)

@Composable fun DosboxTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = AppColors,
        shapes = Shapes(
            extraSmall = RoundedCornerShape(8.dp), small = RoundedCornerShape(12.dp),
            medium = RoundedCornerShape(18.dp), large = RoundedCornerShape(26.dp), extraLarge = RoundedCornerShape(32.dp)
        ),
        typography = AppTypography
    ) {
        CompositionLocalProvider(LocalContentColor provides AppColors.onSurface, content = content)
    }
}

/** Monospace accent used for DOS-flavoured labels (eyebrows, file names, commands). */
internal val MonoLabel = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.6.sp)

/** Deep gradient backdrop with a soft phosphor glow, shared by every non-emulator screen. */
@Composable fun Modifier.appBackground(): Modifier {
    val colors = MaterialTheme.colorScheme
    return drawBehind {
        drawRect(Brush.verticalGradient(listOf(Color(0xff101a25), colors.background, colors.background)))
        drawRect(Brush.radialGradient(listOf(colors.primary.copy(alpha = .10f), Color.Transparent),
            center = Offset(size.width * .1f, 0f), radius = size.maxDimension * .65f))
        drawRect(Brush.radialGradient(listOf(colors.secondary.copy(alpha = .06f), Color.Transparent),
            center = Offset(size.width, size.height * .35f), radius = size.maxDimension * .5f))
    }
}

/** Faint CRT scanlines drawn over the content. */
internal fun Modifier.scanlines(color: Color = Color.Black, alpha: Float = .18f, spacing: Dp = 3.dp): Modifier = drawWithContent {
    drawContent()
    val step = spacing.toPx()
    var y = 0f
    while (y < size.height) {
        drawLine(color.copy(alpha = alpha), Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
        y += step
    }
}

/** Standard elevated panel: tonal fill plus a hairline outline. */
@Composable fun PanelCard(
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.surfaceContainerLow,
    border: Color = MaterialTheme.colorScheme.outlineVariant,
    shape: Shape = MaterialTheme.shapes.medium,
    content: @Composable () -> Unit
) = Surface(modifier, shape = shape, color = color, border = BorderStroke(1.dp, border), content = content)

@Composable fun IconTile(
    icon: ImageVector, modifier: Modifier = Modifier, size: Dp = 40.dp,
    container: Color = MaterialTheme.colorScheme.primaryContainer, tint: Color = MaterialTheme.colorScheme.primary
) {
    Box(modifier.size(size).background(container, RoundedCornerShape(size * .3f)), contentAlignment = Alignment.Center) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(size * .55f))
    }
}

@Composable fun BrandMark(size: Dp = 40.dp) {
    Box(Modifier.size(size).clip(RoundedCornerShape(size * .3f))
        .background(Brush.linearGradient(listOf(Color(0xff1b5d52), Color(0xff22385a))))
        .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = .45f), RoundedCornerShape(size * .3f))
        .scanlines(alpha = .22f), contentAlignment = Alignment.Center) {
        androidx.compose.material3.Text(">_", color = MaterialTheme.colorScheme.primary, fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold, fontSize = (size.value * .36f).sp)
    }
}

@Composable fun BrandTitle(modifier: Modifier = Modifier) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        BrandMark()
        Row(verticalAlignment = Alignment.Bottom) {
            androidx.compose.material3.Text("DOSBox", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            androidx.compose.material3.Text(" Plus", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable fun SectionHeading(title: String, subtitle: String? = null, eyebrow: String? = null) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (eyebrow != null) androidx.compose.material3.Text(tr(eyebrow).uppercase(), style = MonoLabel, color = MaterialTheme.colorScheme.primary)
        Text(title, style = MaterialTheme.typography.headlineMedium, modifier = Modifier.semantics { heading() })
        if (subtitle != null) Text(subtitle, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyLarge)
    }
}

/** Numbered step; [connector] draws a line down to the next step so sequences read as a path. */
@Composable fun GuideStep(number: String, title: String, description: String, connector: Boolean = false) {
    val line = MaterialTheme.colorScheme.outlineVariant
    Row(Modifier.height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        Column(Modifier.fillMaxHeight(), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(Modifier.size(34.dp).background(MaterialTheme.colorScheme.primaryContainer, CircleShape)
                .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = .5f), CircleShape), contentAlignment = Alignment.Center) {
                androidx.compose.material3.Text(number, color = MaterialTheme.colorScheme.primary, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
            }
            if (connector) Box(Modifier.padding(vertical = 4.dp).width(2.dp).weight(1f).background(line, RoundedCornerShape(1.dp)))
        }
        Column(Modifier.weight(1f).padding(top = 5.dp, bottom = if (connector) 14.dp else 0.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

/** Small rounded badge with optional icon. */
@Composable fun StatusPill(text: String, icon: ImageVector? = null, color: Color = MaterialTheme.colorScheme.secondary) {
    Row(Modifier.background(color.copy(alpha = .14f), CircleShape).padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        if (icon != null) Icon(icon, null, tint = color, modifier = Modifier.size(14.dp))
        Text(text, style = MaterialTheme.typography.labelMedium, color = color, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

private val coverPalettes = listOf(
    Color(0xff1b5d52) to Color(0xff0f2e3a), Color(0xff2b3f73) to Color(0xff151f3d),
    Color(0xff6b3a1f) to Color(0xff2e1a12), Color(0xff4c2a66) to Color(0xff1f1430),
    Color(0xff1f5470) to Color(0xff0f2433), Color(0xff5f2f3e) to Color(0xff28141b),
    Color(0xff3d5a22) to Color(0xff1a2710)
)
private val coverInk = listOf(
    Color(0xff8ff0da), Color(0xffb7cdff), Color(0xffffcf8a), Color(0xffe2b8ff),
    Color(0xff9fdcff), Color(0xffffb7c8), Color(0xffc9ee9a)
)

/** Deterministic retro "box art" for a game, generated from its title. */
@Composable fun GameCover(title: String, modifier: Modifier = Modifier, size: Dp = 64.dp) {
    val index = title.trim().lowercase().hashCode().absoluteValue % coverPalettes.size
    val (start, end) = coverPalettes[index]
    val words = title.trim().split(Regex("[\\s:._-]+")).filter { it.isNotEmpty() }
    val initials = (if (words.size >= 2) "${words[0].first()}${words[1].first()}" else title.trim().take(2)).uppercase().ifEmpty { "?" }
    Box(modifier.size(size).clip(RoundedCornerShape(size * .26f))
        .background(Brush.linearGradient(listOf(start, end)))
        .border(1.dp, coverInk[index].copy(alpha = .3f), RoundedCornerShape(size * .26f))
        .scanlines(alpha = .2f), contentAlignment = Alignment.Center) {
        androidx.compose.material3.Text(initials, color = coverInk[index], fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold, fontSize = (size.value * .34f).sp)
    }
}

/** A small DOS terminal window with a blinking cursor. */
@Composable fun WelcomeArtwork(modifier: Modifier = Modifier) {
    val cursor by rememberInfiniteTransition(label = "cursor").animateFloat(
        1f, 0f, infiniteRepeatable(tween(530, easing = { if (it < .5f) 0f else 1f }), RepeatMode.Reverse), label = "blink")
    val phosphor = MaterialTheme.colorScheme.primary
    Box(modifier.fillMaxWidth().background(
        Brush.linearGradient(listOf(Color(0xff163c40), Color(0xff1c2c4c), Color(0xff221f3d))), MaterialTheme.shapes.large
    ).border(1.dp, Color.White.copy(alpha = .08f), MaterialTheme.shapes.large).padding(22.dp), contentAlignment = Alignment.Center) {
        Surface(color = Color(0xff070c11), shape = RoundedCornerShape(14.dp), border = BorderStroke(1.dp, Color(0xff35506a)),
            shadowElevation = 12.dp, modifier = Modifier.widthIn(max = 340.dp).fillMaxWidth()) {
            Column {
                Row(Modifier.fillMaxWidth().background(Color(0xff142230)).padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(Color(0xffff8a80), Color(0xfff6c97f), phosphor).forEach { Box(Modifier.size(9.dp).background(it, CircleShape)) }
                    Spacer(Modifier.weight(1f))
                    androidx.compose.material3.Text("DOSBOX+  C:\\", style = MonoLabel, fontSize = 10.sp, color = Color(0xff7f93a8))
                }
                Column(Modifier.fillMaxWidth().scanlines(alpha = .35f).padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    androidx.compose.material3.Text("C:\\> DIR /W", color = Color(0xff5f7a8f), fontFamily = FontFamily.Monospace, style = MaterialTheme.typography.bodyMedium)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("C:\\> Sei pronto?", color = phosphor, fontFamily = FontFamily.Monospace, style = MaterialTheme.typography.titleMedium)
                        Box(Modifier.padding(start = 4.dp).size(10.dp, 18.dp).alpha(cursor).background(phosphor))
                    }
                    Text("I tuoi classici, un tocco alla volta.", color = Color(0xffd7e6ff), style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}
