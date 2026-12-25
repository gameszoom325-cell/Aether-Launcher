package app.aether.core.designsystem.theme

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

object AetherSpacing {
    val Xs = 4.dp
    val Sm = 8.dp
    val SmMd = 12.dp
    val Md = 16.dp
    val PageMargin = 20.dp
    val Lg = 24.dp
    val Xl = 32.dp
    val Section = 40.dp
}

object AetherSize {
    val IconTile = 44.dp
    val HomeIcon = 38.dp
    val IconGlyph = 20.dp
    val TouchTargetMin = 48.dp
    val SearchPillHeight = 52.dp
    val TopBarButton = 40.dp
    val NotificationDot = 7.dp
    val Hairline = 1.dp
}

object AetherMotion {
    const val STATE_CHANGE_MS = 100
    const val SURFACE_ENTER_MS = 220
    const val SURFACE_EXIT_MS = 150
    val StateChangeEasing = CubicBezierEasing(0.2f, 0f, 0f, 1f)
    val SurfaceEnterEasing = CubicBezierEasing(0.16f, 1f, 0.3f, 1f)
    val SurfaceExitEasing = CubicBezierEasing(0.4f, 0f, 1f, 1f)
}

val AetherShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(20.dp),
)
