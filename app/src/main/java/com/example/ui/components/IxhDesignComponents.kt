package com.example.ui.components

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.DrawableRes
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Assignment
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.addOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription as semanticsContentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.R
import com.example.data.local.WaNumberStatus
import com.example.notifications.IxhNotificationHelper
import com.example.ui.theme.IxhAlertYellowBg
import com.example.ui.theme.IxhAmber
import com.example.ui.theme.IxhAmberBg
import com.example.ui.theme.IxhAmberText
import com.example.ui.theme.IxhBlue
import com.example.ui.theme.IxhBlueBg
import com.example.ui.theme.IxhBlueText
import com.example.ui.theme.IxhBorder
import com.example.ui.theme.IxhCream
import com.example.ui.theme.IxhGlassBorder
import com.example.ui.theme.IxhGreen
import com.example.ui.theme.IxhGreenBg
import com.example.ui.theme.IxhGreenText
import com.example.ui.theme.IxhInk
import com.example.ui.theme.IxhPopCoral
import com.example.ui.theme.IxhPopCoralBg
import com.example.ui.theme.IxhPopCoralLight
import com.example.ui.theme.IxhPopLavender
import com.example.ui.theme.IxhPopLavenderBg
import com.example.ui.theme.IxhPopLavenderLight
import com.example.ui.theme.IxhPopMint
import com.example.ui.theme.IxhPopMintBg
import com.example.ui.theme.IxhPopMintLight
import com.example.ui.theme.IxhPopPink
import com.example.ui.theme.IxhPopPinkBg
import com.example.ui.theme.IxhPopPinkLight
import com.example.ui.theme.IxhPopSky
import com.example.ui.theme.IxhPopSkyBg
import com.example.ui.theme.IxhPopSkyLight
import com.example.ui.theme.IxhRed
import com.example.ui.theme.IxhRedBg
import com.example.ui.theme.IxhSurfaceMuted
import com.example.ui.theme.IxhTextSecondary
import com.example.ui.theme.IxhWaBubbleSent
import com.example.ui.theme.IxhWaChatBg
import com.example.ui.theme.IxhWaHeader
import com.example.ui.theme.IxhWhite
import com.example.ui.theme.IxhYellow
import com.example.ui.theme.IxhYellowLight
import com.example.ui.theme.IxhAdaptiveGlassLayer
import com.example.ui.theme.LocalIxhDesign
import com.example.ui.theme.LocalLayerBackdrop
import com.example.ui.theme.VisualThemeStyle
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Pemetaan 10 ekspresi final maskot Blob ke aset PNG 3D-Glossy di res/drawable.
 * Interaksi Password:
 * - PASSWORD_HIDE: Password tersembunyi -> mata Blob terbuka (blob_password_hide.png).
 * - PASSWORD_SHOW: Password terlihat -> Blob menutup mata (blob_password_show.png).
 */
enum class BlobExpression(@DrawableRes val drawableRes: Int, val contentDesc: String) {
    IDLE(R.drawable.blob_idle, "Maskot Blob Idle"),
    SMILE(R.drawable.blob_smile, "Maskot Blob Tersenyum"),
    SAD(R.drawable.blob_sad, "Maskot Blob Sedih"),
    BLINK(R.drawable.blob_blink, "Maskot Blob Berkedip"),
    FOCUS(R.drawable.blob_focus, "Maskot Blob Fokus"),
    SLEEP(R.drawable.blob_sleep, "Maskot Blob Tidur"),
    PASSWORD_SHOW(R.drawable.blob_password_show, "Maskot Blob Menutup Mata Saat Password Terlihat"),
    PASSWORD_HIDE(R.drawable.blob_password_hide, "Maskot Blob Membuka Mata Saat Password Tersembunyi"),
    THINKING(R.drawable.blob_thinking, "Maskot Blob Berpikir"),
    EXCITED(R.drawable.blob_excited, "Maskot Blob Gembira");

    companion object {
        // Alias kompatibilitas untuk layar lama sebelum pembaruan tahap berikutnya
        val IDLE_OPEN: BlobExpression get() = IDLE
        val LOOK_INPUT: BlobExpression get() = FOCUS
        val SLEEP_CLOSED: BlobExpression get() = PASSWORD_SHOW
        val SMILE_HAPPY: BlobExpression get() = SMILE
        val SAD_ERROR: BlobExpression get() = SAD
    }
}

/**
 * Single-pass 2D Directional Neubrutalism offset shadow modifier.
 * Optimized for 2 GB RAM devices by drawing directly on the Canvas without extra Box nodes.
 */
fun Modifier.neubrutalShadow(
    enabled: Boolean = true,
    cornerRadius: Dp,
    offsetY: Dp = 4.dp,
    offsetX: Dp = 2.8.dp,
    shadowColor: Color = IxhInk
): Modifier = if (!enabled) {
    this
} else {
    this.drawBehind {
        val radiusPx = cornerRadius.toPx()
        val dx = offsetX.toPx()
        val dy = offsetY.toPx()
        drawRoundRect(
            color = shadowColor,
            topLeft = Offset(dx, dy),
            size = Size(size.width, size.height),
            cornerRadius = CornerRadius(radiusPx, radiusPx)
        )
    }
}

/**
 * Unified Organic Cream Canvas Backdrop for every screen in IX-H HUB 1.0.
 * Draws layered flowing golden-cream waves with subtle charcoal contour lines
 * in a single lightweight Canvas pass.
 */
@Composable
fun Modifier.ixhOrganicScreenBackdrop(
    topWaveColor: Color = IxhYellowLight,
    bottomWaveColor: Color = IxhPopSkyBg
): Modifier {
    val design = LocalIxhDesign.current
    val bgCol = design.resolvedBackground
    val resolvedTopWave = if (design.darkMode) Color(0xFF3A3114) else topWaveColor
    val resolvedBottomWave = if (design.darkMode) IxhPopSky.copy(alpha = 0.16f) else bottomWaveColor
    val resolvedMidAccent = if (design.darkMode) IxhPopMint.copy(alpha = 0.14f) else IxhPopMintBg.copy(alpha = 0.72f)
    val contourCol = design.resolvedInk.copy(alpha = if (design.darkMode) 0.16f else 0.11f)

    return this
        .background(bgCol)
        .drawBehind {
            val w = size.width
            val h = size.height

            // Subtle neubrutalist grid dots in upper background
            val dotCol = design.resolvedInk.copy(alpha = if (design.darkMode) 0.08f else 0.055f)
            val gridStep = 24.dp.toPx()
            val dotR = 1.3.dp.toPx()
            var gx = gridStep
            while (gx < w) {
                var gy = gridStep
                while (gy < h * 0.28f) {
                    drawCircle(color = dotCol, radius = dotR, center = Offset(gx, gy))
                    gy += gridStep
                }
                gx += gridStep
            }

            // Upper right flowing organic yellow-cream lobe
            val topLobe = Path().apply {
                moveTo(w * 0.28f, 0f)
                cubicTo(
                    w * 0.42f, h * 0.08f,
                    w * 0.72f, h * 0.04f,
                    w, h * 0.17f
                )
                lineTo(w, 0f)
                close()
            }
            drawPath(topLobe, color = resolvedTopWave.copy(alpha = 0.72f))

            val topContour = Path().apply {
                moveTo(w * 0.28f, 0f)
                cubicTo(
                    w * 0.42f, h * 0.08f,
                    w * 0.72f, h * 0.04f,
                    w, h * 0.17f
                )
            }
            drawPath(
                path = topContour,
                color = contourCol,
                style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round)
            )

            // Mid-left colorful mint accent pocket
            val midPocket = Path().apply {
                moveTo(0f, h * 0.34f)
                cubicTo(
                    w * 0.22f, h * 0.39f,
                    w * 0.24f, h * 0.50f,
                    0f, h * 0.56f
                )
                close()
            }
            drawPath(midPocket, color = resolvedMidAccent)

            // Lower flowing sky-blue organic S-curve
            val bottomLobe = Path().apply {
                moveTo(0f, h * 0.87f)
                cubicTo(
                    w * 0.30f, h * 0.81f,
                    w * 0.66f, h * 0.94f,
                    w, h * 0.84f
                )
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }
            drawPath(bottomLobe, color = resolvedBottomWave.copy(alpha = if (design.darkMode) 0.55f else 0.72f))

            val bottomContour = Path().apply {
                moveTo(0f, h * 0.87f)
                cubicTo(
                    w * 0.30f, h * 0.81f,
                    w * 0.66f, h * 0.94f,
                    w, h * 0.84f
                )
            }
            drawPath(
                path = bottomContour,
                color = contourCol,
                style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round)
            )
        }
}

/**
 * Komponen Maskot Blob 3D-Glossy dengan animasi berbasis state (bukan infinite loop permanen),
 * ramah RAM 2 GB (transformasi via RenderNode graphicsLayer tanpa re-layout), dan otomatis
 * menghentikan seluruh animasi saat layar/aplikasi berada di background.
 */
@Composable
fun IxhBlobMascot(
    expression: BlobExpression = BlobExpression.IDLE,
    size: Dp = 76.dp,
    animateBounce: Boolean = false,
    animationTriggerKey: Int = 0,
    modifier: Modifier = Modifier
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    var isLifecycleResumed by remember {
        mutableStateOf(
            lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)
        )
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            isLifecycleResumed = when (event) {
                Lifecycle.Event.ON_RESUME -> true
                Lifecycle.Event.ON_PAUSE,
                Lifecycle.Event.ON_STOP,
                Lifecycle.Event.ON_DESTROY -> false
                else -> isLifecycleResumed
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    var displayedExpression by remember(expression) { mutableStateOf(expression) }

    val offsetX = remember { Animatable(0f) }
    val offsetY = remember { Animatable(0f) }
    val scaleX = remember { Animatable(1f) }
    val scaleY = remember { Animatable(1f) }
    val rotationZ = remember { Animatable(0f) }

    val density = LocalDensity.current
    val dpToPx = remember(density) { with(density) { 1.dp.toPx() } }

    LaunchedEffect(expression, animateBounce, animationTriggerKey, isLifecycleResumed) {
        displayedExpression = expression

        if (!isLifecycleResumed) {
            offsetX.snapTo(0f)
            offsetY.snapTo(0f)
            scaleX.snapTo(1f)
            scaleY.snapTo(1f)
            rotationZ.snapTo(0f)
            return@LaunchedEffect
        }

        coroutineScope {
            launch { offsetX.animateTo(0f, tween(140)) }
            launch { offsetY.animateTo(0f, tween(140)) }
            launch { scaleX.animateTo(1f, tween(140)) }
            launch { scaleY.animateTo(1f, tween(140)) }
            launch { rotationZ.animateTo(0f, tween(140)) }
        }

        when (expression) {
            BlobExpression.IDLE -> {
                repeat(3) { cycle ->
                    coroutineScope {
                        launch {
                            offsetY.animateTo(
                                targetValue = -3.5f * dpToPx,
                                animationSpec = tween(1050, easing = FastOutSlowInEasing)
                            )
                        }
                        launch {
                            scaleY.animateTo(
                                targetValue = 1.028f,
                                animationSpec = tween(1050, easing = FastOutSlowInEasing)
                            )
                        }
                        launch {
                            scaleX.animateTo(
                                targetValue = 0.985f,
                                animationSpec = tween(1050, easing = FastOutSlowInEasing)
                            )
                        }
                    }
                    if (cycle == 1) {
                        displayedExpression = BlobExpression.BLINK
                        scaleY.animateTo(0.97f, tween(65))
                        delay(75)
                        displayedExpression = BlobExpression.IDLE
                        scaleY.animateTo(1.015f, tween(70))
                    }
                    coroutineScope {
                        launch {
                            offsetY.animateTo(
                                targetValue = 0f,
                                animationSpec = tween(1100, easing = FastOutSlowInEasing)
                            )
                        }
                        launch {
                            scaleY.animateTo(
                                targetValue = 1f,
                                animationSpec = tween(1100, easing = FastOutSlowInEasing)
                            )
                        }
                        launch {
                            scaleX.animateTo(
                                targetValue = 1f,
                                animationSpec = tween(1100, easing = FastOutSlowInEasing)
                            )
                        }
                    }
                }
            }

            BlobExpression.BLINK -> {
                coroutineScope {
                    launch { scaleY.animateTo(0.955f, tween(75, easing = FastOutSlowInEasing)) }
                    launch { scaleX.animateTo(1.02f, tween(75, easing = FastOutSlowInEasing)) }
                }
                delay(70)
                coroutineScope {
                    launch { scaleY.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy)) }
                    launch { scaleX.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy)) }
                }
            }

            BlobExpression.SMILE -> {
                val hops = if (animateBounce) 2 else 1
                repeat(hops) {
                    coroutineScope {
                        launch { scaleX.animateTo(1.045f, tween(95)) }
                        launch { scaleY.animateTo(0.955f, tween(95)) }
                    }
                    coroutineScope {
                        launch {
                            offsetY.animateTo(
                                targetValue = -7.5f * dpToPx,
                                animationSpec = tween(190, easing = LinearOutSlowInEasing)
                            )
                        }
                        launch { scaleX.animateTo(0.975f, tween(190)) }
                        launch { scaleY.animateTo(1.04f, tween(190)) }
                        launch { rotationZ.animateTo(2.6f, tween(190)) }
                    }
                    coroutineScope {
                        launch {
                            offsetY.animateTo(
                                targetValue = 0f,
                                animationSpec = spring(
                                    dampingRatio = Spring.DampingRatioMediumBouncy,
                                    stiffness = Spring.StiffnessMediumLow
                                )
                            )
                        }
                        launch {
                            scaleX.animateTo(
                                targetValue = 1f,
                                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)
                            )
                        }
                        launch {
                            scaleY.animateTo(
                                targetValue = 1f,
                                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)
                            )
                        }
                        launch {
                            rotationZ.animateTo(0f, tween(240, easing = FastOutSlowInEasing))
                        }
                    }
                    if (hops > 1) delay(160)
                }
            }

            BlobExpression.SAD -> {
                coroutineScope {
                    launch {
                        offsetY.animateTo(
                            targetValue = 4.5f * dpToPx,
                            animationSpec = tween(420, easing = FastOutSlowInEasing)
                        )
                    }
                    launch {
                        scaleY.animateTo(
                            targetValue = 0.945f,
                            animationSpec = tween(420, easing = FastOutSlowInEasing)
                        )
                    }
                    launch {
                        scaleX.animateTo(
                            targetValue = 1.035f,
                            animationSpec = tween(420, easing = FastOutSlowInEasing)
                        )
                    }
                    launch {
                        rotationZ.animateTo(
                            targetValue = -4.2f,
                            animationSpec = tween(360, easing = FastOutSlowInEasing)
                        )
                    }
                }
                rotationZ.animateTo(-2.5f, tween(340, easing = FastOutSlowInEasing))
            }

            BlobExpression.FOCUS -> {
                coroutineScope {
                    launch { offsetY.animateTo(1.8f * dpToPx, tween(220)) }
                    launch { scaleX.animateTo(1.018f, tween(220)) }
                    launch { scaleY.animateTo(0.988f, tween(220)) }
                }
                offsetX.animateTo(-2.4f * dpToPx, tween(280, easing = FastOutSlowInEasing))
                offsetX.animateTo(2.4f * dpToPx, tween(360, easing = FastOutSlowInEasing))
                offsetX.animateTo(0f, tween(260, easing = FastOutSlowInEasing))
            }

            BlobExpression.SLEEP -> {
                rotationZ.animateTo(-2.0f, tween(400, easing = FastOutSlowInEasing))
                repeat(3) {
                    coroutineScope {
                        launch {
                            scaleY.animateTo(
                                targetValue = 1.025f,
                                animationSpec = tween(1500, easing = FastOutSlowInEasing)
                            )
                        }
                        launch {
                            scaleX.animateTo(
                                targetValue = 0.984f,
                                animationSpec = tween(1500, easing = FastOutSlowInEasing)
                            )
                        }
                        launch {
                            offsetY.animateTo(
                                targetValue = -1.2f * dpToPx,
                                animationSpec = tween(1500, easing = FastOutSlowInEasing)
                            )
                        }
                    }
                    coroutineScope {
                        launch {
                            scaleY.animateTo(
                                targetValue = 0.99f,
                                animationSpec = tween(1550, easing = FastOutSlowInEasing)
                            )
                        }
                        launch {
                            scaleX.animateTo(
                                targetValue = 1.01f,
                                animationSpec = tween(1550, easing = FastOutSlowInEasing)
                            )
                        }
                        launch {
                            offsetY.animateTo(
                                targetValue = 1.2f * dpToPx,
                                animationSpec = tween(1550, easing = FastOutSlowInEasing)
                            )
                        }
                    }
                }
                coroutineScope {
                    launch { scaleY.animateTo(1f, tween(500)) }
                    launch { scaleX.animateTo(1f, tween(500)) }
                    launch { offsetY.animateTo(0f, tween(500)) }
                }
            }

            BlobExpression.PASSWORD_SHOW -> {
                coroutineScope {
                    launch { scaleY.animateTo(0.955f, tween(110, easing = FastOutSlowInEasing)) }
                    launch { scaleX.animateTo(1.025f, tween(110, easing = FastOutSlowInEasing)) }
                    launch { offsetY.animateTo(2.0f * dpToPx, tween(110, easing = FastOutSlowInEasing)) }
                }
                coroutineScope {
                    launch {
                        scaleY.animateTo(
                            targetValue = 1f,
                            animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)
                        )
                    }
                    launch {
                        scaleX.animateTo(
                            targetValue = 1f,
                            animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)
                        )
                    }
                    launch {
                        offsetY.animateTo(
                            targetValue = 0f,
                            animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)
                        )
                    }
                }
            }

            BlobExpression.PASSWORD_HIDE -> {
                coroutineScope {
                    launch { scaleY.animateTo(1.032f, tween(115, easing = LinearOutSlowInEasing)) }
                    launch { scaleX.animateTo(0.98f, tween(115, easing = LinearOutSlowInEasing)) }
                    launch { offsetY.animateTo(-2.0f * dpToPx, tween(115, easing = LinearOutSlowInEasing)) }
                }
                coroutineScope {
                    launch {
                        scaleY.animateTo(
                            targetValue = 1f,
                            animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)
                        )
                    }
                    launch {
                        scaleX.animateTo(
                            targetValue = 1f,
                            animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)
                        )
                    }
                    launch {
                        offsetY.animateTo(
                            targetValue = 0f,
                            animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)
                        )
                    }
                }
            }

            BlobExpression.THINKING -> {
                coroutineScope {
                    launch { rotationZ.animateTo(-3.8f, tween(300, easing = FastOutSlowInEasing)) }
                    launch { offsetY.animateTo(-2.2f * dpToPx, tween(300, easing = FastOutSlowInEasing)) }
                }
                rotationZ.animateTo(3.6f, tween(380, easing = FastOutSlowInEasing))
                coroutineScope {
                    launch { rotationZ.animateTo(-1.8f, tween(320, easing = FastOutSlowInEasing)) }
                    launch { offsetY.animateTo(0f, tween(320, easing = FastOutSlowInEasing)) }
                }
            }

            BlobExpression.EXCITED -> {
                repeat(2) { idx ->
                    val jumpHeight = if (idx == 0) -11.5f * dpToPx else -7.0f * dpToPx
                    val tilt = if (idx == 0) -3.8f else 3.5f
                    coroutineScope {
                        launch { scaleX.animateTo(1.06f, tween(80)) }
                        launch { scaleY.animateTo(0.935f, tween(80)) }
                    }
                    coroutineScope {
                        launch {
                            offsetY.animateTo(
                                targetValue = jumpHeight,
                                animationSpec = tween(175, easing = LinearOutSlowInEasing)
                            )
                        }
                        launch { scaleX.animateTo(0.955f, tween(175)) }
                        launch { scaleY.animateTo(1.065f, tween(175)) }
                        launch { rotationZ.animateTo(tilt, tween(175)) }
                    }
                    coroutineScope {
                        launch {
                            offsetY.animateTo(
                                targetValue = 0f,
                                animationSpec = spring(
                                    dampingRatio = Spring.DampingRatioLowBouncy,
                                    stiffness = Spring.StiffnessMedium
                                )
                            )
                        }
                        launch {
                            scaleX.animateTo(
                                targetValue = 1f,
                                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)
                            )
                        }
                        launch {
                            scaleY.animateTo(
                                targetValue = 1f,
                                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)
                            )
                        }
                        launch {
                            rotationZ.animateTo(0f, tween(210, easing = FastOutSlowInEasing))
                        }
                    }
                }
            }
        }
    }

    Box(
        modifier = modifier
            .size(size)
            .drawBehind {
                val liftFactor = (-offsetY.value / (12f * dpToPx)).coerceIn(-0.35f, 1f)
                val shadowScale = 1f - (liftFactor * 0.22f)
                val shadowAlpha = (0.22f * (1f - liftFactor * 0.45f)).coerceIn(0.08f, 0.30f)
                val shadowW = this.size.width * 0.58f * shadowScale
                val shadowH = this.size.height * 0.095f * shadowScale
                drawOval(
                    color = IxhInk.copy(alpha = shadowAlpha),
                    topLeft = Offset(
                        x = (this.size.width - shadowW) / 2f,
                        y = this.size.height * 0.865f
                    ),
                    size = Size(shadowW, shadowH)
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Crossfade(
            targetState = displayedExpression,
            animationSpec = tween(durationMillis = 150, easing = FastOutSlowInEasing),
            label = "blob_expression_crossfade"
        ) { targetExp ->
            Image(
                painter = painterResource(id = targetExp.drawableRes),
                contentDescription = targetExp.contentDesc,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        translationX = offsetX.value
                        translationY = offsetY.value
                        this.scaleX = scaleX.value
                        this.scaleY = scaleY.value
                        this.rotationZ = rotationZ.value
                        transformOrigin = TransformOrigin(0.5f, 0.85f)
                    }
            )
        }
    }
}

/**
 * Permukaan kaca ringan (Simple Glass Fallback) untuk kartu, tombol, dan badge biasa.
 * Efek kaca berat (shader refraksi Kyant0 API 33+ / compatibility magnifier GraphicsLayer API 26–32)
 * dibatasi maksimal 1–2 elemen utama (mis. LiquidBottomTabs & pratinjau lensa) agar scrolling tetap halus.
 */
@Composable
fun Modifier.ixhLiquidGlassBackdropSurface(
    shape: Shape,
    surfaceColor: Color,
    blurDp: Dp = 16.dp,
    refractionHeightDp: Dp = 12.dp,
    refractionAmountDp: Dp = 24.dp
): Modifier {
    val design = LocalIxhDesign.current
    val resolvedGlassSurface = if (design.isGlass) {
        if (!design.glassEffectEnabled || design.lowRamSolidMode || design.isLowRamHardware) {
            surfaceColor.copy(alpha = 0.94f)
        } else {
            surfaceColor.copy(alpha = if (design.darkMode) 0.86f else 0.84f)
        }
    } else {
        surfaceColor
    }
    return this
        .clip(shape)
        .background(resolvedGlassSurface, shape)
        .then(
            if (design.isGlass) {
                Modifier.drawBehind {
                    drawLine(
                        color = Color.White.copy(alpha = if (design.darkMode) 0.16f else 0.55f),
                        start = Offset(0f, 1.dp.toPx()),
                        end = Offset(size.width, 1.dp.toPx()),
                        strokeWidth = 1.2.dp.toPx()
                    )
                }
            } else {
                Modifier
            }
        )
}

fun ixhTodayFullDateLabel(date: Date = Date()): String {
    val idLocale = Locale("id", "ID")
    val sdf = SimpleDateFormat("EEEE, dd MMMM yyyy", idLocale)
    sdf.timeZone = TimeZone.getTimeZone("Asia/Jakarta")
    return sdf.format(date).replaceFirstChar {
        if (it.isLowerCase()) it.titlecase(idLocale) else it.toString()
    }
}

fun formatWaStatusLabel(rawStatus: String): String {
    val clean = rawStatus.trim()
    if (clean.isEmpty()) return WaNumberStatus.BELUM_DICEK.label
    return WaNumberStatus.entries.firstOrNull { it.name.equals(clean, ignoreCase = true) }?.label ?: clean
}

fun formatIndonesianWaPhone(rawPhone: String): String {
    val trimmed = rawPhone.trim()
    if (trimmed.isBlank()) return ""
    val digits = trimmed.filter { it.isDigit() }
    val national = when {
        digits.startsWith("62") -> digits.drop(2)
        digits.startsWith("0") -> digits.drop(1)
        else -> digits
    }
    if (national.length < 8) return trimmed
    val p1 = national.take(3)
    val rest = national.drop(3)
    val p2 = rest.take(4)
    val p3 = rest.drop(4)
    return if (p3.isNotBlank()) "+62 $p1-$p2-$p3" else "+62 $p1-$p2"
}

fun formatBackupPathDisplay(rawPath: String): String {
    val trimmed = rawPath.trim()
    if (trimmed.isBlank()) return "files/backups/ixh_hub_latest_backup.json"
    val idx = trimmed.indexOf("files/")
    return if (idx >= 0) trimmed.substring(idx) else trimmed
}

@Composable
fun IxhDateHeaderBadge(
    modifier: Modifier = Modifier,
    dateText: String = remember { ixhTodayFullDateLabel() }
) {
    val design = LocalIxhDesign.current
    val shape = RoundedCornerShape(14.dp)
    val tintColor = if (design.isGlass && !design.lowRamSolidMode) {
        design.resolvedSurface
    } else {
        design.resolvedYellowSoft
    }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .ixhLiquidGlassBackdropSurface(
                shape = shape,
                surfaceColor = tintColor,
                blurDp = 14.dp,
                refractionHeightDp = 8.dp,
                refractionAmountDp = 18.dp
            )
            .border(if (design.isGlass) 1.2.dp else 2.dp, design.resolvedOutline, shape)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = Icons.Outlined.CalendarMonth,
            contentDescription = null,
            tint = design.resolvedInk,
            modifier = Modifier.size(16.dp)
        )
        Text(
            text = dateText,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.ExtraBold,
            color = design.resolvedInk,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun IxhCard(
    modifier: Modifier = Modifier,
    backgroundColor: Color = IxhWhite,
    borderColor: Color? = null,
    hasHardShadow: Boolean = false,
    leftStripeColor: Color? = null,
    onClick: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(14.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    val design = LocalIxhDesign.current
    val isGlass = design.isGlass
    val isDark = design.darkMode
    val shape = if (isGlass) {
        RoundedCornerShape(design.cardCornerRadius)
    } else if (hasHardShadow) {
        RoundedCornerShape(topStart = 18.dp, topEnd = 12.dp, bottomStart = 12.dp, bottomEnd = 20.dp)
    } else {
        RoundedCornerShape(topStart = 16.dp, topEnd = 11.dp, bottomStart = 11.dp, bottomEnd = 18.dp)
    }
    val resolvedBg = when {
        backgroundColor == IxhWhite -> design.resolvedSurface
        backgroundColor == IxhCream -> design.resolvedBackground
        backgroundColor == IxhSurfaceMuted -> design.resolvedSurfaceMuted
        backgroundColor == IxhYellowLight && isDark -> design.resolvedYellowSoft
        backgroundColor == IxhPopMintBg && isDark -> design.resolvedPopMintBg
        backgroundColor == IxhPopSkyBg && isDark -> design.resolvedPopSkyBg
        backgroundColor == IxhPopCoralBg && isDark -> design.resolvedPopCoralBg
        backgroundColor == IxhPopLavenderBg && isDark -> design.resolvedPopLavenderBg
        backgroundColor == IxhPopPinkBg && isDark -> design.resolvedPopPinkBg
        backgroundColor == IxhGreenBg && isDark -> design.resolvedSuccessBg
        backgroundColor == IxhRedBg && isDark -> design.resolvedErrorBg
        backgroundColor == IxhBlueBg && isDark -> design.resolvedInfoBg
        backgroundColor == IxhAmberBg && isDark -> design.resolvedWarningBg
        isGlass && !design.lowRamSolidMode -> backgroundColor.copy(alpha = 0.78f)
        else -> backgroundColor
    }
    val resolvedBorderColor = when {
        borderColor == null -> design.resolvedOutline
        borderColor == IxhInk -> design.resolvedOutline
        else -> borderColor
    }
    val borderWidth = when {
        isGlass -> 1.3.dp
        hasHardShadow -> 2.8.dp
        else -> 2.3.dp
    }
    val shadowOffset = if (hasHardShadow) 5.2.dp else 3.6.dp
    val shadowOffsetX = if (hasHardShadow) 4.dp else 2.6.dp
    val shadowCol = if (borderColor == null || borderColor == IxhInk) design.resolvedShadowColor else resolvedBorderColor

    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressOffset by animateDpAsState(
        targetValue = if (onClick != null && isPressed && !isGlass) 2.5.dp else 0.dp,
        animationSpec = tween(80),
        label = "card_press_offset"
    )

    val clickMod = if (onClick != null) {
        Modifier.clickable(
            interactionSource = interactionSource,
            indication = null,
            onClick = onClick
        )
    } else {
        Modifier
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .then(modifier)
            .offset(x = pressOffset * 0.7f, y = pressOffset)
            .neubrutalShadow(
                enabled = !isGlass,
                cornerRadius = if (isGlass) design.cardCornerRadius else 18.dp,
                offsetY = (shadowOffset - pressOffset).coerceAtLeast(1.dp),
                offsetX = (shadowOffsetX - pressOffset * 0.7f).coerceAtLeast(1.dp),
                shadowColor = shadowCol
            )
            .ixhLiquidGlassBackdropSurface(
                shape = shape,
                surfaceColor = resolvedBg,
                blurDp = 16.dp,
                refractionHeightDp = 10.dp,
                refractionAmountDp = 22.dp
            )
            .drawBehind {
                val w = size.width
                val h = size.height
                val outlinePath = Path().apply {
                    addOutline(shape.createOutline(size, layoutDirection, this@drawBehind))
                }
                clipPath(outlinePath) {
                    if (backgroundColor == IxhYellow || backgroundColor == IxhYellowLight) {
                        val wave = Path().apply {
                            moveTo(w * 0.56f, h)
                            cubicTo(
                                w * 0.68f, h * 0.72f,
                                w * 0.85f, h * 0.60f,
                                w, h * 0.42f
                            )
                            lineTo(w, h)
                            close()
                        }
                        drawPath(
                            path = wave,
                            color = if (backgroundColor == IxhYellow) {
                                Color(0xFFFFE066).copy(alpha = 0.72f)
                            } else {
                                IxhYellow.copy(alpha = if (isDark) 0.14f else 0.30f)
                            }
                        )
                        val contour = Path().apply {
                            moveTo(w * 0.56f, h)
                            cubicTo(w * 0.68f, h * 0.72f, w * 0.85f, h * 0.60f, w, h * 0.42f)
                        }
                        drawPath(
                            path = contour,
                            color = design.resolvedInk.copy(alpha = 0.14f),
                            style = Stroke(width = 1.4.dp.toPx(), cap = StrokeCap.Round)
                        )
                    } else if (backgroundColor == IxhWhite) {
                        val cornerWave = Path().apply {
                            moveTo(w * 0.74f, h)
                            cubicTo(w * 0.84f, h * 0.80f, w * 0.92f, h * 0.72f, w, h * 0.58f)
                            lineTo(w, h)
                            close()
                        }
                        drawPath(
                            cornerWave,
                            color = if (isDark) IxhYellow.copy(alpha = 0.08f) else IxhYellowLight.copy(alpha = 0.44f)
                        )
                    } else if (
                        backgroundColor == IxhPopMintBg ||
                        backgroundColor == IxhPopSkyBg ||
                        backgroundColor == IxhPopCoralBg ||
                        backgroundColor == IxhPopLavenderBg ||
                        backgroundColor == IxhPopPinkBg
                    ) {
                        val popWaveCol = when (backgroundColor) {
                            IxhPopMintBg -> IxhPopMint
                            IxhPopSkyBg -> IxhPopSky
                            IxhPopCoralBg -> IxhPopCoral
                            IxhPopLavenderBg -> IxhPopLavender
                            else -> IxhPopPink
                        }
                        val cornerWave = Path().apply {
                            moveTo(w * 0.68f, h)
                            cubicTo(w * 0.80f, h * 0.74f, w * 0.90f, h * 0.66f, w, h * 0.48f)
                            lineTo(w, h)
                            close()
                        }
                        drawPath(cornerWave, color = popWaveCol.copy(alpha = if (isDark) 0.18f else 0.34f))
                    }

                    if (leftStripeColor != null) {
                        val stripeW = 9.dp.toPx()
                        drawRect(
                            color = leftStripeColor,
                            topLeft = Offset.Zero,
                            size = Size(stripeW, h)
                        )
                        drawLine(
                            color = resolvedBorderColor,
                            start = Offset(stripeW, 0f),
                            end = Offset(stripeW, h),
                            strokeWidth = 2.dp.toPx()
                        )
                    }
                }
            }
            .border(borderWidth, resolvedBorderColor, shape)
            .then(clickMod)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = if (leftStripeColor != null) 9.dp else 0.dp)
                .padding(contentPadding),
            content = content
        )
    }
}

@Composable
fun IxhPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    containerColor: Color = IxhYellow,
    testTag: String? = null
) {
    val design = LocalIxhDesign.current
    val isGlass = design.isGlass
    val shape = if (isGlass) {
        RoundedCornerShape(design.buttonCornerRadius)
    } else {
        RoundedCornerShape(topStart = 16.dp, topEnd = 11.dp, bottomStart = 11.dp, bottomEnd = 18.dp)
    }
    val bgColor = when {
        !enabled -> design.resolvedSurfaceMuted
        isGlass && !design.lowRamSolidMode -> containerColor.copy(alpha = if (design.darkMode) 0.76f else 0.82f)
        else -> containerColor
    }
    val textColor = if (enabled) IxhInk else design.resolvedTextSecondary
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressOffset by animateDpAsState(
        targetValue = if (enabled && isPressed && !isGlass) 2.8.dp else 0.dp,
        animationSpec = tween(75),
        label = "primary_btn_press"
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 50.dp)
            .let { if (testTag != null) it.testTag(testTag) else it }
            .offset(x = pressOffset * 0.7f, y = pressOffset)
            .neubrutalShadow(
                enabled = !isGlass && enabled,
                cornerRadius = 15.dp,
                offsetY = (4.8.dp - pressOffset).coerceAtLeast(1.dp),
                offsetX = (3.6.dp - pressOffset * 0.7f).coerceAtLeast(1.dp),
                shadowColor = design.resolvedShadowColor
            )
            .ixhLiquidGlassBackdropSurface(
                shape = shape,
                surfaceColor = bgColor,
                blurDp = 14.dp,
                refractionHeightDp = 10.dp,
                refractionAmountDp = 20.dp
            )
            .drawBehind {
                if (enabled) {
                    val w = size.width
                    val h = size.height
                    val highlightWave = Path().apply {
                        moveTo(0f, 0f)
                        lineTo(w * 0.42f, 0f)
                        cubicTo(w * 0.32f, h * 0.45f, w * 0.14f, h * 0.65f, 0f, h * 0.82f)
                        close()
                    }
                    drawPath(highlightWave, color = Color(0xFFFFDE6A).copy(alpha = 0.62f))
                }
            }
            .border(
                width = if (isGlass) 1.2.dp else 2.6.dp,
                color = when {
                    !enabled -> design.resolvedTextSecondary.copy(alpha = 0.4f)
                    isGlass -> design.resolvedOutline
                    else -> design.resolvedOutline
                },
                shape = shape
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick
            )
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = textColor,
                modifier = Modifier.size(19.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = textColor,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 13.sp,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun IxhSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    isDanger: Boolean = false,
    enabled: Boolean = true,
    testTag: String? = null
) {
    val design = LocalIxhDesign.current
    val isGlass = design.isGlass
    val shape = if (isGlass) {
        RoundedCornerShape(design.buttonCornerRadius)
    } else {
        RoundedCornerShape(topStart = 18.dp, topEnd = 12.dp, bottomStart = 12.dp, bottomEnd = 20.dp)
    }
    val strokeColor = when {
        !enabled -> design.resolvedTextSecondary.copy(alpha = 0.45f)
        isDanger -> IxhRed
        isGlass -> design.resolvedOutline
        else -> design.resolvedOutline
    }
    val bgColor = when {
        !enabled -> design.resolvedSurfaceMuted
        isDanger && isGlass && !design.lowRamSolidMode -> design.resolvedErrorBg.copy(alpha = 0.80f)
        isDanger -> design.resolvedErrorBg
        else -> design.resolvedSurface
    }
    val contentColor = when {
        !enabled -> design.resolvedTextSecondary
        isDanger -> if (design.darkMode) design.resolvedErrorText else IxhRed
        else -> design.resolvedInk
    }
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressOffset by animateDpAsState(
        targetValue = if (enabled && isPressed && !isGlass) 1.8.dp else 0.dp,
        animationSpec = tween(75),
        label = "sec_btn_press"
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .let { if (testTag != null) it.testTag(testTag) else it }
            .offset(x = pressOffset * 0.7f, y = pressOffset)
            .neubrutalShadow(
                enabled = !isGlass && enabled,
                cornerRadius = 16.dp,
                offsetY = (3.4.dp - pressOffset).coerceAtLeast(1.dp),
                offsetX = (2.4.dp - pressOffset * 0.7f).coerceAtLeast(1.dp),
                shadowColor = if (isDanger) IxhRed else design.resolvedShadowColor
            )
            .ixhLiquidGlassBackdropSurface(
                shape = shape,
                surfaceColor = bgColor,
                blurDp = 14.dp,
                refractionHeightDp = 9.dp,
                refractionAmountDp = 18.dp
            )
            .border(if (isGlass) 1.3.dp else 2.3.dp, strokeColor, shape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick
            )
            .padding(horizontal = 14.dp, vertical = 9.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = contentColor,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 12.5.sp,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

enum class ChipTone {
    GREEN, YELLOW, BLUE, RED, NEUTRAL, OUTLINE_YELLOW
}

@Composable
fun IxhStatusChip(
    text: String,
    tone: ChipTone = ChipTone.NEUTRAL,
    modifier: Modifier = Modifier
) {
    val design = LocalIxhDesign.current
    val isGlass = design.isGlass
    val (bg, fg, borderCol) = when (tone) {
        ChipTone.GREEN -> if (design.darkMode) {
            Triple(design.resolvedSuccessBg, design.resolvedSuccessText, design.resolvedOutline)
        } else {
            Triple(IxhPopMintBg, IxhInk, design.resolvedOutline)
        }
        ChipTone.YELLOW -> Triple(IxhYellow, IxhInk, design.resolvedOutline)
        ChipTone.BLUE -> if (design.darkMode) {
            Triple(design.resolvedInfoBg, design.resolvedInfoText, design.resolvedOutline)
        } else {
            Triple(IxhPopSkyBg, IxhInk, design.resolvedOutline)
        }
        ChipTone.RED -> if (design.darkMode) {
            Triple(design.resolvedErrorBg, design.resolvedErrorText, design.resolvedOutline)
        } else {
            Triple(IxhPopCoralBg, IxhInk, design.resolvedOutline)
        }
        ChipTone.NEUTRAL -> Triple(design.resolvedSurfaceMuted, design.resolvedInk, design.resolvedOutline)
        ChipTone.OUTLINE_YELLOW -> Triple(IxhYellow, IxhInk, design.resolvedOutline)
    }
    val shape = RoundedCornerShape(topStart = 11.dp, topEnd = 7.dp, bottomStart = 7.dp, bottomEnd = 12.dp)
    Box(
        modifier = modifier
            .neubrutalShadow(
                enabled = !isGlass,
                cornerRadius = 10.dp,
                offsetY = 2.4.dp,
                offsetX = 1.8.dp,
                shadowColor = design.resolvedShadowColor
            )
            .clip(shape)
            .background(bg, shape)
            .border(if (isGlass) 1.2.dp else 2.dp, borderCol, shape)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontSize = 10.5.sp,
            fontWeight = FontWeight.ExtraBold,
            color = fg,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun IxhCircleIcon(
    icon: ImageVector,
    modifier: Modifier = Modifier,
    bgColor: Color = IxhYellowLight,
    iconTint: Color = IxhInk,
    hasBorder: Boolean = true,
    size: Dp = 38.dp
) {
    val design = LocalIxhDesign.current
    val isDark = design.darkMode
    val resolvedBg = when {
        bgColor == IxhYellowLight && isDark -> design.resolvedYellowSoft
        bgColor == IxhGreenBg && isDark -> design.resolvedSuccessBg
        bgColor == IxhRedBg && isDark -> design.resolvedErrorBg
        bgColor == IxhBlueBg && isDark -> design.resolvedInfoBg
        bgColor == IxhWhite -> design.resolvedSurface
        else -> bgColor
    }
    val resolvedTint = if (iconTint == IxhInk && isDark && bgColor != IxhYellow) design.resolvedInk else iconTint
    val podShape = RoundedCornerShape(topStart = size * 0.42f, topEnd = size * 0.28f, bottomStart = size * 0.28f, bottomEnd = size * 0.46f)
    Box(
        modifier = modifier
            .size(size)
            .neubrutalShadow(
                enabled = hasBorder && !design.isGlass,
                cornerRadius = size * 0.35f,
                offsetY = 2.2.dp,
                offsetX = 1.8.dp,
                shadowColor = design.resolvedShadowColor
            )
            .clip(podShape)
            .background(resolvedBg, podShape)
            .border(if (hasBorder) 2.dp else 1.5.dp, design.resolvedOutline, podShape),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = resolvedTint,
            modifier = Modifier.size(size * 0.52f)
        )
    }
}

@Composable
fun IxhAlertBanner(
    text: String,
    tone: ChipTone = ChipTone.BLUE,
    title: String? = null,
    icon: ImageVector = Icons.Outlined.Info,
    actionText: String? = null,
    actionTestTag: String? = null,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val design = LocalIxhDesign.current
    val (bg, accentCol, textCol) = when (tone) {
        ChipTone.RED -> Triple(design.resolvedErrorBg, IxhRed, design.resolvedErrorText)
        ChipTone.YELLOW -> Triple(design.resolvedYellowSoft, IxhYellow, design.resolvedInk)
        ChipTone.GREEN -> Triple(design.resolvedSuccessBg, IxhGreen, design.resolvedSuccessText)
        else -> Triple(design.resolvedInfoBg, IxhBlue, design.resolvedInfoText)
    }
    val shape = RoundedCornerShape(topStart = 20.dp, topEnd = 12.dp, bottomStart = 12.dp, bottomEnd = 22.dp)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .neubrutalShadow(
                enabled = !design.isGlass,
                cornerRadius = 16.dp,
                offsetY = 3.dp,
                offsetX = 2.2.dp,
                shadowColor = design.resolvedShadowColor
            )
            .clip(shape)
            .background(bg, shape)
            .drawBehind {
                val w = size.width
                val h = size.height
                val leftWave = Path().apply {
                    moveTo(0f, 0f)
                    lineTo(w * 0.16f, 0f)
                    cubicTo(w * 0.12f, h * 0.45f, w * 0.20f, h * 0.75f, w * 0.08f, h)
                    lineTo(0f, h)
                    close()
                }
                drawPath(leftWave, color = accentCol.copy(alpha = 0.28f))
            }
            .border(if (design.isGlass) 1.3.dp else 2.2.dp, design.resolvedOutline, shape)
            .then(if (onClick != null && actionText == null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 13.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(if (tone == ChipTone.YELLOW) IxhYellow else design.resolvedSurface)
                .border(1.8.dp, design.resolvedOutline, RoundedCornerShape(10.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = when {
                    tone == ChipTone.RED -> IxhRed
                    tone == ChipTone.YELLOW -> IxhInk
                    else -> design.resolvedInk
                },
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(modifier = Modifier.width(11.dp))
        Column(modifier = Modifier.weight(1f)) {
            if (title != null) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (tone == ChipTone.RED) textCol else design.resolvedInk,
                    fontWeight = FontWeight.ExtraBold
                )
                Spacer(modifier = Modifier.height(1.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.bodySmall,
                color = design.resolvedInk,
                fontWeight = FontWeight.Medium
            )
            if (actionText != null && onClick != null) {
                Spacer(modifier = Modifier.height(8.dp))
                val ctaShape = RoundedCornerShape(12.dp)
                Box(
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .let { if (actionTestTag != null) it.testTag(actionTestTag) else it }
                        .clip(ctaShape)
                        .background(IxhYellow, ctaShape)
                        .border(if (design.isGlass) 1.2.dp else 2.dp, design.resolvedOutline, ctaShape)
                        .clickable(role = Role.Button, onClick = onClick)
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = actionText,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = IxhInk,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun IxhNeubrutalToggle(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    enabled: Boolean = true,
    modifier: Modifier = Modifier
) {
    val design = LocalIxhDesign.current
    val isGlass = design.isGlass
    val shape = RoundedCornerShape(13.dp)
    val trackColor by animateColorAsState(
        targetValue = if (checked) IxhYellow else design.resolvedSurfaceMuted,
        animationSpec = tween(160),
        label = "toggle_track_color"
    )
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 22.dp else 0.dp,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "toggle_thumb_offset"
    )
    Box(
        modifier = modifier
            .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
            .alpha(if (enabled) 1f else 0.5f)
            .toggleable(
                value = checked,
                enabled = enabled,
                role = Role.Switch,
                onValueChange = onCheckedChange
            ),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .width(48.dp)
                .height(26.dp)
                .neubrutalShadow(
                    enabled = !isGlass,
                    cornerRadius = 13.dp,
                    offsetY = 2.dp,
                    offsetX = 1.5.dp,
                    shadowColor = design.resolvedShadowColor
                )
                .clip(shape)
                .background(trackColor, shape)
                .border(if (isGlass) 1.4.dp else 2.2.dp, design.resolvedOutline, shape)
                .padding(horizontal = 3.5.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Box(
                modifier = Modifier
                    .offset(x = thumbOffset)
                    .size(16.dp)
                    .clip(CircleShape)
                    .background(if (checked) IxhInk else design.resolvedSurface, CircleShape)
                    .border(1.5.dp, IxhInk, CircleShape)
            )
        }
    }
}

@Composable
fun IxhSegmentedTabs(
    tabs: List<String>,
    selectedIndex: Int,
    onTabSelected: (Int) -> Unit,
    badgeMap: Map<Int, Int> = emptyMap(),
    modifier: Modifier = Modifier,
    activeColor: Color = IxhYellow
) {
    val design = LocalIxhDesign.current
    val isGlass = design.isGlass
    val dockShape = RoundedCornerShape(topStart = 16.dp, topEnd = 11.dp, bottomStart = 11.dp, bottomEnd = 18.dp)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .neubrutalShadow(
                enabled = !isGlass,
                cornerRadius = 15.dp,
                offsetY = 3.6.dp,
                offsetX = 2.8.dp,
                shadowColor = design.resolvedShadowColor
            )
            .clip(dockShape)
            .background(design.resolvedSurface, dockShape)
            .border(if (isGlass) 1.3.dp else 2.4.dp, design.resolvedOutline, dockShape)
            .padding(5.dp),
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        tabs.forEachIndexed { idx, label ->
            val isSelected = idx == selectedIndex
            val itemShape = RoundedCornerShape(topStart = 12.dp, topEnd = 8.dp, bottomStart = 8.dp, bottomEnd = 13.dp)
            Row(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .then(
                        if (isSelected && !isGlass) {
                            Modifier.neubrutalShadow(
                                enabled = true,
                                cornerRadius = 10.dp,
                                offsetY = 2.dp,
                                offsetX = 1.6.dp,
                                shadowColor = design.resolvedShadowColor
                            )
                        } else Modifier
                    )
                    .clip(itemShape)
                    .background(if (isSelected) activeColor else Color.Transparent)
                    .then(
                        if (isSelected) Modifier.border(if (isGlass) 1.2.dp else 2.2.dp, IxhInk, itemShape)
                        else Modifier
                    )
                    .clickable(role = Role.Tab) { onTabSelected(idx) }
                    .padding(horizontal = 6.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Bold,
                    color = if (isSelected) IxhInk else design.resolvedInk,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                val badgeCount = badgeMap[idx] ?: 0
                if (badgeCount > 0) {
                    Spacer(modifier = Modifier.width(6.dp))
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (isSelected) IxhInk else IxhRed)
                            .border(1.2.dp, IxhInk, CircleShape)
                            .padding(horizontal = 6.dp, vertical = 1.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = badgeCount.toString(),
                            color = if (isSelected) IxhYellow else Color.White,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun IxhWaBubblePreview(
    senderTitle: String = "IX-H Hub",
    messageBody: String,
    timeLabel: String = "08.10",
    outgoingReply: String? = null,
    modifier: Modifier = Modifier
) {
    val design = LocalIxhDesign.current
    val outerShape = RoundedCornerShape(topStart = 18.dp, topEnd = 12.dp, bottomStart = 12.dp, bottomEnd = 20.dp)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .neubrutalShadow(
                enabled = !design.isGlass,
                cornerRadius = 16.dp,
                offsetY = 3.dp,
                offsetX = 2.dp,
                shadowColor = design.resolvedShadowColor
            )
            .clip(outerShape)
            .background(if (design.darkMode) Color(0xFF1F2623) else IxhWaChatBg, outerShape)
            .border(2.dp, design.resolvedOutline, outerShape)
            .padding(11.dp)
    ) {
        val bubbleShape = RoundedCornerShape(topStart = 4.dp, topEnd = 14.dp, bottomEnd = 14.dp, bottomStart = 14.dp)
        Column(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .clip(bubbleShape)
                .background(design.resolvedSurface, bubbleShape)
                .border(1.8.dp, design.resolvedOutline, bubbleShape)
                .padding(10.dp)
        ) {
            Text(
                text = senderTitle,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.ExtraBold,
                color = if (design.darkMode) Color(0xFF5EEAD4) else IxhWaHeader
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = messageBody,
                style = MaterialTheme.typography.bodySmall,
                color = design.resolvedInk,
                fontWeight = FontWeight.Medium,
                lineHeight = 16.sp
            )
            Text(
                text = timeLabel,
                style = MaterialTheme.typography.labelSmall,
                color = design.resolvedTextSecondary,
                modifier = Modifier.align(Alignment.End)
            )
        }
        if (outgoingReply != null) {
            Spacer(modifier = Modifier.height(8.dp))
            val replyShape = RoundedCornerShape(topStart = 14.dp, topEnd = 4.dp, bottomEnd = 14.dp, bottomStart = 14.dp)
            Column(
                modifier = Modifier
                    .align(Alignment.End)
                    .clip(replyShape)
                    .background(if (design.darkMode) Color(0xFF164A37) else IxhWaBubbleSent, replyShape)
                    .border(1.8.dp, design.resolvedOutline, replyShape)
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Text(
                    text = outgoingReply,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                    color = design.resolvedInk
                )
                Text(
                    text = "$timeLabel ✓✓",
                    style = MaterialTheme.typography.labelSmall,
                    color = design.resolvedTextSecondary,
                    modifier = Modifier.align(Alignment.End)
                )
            }
        }
    }
}

@Composable
fun IxhDonutChart(
    centerValueText: String,
    centerSubText: String,
    segments: List<Pair<Float, Color>>,
    size: Dp = 104.dp,
    modifier: Modifier = Modifier
) {
    val design = LocalIxhDesign.current
    val ringColor = design.resolvedOutline
    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.matchParentSize().padding(8.dp)) {
            val total = segments.sumOf { it.first.toDouble() }.toFloat().coerceAtLeast(1f)
            var startAngle = -90f
            val outerBorderStroke = Stroke(width = 16.dp.toPx(), cap = StrokeCap.Butt)
            val fillStroke = Stroke(width = 12.dp.toPx(), cap = StrokeCap.Butt)
            drawArc(
                color = ringColor,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                style = outerBorderStroke
            )
            segments.forEach { (value, color) ->
                val sweep = (value / total) * 360f
                if (sweep > 0f) {
                    drawArc(
                        color = color,
                        startAngle = startAngle,
                        sweepAngle = (sweep - 3f).coerceAtLeast(1f),
                        useCenter = false,
                        style = fillStroke
                    )
                    startAngle += sweep
                }
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = centerValueText,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = design.resolvedInk
            )
            Text(
                text = centerSubText.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.ExtraBold,
                color = design.resolvedInk,
                fontSize = 9.sp
            )
        }
    }
}

fun formatRupiah(amount: Int): String {
    val isNeg = amount < 0
    val absVal = kotlin.math.abs(amount)
    val formatted = absVal.toString().reversed().chunked(3).joinToString(".").reversed()
    return if (isNeg) "-Rp$formatted" else "Rp$formatted"
}

typealias BlobMascotState = BlobExpression

@Composable
fun IxhEmptyStateCard(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    expression: BlobExpression = BlobExpression.IDLE,
    mascotState: BlobExpression = expression,
    actionText: String? = null,
    onActionClick: (() -> Unit)? = null,
    actionTestTag: String? = null,
    testTag: String? = null
) {
    val design = LocalIxhDesign.current
    val isDark = design.darkMode
    val emptyShape = if (design.isGlass) {
        RoundedCornerShape(design.cardCornerRadius)
    } else {
        RoundedCornerShape(topStart = 26.dp, topEnd = 16.dp, bottomStart = 16.dp, bottomEnd = 30.dp)
    }
    Box(
        modifier = modifier
            .fillMaxWidth()
            .let { if (testTag != null) it.testTag(testTag) else it }
            .neubrutalShadow(
                enabled = !design.isGlass,
                cornerRadius = 22.dp,
                offsetY = 4.5.dp,
                offsetX = 3.dp,
                shadowColor = design.resolvedShadowColor
            )
            .clip(emptyShape)
            .background(design.resolvedSurface, emptyShape)
            .drawBehind {
                val w = size.width
                val h = size.height
                val topWave = Path().apply {
                    moveTo(0f, 0f)
                    lineTo(w * 0.45f, 0f)
                    cubicTo(w * 0.34f, h * 0.18f, w * 0.15f, h * 0.24f, 0f, h * 0.36f)
                    close()
                }
                drawPath(topWave, color = design.resolvedYellowSoft.copy(alpha = 0.85f))

                val bottomWave = Path().apply {
                    moveTo(w * 0.52f, h)
                    cubicTo(w * 0.68f, h * 0.82f, w * 0.85f, h * 0.76f, w, h * 0.62f)
                    lineTo(w, h)
                    close()
                }
                drawPath(bottomWave, color = IxhYellow.copy(alpha = if (isDark) 0.18f else 0.32f))
            }
            .border(if (design.isGlass) 1.3.dp else 2.4.dp, design.resolvedOutline, emptyShape)
            .padding(horizontal = 18.dp, vertical = 18.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(92.dp)
                    .neubrutalShadow(
                        enabled = !design.isGlass,
                        cornerRadius = 24.dp,
                        offsetY = 3.dp,
                        offsetX = 2.dp,
                        shadowColor = design.resolvedShadowColor
                    )
                    .clip(RoundedCornerShape(topStart = 26.dp, topEnd = 18.dp, bottomStart = 18.dp, bottomEnd = 28.dp))
                    .background(design.resolvedYellowSoft)
                    .border(2.2.dp, design.resolvedOutline, RoundedCornerShape(topStart = 26.dp, topEnd = 18.dp, bottomStart = 18.dp, bottomEnd = 28.dp)),
                contentAlignment = Alignment.Center
            ) {
                IxhBlobMascot(
                    expression = mascotState,
                    size = 72.dp
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = design.resolvedInk,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = design.resolvedTextSecondary,
                fontWeight = FontWeight.Medium,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
            if (actionText != null && onActionClick != null) {
                Spacer(modifier = Modifier.height(14.dp))
                IxhPrimaryButton(
                    text = actionText,
                    onClick = onActionClick,
                    testTag = actionTestTag ?: testTag?.let { "${it}_action" }
                )
            }
        }
    }
}

@Composable
fun IxhTopBrandHeader(
    roleLabel: String,
    unreadNotificationCount: Int,
    onNotificationsClick: () -> Unit,
    onProfileClick: () -> Unit,
    onRoleBadgeClick: () -> Unit,
    modifier: Modifier = Modifier,
    onSearchClick: (() -> Unit)? = null
) {
    val design = LocalIxhDesign.current
    val isGlass = design.isGlass
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .padding(end = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IxhBlobMascotSlot(
                slotStyle = IxhBlobSlotStyle.APP_BADGE_3D,
                size = 38.dp
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "IX-H HUB",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = design.resolvedInk,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Box(
                        modifier = Modifier
                            .neubrutalShadow(
                                enabled = !isGlass,
                                cornerRadius = 7.dp,
                                offsetY = 2.dp,
                                offsetX = 1.5.dp,
                                shadowColor = design.resolvedShadowColor
                            )
                            .clip(RoundedCornerShape(7.dp))
                            .background(IxhYellow)
                            .border(1.8.dp, design.resolvedOutline, RoundedCornerShape(7.dp))
                            .padding(horizontal = 6.dp, vertical = 1.dp)
                    ) {
                        Text(
                            text = "1.0",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = IxhInk
                        )
                    }
                }
                Text(
                    text = "Kelas IX-H • Spensari",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = design.resolvedTextSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            val rolePillBg = when (roleLabel.uppercase()) {
                "ADMIN" -> IxhPopCoral
                "PENGURUS" -> IxhPopMint
                "SISWA" -> IxhPopSky
                else -> IxhYellow
            }
            val rolePillShape = RoundedCornerShape(topStart = 12.dp, topEnd = 8.dp, bottomStart = 8.dp, bottomEnd = 13.dp)
            Box(
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .clickable(role = Role.Button, onClick = onRoleBadgeClick)
                    .testTag("role_badge_button"),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .neubrutalShadow(
                            enabled = !isGlass,
                            cornerRadius = 11.dp,
                            offsetY = 2.8.dp,
                            offsetX = 2.dp,
                            shadowColor = design.resolvedShadowColor
                        )
                        .clip(rolePillShape)
                        .background(rolePillBg, rolePillShape)
                        .border(if (isGlass) 1.2.dp else 2.2.dp, design.resolvedOutline, rolePillShape)
                        .padding(horizontal = 9.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = roleLabel,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = IxhInk,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (onSearchClick != null) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clickable(role = Role.Button, onClick = onSearchClick)
                        .testTag("header_search_button"),
                    contentAlignment = Alignment.Center
                ) {
                    val btnShape = RoundedCornerShape(topStart = 12.dp, topEnd = 9.dp, bottomStart = 9.dp, bottomEnd = 14.dp)
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .neubrutalShadow(
                                enabled = !isGlass,
                                cornerRadius = 11.dp,
                                offsetY = 2.8.dp,
                                offsetX = 2.dp,
                                shadowColor = design.resolvedShadowColor
                            )
                            .clip(btnShape)
                            .background(design.resolvedPopSkyBg, btnShape)
                            .border(if (isGlass) 1.2.dp else 2.2.dp, design.resolvedOutline, btnShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Search,
                            contentDescription = "Cari",
                            tint = design.resolvedInk,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clickable(role = Role.Button, onClick = onNotificationsClick)
                    .semantics { semanticsContentDescription = "Notifikasi ($unreadNotificationCount belum dibaca)" }
                    .testTag("header_notifications_button"),
                contentAlignment = Alignment.Center
            ) {
                val notifShape = RoundedCornerShape(topStart = 12.dp, topEnd = 9.dp, bottomStart = 9.dp, bottomEnd = 14.dp)
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .neubrutalShadow(
                            enabled = !isGlass,
                            cornerRadius = 11.dp,
                            offsetY = 2.8.dp,
                            offsetX = 2.dp,
                            shadowColor = design.resolvedShadowColor
                        )
                        .clip(notifShape)
                        .background(design.resolvedPopLavenderBg, notifShape)
                        .border(if (isGlass) 1.2.dp else 2.2.dp, design.resolvedOutline, notifShape),
                    contentAlignment = Alignment.Center
                ) {
                    IxhDualToneSystemIcon(
                        iconType = IxhSystemIconType.NOTIFIKASI,
                        size = 19.dp
                    )
                }
                if (unreadNotificationCount > 0) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(top = 2.dp, end = 2.dp)
                            .clip(CircleShape)
                            .background(IxhRed)
                            .border(1.5.dp, IxhInk, CircleShape)
                            .padding(horizontal = 5.dp, vertical = 1.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = unreadNotificationCount.toString(),
                            color = Color.White,
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }

            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clickable(role = Role.Button, onClick = onProfileClick)
                    .semantics { semanticsContentDescription = "Profil dan Akun" }
                    .testTag("header_profile_button"),
                contentAlignment = Alignment.Center
            ) {
                val profShape = RoundedCornerShape(topStart = 12.dp, topEnd = 9.dp, bottomStart = 9.dp, bottomEnd = 14.dp)
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .neubrutalShadow(
                            enabled = !isGlass,
                            cornerRadius = 11.dp,
                            offsetY = 2.8.dp,
                            offsetX = 2.dp,
                            shadowColor = design.resolvedShadowColor
                        )
                        .clip(profShape)
                        .background(IxhPopPink, profShape)
                        .border(if (isGlass) 1.2.dp else 2.2.dp, design.resolvedOutline, profShape),
                    contentAlignment = Alignment.Center
                ) {
                    IxhDualToneSystemIcon(
                        iconType = IxhSystemIconType.PROFIL,
                        size = 19.dp
                    )
                }
            }
        }
    }
}

/**
 * Signature Sculpted Organic Greeting Card for IX-H HUB 1.0
 */
@Composable
fun IxhOrganicGreetingCard(
    greetingTitle: String,
    userName: String,
    subRoleLabel: String,
    classSubTitle: String,
    syncStatusLabel: String,
    pendingSyncCount: Int,
    onSearchBarClick: () -> Unit,
    onSyncStatusClick: () -> Unit,
    modifier: Modifier = Modifier,
    blobExpression: BlobExpression = BlobExpression.SMILE
) {
    val design = LocalIxhDesign.current
    val isGlass = design.isGlass
    val cardShape = if (isGlass) {
        RoundedCornerShape(design.cardCornerRadius)
    } else {
        RoundedCornerShape(topStart = 22.dp, topEnd = 14.dp, bottomStart = 14.dp, bottomEnd = 24.dp)
    }
    Box(
        modifier = modifier
            .fillMaxWidth()
            .neubrutalShadow(
                enabled = !isGlass,
                cornerRadius = 20.dp,
                offsetY = 5.8.dp,
                offsetX = 4.2.dp,
                shadowColor = design.resolvedShadowColor
            )
            .clip(cardShape)
            .background(IxhYellow, cardShape)
            .border(if (isGlass) 1.4.dp else 2.8.dp, design.resolvedOutline, cardShape)
            .drawBehind {
                val w = size.width
                val h = size.height

                // Pop Coral upper-right organic color block
                val upperWave = Path().apply {
                    moveTo(w * 0.44f, 0f)
                    cubicTo(
                        w * 0.62f, h * 0.16f,
                        w * 0.72f, h * 0.48f,
                        w, h * 0.38f
                    )
                    lineTo(w, 0f)
                    close()
                }
                drawPath(
                    path = upperWave,
                    color = IxhPopCoral.copy(alpha = 0.75f)
                )
                val upperWaveContour = Path().apply {
                    moveTo(w * 0.44f, 0f)
                    cubicTo(
                        w * 0.62f, h * 0.16f,
                        w * 0.72f, h * 0.48f,
                        w, h * 0.38f
                    )
                }
                drawPath(
                    path = upperWaveContour,
                    color = IxhInk.copy(alpha = 0.28f),
                    style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
                )

                // Pop Mint lower accent ribbon
                val lowerWave = Path().apply {
                    moveTo(0f, h * 0.68f)
                    cubicTo(
                        w * 0.32f, h * 0.54f,
                        w * 0.58f, h * 0.88f,
                        w, h * 0.60f
                    )
                    lineTo(w, h)
                    lineTo(0f, h)
                    close()
                }
                drawPath(
                    path = lowerWave,
                    color = IxhPopMint.copy(alpha = 0.52f)
                )
                val lowerWaveContour = Path().apply {
                    moveTo(0f, h * 0.68f)
                    cubicTo(
                        w * 0.32f, h * 0.54f,
                        w * 0.58f, h * 0.88f,
                        w, h * 0.60f
                    )
                }
                drawPath(
                    path = lowerWaveContour,
                    color = IxhInk.copy(alpha = 0.28f),
                    style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
                )

                val dotColor = IxhInk.copy(alpha = 0.18f)
                val step = 12.dp.toPx()
                for (row in 0..3) {
                    for (col in 0..5) {
                        val cx = w - (col * step) - 14.dp.toPx()
                        val cy = (row * step) + 14.dp.toPx()
                        val r = (2.4f - row * 0.35f).coerceAtLeast(1.1f).dp.toPx()
                        drawCircle(color = dotColor, radius = r, center = Offset(cx, cy))
                    }
                }
            }
            .padding(horizontal = 16.dp, vertical = 15.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val roleBadgeShape = RoundedCornerShape(topStart = 12.dp, topEnd = 8.dp, bottomStart = 8.dp, bottomEnd = 14.dp)
                        Row(
                            modifier = Modifier
                                .clip(roleBadgeShape)
                                .background(IxhInk)
                                .padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(IxhYellow)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = subRoleLabel.uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = IxhYellow,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 9.5.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Box(
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .clickable(role = Role.Button, onClick = onSyncStatusClick)
                                .testTag("greeting_sync_pill"),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(design.resolvedSurface)
                                    .border(1.8.dp, design.resolvedOutline, RoundedCornerShape(999.dp))
                                    .padding(horizontal = 9.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = if (pendingSyncCount > 0) "Lokal • $pendingSyncCount Antrean" else syncStatusLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = design.resolvedInk,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 9.5.sp,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = greetingTitle,
                        style = MaterialTheme.typography.labelLarge,
                        color = IxhInk,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = userName,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = IxhInk,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = classSubTitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = IxhInk,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))
                val mascotPodShape = RoundedCornerShape(topStart = 20.dp, topEnd = 13.dp, bottomStart = 13.dp, bottomEnd = 22.dp)
                Box(
                    modifier = Modifier
                        .size(88.dp)
                        .neubrutalShadow(
                            enabled = !isGlass,
                            cornerRadius = 18.dp,
                            offsetY = 4.dp,
                            offsetX = 3.dp,
                            shadowColor = design.resolvedShadowColor
                        )
                        .clip(mascotPodShape)
                        .background(IxhPopSkyBg, mascotPodShape)
                        .border(2.5.dp, design.resolvedOutline, mascotPodShape),
                    contentAlignment = Alignment.Center
                ) {
                    IxhBlobMascot(
                        expression = blobExpression,
                        size = 70.dp
                    )
                }
            }

            Spacer(modifier = Modifier.height(13.dp))
            val searchDockShape = RoundedCornerShape(topStart = 16.dp, topEnd = 12.dp, bottomStart = 12.dp, bottomEnd = 18.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .neubrutalShadow(
                        enabled = !isGlass,
                        cornerRadius = 15.dp,
                        offsetY = 3.dp,
                        offsetX = 2.dp,
                        shadowColor = design.resolvedShadowColor
                    )
                    .clip(searchDockShape)
                    .background(design.resolvedSurface, searchDockShape)
                    .border(2.2.dp, design.resolvedOutline, searchDockShape)
                    .clickable(role = Role.Button, onClick = onSearchBarClick)
                    .padding(horizontal = 12.dp, vertical = 6.dp)
                    .testTag("dashboard_global_search_bar"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Search,
                        contentDescription = "Cari",
                        tint = design.resolvedInk,
                        modifier = Modifier.size(19.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Cari siswa, tugas, jadwal, kas, pengumuman...",
                        style = MaterialTheme.typography.bodySmall,
                        color = design.resolvedTextSecondary,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(9.dp))
                        .background(IxhPopLavender)
                        .border(1.5.dp, IxhInk, RoundedCornerShape(9.dp))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "CARI",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = IxhInk,
                        fontSize = 9.5.sp,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

/**
 * Purpose-Built Sculpted Organic Module Banner for Domain Screens
 */
@Composable
fun IxhOrganicModuleBanner(
    eyebrowTag: String,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    iconType: IxhSystemIconType? = null,
    containerColor: Color = Color.Unspecified,
    accentWaveColor: Color = Color.Unspecified,
    rightBadgeContent: (@Composable () -> Unit)? = null,
    trailingContent: (@Composable () -> Unit)? = rightBadgeContent
) {
    val design = LocalIxhDesign.current
    val isDark = design.darkMode
    val defaultModuleColors = when (iconType) {
        IxhSystemIconType.ABSENSI -> IxhPopMint to IxhPopMintLight
        IxhSystemIconType.KAS, IxhSystemIconType.TAGIHAN -> IxhPopLavender to IxhPopLavenderLight
        IxhSystemIconType.JADWAL -> IxhPopSky to IxhPopSkyLight
        IxhSystemIconType.TUGAS -> IxhPopCoral to IxhPopCoralLight
        IxhSystemIconType.PENGGUNA -> IxhPopPink to IxhPopPinkLight
        IxhSystemIconType.PANEL_BOT -> IxhPopMint to IxhYellow
        IxhSystemIconType.PENGUMUMAN -> IxhYellow to IxhPopSkyLight
        else -> IxhYellow to Color(0xFFFFE47A)
    }
    val effectiveContainerColor = if (containerColor == Color.Unspecified) defaultModuleColors.first else containerColor
    val effectiveWaveColor = if (accentWaveColor == Color.Unspecified) defaultModuleColors.second else accentWaveColor
    val resolvedContainer = when {
        effectiveContainerColor == IxhGreenBg && isDark -> design.resolvedSuccessBg
        effectiveContainerColor == IxhRedBg && isDark -> design.resolvedErrorBg
        effectiveContainerColor == IxhYellowLight && isDark -> design.resolvedYellowSoft
        design.isGlass && !design.lowRamSolidMode -> effectiveContainerColor.copy(alpha = 0.84f)
        else -> effectiveContainerColor
    }
    val isVibrantSurface = effectiveContainerColor in listOf(
        IxhYellow, IxhPopMint, IxhPopSky, IxhPopCoral, IxhPopLavender, IxhPopPink
    )
    val textColor = if (isVibrantSurface || !isDark) IxhInk else design.resolvedInk
    val bannerShape = if (design.isGlass) {
        RoundedCornerShape(design.cardCornerRadius)
    } else {
        RoundedCornerShape(topStart = 20.dp, topEnd = 12.dp, bottomStart = 12.dp, bottomEnd = 22.dp)
    }
    Box(
        modifier = modifier
            .fillMaxWidth()
            .neubrutalShadow(
                enabled = !design.isGlass,
                cornerRadius = 18.dp,
                offsetY = 5.2.dp,
                offsetX = 3.8.dp,
                shadowColor = design.resolvedShadowColor
            )
            .ixhLiquidGlassBackdropSurface(
                shape = bannerShape,
                surfaceColor = resolvedContainer,
                blurDp = 16.dp,
                refractionHeightDp = 10.dp,
                refractionAmountDp = 22.dp
            )
            .drawBehind {
                val w = size.width
                val h = size.height
                val wave = Path().apply {
                    moveTo(w * 0.42f, 0f)
                    cubicTo(
                        w * 0.58f, h * 0.35f,
                        w * 0.76f, h * 0.25f,
                        w, h * 0.68f
                    )
                    lineTo(w, 0f)
                    close()
                }
                drawPath(wave, color = effectiveWaveColor.copy(alpha = if (isDark && !isVibrantSurface) 0.28f else 0.78f))

                val contour = Path().apply {
                    moveTo(w * 0.42f, 0f)
                    cubicTo(
                        w * 0.58f, h * 0.35f,
                        w * 0.76f, h * 0.25f,
                        w, h * 0.68f
                    )
                }
                drawPath(
                    path = contour,
                    color = textColor.copy(alpha = 0.24f),
                    style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
                )
            }
            .border(if (design.isGlass) 1.3.dp else 2.8.dp, design.resolvedOutline, bannerShape)
            .padding(horizontal = 15.dp, vertical = 13.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (iconType != null) {
                        Box(
                            modifier = Modifier
                                .size(26.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(design.resolvedSurface)
                                .border(1.8.dp, design.resolvedOutline, RoundedCornerShape(8.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            IxhDualToneSystemIcon(iconType = iconType, size = 16.dp)
                        }
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(topStart = 10.dp, topEnd = 6.dp, bottomStart = 6.dp, bottomEnd = 10.dp))
                            .background(IxhInk)
                            .padding(horizontal = 9.dp, vertical = 2.5.dp)
                    ) {
                        Text(
                            text = eyebrowTag.uppercase(),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = IxhYellow,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                if (iconType == IxhSystemIconType.ABSENSI || iconType == IxhSystemIconType.KAS) {
                    Spacer(modifier = Modifier.height(6.dp))
                    val todayDateText = remember { ixhTodayFullDateLabel() }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(design.resolvedSurface.copy(alpha = 0.90f))
                            .border(1.4.dp, design.resolvedOutline, RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.CalendarMonth,
                            contentDescription = null,
                            tint = design.resolvedInk,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = todayDateText,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = design.resolvedInk,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = textColor
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                    color = textColor.copy(alpha = 0.86f)
                )
            }
            if (trailingContent != null) {
                Spacer(modifier = Modifier.width(10.dp))
                trailingContent()
            }
        }
    }
}

/**
 * Sculpted Section Title with Bordered Yellow Organic Pill Marker
 */
@Composable
fun IxhSculptedSectionHeader(
    title: String,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    markerColor: Color = IxhYellow
) {
    val design = LocalIxhDesign.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .width(10.dp)
                    .height(22.dp)
                    .neubrutalShadow(
                        enabled = !design.isGlass,
                        cornerRadius = 5.dp,
                        offsetX = 1.4.dp,
                        offsetY = 1.8.dp,
                        shadowColor = design.resolvedShadowColor
                    )
                    .clip(RoundedCornerShape(topStart = 6.dp, bottomEnd = 6.dp))
                    .background(markerColor)
                    .border(1.8.dp, design.resolvedOutline, RoundedCornerShape(topStart = 6.dp, bottomEnd = 6.dp))
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = design.resolvedInk,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (actionLabel != null && onActionClick != null) {
            Spacer(modifier = Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .clickable(role = Role.Button, onClick = onActionClick),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .neubrutalShadow(
                            enabled = !design.isGlass,
                            cornerRadius = 10.dp,
                            offsetX = 1.6.dp,
                            offsetY = 2.dp,
                            shadowColor = design.resolvedShadowColor
                        )
                        .clip(RoundedCornerShape(10.dp))
                        .background(markerColor)
                        .border(1.8.dp, design.resolvedOutline, RoundedCornerShape(10.dp))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = actionLabel,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = IxhInk,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun IxhOrganicWaveDivider(
    modifier: Modifier = Modifier,
    waveFillColor: Color = IxhYellowLight,
    accentDotColor: Color = IxhYellow
) {
    val design = LocalIxhDesign.current
    val resolvedWaveFill = if (design.darkMode && waveFillColor == IxhYellowLight) design.resolvedYellowSoft else waveFillColor
    val contourColor = design.resolvedInk.copy(alpha = 0.28f)
    val dotOutlineColor = design.resolvedOutline
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(14.dp)
    ) {
        val w = size.width
        val h = size.height
        val wave = Path().apply {
            moveTo(0f, h * 0.55f)
            cubicTo(w * 0.25f, h * 0.10f, w * 0.45f, h * 0.95f, w * 0.72f, h * 0.45f)
            cubicTo(w * 0.86f, h * 0.20f, w * 0.94f, h * 0.65f, w, h * 0.42f)
        }
        val fillBand = Path().apply {
            moveTo(0f, h * 0.55f)
            cubicTo(w * 0.25f, h * 0.10f, w * 0.45f, h * 0.95f, w * 0.72f, h * 0.45f)
            cubicTo(w * 0.86f, h * 0.20f, w * 0.94f, h * 0.65f, w, h * 0.42f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(fillBand, color = resolvedWaveFill.copy(alpha = 0.45f))
        drawPath(
            path = wave,
            color = contourColor,
            style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round)
        )
        drawCircle(
            color = accentDotColor,
            radius = 4.dp.toPx(),
            center = Offset(w * 0.50f, h * 0.56f)
        )
        drawCircle(
            color = dotOutlineColor,
            radius = 4.dp.toPx(),
            center = Offset(w * 0.50f, h * 0.56f),
            style = Stroke(width = 1.4.dp.toPx())
        )
    }
}

@Composable
fun IxhSculptedFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    selectedBg: Color = IxhYellow,
    selectedText: Color = IxhInk
) {
    val design = LocalIxhDesign.current
    val chipShape = RoundedCornerShape(topStart = 12.dp, topEnd = 8.dp, bottomStart = 8.dp, bottomEnd = 13.dp)
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressOffset by animateDpAsState(
        targetValue = if (isPressed && !design.isGlass) 1.5.dp else 0.dp,
        animationSpec = tween(75),
        label = "filter_chip_press"
    )
    Box(
        modifier = modifier
            .heightIn(min = 48.dp)
            .offset(x = pressOffset * 0.7f, y = pressOffset)
            .neubrutalShadow(
                enabled = !design.isGlass,
                cornerRadius = 11.dp,
                offsetY = ((if (selected) 3.2.dp else 2.2.dp) - pressOffset).coerceAtLeast(0.8.dp),
                offsetX = ((if (selected) 2.4.dp else 1.6.dp) - pressOffset * 0.7f).coerceAtLeast(0.8.dp),
                shadowColor = design.resolvedShadowColor
            )
            .clip(chipShape)
            .background(if (selected) selectedBg else design.resolvedSurface, chipShape)
            .border(if (selected) 2.4.dp else 1.8.dp, design.resolvedOutline, chipShape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = onClick
            )
            .padding(horizontal = 12.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.ExtraBold,
            color = if (selected) selectedText else design.resolvedInk,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun IxhSculptedFab(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = IxhYellow,
    testTag: String? = null
) {
    val design = LocalIxhDesign.current
    val fabShape = RoundedCornerShape(topStart = 20.dp, topEnd = 12.dp, bottomStart = 12.dp, bottomEnd = 22.dp)
    Box(
        modifier = modifier
            .size(56.dp)
            .let { if (testTag != null) it.testTag(testTag) else it }
            .neubrutalShadow(
                enabled = !design.isGlass,
                cornerRadius = 18.dp,
                offsetY = 4.5.dp,
                offsetX = 3.2.dp,
                shadowColor = design.resolvedShadowColor
            )
            .clip(fabShape)
            .background(containerColor, fabShape)
            .drawBehind {
                val w = size.width
                val h = size.height
                val sheen = Path().apply {
                    moveTo(0f, 0f)
                    lineTo(w * 0.58f, 0f)
                    cubicTo(w * 0.35f, h * 0.36f, w * 0.18f, h * 0.54f, 0f, h * 0.65f)
                    close()
                }
                drawPath(sheen, color = Color.White.copy(alpha = 0.28f))
            }
            .border(if (design.isGlass) 1.4.dp else 2.5.dp, design.resolvedOutline, fabShape)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = IxhInk,
            modifier = Modifier.size(25.dp)
        )
    }
}

@Composable
fun IxhStyledTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String? = null,
    placeholder: String? = null,
    leadingIcon: ImageVector? = null,
    modifier: Modifier = Modifier,
    singleLine: Boolean = true,
    minLines: Int = 1,
    maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
    fontFamily: FontFamily? = null,
    enabled: Boolean = true,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    testTag: String? = null
) {
    val design = LocalIxhDesign.current
    val fieldShape = RoundedCornerShape(topStart = 18.dp, topEnd = 11.dp, bottomStart = 11.dp, bottomEnd = 20.dp)
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val borderColor = if (isFocused) IxhYellow else design.resolvedOutline
    val borderWidth = if (isFocused) 2.6.dp else if (design.isGlass) 1.3.dp else 2.2.dp

    Column(modifier = modifier.fillMaxWidth()) {
        if (label != null) {
            Text(
                text = label.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.ExtraBold,
                color = design.resolvedInk,
                modifier = Modifier.padding(start = 4.dp, bottom = 5.dp)
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .neubrutalShadow(
                    enabled = !design.isGlass,
                    cornerRadius = 15.dp,
                    offsetY = 2.8.dp,
                    offsetX = 2.dp,
                    shadowColor = design.resolvedShadowColor
                )
                .clip(fieldShape)
                .background(if (enabled) design.resolvedSurface else design.resolvedSurfaceMuted, fieldShape)
                .border(borderWidth, borderColor, fieldShape)
        ) {
            OutlinedTextField(
                value = value,
                onValueChange = onValueChange,
                enabled = enabled,
                interactionSource = interactionSource,
                keyboardOptions = keyboardOptions,
                visualTransformation = visualTransformation,
                placeholder = if (placeholder != null) {
                    {
                        Text(
                            text = placeholder,
                            style = MaterialTheme.typography.bodySmall,
                            color = design.resolvedTextSecondary,
                            fontWeight = FontWeight.Medium
                        )
                    }
                } else null,
                leadingIcon = if (leadingIcon != null) {
                    {
                        Icon(
                            imageVector = leadingIcon,
                            contentDescription = null,
                            tint = design.resolvedInk,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                } else null,
                singleLine = singleLine,
                minLines = minLines,
                maxLines = maxLines,
                shape = fieldShape,
                textStyle = MaterialTheme.typography.bodyMedium.copy(
                    color = design.resolvedInk,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = fontFamily
                ),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    disabledContainerColor = Color.Transparent,
                    focusedBorderColor = Color.Transparent,
                    unfocusedBorderColor = Color.Transparent,
                    disabledBorderColor = Color.Transparent,
                    cursorColor = design.resolvedInk
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .let { if (testTag != null) it.testTag(testTag) else it }
            )
        }
    }
}

@Composable
fun IxhOrganicStatTile(
    label: String,
    value: String,
    accentColor: Color = IxhYellow,
    modifier: Modifier = Modifier,
    valueColor: Color = IxhInk
) {
    val design = LocalIxhDesign.current
    val resolvedValueColor = if (valueColor == IxhInk) design.resolvedInk else valueColor
    val tileShape = RoundedCornerShape(topStart = 18.dp, topEnd = 10.dp, bottomStart = 10.dp, bottomEnd = 20.dp)
    Column(
        modifier = modifier
            .neubrutalShadow(
                enabled = !design.isGlass,
                cornerRadius = 15.dp,
                offsetY = 3.dp,
                offsetX = 2.2.dp,
                shadowColor = design.resolvedShadowColor
            )
            .clip(tileShape)
            .background(design.resolvedSurface, tileShape)
            .drawBehind {
                val w = size.width
                val h = size.height
                val topWave = Path().apply {
                    moveTo(0f, 0f)
                    lineTo(w, 0f)
                    lineTo(w, h * 0.30f)
                    cubicTo(w * 0.65f, h * 0.44f, w * 0.32f, h * 0.16f, 0f, h * 0.34f)
                    close()
                }
                drawPath(topWave, color = accentColor.copy(alpha = if (design.darkMode) 0.35f else 0.55f))
            }
            .border(if (design.isGlass) 1.3.dp else 2.2.dp, design.resolvedOutline, tileShape)
            .padding(horizontal = 10.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            fontSize = 18.sp,
            fontWeight = FontWeight.ExtraBold,
            color = resolvedValueColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = label.uppercase(),
            fontSize = 9.sp,
            fontWeight = FontWeight.ExtraBold,
            color = design.resolvedTextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun IxhSubScreenTopBar(
    title: String,
    onBack: () -> Unit,
    rightContent: (@Composable RowScope.() -> Unit)? = null
) {
    val design = LocalIxhDesign.current
    val barShape = RoundedCornerShape(topStart = 20.dp, topEnd = 12.dp, bottomStart = 12.dp, bottomEnd = 22.dp)
    val backShape = RoundedCornerShape(topStart = 14.dp, topEnd = 9.dp, bottomStart = 9.dp, bottomEnd = 16.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .neubrutalShadow(
                enabled = !design.isGlass,
                cornerRadius = 16.dp,
                offsetY = 2.8.dp,
                offsetX = 2.dp,
                shadowColor = design.resolvedShadowColor
            )
            .clip(barShape)
            .background(design.resolvedSurface, barShape)
            .drawBehind {
                val w = size.width
                val h = size.height
                val accent = Path().apply {
                    moveTo(w * 0.62f, 0f)
                    lineTo(w, 0f)
                    lineTo(w, h)
                    lineTo(w * 0.78f, h)
                    cubicTo(w * 0.72f, h * 0.52f, w * 0.68f, h * 0.25f, w * 0.62f, 0f)
                    close()
                }
                drawPath(accent, color = design.resolvedYellowSoft.copy(alpha = 0.65f))
            }
            .border(if (design.isGlass) 1.3.dp else 2.2.dp, design.resolvedOutline, barShape)
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clickable(role = Role.Button, onClick = onBack)
                .testTag("subscreen_back_button"),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .neubrutalShadow(
                        enabled = !design.isGlass,
                        cornerRadius = 12.dp,
                        offsetY = 2.2.dp,
                        offsetX = 1.6.dp,
                        shadowColor = design.resolvedShadowColor
                    )
                    .clip(backShape)
                    .background(IxhYellow, backShape)
                    .border(2.2.dp, design.resolvedOutline, backShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                    contentDescription = "Kembali",
                    tint = IxhInk,
                    modifier = Modifier.size(19.dp)
                )
            }
        }
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.ExtraBold,
            color = design.resolvedInk,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        if (rightContent != null) {
            Spacer(modifier = Modifier.width(6.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                content = rightContent
            )
        }
    }
}

enum class MainNavTab(
    val label: String,
    val icon: ImageVector,
    val systemIcon: IxhSystemIconType
) {
    BERANDA("Beranda", Icons.Outlined.Home, IxhSystemIconType.BERANDA),
    ABSENSI("Absensi", Icons.Outlined.CheckCircle, IxhSystemIconType.ABSENSI),
    KAS("Kas", Icons.Outlined.AccountBalanceWallet, IxhSystemIconType.KAS),
    JADWAL("Jadwal", Icons.Outlined.CalendarMonth, IxhSystemIconType.JADWAL),
    TUGAS("Tugas", Icons.Outlined.Assignment, IxhSystemIconType.TUGAS)
}

@Composable
fun LiquidBottomTabs(
    currentTab: MainNavTab,
    onTabSelected: (MainNavTab) -> Unit,
    modifier: Modifier = Modifier,
    windowInsets: WindowInsets = WindowInsets.navigationBars
) {
    val design = LocalIxhDesign.current
    val isGlass = design.isGlass
    val useAdaptiveGlass = isGlass
    var dockWidthPx by remember { mutableStateOf(0f) }
    var dockHeightPx by remember { mutableStateOf(0f) }
    var gestureFocalOffset by remember { mutableStateOf(Offset.Zero) }
    val dockShape = if (isGlass) {
        RoundedCornerShape(28.dp)
    } else {
        RoundedCornerShape(topStart = 24.dp, topEnd = 16.dp, bottomStart = 16.dp, bottomEnd = 26.dp)
    }
    val glassSurfaceTint = if (design.darkMode) {
        Color(0xFF201E26).copy(alpha = 0.56f)
    } else {
        Color.White.copy(alpha = 0.44f)
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(if (useAdaptiveGlass) Color.Transparent else design.resolvedBackground)
            .windowInsetsPadding(windowInsets)
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .neubrutalShadow(
                    enabled = !isGlass,
                    cornerRadius = 22.dp,
                    offsetY = 4.dp,
                    offsetX = 2.8.dp,
                    shadowColor = design.resolvedShadowColor
                )
                .clip(dockShape)
                .onSizeChanged {
                    dockWidthPx = it.width.toFloat()
                    dockHeightPx = it.height.toFloat()
                }
                .pointerInput(useAdaptiveGlass) {
                    if (!useAdaptiveGlass) return@pointerInput
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        gestureFocalOffset = Offset(
                            x = down.position.x - dockWidthPx * 0.5f,
                            y = down.position.y - dockHeightPx * 0.5f
                        )
                        do {
                            val event = awaitPointerEvent()
                            val activeChange = event.changes.firstOrNull { it.pressed }
                            if (activeChange != null) {
                                gestureFocalOffset = Offset(
                                    x = activeChange.position.x - dockWidthPx * 0.5f,
                                    y = activeChange.position.y - dockHeightPx * 0.5f
                                )
                            }
                        } while (event.changes.any { it.pressed })
                        gestureFocalOffset = Offset.Zero
                    }
                }
        ) {
            if (useAdaptiveGlass) {
                IxhAdaptiveGlassLayer(
                    shape = dockShape,
                    surfaceTint = glassSurfaceTint,
                    blurDp = 20.dp,
                    refractionHeightDp = 16.dp,
                    refractionAmountDp = 32.dp,
                    magnifyScale = 1.20f,
                    gestureFocalOffset = gestureFocalOffset,
                    modifier = Modifier.matchParentSize()
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(
                        if (!useAdaptiveGlass) {
                            Modifier
                                .background(design.resolvedSurface, dockShape)
                                .drawBehind {
                                    val w = size.width
                                    val h = size.height
                                    val dockWave = Path().apply {
                                        moveTo(0f, h * 0.65f)
                                        cubicTo(w * 0.30f, h * 0.40f, w * 0.70f, h * 0.90f, w, h * 0.55f)
                                        lineTo(w, h)
                                        lineTo(0f, h)
                                        close()
                                    }
                                    drawPath(
                                        dockWave,
                                        color = design.resolvedYellowSoft.copy(alpha = 0.45f)
                                    )
                                }
                                .border(
                                    width = 2.4.dp,
                                    color = design.resolvedOutline,
                                    shape = dockShape
                                )
                        } else {
                            Modifier
                        }
                    )
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
            MainNavTab.entries.forEach { tab ->
                val selected = tab == currentTab
                val tabAccentColor = when (tab) {
                    MainNavTab.BERANDA -> IxhYellow
                    MainNavTab.ABSENSI -> IxhPopMint
                    MainNavTab.KAS -> IxhPopLavender
                    MainNavTab.JADWAL -> IxhPopSky
                    MainNavTab.TUGAS -> IxhPopCoral
                }
                val pillShape = if (isGlass) {
                    RoundedCornerShape(22.dp)
                } else {
                    RoundedCornerShape(topStart = 14.dp, topEnd = 9.dp, bottomStart = 9.dp, bottomEnd = 15.dp)
                }
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .then(
                            if (selected && !isGlass) {
                                Modifier.neubrutalShadow(
                                    enabled = true,
                                    cornerRadius = 12.dp,
                                    offsetY = 2.6.dp,
                                    offsetX = 2.dp,
                                    shadowColor = design.resolvedShadowColor
                                )
                            } else Modifier
                        )
                        .clip(pillShape)
                        .background(
                            when {
                                selected && useAdaptiveGlass -> tabAccentColor.copy(alpha = 0.80f)
                                selected -> tabAccentColor
                                else -> Color.Transparent
                            }
                        )
                        .then(
                            if (selected) Modifier.border(if (isGlass) 1.2.dp else 2.2.dp, IxhInk, pillShape)
                            else Modifier
                        )
                        .clickable(role = Role.Tab, onClick = { onTabSelected(tab) })
                        .padding(horizontal = 4.dp, vertical = 5.dp)
                        .testTag("nav_${tab.name.lowercase()}"),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    IxhDualToneSystemIcon(
                        iconType = tab.systemIcon,
                        size = 22.dp
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = tab.label,
                        fontSize = 10.sp,
                        fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Bold,
                        color = if (selected) IxhInk else design.resolvedInk,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            }
        }
    }
}

@Composable
fun IxhBottomNavigationBar(
    currentTab: MainNavTab,
    onTabSelected: (MainNavTab) -> Unit,
    modifier: Modifier = Modifier,
    windowInsets: WindowInsets = WindowInsets.navigationBars
) {
    LiquidBottomTabs(
        currentTab = currentTab,
        onTabSelected = onTabSelected,
        modifier = modifier,
        windowInsets = windowInsets
    )
}

@Composable
fun IxhNotificationPermissionRationaleDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val design = LocalIxhDesign.current
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(28.dp),
        containerColor = design.resolvedSurface,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IxhCircleIcon(
                    icon = Icons.Outlined.NotificationsActive,
                    bgColor = IxhYellow,
                    size = 38.dp
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "Izinkan Notifikasi Pengingat?",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = design.resolvedInk,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        },
        text = {
            Text(
                text = "IX-H Hub membutuhkan izin notifikasi agar dapat mengirim pengingat jadwal malam (20.00 WIB) dan pengingat tugas H-1 langsung ke perangkat Anda. Data kelas tetap tersimpan meskipun izin tidak diaktifkan.",
                style = MaterialTheme.typography.bodyMedium,
                color = design.resolvedTextSecondary
            )
        },
        confirmButton = {
            TextButton(
                onClick = onConfirm,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text("Izinkan", fontWeight = FontWeight.ExtraBold, color = design.resolvedInk)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text("Nanti Saja", color = design.resolvedTextSecondary)
            }
        }
    )
}

/**
 * Mengelola permintaan izin POST_NOTIFICATIONS Android 13+ secara kontekstual
 * dengan dialog penjelasan singkat sebelum memunculkan dialog izin sistem.
 */
@Composable
fun rememberNotificationPermissionRequester(
    onResolved: () -> Unit
): () -> Unit {
    val context = LocalContext.current
    var showRationale by remember { mutableStateOf(false) }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        IxhNotificationHelper.markRationaleHandled(context)
        if (granted) {
            IxhNotificationHelper.ensureNotificationChannels(context)
        }
        onResolved()
    }

    if (showRationale) {
        IxhNotificationPermissionRationaleDialog(
            onConfirm = {
                showRationale = false
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
                } else {
                    onResolved()
                }
            },
            onDismiss = {
                showRationale = false
                IxhNotificationHelper.markRationaleHandled(context)
                onResolved()
            }
        )
    }

    return {
        if (IxhNotificationHelper.shouldOfferNotificationRationale(context)) {
            showRationale = true
        } else {
            onResolved()
        }
    }
}

/**
 * Kartu informasi izin notifikasi, exact alarm Android 12+, dan panduan baterai non-koersif.
 */
@Composable
fun IxhReminderReliabilityCard(
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val design = LocalIxhDesign.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var status by remember { mutableStateOf(IxhNotificationHelper.getReliabilityStatus(context)) }
    var showRationaleDialog by remember { mutableStateOf(false) }

    DisposableEffect(lifecycleOwner, context) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                status = IxhNotificationHelper.getReliabilityStatus(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        IxhNotificationHelper.markRationaleHandled(context)
        if (granted) {
            IxhNotificationHelper.ensureNotificationChannels(context)
        }
        status = IxhNotificationHelper.getReliabilityStatus(context)
    }

    if (showRationaleDialog) {
        IxhNotificationPermissionRationaleDialog(
            onConfirm = {
                showRationaleDialog = false
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
                } else {
                    runCatching { context.startActivity(IxhNotificationHelper.openAppNotificationSettingsIntent(context)) }
                }
            },
            onDismiss = {
                showRationaleDialog = false
                IxhNotificationHelper.markRationaleHandled(context)
            }
        )
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (status.shouldShowPermissionPrompt) {
            IxhAlertBanner(
                title = "Izin Notifikasi Belum Aktif",
                text = "Aktifkan izin notifikasi perangkat agar pengingat tugas H-1 dan jadwal pukul 20.00 WIB dapat tampil.",
                tone = ChipTone.YELLOW,
                icon = Icons.Outlined.Notifications,
                actionText = "Aktifkan Izin",
                onClick = {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !status.postNotificationGranted) {
                        showRationaleDialog = true
                    } else {
                        runCatching { context.startActivity(IxhNotificationHelper.openAppNotificationSettingsIntent(context)) }
                    }
                }
            )
        }

        if (status.shouldShowPermissionPrompt.not() && status.shouldShowBatteryOrDelayGuidance) {
            IxhCard(
                backgroundColor = IxhBlueBg,
                leftStripeColor = IxhBlue,
                contentPadding = PaddingValues(13.dp)
            ) {
                Text(
                    text = "KEANDALAN PENGINGAT & BATERAI",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = design.resolvedInfoText
                )
                Spacer(modifier = Modifier.height(4.dp))
                val notes = buildList {
                    if (!status.exactAlarmPermitted) {
                        add("Izin alarm presisi belum diaktifkan, sehingga pengingat tetap berjalan otomatis namun dapat bergeser beberapa menit.")
                    }
                    if (!status.ignoringBatteryOptimizations) {
                        add("Pada beberapa perangkat, penghemat baterai dapat menunda pengingat latar belakang. Jika terasa terlambat, Anda dapat memilih mode 'Tidak dibatasi' di pengaturan baterai aplikasi (opsional).")
                    }
                }.joinToString("\n\n")
                Text(
                    text = notes,
                    style = MaterialTheme.typography.bodySmall,
                    color = design.resolvedInk
                )
                Spacer(modifier = Modifier.height(8.dp))
                if (!status.exactAlarmPermitted && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    IxhSecondaryButton(
                        text = "Buka Izin Alarm Tepat Waktu",
                        icon = Icons.Outlined.Settings,
                        onClick = {
                            runCatching { context.startActivity(IxhNotificationHelper.openExactAlarmSettingsIntent(context)) }
                        }
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                }
                if (!status.ignoringBatteryOptimizations) {
                    IxhSecondaryButton(
                        text = "Panduan Pengaturan Baterai",
                        icon = Icons.Outlined.Settings,
                        onClick = {
                            runCatching { context.startActivity(IxhNotificationHelper.openAppDetailsSettingsIntent(context)) }
                        }
                    )
                }
            }
        } else if (!status.shouldShowPermissionPrompt) {
            IxhAlertBanner(
                title = "Pengingat Siap Berjalan",
                text = "Notifikasi, alarm pengingat 20.00 WIB, dan H-1 tugas aktif tanpa pembatasan baterai.",
                tone = ChipTone.GREEN,
                icon = Icons.Outlined.CheckCircle
            )
        }
    }
}
