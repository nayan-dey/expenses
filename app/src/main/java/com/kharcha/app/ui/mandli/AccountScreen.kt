package com.kharcha.app.ui.mandli

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kharcha.app.ui.components.AppBar
import com.kharcha.app.ui.components.ConfirmDialog
import com.kharcha.app.ui.components.EmptyState
import com.kharcha.app.ui.components.Foot
import com.kharcha.app.ui.components.KGroup
import com.kharcha.app.ui.components.PromptDialog
import com.kharcha.app.ui.components.ScreenColumn
import com.kharcha.app.ui.components.SectionHeader
import com.kharcha.app.ui.components.SettingRow
import com.kharcha.app.ui.components.ShapeAvatar
import com.kharcha.app.ui.icons.Ic
import com.kharcha.app.ui.nav.LocalContainer
import com.kharcha.app.ui.nav.LocalMessenger
import com.kharcha.app.ui.nav.LocalNav
import kotlinx.coroutines.launch

/**
 * The Google sign-in: who is signed in, the UPI address shared with your Mandlis, signing out,
 * and deleting the account. None of this touches the sheets on the phone.
 */
@Composable
fun AccountScreen() {
    val app = LocalContainer.current
    val nav = LocalNav.current
    val messenger = LocalMessenger.current
    val scope = rememberCoroutineScope()
    val cloud = app.cloud
    val user by cloud.user.collectAsStateWithLifecycle()
    val settings by app.settings.settings.collectAsStateWithLifecycle()
    var editUpi by remember { mutableStateOf(false) }
    var confirmOut by remember { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf(false) }
    var deleting by remember { mutableStateOf(false) }

    ScreenColumn {
        AppBar(onBack = { nav.back() }, title = "Account", eye = false)
        val signedIn = user
        when {
            !cloud.available -> EmptyState(
                title = "No account in this build",
                text = "This build of Kharcha was made without a cloud project, so there is nothing to sign in to. Everything on this phone works as always.",
                icon = Ic.cloud_off,
            )
            signedIn == null -> EmptyState(
                title = "Not signed in",
                text = "Kharcha works without an account. A Google sign-in is only needed for a Mandli, a group that shares expenses between phones. Your own sheets are never uploaded.",
                icon = Ic.person,
                action = { SignInButton() },
            )
            else -> {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 22.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    ShapeAvatar(signedIn.name, signedIn.uid, size = 64.dp)
                    Column(Modifier.weight(1f)) {
                        Text(signedIn.name, style = MaterialTheme.typography.headlineSmall)
                        Text(signedIn.email, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                KGroup {
                    SettingRow(
                        0, 1, "Your UPI address",
                        icon = Ic.payments,
                        iconColor = Color(0xFF2FA866),
                        subtitle = "Shown to the people in your Mandlis, so they can pay you back in one tap",
                        value = settings.myUpi.ifBlank { "Not set" },
                        onClick = { editUpi = true },
                    )
                }
                Foot("What the cloud holds about you: your name and email from Google, the Mandlis you are in, their expenses, and this UPI address if you set one. Your own sheets, categories and backups are not there.")

                SectionHeader("Sign-in")
                KGroup {
                    SettingRow(0, 2, "Sign out", icon = Ic.logout, iconColor = Color(0xFF8E8E93), subtitle = "Your Mandlis stay, and come back when you sign in again", onClick = { confirmOut = true })
                    SettingRow(
                        1, 2, if (deleting) "Deleting" else "Delete my account",
                        icon = Ic.delete_forever,
                        iconColor = Color(0xFFEF5350),
                        subtitle = "Leaves every Mandli and removes the sign-in for good",
                        onClick = { if (!deleting) confirmDelete = true },
                    )
                }
                Foot("Deleting the account does not touch the sheets on this phone.")
            }
        }
    }

    if (editUpi) {
        PromptDialog(
            title = "Your UPI address",
            label = "UPI address",
            initial = settings.myUpi,
            text = "Like name@bank. Leave it empty to stop sharing it.",
            onConfirm = { typed ->
                val upi = typed.trim()
                app.settings.update { it.copy(myUpi = upi) }
                cloud.shareUpi(upi)
            },
            onDismiss = { editUpi = false },
        )
    }
    if (confirmOut) {
        ConfirmDialog(
            title = "Sign out?",
            text = "Mandli is put away until you sign in again. Nothing is deleted.",
            confirm = "Sign out",
            onConfirm = {
                cloud.signOut()
                messenger.show("Signed out")
            },
            onDismiss = { confirmOut = false },
        )
    }
    if (confirmDelete) {
        ConfirmDialog(
            title = "Delete your account?",
            text = "You leave every Mandli and your name there becomes \"Former member\". Expenses you added stay, because they are the other members' records too. This cannot be undone.",
            confirm = "Delete",
            danger = true,
            onConfirm = {
                deleting = true
                scope.launch {
                    val problem = cloud.deleteAccount()
                    deleting = false
                    messenger.show(problem ?: "Account deleted")
                }
            },
            onDismiss = { confirmDelete = false },
        )
    }
}
