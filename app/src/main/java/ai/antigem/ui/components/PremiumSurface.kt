package ai.antigem.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import ai.antigem.theme.AntiGemShapes
import ai.antigem.theme.LocalPerformanceTier
import ai.antigem.theme.PerformanceTier
import ai.antigem.theme.isAppInDarkTheme
import com.kyant.backdrop.Backdrop

/**
 * Adaptive surface modifier driven by [LocalPerformanceTier].
 *
 * - On [PerformanceTier.HIGH]: applies [Modifier.liquidGlass] (hardware AGSL refraction on API 33+
 *   when a [Backdrop] is active, or subtle translucent frosted glass otherwise).
 * - On [PerformanceTier.LOW] / [PerformanceTier.BALANCED]: skips all blur/backdrop passes and
 *   renders a crisp, zero-overdraw tonal surface with a 1dp hairline border for smooth frame times
 *   on older or low-RAM devices.
 */
@Composable
fun Modifier.premiumSurface(
    shape: CornerBasedShape = AntiGemShapes.large,
    backdrop: Backdrop? = null,
    tintColor: Color? = null,
    clear: Boolean = false,
    elevated: Boolean = true
): Modifier {
    val tier = LocalPerformanceTier.current
    if (tier.supportsBlurAndBackdrop && GlassPreferences.enabled) {
        return this.liquidGlass(
            shape = shape,
            backdrop = backdrop,
            tintColor = tintColor,
            clear = clear,
            elevated = elevated
        )
    }
    val scheme = MaterialTheme.colorScheme
    val isDark = isAppInDarkTheme()
    val fill = tintColor ?: if (isDark && GlassPreferences.pureBlackMode) {
        Color(0xFF101014)
    } else if (elevated) {
        scheme.surfaceContainerHigh
    } else {
        scheme.surfaceContainer
    }
    val border = scheme.outlineVariant.copy(alpha = if (isDark) 0.32f else 0.42f)
    return this
        .clip(shape)
        .background(fill, shape)
        .border(1.dp, border, shape)
}

@Composable
fun PremiumSurface(
    modifier: Modifier = Modifier,
    shape: CornerBasedShape = AntiGemShapes.large,
    backdrop: Backdrop? = null,
    tintColor: Color? = null,
    clear: Boolean = false,
    elevated: Boolean = true,
    contentAlignment: Alignment = Alignment.TopStart,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier.premiumSurface(
            shape = shape,
            backdrop = backdrop,
            tintColor = tintColor,
            clear = clear,
            elevated = elevated
        ),
        contentAlignment = contentAlignment,
        content = content
    )
}
