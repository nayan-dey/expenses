package com.kharcha.app.ui.onboarding

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.graphics.shapes.RoundedPolygon
import com.kharcha.app.ui.components.Btn
import com.kharcha.app.ui.components.BtnStyle
import com.kharcha.app.ui.components.Eyebrow
import com.kharcha.app.ui.components.Gap
import com.kharcha.app.ui.components.KSheet
import com.kharcha.app.ui.components.ShapeIcon
import com.kharcha.app.ui.icons.Ic

private class TourStep(val icon: Ic, val shape: RoundedPolygon, val title: String, val text: String)

/**
 * The tour: four cards that say, in plain words, what a sheet is, how to add something, where
 * the pictures are and how to share costs. It opens by itself the first time the home screen
 * is shown, and again from Settings, "How Kharcha works". One idea per card, and "Skip the
 * tour" is always there.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun TourSheet(onDone: () -> Unit) {
    val steps = listOf(
        TourStep(
            Ic.description, MaterialShapes.Cookie9Sided, "A sheet is a notebook",
            "Each sheet is one notebook of money with its own total: Personal for your own spending, Home for the house, Goa for a trip. Most people need just one. You can make more any time.",
        ),
        TourStep(
            Ic.add_circle, MaterialShapes.Sunny, "Add in a few seconds",
            "Tap the + at the bottom for something you spent. Drag the + upwards and let go for money you received. Type the amount, pick a category, done.",
        ),
        TourStep(
            Ic.pie_chart, MaterialShapes.Clover4Leaf, "See where it goes",
            "Home shows each of the last seven days as a bar, and this month as a ring cut by category. Open a sheet for its full list, its stats and its trends.",
        ),
        TourStep(
            Ic.groups, MaterialShapes.Cookie9Sided, "Share costs with people",
            "Friends is for a bill you split now and then. Groups is for people who share costs all the time, like flatmates: everyone adds what they paid and Kharcha says who pays whom.",
        ),
    )
    var step by rememberSaveable { mutableIntStateOf(0) }
    val last = step >= steps.lastIndex
    val scheme = MaterialTheme.colorScheme

    KSheet(onDone) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Eyebrow("How Kharcha works · ${step + 1} of ${steps.size}")
            Gap(16.dp)
            AnimatedContent(step, transitionSpec = { fadeIn() togetherWith fadeOut() }, label = "tour") { shown ->
                val card = steps[shown.coerceIn(0, steps.lastIndex)]
                Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    ShapeIcon(card.icon, size = 104.dp, shape = card.shape)
                    Gap(20.dp)
                    Text(card.title, style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center)
                    Gap(8.dp)
                    Text(card.text, style = MaterialTheme.typography.bodyLarge, color = scheme.onSurfaceVariant, textAlign = TextAlign.Center)
                }
            }
            Gap(20.dp)
            // Which card this is: one long dot among short ones.
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                steps.indices.forEach { index ->
                    Box(
                        Modifier
                            .height(8.dp)
                            .width(if (index == step) 24.dp else 8.dp)
                            .clip(CircleShape)
                            .background(if (index == step) scheme.primary else scheme.outlineVariant),
                    )
                }
            }
            Gap(20.dp)
            Btn(
                if (last) "Got it" else "Next",
                { if (last) onDone() else step += 1 },
                modifier = Modifier.fillMaxWidth(),
                trailing = if (last) Ic.check else Ic.arrow_forward,
            )
            if (!last) {
                Gap(4.dp)
                Btn("Skip the tour", onDone, style = BtnStyle.TEXT)
            }
            Gap(20.dp)
        }
    }
}
