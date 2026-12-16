package com.kharcha.app.platform

import android.content.Context
import android.content.Intent
import androidx.core.content.pm.ShortcutInfoCompat
import androidx.core.content.pm.ShortcutManagerCompat
import androidx.core.graphics.drawable.IconCompat
import com.kharcha.app.MainActivity
import com.kharcha.app.R

/**
 * The two entries that appear when the app's icon is held down on the phone's home screen:
 * "Add expense" and "Add income". They are set from code, not from an XML file, because an XML
 * shortcut must name the app id, and Dev and Stable have different ones.
 */
object Shortcuts {
    private const val IRIS = 0xFF4A52D8.toInt()

    fun install(context: Context) {
        runCatching {
            fun entry(id: String, label: String, icon: Int, action: String) =
                ShortcutInfoCompat.Builder(context, id)
                    .setShortLabel(label)
                    .setLongLabel(label)
                    .setIcon(IconCompat.createWithResource(context, icon).setTint(IRIS))
                    .setIntent(Intent(context, MainActivity::class.java).setAction(action).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP))
                    .build()
            ShortcutManagerCompat.setDynamicShortcuts(
                context,
                listOf(
                    entry("add_income", "Add income", R.drawable.ic_arrow_downward, Launch.NEW_INCOME),
                    entry("add_expense", "Add expense", R.drawable.ic_add, Launch.NEW_ITEM),
                ),
            )
        }
    }
}
