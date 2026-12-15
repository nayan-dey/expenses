package com.kharcha.app.domain

import com.kharcha.app.core.model.Mandli
import com.kharcha.app.core.model.MandliEntry
import com.kharcha.app.core.model.Transfer
import com.kharcha.app.core.util.Dates
import com.kharcha.app.core.util.Money

/*
 * The sums of a Mandli. Pure functions: no cloud, no phone, so they are covered by plain tests.
 *
 * Example: four flatmates. Asha pays 1,200 for groceries, split between all four (300 each).
 * Asha is now owed 900: she paid 1,200 and used 300. Each of the others owes 300.
 */

/**
 * Splits an amount equally between these people, in minor units. When it does not divide
 * evenly the spare paise go one each to the first people in id order, so every phone works
 * out exactly the same shares and they always add up to the amount.
 */
fun equalShares(amount: Long, uids: Collection<String>): Map<String, Long> {
    val people = uids.distinct().sorted()
    if (people.isEmpty() || amount <= 0L) return emptyMap()
    val base = amount / people.size
    val spare = (amount % people.size).toInt()
    return people.mapIndexed { index, uid -> uid to base + if (index < spare) 1L else 0L }.toMap()
}

/**
 * Where everyone stands: a plus means the group owes this person money, a minus means this
 * person owes the group. The numbers always add up to zero.
 */
fun mandliBalances(entries: List<MandliEntry>): Map<String, Long> {
    val balance = HashMap<String, Long>()
    for (entry in entries) {
        if (entry.deleted || entry.paidBy.isBlank()) continue
        // The payer is credited with what the others' shares add up to, so a badly written
        // entry can never make money appear or vanish.
        val total = entry.shares.values.sum()
        balance[entry.paidBy] = (balance[entry.paidBy] ?: 0L) + total
        for ((uid, share) in entry.shares) balance[uid] = (balance[uid] ?: 0L) - share
    }
    return balance.filterValues { it != 0L }
}

/**
 * The fewest sensible payments that make everyone square: the person who owes the most pays
 * the person who is owed the most, and so on. With four people this is at most three payments,
 * however many bills there were.
 */
fun settlePlan(balances: Map<String, Long>): List<Transfer> {
    val order = compareByDescending<Pair<String, Long>> { it.second }.thenBy { it.first }
    val owing = balances.filterValues { it < 0L }.map { it.key to -it.value }.sortedWith(order).toMutableList()
    val owed = balances.filterValues { it > 0L }.map { it.key to it.value }.sortedWith(order).toMutableList()
    val plan = ArrayList<Transfer>()
    var i = 0
    var j = 0
    while (i < owing.size && j < owed.size) {
        val pay = minOf(owing[i].second, owed[j].second)
        if (pay > 0L) plan += Transfer(owing[i].first, owed[j].first, pay)
        owing[i] = owing[i].first to owing[i].second - pay
        owed[j] = owed[j].first to owed[j].second - pay
        if (owing[i].second == 0L) i++
        if (owed[j].second == 0L) j++
    }
    return plan
}

/** What one month looked like: the total, and per person what they paid and what they used. */
data class MandliMonth(
    val total: Long,
    val count: Int,
    val paid: Map<String, Long>,
    val used: Map<String, Long>,
)

/** Sums the expenses (not the payments between members) whose date falls in [from, to). */
fun mandliMonth(entries: List<MandliEntry>, from: Long, to: Long): MandliMonth {
    val paid = HashMap<String, Long>()
    val used = HashMap<String, Long>()
    var total = 0L
    var count = 0
    for (entry in entries) {
        if (entry.deleted || entry.settle || entry.at < from || entry.at >= to) continue
        val sum = entry.shares.values.sum()
        total += sum
        count++
        paid[entry.paidBy] = (paid[entry.paidBy] ?: 0L) + sum
        for ((uid, share) in entry.shares) used[uid] = (used[uid] ?: 0L) + share
    }
    return MandliMonth(total, count, paid, used)
}

/**
 * The month as a short message for the group chat: what was spent, who paid what, and who
 * should pay whom to be square.
 */
fun mandliWrap(mandli: Mandli, month: MandliMonth, plan: List<Transfer>, monthStart: Long): String {
    val code = mandli.currency
    val lines = ArrayList<String>()
    lines += "${mandli.name} · ${Dates.monthYear(monthStart)}"
    lines += "Spent together: ${Money.format(month.total, code)} in ${month.count} ${if (month.count == 1) "expense" else "expenses"}"
    if (month.paid.isNotEmpty()) {
        lines += ""
        lines += "Who paid"
        month.paid.entries.sortedByDescending { it.value }.forEach { lines += "• ${mandli.nameOf(it.key)}: ${Money.format(it.value, code)}" }
    }
    lines += ""
    if (plan.isEmpty()) {
        lines += "Everyone is square."
    } else {
        lines += "To settle up"
        plan.forEach { lines += "• ${mandli.nameOf(it.from)} pays ${mandli.nameOf(it.to)} ${Money.format(it.amount, code)}" }
    }
    lines += ""
    lines += "Tracked with Kharcha"
    return lines.joinToString("\n")
}
