package fr.spotifeur.presentation.navigation

import android.os.SystemClock
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.animateDp
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.animation.core.animateFloat
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp

private val EmphasizedDecelerate = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1f)
private val Emphasized = CubicBezierEasing(0.2f, 0f, 0f, 1f)

private const val PUSH_MS = 400
private const val FADE_THROUGH_MS = 300
private const val FADE_THROUGH_OUT_MS = 90

// A back gesture seeks the pop timeline: its first POP_GESTURE_MS are what follows the finger.
private const val POP_MS = 350
private const val POP_GESTURE_MS = 120
private const val POP_GESTURE_SCALE = 0.9f
private const val POP_END_SCALE = 0.85f
private const val POP_GESTURE_SHIFT = 0.06f
private const val POP_END_SHIFT = 0.5f
private const val POP_UNDER_SCALE = 0.95f
private const val ENTER_DIM = 0.6f
private val PopCornerRadius = 28.dp

/** Shared axis X, forward: the new page slides a tenth of the width in while the old one recedes. */
fun pushEnter(): EnterTransition =
    slideInHorizontally(tween(PUSH_MS, easing = EmphasizedDecelerate)) { (it * 0.1f).toInt() } +
        fadeIn(tween(PUSH_MS - 100, delayMillis = 100, easing = LinearEasing))

fun pushExit(): ExitTransition =
    slideOutHorizontally(tween(PUSH_MS, easing = Emphasized)) { -(it * 0.1f).toInt() } +
        fadeOut(tween(100, easing = LinearEasing))

/** The page under a closing one waits slightly shrunk and dimmed, then settles once the back commits. */
fun popEnter(): EnterTransition =
    scaleIn(
        keyframes {
            durationMillis = POP_MS
            POP_UNDER_SCALE at 0 using EmphasizedDecelerate
            POP_UNDER_SCALE + 0.01f at POP_GESTURE_MS using Emphasized
        },
        initialScale = POP_UNDER_SCALE,
    )

/** The closing page shrinks and leans right, where it came from, then leaves that way. */
fun popExit(widthPx: Int): ExitTransition =
    slideOutHorizontally(
        keyframes {
            durationMillis = POP_MS
            IntOffset.Zero at 0 using EmphasizedDecelerate
            IntOffset((widthPx * POP_GESTURE_SHIFT).toInt(), 0) at POP_GESTURE_MS using EmphasizedDecelerate
        }
    ) { width -> (width * POP_END_SHIFT).toInt() } + scaleOut(
        keyframes {
            durationMillis = POP_MS
            1f at 0 using EmphasizedDecelerate
            POP_GESTURE_SCALE at POP_GESTURE_MS using EmphasizedDecelerate
        },
        targetScale = POP_END_SCALE,
    ) + fadeOut(
        keyframes {
            durationMillis = POP_MS
            1f at POP_GESTURE_MS using LinearEasing
        }
    )

/** Navigation bar destinations: M3 fade through. */
fun fadeThroughEnter(): EnterTransition =
    fadeIn(tween(FADE_THROUGH_MS - FADE_THROUGH_OUT_MS, delayMillis = FADE_THROUGH_OUT_MS, easing = Emphasized)) +
        scaleIn(tween(FADE_THROUGH_MS - FADE_THROUGH_OUT_MS, delayMillis = FADE_THROUGH_OUT_MS, easing = Emphasized), initialScale = 0.92f)

fun fadeThroughExit(): ExitTransition = fadeOut(tween(FADE_THROUGH_OUT_MS, easing = LinearEasing))

/**
 * A tap on a navigation bar item pops back to the start destination, which the navigator reports
 * as a pop like a back gesture; the tap is remembered for the transition that follows it.
 */
internal object TabSwitch {
    @Volatile private var markedAtMs = 0L
    fun mark() { markedAtMs = SystemClock.uptimeMillis() }
    fun isRecent(): Boolean = SystemClock.uptimeMillis() - markedAtMs < 500
}

/** A closing page becomes a rounded card; the page coming in is dimmed until it settles, as in the system Settings. */
@Composable
fun Modifier.navigationFrame(scope: AnimatedVisibilityScope): Modifier {
    val dim by scope.transition.animateFloat(
        transitionSpec = {
            if (initialState != EnterExitState.PreEnter) snap()
            else keyframes {
                durationMillis = POP_MS
                ENTER_DIM at 0 using EmphasizedDecelerate
                ENTER_DIM * 0.85f at POP_GESTURE_MS using Emphasized
            }
        },
        label = "navigationFrameDim",
    ) { state -> if (state == EnterExitState.PreEnter) ENTER_DIM else 0f }
    val radius by scope.transition.animateDp(
        transitionSpec = {
            if (targetState != EnterExitState.PostExit) snap()
            else keyframes {
                durationMillis = POP_MS
                0.dp at 0 using EmphasizedDecelerate
                PopCornerRadius at POP_GESTURE_MS
            }
        },
        label = "navigationFrameCorner",
    ) { state -> if (state == EnterExitState.PostExit) PopCornerRadius else 0.dp }
    val dimmed = if (dim <= 0f) this else drawWithContent {
        drawContent()
        drawRect(Color.Black.copy(alpha = dim))
    }
    if (radius <= 0.dp) return dimmed
    return dimmed.graphicsLayer {
        shape = RoundedCornerShape(radius)
        clip = true
    }
}
