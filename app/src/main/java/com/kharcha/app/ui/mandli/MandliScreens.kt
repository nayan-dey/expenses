package com.kharcha.app.ui.mandli

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kharcha.app.core.model.Mandli
import com.kharcha.app.core.model.MandliEntry
import com.kharcha.app.core.model.Transfer
import com.kharcha.app.core.util.Currencies
import com.kharcha.app.core.util.Dates
import com.kharcha.app.core.util.Money
import com.kharcha.app.domain.mandliBalances
import com.kharcha.app.domain.mandliMonth
import com.kharcha.app.domain.mandliWrap
import com.kharcha.app.domain.settlePlan
import com.kharcha.app.platform.Qr
import com.kharcha.app.platform.findActivity
import com.kharcha.app.ui.components.AppBar
import com.kharcha.app.ui.components.Btn
import com.kharcha.app.ui.components.BtnSize
import com.kharcha.app.ui.components.BtnStyle
import com.kharcha.app.ui.components.Chevron
import com.kharcha.app.ui.components.ConfirmDialog
import com.kharcha.app.ui.components.EmptyState
import com.kharcha.app.ui.components.Eyebrow
import com.kharcha.app.ui.components.FieldKind
import com.kharcha.app.ui.components.Foot
import com.kharcha.app.ui.components.Gap
import com.kharcha.app.ui.components.GroupItem
import com.kharcha.app.ui.components.HIDDEN_AMOUNT
import com.kharcha.app.ui.components.HeroAmount
import com.kharcha.app.ui.components.HeroCard
import com.kharcha.app.ui.components.IconBtn
import com.kharcha.app.ui.components.IconBtnStyle
import com.kharcha.app.ui.components.KCard
import com.kharcha.app.ui.components.KField
import com.kharcha.app.ui.components.KGroup
import com.kharcha.app.ui.components.KMenu
import com.kharcha.app.ui.components.KSheet
import com.kharcha.app.ui.components.MenuItem
import com.kharcha.app.ui.components.PromptDialog
import com.kharcha.app.ui.components.RowContent
import com.kharcha.app.ui.components.ScreenColumn
import com.kharcha.app.ui.components.SectionHeader
import com.kharcha.app.ui.components.ShapeAvatar
import com.kharcha.app.ui.components.money
import com.kharcha.app.ui.components.rememberHaptics
import com.kharcha.app.ui.components.rememberNow
import com.kharcha.app.ui.icons.Ic
import com.kharcha.app.ui.nav.AccountRoute
import com.kharcha.app.ui.nav.LocalContainer
import com.kharcha.app.ui.nav.LocalMessenger
import com.kharcha.app.ui.nav.LocalNav
import com.kharcha.app.ui.nav.MandliEntryRoute
import com.kharcha.app.ui.nav.MandliRoute
import com.kharcha.app.ui.theme.KharchaTheme
import com.kharcha.app.ui.theme.KharchaType
import com.kharcha.app.ui.theme.LocalSensitive
import java.time.LocalDate
import java.time.LocalTime
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** An amount as text, or dots in Sensitive mode. A plain function, so it can be used inside list operations. */
private fun shown(amount: Long, code: String, hidden: Boolean): String = if (hidden) HIDDEN_AMOUNT else Money.format(amount, code)

/** Hands a piece of text to WhatsApp or any other app the person picks. */
private fun shareText(context: Context, text: String, title: String) {
    val send = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
    }
    runCatching { context.startActivity(Intent.createChooser(send, title)) }
}

/** "Continue with Google", for the places inside the app where a sign-in is needed. Problems go to the snackbar. */
@Composable
fun SignInButton(modifier: Modifier = Modifier) {
    val app = LocalContainer.current
    val messenger = LocalMessenger.current
    val activity = LocalContext.current.findActivity()
    val scope = rememberCoroutineScope()
    var busy by remember { mutableStateOf(false) }
    Btn(
        if (busy) "Signing in" else "Continue with Google",
        {
            if (activity != null && !busy) {
                busy = true
                scope.launch {
                    val problem = app.cloud.signIn(activity)
                    busy = false
                    if (!problem.isNullOrBlank()) messenger.show(problem)
                }
            }
        },
        modifier = modifier,
        icon = Ic.person,
        enabled = !busy,
    )
}

/**
 * Every Mandli you are in. A Mandli is a group that shares expenses and lives online, so this
 * is the one screen of the app that asks for a sign-in: skipped at the start, it is asked here.
 */
@Composable
fun MandliListScreen() {
    val app = LocalContainer.current
    val nav = LocalNav.current
    val cloud = app.cloud
    val user by cloud.user.collectAsStateWithLifecycle()
    val mandlis by cloud.mandlis.collectAsStateWithLifecycle()
    val settings by app.settings.settings.collectAsStateWithLifecycle()
    var creating by remember { mutableStateOf(false) }
    var joining by remember { mutableStateOf(false) }
    val currency = settings.preferredCurrency.ifBlank { Currencies.ofPhone() }

    ScreenColumn {
        AppBar(
            onBack = { nav.back() },
            title = "Groups",
            subtitle = user?.name.orEmpty(),
            actions = { if (cloud.available) IconBtn(Ic.person, "Account", { nav.go(AccountRoute) }) },
        )
        val list = mandlis
        when {
            !cloud.available -> EmptyState(
                title = "Groups are not switched on yet",
                text = "This build of Kharcha was made without a cloud project, so shared groups cannot work in it. Everything else works as always.",
                icon = Ic.cloud_off,
            )
            user == null -> EmptyState(
                title = "Sign in to use groups",
                text = "A group is a group that shares expenses: flatmates, a trip, a team lunch. It is shared between phones, so it lives online and needs to know who is who. Your own sheets stay on this phone and are never uploaded.",
                icon = Ic.groups,
                action = { SignInButton() },
            )
            list == null -> Foot("Looking for your groups.")
            list.isEmpty() -> EmptyState(
                title = "Start your first group",
                text = "Make one for your flat or your trip and invite the others with a code or a QR. Everyone adds what they paid, and Kharcha works out who pays whom.",
                icon = Ic.groups,
                action = {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Btn("Create", { creating = true }, icon = Ic.add)
                        Btn("Join", { joining = true }, icon = Ic.qr_code_scanner, style = BtnStyle.TONAL)
                    }
                },
            )
            else -> {
                KGroup {
                    list.forEachIndexed { index, mandli ->
                        GroupItem(index, list.size, onClick = { nav.go(MandliRoute(mandli.id)) }) {
                            RowContent(
                                title = mandli.name,
                                subtitle = mandli.members.joinToString(", ") { it.name.substringBefore(' ') },
                                leading = { ShapeAvatar(mandli.name, mandli.id) },
                                trailing = { Chevron() },
                            )
                        }
                    }
                }
                Row(Modifier.padding(horizontal = 16.dp, vertical = 14.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Btn("Create", { creating = true }, icon = Ic.add, size = BtnSize.SM)
                    Btn("Join", { joining = true }, icon = Ic.qr_code_scanner, style = BtnStyle.TONAL, size = BtnSize.SM)
                }
                Foot("A group is online so every member sees the same list. An expense added with no network is kept on this phone and sent when the network is back.")
            }
        }
    }

    if (creating) {
        PromptDialog(
            title = "New group",
            label = "Name",
            initial = "",
            kind = FieldKind.NAME,
            text = "Like \"Flat 402\" or \"Goa trip\". It will count in $currency. You invite the others next.",
            confirm = "Create",
            onConfirm = { name ->
                if (name.isNotBlank()) {
                    val id = cloud.createMandli(name.trim(), currency, settings.myUpi)
                    if (id != null) nav.go(MandliRoute(id, invite = true))
                }
            },
            onDismiss = { creating = false },
        )
    }
    if (joining) {
        JoinDialog(
            onJoined = { id ->
                joining = false
                nav.go(MandliRoute(id))
            },
            onDismiss = { joining = false },
        )
    }
}

/** Type the six-letter code, or scan the QR another member is showing. */
@Composable
private fun JoinDialog(onJoined: (String) -> Unit, onDismiss: () -> Unit) {
    val app = LocalContainer.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var code by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var problem by remember { mutableStateOf<String?>(null) }

    fun join(typed: String) {
        if (busy) return
        busy = true
        problem = null
        scope.launch {
            val result = app.cloud.join(typed, app.settings.current.myUpi)
            busy = false
            result.fold(onSuccess = onJoined, onFailure = { problem = it.message })
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Join a group") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Ask someone in the group for its code, or scan the QR on their phone.")
                KField(code, { code = Qr.clean(it) }, "Code", error = problem, supporting = "Six letters and digits", last = true)
                Btn(
                    "Scan a QR code",
                    {
                        Qr.scan(
                            context,
                            onCode = { scanned ->
                                code = Qr.codeFrom(scanned)
                                if (code.length == Qr.CODE_LENGTH) join(code) else problem = "That QR is not a group invitation."
                            },
                            onProblem = { problem = it },
                        )
                    },
                    icon = Ic.qr_code_scanner,
                    style = BtnStyle.TONAL,
                    size = BtnSize.SM,
                )
            }
        },
        confirmButton = { TextButton(onClick = { join(code) }, enabled = !busy && code.length == Qr.CODE_LENGTH) { Text(if (busy) "Joining" else "Join") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}

/** A QR code drawn square by square. It always sits on white, in both themes, so cameras can read it. */
@Composable
private fun QrPicture(text: String, modifier: Modifier = Modifier, side: Dp = 208.dp) {
    val squares = remember(text) { Qr.squares(text) }
    Box(
        modifier
            .clip(MaterialTheme.shapes.medium)
            .background(Color.White)
            .padding(10.dp)
            .semantics { contentDescription = "QR code to join this group" },
    ) {
        Canvas(Modifier.size(side)) {
            val grid = squares ?: return@Canvas
            val cell = size.minDimension / grid.size
            grid.forEachIndexed { y, row ->
                row.forEachIndexed { x, dark ->
                    // A hair bigger than the cell, so no white lines show between squares.
                    if (dark) drawRect(Color.Black, topLeft = Offset(x * cell, y * cell), size = Size(cell + 0.5f, cell + 0.5f))
                }
            }
        }
    }
}

/** The message that goes to a chat app when somebody is invited. */
private fun inviteMessage(mandli: Mandli): String =
    "Join our group \"${mandli.name}\" on Kharcha to share expenses.\n\nCode: ${mandli.code}\n\nGet the app: https://github.com/nayan-dey/expenses/releases/latest/download/kharcha.apk\nThen open Groups, tap Join and type the code."

/**
 * The QR and the code, on the group's own page: a flatmate standing next to you can scan it
 * straight off the screen, without anybody opening the invite sheet first.
 */
@Composable
private fun InviteCard(mandli: Mandli, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    KCard(modifier.fillMaxWidth(), padding = 16.dp) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            QrPicture(Qr.inviteLink(mandli.code), side = 116.dp)
            Column(Modifier.weight(1f)) {
                Eyebrow("Code")
                Text(mandli.code.chunked(3).joinToString(" "), style = MaterialTheme.typography.headlineSmall, maxLines = 1)
                Gap(4.dp)
                Text(
                    "In Kharcha they open Groups, tap Join, and scan this or type the code.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Gap(8.dp)
                Btn("Send", { shareText(context, inviteMessage(mandli), "Invite to ${mandli.name}") }, icon = Ic.share, style = BtnStyle.TONAL, size = BtnSize.SM)
            }
        }
    }
}

/** The invitation: the QR, the code in big letters, and a message to send. */
@Composable
private fun InviteSheet(mandli: Mandli, onDismiss: () -> Unit) {
    val context = LocalContext.current
    KSheet(onDismiss, "Invite to ${mandli.name}") {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            QrPicture(Qr.inviteLink(mandli.code))
            Gap(16.dp)
            Eyebrow("Code")
            Text(mandli.code.chunked(3).joinToString(" "), style = MaterialTheme.typography.displaySmall)
            Gap(8.dp)
            Text(
                "In Kharcha they open Groups, tap Join, and scan this or type the code.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            Gap(16.dp)
            Btn(
                "Send the invitation",
                {
                    shareText(context, inviteMessage(mandli), "Invite to ${mandli.name}")
                },
                icon = Ic.share,
            )
            Gap(24.dp)
        }
    }
}

/** What can be done about one line of "who pays whom". */
@Composable
private fun TransferSheet(mandli: Mandli, transfer: Transfer, me: String, onPaid: () -> Unit, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val messenger = LocalMessenger.current
    val hidden = LocalSensitive.current
    val from = mandli.nameOf(transfer.from, me)
    val to = mandli.nameOf(transfer.to, me)
    val receiver = mandli.member(transfer.to)
    KSheet(onDismiss, "$from ${if (transfer.from == me) "pay" else "pays"} $to ${money(transfer.amount, mandli.currency)}") {
        Column(Modifier.padding(horizontal = 24.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (transfer.from == me && mandli.currency == "INR" && !receiver?.upi.isNullOrBlank()) {
                Btn(
                    "Pay by UPI",
                    {
                        // Opens the phone's UPI app with the receiver and the amount already filled in.
                        val uri = Uri.Builder().scheme("upi").authority("pay")
                            .appendQueryParameter("pa", receiver?.upi.orEmpty())
                            .appendQueryParameter("pn", receiver?.name.orEmpty())
                            .appendQueryParameter("am", Money.plain(transfer.amount, "INR"))
                            .appendQueryParameter("cu", "INR")
                            .appendQueryParameter("tn", mandli.name)
                            .build()
                        val ok = runCatching { context.startActivity(Intent.createChooser(Intent(Intent.ACTION_VIEW, uri), "Pay with")) }.isSuccess
                        if (!ok) messenger.show("No UPI app found on this phone")
                    },
                    modifier = Modifier.fillMaxWidth(),
                    icon = Ic.payments,
                )
            }
            if (transfer.to == me) {
                Btn(
                    "Send a reminder",
                    {
                        shareText(
                            context,
                            "Hi ${mandli.nameOf(transfer.from)}, a reminder from our group \"${mandli.name}\": you owe me ${shown(transfer.amount, mandli.currency, hidden)}. Thanks!",
                            "Remind ${mandli.nameOf(transfer.from)}",
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    icon = Ic.share,
                    style = BtnStyle.TONAL,
                )
            }
            Btn(
                "Mark as paid",
                {
                    onDismiss()
                    onPaid()
                },
                modifier = Modifier.fillMaxWidth(),
                icon = Ic.check_circle,
                style = if (transfer.from == me || transfer.to == me) BtnStyle.FILLED else BtnStyle.TONAL,
            )
            Text(
                "\"Mark as paid\" writes the payment into the group for everyone. Kharcha cannot see whether money really moved, so tap it only once it has.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Gap(16.dp)
        }
    }
}

/** One Mandli: where you stand, who pays whom, the members, and every expense. */
@Composable
fun MandliScreen(key: MandliRoute) {
    val app = LocalContainer.current
    val nav = LocalNav.current
    val messenger = LocalMessenger.current
    val haptics = rememberHaptics()
    val context = LocalContext.current
    val scheme = MaterialTheme.colorScheme
    val hidden = LocalSensitive.current
    val cloud = app.cloud
    val now = rememberNow()
    val user by cloud.user.collectAsStateWithLifecycle()
    val mandlis by cloud.mandlis.collectAsStateWithLifecycle()
    val entryFlow = remember(key.id) { cloud.entries(key.id) }
    val loaded by entryFlow.collectAsStateWithLifecycle(initialValue = null)

    var inviting by remember { mutableStateOf(key.invite) }
    var menu by remember { mutableStateOf(false) }
    var renaming by remember { mutableStateOf(false) }
    var leaving by remember { mutableStateOf(false) }
    var acting by remember { mutableStateOf<Transfer?>(null) }
    var removing by remember { mutableStateOf<MandliEntry?>(null) }

    val me = user?.uid
    val mandli = mandlis?.firstOrNull { it.id == key.id }
    // A Mandli just made or just joined takes a moment to show up in the list: wait before giving up on it.
    var patient by remember { mutableStateOf(true) }
    LaunchedEffect(Unit) {
        delay(5000L)
        patient = false
    }
    // Signed out, or no longer a member (you left, or someone else's list came back without it).
    val gone = me == null || (mandlis != null && mandli == null && !patient)
    if (gone) {
        LaunchedEffect(Unit) { nav.back() }
        return
    }
    if (mandli == null || me == null) {
        ScreenColumn {
            AppBar(onBack = { nav.back() }, title = "Group")
            Foot("Opening the group.")
        }
        return
    }

    val entries = loaded.orEmpty()
    val code = mandli.currency
    val balances = remember(entries) { mandliBalances(entries) }
    val plan = remember(balances) { settlePlan(balances) }
    val monthStart = remember(now) { Dates.startOfDay(Dates.dateOf(now).withDayOfMonth(1)) }
    val month = remember(entries, monthStart) { mandliMonth(entries, monthStart, Long.MAX_VALUE) }
    val mine = balances[me] ?: 0L

    ScreenColumn {
        AppBar(
            onBack = { nav.back() },
            title = mandli.name,
            subtitle = "${mandli.members.size} ${if (mandli.members.size == 1) "member" else "members"} · code ${mandli.code}",
            actions = {
                IconBtn(Ic.group_add, "Invite", { inviting = true }, style = IconBtnStyle.TONAL)
                Box {
                    IconBtn(Ic.more_vert, "More", { menu = true })
                    KMenu(menu, { menu = false }) {
                        MenuItem("Share this month", Ic.share, {
                            menu = false
                            shareText(context, mandliWrap(mandli, month, plan, monthStart), "Share ${mandli.name}")
                        })
                        MenuItem("Rename", Ic.edit, {
                            menu = false
                            renaming = true
                        })
                        MenuItem("Leave this group", Ic.logout, {
                            menu = false
                            leaving = true
                        }, danger = true)
                    }
                }
            },
        )
        HeroCard(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
            val soft = KharchaTheme.extras.onHero.copy(alpha = 0.75f)
            Eyebrow(
                when {
                    mine > 0L -> "You get back"
                    mine < 0L -> "You owe"
                    else -> "Where you stand"
                },
                color = soft,
            )
            Gap(4.dp)
            HeroAmount(if (mine == 0L) "All square" else money(kotlin.math.abs(mine), code))
            Gap(10.dp)
            Eyebrow("Spent together in ${Dates.monthYear(monthStart)}", color = soft)
            Text(money(month.total, code), style = KharchaType.amount)
            Gap(14.dp)
            Btn("Add an expense", { nav.go(MandliEntryRoute(mandli.id)) }, icon = Ic.add, style = BtnStyle.HERO, size = BtnSize.SM)
        }
        if (mandli.members.size == 1) {
            Foot("You are the only one here. Tap the invite button at the top to bring the others in.")
        }

        SectionHeader("Who pays whom")
        if (plan.isEmpty()) {
            Foot(if (entries.isEmpty()) "Nothing to settle yet. Add the first expense." else "Everyone is square. Nobody owes anybody.")
        } else {
            KGroup {
                plan.forEachIndexed { index, transfer ->
                    val from = mandli.nameOf(transfer.from, me)
                    val mineToPay = transfer.from == me
                    GroupItem(index, plan.size, onClick = { acting = transfer }) {
                        RowContent(
                            title = "$from ${if (mineToPay) "pay" else "pays"} ${mandli.nameOf(transfer.to, me)}",
                            subtitle = if (mineToPay) "Tap to pay or mark as paid" else if (transfer.to == me) "Tap to remind or mark as paid" else "Between the two of them",
                            leading = { ShapeAvatar(mandli.nameOf(transfer.from), transfer.from, size = 40.dp) },
                            trailing = {
                                Text(
                                    shown(transfer.amount, code, hidden),
                                    style = KharchaType.amount,
                                    color = if (mineToPay) KharchaTheme.extras.expense else if (transfer.to == me) KharchaTheme.extras.income else scheme.onSurface,
                                    maxLines = 1,
                                )
                            },
                        )
                    }
                }
            }
            Foot("These are the fewest payments that make everyone square, however many bills there were.")
        }

        SectionHeader("Members")
        KGroup {
            mandli.members.forEachIndexed { index, member ->
                val balance = balances[member.uid] ?: 0L
                GroupItem(index, mandli.members.size) {
                    RowContent(
                        title = if (member.uid == me) "${member.name} (you)" else member.name,
                        subtitle = "Paid ${shown(month.paid[member.uid] ?: 0L, code, hidden)} this month, used ${shown(month.used[member.uid] ?: 0L, code, hidden)}",
                        leading = { ShapeAvatar(member.name, member.uid, size = 40.dp) },
                        trailing = {
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    if (balance == 0L) "Square" else shown(kotlin.math.abs(balance), code, hidden),
                                    style = KharchaType.amount,
                                    color = if (balance > 0L) KharchaTheme.extras.income else if (balance < 0L) KharchaTheme.extras.expense else scheme.onSurfaceVariant,
                                    maxLines = 1,
                                )
                                if (balance != 0L) {
                                    Text(if (balance > 0L) "gets back" else "owes", style = MaterialTheme.typography.labelSmall, color = scheme.onSurfaceVariant)
                                }
                            }
                        },
                    )
                }
            }
        }

        SectionHeader("Invite")
        InviteCard(mandli, Modifier.padding(horizontal = 16.dp))

        SectionHeader("Expenses · ${entries.size}")
        if (loaded == null) {
            Foot("Loading.")
        } else if (entries.isEmpty()) {
            Foot("Nothing here yet. Whoever pays for something the group shares adds it, and picks who it is split between.")
        } else {
            KGroup {
                entries.forEachIndexed { index, entry ->
                    val share = entry.shares[me] ?: 0L
                    val wait = if (entry.waiting) " · waiting to send" else ""
                    GroupItem(index, entries.size, onClick = {
                        when {
                            !entry.settle -> nav.go(MandliEntryRoute(mandli.id, entry.id))
                            entry.by == me -> removing = entry
                            // Somebody else recorded this payment: only they can take it back.
                            else -> messenger.show("Only ${mandli.nameOf(entry.by, me)}, who recorded this payment, can remove it.")
                        }
                    }) {
                        if (entry.settle) {
                            val receiver = entry.shares.keys.firstOrNull().orEmpty()
                            RowContent(
                                title = "${mandli.nameOf(entry.paidBy, me)} paid ${mandli.nameOf(receiver, me)}",
                                subtitle = "Settled up · ${Dates.medium(entry.at)}$wait",
                                trailing = { Text(shown(entry.amount, code, hidden), style = KharchaType.amount, color = scheme.onSurfaceVariant, maxLines = 1) },
                            )
                        } else {
                            RowContent(
                                title = entry.note.ifBlank { "Expense" },
                                subtitle = "${mandli.nameOf(entry.paidBy, me)} paid · split ${entry.shares.size} ${if (entry.shares.size == 1) "way" else "ways"} · ${Dates.dayMonth(entry.at)}$wait",
                                trailing = {
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(shown(entry.amount, code, hidden), style = KharchaType.amount, maxLines = 1)
                                        Text(
                                            if (share > 0L) "your part ${shown(share, code, hidden)}" else "not yours",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = scheme.onSurfaceVariant,
                                        )
                                    }
                                },
                            )
                        }
                    }
                }
            }
        }
    }

    if (inviting) InviteSheet(mandli, onDismiss = { inviting = false })
    val transfer = acting
    if (transfer != null) {
        TransferSheet(
            mandli = mandli,
            transfer = transfer,
            me = me,
            onPaid = {
                cloud.saveEntry(
                    mandli.id,
                    MandliEntry(settle = true, note = "Settled up", amount = transfer.amount, paidBy = transfer.from, shares = mapOf(transfer.to to transfer.amount), at = app.now()),
                )
                haptics.confirm()
                messenger.show("Recorded: ${mandli.nameOf(transfer.from, me)} paid ${mandli.nameOf(transfer.to, me)}")
            },
            onDismiss = { acting = null },
        )
    }
    val payment = removing
    if (payment != null) {
        ConfirmDialog(
            title = "Remove this payment?",
            text = "It disappears for everyone in the group, and the balance it settled comes back.",
            confirm = "Remove",
            danger = true,
            onConfirm = {
                cloud.setDeleted(mandli.id, payment.id, true)
                messenger.show("Payment removed", "Undo") { cloud.setDeleted(mandli.id, payment.id, false) }
            },
            onDismiss = { removing = null },
        )
    }
    if (renaming) {
        PromptDialog(
            title = "Rename the group",
            label = "Name",
            initial = mandli.name,
            kind = FieldKind.NAME,
            onConfirm = { name -> if (name.isNotBlank()) cloud.rename(mandli.id, name.trim()) },
            onDismiss = { renaming = false },
        )
    }
    if (leaving) {
        ConfirmDialog(
            title = "Leave ${mandli.name}?",
            text = if (mine == 0L) {
                "It leaves your list. The others keep the group, and your name stays on the expenses you were part of."
            } else {
                "You are not square yet: ${if (mine > 0L) "the group owes you" else "you owe the group"} ${shown(kotlin.math.abs(mine), code, hidden)}. The others keep the group and that balance stays in it."
            },
            confirm = "Leave",
            danger = true,
            onConfirm = {
                cloud.leave(mandli.id)
                nav.back()
            },
            onDismiss = { leaving = false },
        )
    }
}

/** Today at this moment, or the chosen day at noon: an entry only needs a day. */
internal fun entryTime(day: LocalDate, now: Long): Long =
    if (day == Dates.dateOf(now)) now else Dates.millis(day, LocalTime.NOON)
