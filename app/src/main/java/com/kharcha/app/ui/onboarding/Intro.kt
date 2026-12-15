@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.kharcha.app.ui.onboarding

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kharcha.app.domain.Mood
import com.kharcha.app.platform.findActivity
import com.kharcha.app.ui.components.Btn
import com.kharcha.app.ui.components.BtnSize
import com.kharcha.app.ui.components.BtnStyle
import com.kharcha.app.ui.components.Gap
import com.kharcha.app.ui.components.KharchaLogo
import com.kharcha.app.ui.components.ShapeIcon
import com.kharcha.app.ui.habit.Mascot
import com.kharcha.app.ui.icons.Ic
import com.kharcha.app.ui.nav.LocalContainer
import kotlinx.coroutines.launch

private data class Intro(val title: String, val text: String)

private val intros = listOf(
    Intro("Know where your money goes", "Write down what you spend in a few seconds. Kharcha shows you the month in pictures, so the leaks are easy to see."),
    Intro("Share the house bills", "Make a Mandli with your flatmates or friends. Everyone adds what they paid, and Kharcha works out who pays whom."),
    Intro("Meet Gullu", "Log something every day and Gullu keeps your streak growing into a tree. Small habit, big difference."),
)

/** One of the pages a new install starts with. "Skip" jumps past the rest of them. */
@Composable
fun IntroPage(page: Int, onNext: () -> Unit, onSkip: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(horizontal = 24.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            Btn("Skip", onSkip, style = BtnStyle.TEXT, size = BtnSize.SM)
        }
        AnimatedContent(
            targetState = page,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            transitionSpec = { (fadeIn() + slideInHorizontally { it / 6 }) togetherWith fadeOut() },
            label = "intro",
        ) { shown ->
            val intro = intros[shown.coerceIn(0, intros.lastIndex)]
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Box(Modifier.height(200.dp), contentAlignment = Alignment.Center) {
                    when (shown) {
                        0 -> KharchaLogo(168.dp)
                        1 -> ShapeIcon(Ic.groups, size = 176.dp, shape = MaterialShapes.Clover4Leaf)
                        else -> Mascot(Mood.HAPPY, size = 176.dp)
                    }
                }
                Gap(36.dp)
                Text(intro.title, style = MaterialTheme.typography.headlineLarge, textAlign = TextAlign.Center)
                Gap(12.dp)
                Text(intro.text, style = MaterialTheme.typography.bodyLarge, color = scheme.onSurfaceVariant, textAlign = TextAlign.Center)
            }
        }
        // Which page this is: one long dot among short ones.
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
            intros.indices.forEach { index ->
                Box(
                    Modifier
                        .height(8.dp)
                        .width(if (index == page) 24.dp else 8.dp)
                        .clip(CircleShape)
                        .background(if (index == page) scheme.primary else scheme.surfaceContainerHighest),
                )
            }
        }
        Gap(20.dp)
        Btn(
            if (page == intros.lastIndex) "Get started" else "Next",
            onNext,
            modifier = Modifier.fillMaxWidth(),
            trailing = Ic.arrow_forward,
            size = BtnSize.LG,
        )
    }
}

/**
 * "Continue with Google", or skip. Signing in is only ever needed for a Mandli, and it can be
 * done later from there, so skipping costs nothing.
 */
@Composable
fun AccountPage(onDone: () -> Unit) {
    val app = LocalContainer.current
    val scheme = MaterialTheme.colorScheme
    val activity = LocalContext.current.findActivity()
    val scope = rememberCoroutineScope()
    val user by app.cloud.user.collectAsStateWithLifecycle()
    var busy by remember { mutableStateOf(false) }
    var problem by remember { mutableStateOf<String?>(null) }

    // Signed in (just now, or on an earlier try): nothing left to ask on this page.
    LaunchedEffect(user) { if (user != null) onDone() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(horizontal = 24.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            ShapeIcon(Ic.person, size = 132.dp, shape = MaterialShapes.Cookie9Sided)
            Gap(32.dp)
            Text("Sign in, or don't", style = MaterialTheme.typography.headlineLarge, textAlign = TextAlign.Center)
            Gap(12.dp)
            Text(
                "Your own sheets stay on this phone either way and are never uploaded. A Google sign-in is only needed for a Mandli, because a group shared between phones has to live online.",
                style = MaterialTheme.typography.bodyLarge,
                color = scheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            val message = problem
            if (!message.isNullOrBlank()) {
                Gap(14.dp)
                Text(message, style = MaterialTheme.typography.bodyMedium, color = scheme.error, textAlign = TextAlign.Center)
            }
        }
        Btn(
            if (busy) "Signing in" else "Continue with Google",
            {
                if (activity != null && !busy) {
                    busy = true
                    problem = null
                    scope.launch {
                        problem = app.cloud.signIn(activity)
                        busy = false
                    }
                }
            },
            modifier = Modifier.fillMaxWidth(),
            icon = Ic.person,
            size = BtnSize.LG,
            enabled = !busy,
        )
        Gap(8.dp)
        Btn("Skip for now", onDone, style = BtnStyle.TEXT)
        Gap(4.dp)
        Text("You can sign in later from Mandli.", style = MaterialTheme.typography.bodySmall, color = scheme.onSurfaceVariant)
    }
}
