package com.lawfirm.manager.ui.navigation

import androidx.compose.animation.*
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween

object JudicialTransitions {

    fun enterTransition(style: String): EnterTransition {
        return when (style) {
            "SCALE_FADE" -> {
                scaleIn(
                    initialScale = 0.92f,
                    animationSpec = tween(360, easing = FastOutSlowInEasing)
                ) + fadeIn(animationSpec = tween(320))
            }
            "JUDICIAL_CURTAIN" -> {
                expandVertically(
                    animationSpec = tween(400, easing = FastOutSlowInEasing)
                ) + fadeIn(animationSpec = tween(350))
            }
            else -> { // SLIDE_FADE (RTL-aware horizontal slide + fade)
                slideInHorizontally(
                    initialOffsetX = { fullWidth -> -fullWidth / 3 },
                    animationSpec = tween(350, easing = FastOutSlowInEasing)
                ) + fadeIn(animationSpec = tween(300))
            }
        }
    }

    fun exitTransition(style: String): ExitTransition {
        return when (style) {
            "SCALE_FADE" -> {
                scaleOut(
                    targetScale = 1.04f,
                    animationSpec = tween(300)
                ) + fadeOut(animationSpec = tween(250))
            }
            "JUDICIAL_CURTAIN" -> {
                shrinkVertically(
                    animationSpec = tween(320)
                ) + fadeOut(animationSpec = tween(250))
            }
            else -> {
                slideOutHorizontally(
                    targetOffsetX = { fullWidth -> fullWidth / 4 },
                    animationSpec = tween(320, easing = FastOutSlowInEasing)
                ) + fadeOut(animationSpec = tween(250))
            }
        }
    }

    fun popEnterTransition(style: String): EnterTransition {
        return when (style) {
            "SCALE_FADE" -> {
                scaleIn(initialScale = 1.04f, animationSpec = tween(320)) + fadeIn(tween(280))
            }
            "JUDICIAL_CURTAIN" -> {
                fadeIn(animationSpec = tween(320))
            }
            else -> {
                slideInHorizontally(
                    initialOffsetX = { fullWidth -> fullWidth / 3 },
                    animationSpec = tween(340, easing = FastOutSlowInEasing)
                ) + fadeIn(animationSpec = tween(280))
            }
        }
    }

    fun popExitTransition(style: String): ExitTransition {
        return when (style) {
            "SCALE_FADE" -> {
                scaleOut(targetScale = 0.92f, animationSpec = tween(300)) + fadeOut(tween(250))
            }
            "JUDICIAL_CURTAIN" -> {
                fadeOut(animationSpec = tween(260))
            }
            else -> {
                slideOutHorizontally(
                    targetOffsetX = { fullWidth -> -fullWidth / 3 },
                    animationSpec = tween(320, easing = FastOutSlowInEasing)
                ) + fadeOut(animationSpec = tween(250))
            }
        }
    }
}
