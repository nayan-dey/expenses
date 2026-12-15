package com.kharcha.app.ui.mandli

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kharcha.app.core.model.MandliEntry
import com.kharcha.app.core.util.Dates
import com.kharcha.app.core.util.Money
import com.kharcha.app.domain.equalShares
import com.kharcha.app.ui.components.AppBar
import com.kharcha.app.ui.components.Btn
import com.kharcha.app.ui.components.BtnSize
import com.kharcha.app.ui.components.ButtonGroup
import com.kharcha.app.ui.components.ChipRow
import com.kharcha.app.ui.components.DateDialog
import com.kharcha.app.ui.components.FieldKind
import com.kharcha.app.ui.components.FilterChip
import com.kharcha.app.ui.components.Foot
import com.kharcha.app.ui.components.Gap
import com.kharcha.app.ui.components.GroupOption
import com.kharcha.app.ui.components.IconBtn
import com.kharcha.app.ui.components.KField
import com.kharcha.app.ui.components.KGroup
import com.kharcha.app.ui.components.ScreenColumn
import com.kharcha.app.ui.components.SectionHeader
import com.kharcha.app.ui.components.SettingRow
import com.kharcha.app.ui.components.rememberHaptics
import com.kharcha.app.ui.icons.Ic
import com.kharcha.app.ui.nav.LocalContainer
import com.kharcha.app.ui.nav.LocalMessenger
import com.kharcha.app.ui.nav.LocalNav
import com.kharcha.app.ui.nav.MandliEntryRoute
import java.math.BigDecimal

/** What was typed in an amount box, in minor units, or null when it is not a positive number. */
private fun typedMinor(text: String, currency: String): Long? {
    val value: BigDecimal = text.replace(",", "").trim().toBigDecimalOrNull() ?: return null
    return if (value.signum() > 0) Money.toMinor(value, currency) else null
}

/**
 * The form for one shared expense: how much, what for, who paid, and who it is split between.
 * "Split between" starts with everyone ticked; untick the people who had no part in it, and
 * the bill divides by whoever is left: four ways, three ways, two.
 */
@Composable
fun MandliEntryScreen(key: MandliEntryRoute) {
    val app = LocalContainer.current
    val nav = LocalNav.current
    val messenger = LocalMessenger.current
    val haptics = rememberHaptics()
    val cloud = app.cloud
    val user by cloud.user.collectAsStateWithLifecycle()
    val mandlis by cloud.mandlis.collectAsStateWithLifecycle()
    val entryFlow = remember(key.mandliId) { cloud.entries(key.mandliId) }
    val loaded by entryFlow.collectAsStateWithLifecycle(initialValue = null)

    val me = user?.uid
    val mandli = mandlis?.firstOrNull { it.id == key.mandliId }
    if (me == null || (mandlis != null && mandli == null)) {
        LaunchedEffect(Unit) { nav.back() }
        return
    }
    val existing = if (key.entryId == null) null else loaded?.firstOrNull { it.id == key.entryId }
    // Wait for the Mandli, and for the entry being edited, before drawing the form.
    if (mandli == null || (key.entryId != null && loaded == null)) {
        ScreenColumn {
            AppBar(onBack = { nav.back() }, title = "Expense", eye = false)
            Foot("Loading.")
        }
        return
    }
    if (key.entryId != null && existing == null) {
        // Somebody else deleted it while it was open.
        LaunchedEffect(Unit) { nav.back() }
        return
    }

    val currency = mandli.currency
    // Only the person who added an expense may change or delete it. The database refuses anyone else too.
    if (existing != null && existing.by != me) {
        ScreenColumn {
            AppBar(onBack = { nav.back() }, title = "Expense", subtitle = mandli.name, eye = false)
            KGroup {
                SettingRow(0, 4, "Amount", icon = Ic.payments, value = Money.format(existing.amount, currency))
                SettingRow(1, 4, "What was it for", value = existing.note.ifBlank { "Expense" })
                SettingRow(2, 4, "Date", icon = Ic.calendar_month, value = Dates.medium(existing.at))
                SettingRow(3, 4, "Who paid", value = mandli.nameOf(existing.paidBy, me))
            }
            SectionHeader("Split between")
            KGroup {
                val parts = existing.shares.entries.sortedBy { it.key }
                parts.forEachIndexed { index, (uid, share) ->
                    SettingRow(index, parts.size, mandli.nameOf(uid, me), value = Money.format(share, currency))
                }
            }
            Foot("Added by ${mandli.nameOf(existing.by, me)}. Only the person who added an expense can change or delete it. If it is wrong, ask them.")
        }
        return
    }
    // Everyone who can be on this bill: today's members, plus anyone already on it who has since left.
    val people = remember(mandli, existing) {
        val extra = existing?.let { entry -> (entry.shares.keys + entry.paidBy).filter { uid -> mandli.members.none { it.uid == uid } } }.orEmpty()
        mandli.members.map { it.uid } + extra.distinct()
    }

    // An old entry counts as "typed amounts" when its shares are not what an equal split gives.
    val startsTyped = remember(existing) { existing != null && existing.shares != equalShares(existing.amount, existing.shares.keys) }
    var amount by remember(existing?.id) { mutableStateOf(existing?.let { Money.plain(it.amount, currency) }.orEmpty()) }
    var note by remember(existing?.id) { mutableStateOf(existing?.note.orEmpty()) }
    var paidBy by remember(existing?.id) { mutableStateOf(existing?.paidBy ?: me) }
    var among by remember(existing?.id) { mutableStateOf(existing?.shares?.keys?.toSet() ?: people.toSet()) }
    var typed by remember(existing?.id) { mutableStateOf(startsTyped) }
    var day by remember(existing?.id) { mutableStateOf(Dates.dateOf(existing?.at ?: app.now())) }
    var pickDay by remember { mutableStateOf(false) }
    val parts = remember(existing?.id) {
        mutableStateMapOf<String, String>().also { map -> if (startsTyped) existing?.shares?.forEach { (uid, share) -> map[uid] = Money.plain(share, currency) } }
    }

    val total = typedMinor(amount, currency)
    val shares: Map<String, Long> = when {
        total == null -> emptyMap()
        typed -> people.mapNotNull { uid -> typedMinor(parts[uid].orEmpty(), currency)?.let { uid to it } }.toMap()
        else -> equalShares(total, among)
    }
    val typedSum = shares.values.sum()
    val problem = when {
        total == null -> "Type the amount."
        typed && typedSum != total -> {
            val gap = total - typedSum
            if (gap > 0) "${Money.format(gap, currency)} is still not given to anyone." else "That is ${Money.format(-gap, currency)} more than the bill."
        }
        shares.isEmpty() -> "Pick at least one person to split it between."
        else -> null
    }

    fun save() {
        val sum = total ?: return
        if (problem != null) {
            messenger.show(problem)
            return
        }
        val at = if (existing != null && Dates.dateOf(existing.at) == day) existing.at else entryTime(day, app.now())
        cloud.saveEntry(
            mandli.id,
            MandliEntry(id = existing?.id.orEmpty(), note = note.trim(), amount = sum, paidBy = paidBy, shares = shares, at = at, by = existing?.by.orEmpty()),
        )
        haptics.confirm()
        nav.back()
        messenger.show(if (existing == null) "Added to ${mandli.name}" else "Saved")
    }

    ScreenColumn {
        AppBar(
            onBack = { nav.back() },
            title = if (existing == null) "New expense" else "Expense",
            subtitle = mandli.name,
            eye = false,
            actions = {
                if (existing != null) {
                    IconBtn(Ic.delete, "Delete this expense", {
                        cloud.setDeleted(mandli.id, existing.id, true)
                        nav.back()
                        messenger.show("Expense deleted", "Undo") { cloud.setDeleted(mandli.id, existing.id, false) }
                    })
                }
            },
        )
        Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            KField(amount, { amount = it }, "Amount", kind = FieldKind.MONEY, prefix = Money.symbol(currency))
            KField(note, { note = it }, "What was it for", supporting = "Groceries, electricity bill, dinner", last = true)
        }
        Gap(6.dp)
        KGroup {
            SettingRow(0, 1, "Date", icon = Ic.calendar_month, value = Dates.medium(Dates.startOfDay(day)), onClick = { pickDay = true })
        }

        SectionHeader("Who paid")
        ChipRow {
            people.forEach { uid ->
                FilterChip(mandli.nameOf(uid, me), selected = paidBy == uid, onClick = { paidBy = uid })
            }
        }

        SectionHeader("Split between")
        ButtonGroup(
            options = listOf(GroupOption("Equally"), GroupOption("Type amounts")),
            selectedIndex = if (typed) 1 else 0,
            onSelect = { typed = it == 1 },
            modifier = Modifier.padding(horizontal = 16.dp),
        )
        Gap(10.dp)
        if (typed) {
            Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                people.forEach { uid ->
                    KField(parts[uid].orEmpty(), { parts[uid] = it }, mandli.nameOf(uid, me), kind = FieldKind.MONEY, prefix = Money.symbol(currency))
                }
            }
            Foot("Leave a box empty for someone who had no part in it. The amounts must add up to the bill.")
        } else {
            ChipRow {
                people.forEach { uid ->
                    FilterChip(
                        mandli.nameOf(uid, me),
                        selected = uid in among,
                        onClick = { among = if (uid in among) among - uid else among + uid },
                    )
                }
            }
            val each = shares.values.maxOrNull()
            Foot(
                when {
                    among.isEmpty() -> "Pick at least one person."
                    each == null -> "Split ${among.size} ${if (among.size == 1) "way" else "ways"}. Untick anyone who had no part in it."
                    else -> "Split ${among.size} ${if (among.size == 1) "way" else "ways"}: ${Money.format(each, currency)} each. Untick anyone who had no part in it."
                },
            )
        }

        if (problem != null && total != null) {
            Text(problem, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(horizontal = 22.dp, vertical = 4.dp))
        }
        Gap(10.dp)
        Btn(
            if (existing == null) "Add to the Mandli" else "Save",
            { save() },
            modifier = Modifier
                .padding(horizontal = 16.dp),
            icon = Ic.check,
            size = BtnSize.LG,
        )
    }

    if (pickDay) DateDialog(day, onPick = { day = it }, onDismiss = { pickDay = false })
}
