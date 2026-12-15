package com.kharcha.app.core.model

/*
 * A Mandli ("a circle of people") is a group that shares expenses: flatmates, a trip, a team
 * lunch. Unlike everything else in Kharcha it does NOT live in the files on this phone. It
 * lives in the cloud (data/Cloud.kt), because several phones must see the same list.
 *
 * These classes are plain values with no cloud code in them, so the sums in
 * domain/MandliMath.kt can be tested without a phone.
 */

/** One person in a Mandli. `uid` is the id their Google sign-in has in the cloud. */
data class Member(
    val uid: String,
    val name: String,
    /** Their UPI address, if they chose to share one with the group. */
    val upi: String = "",
)

data class Mandli(
    val id: String,
    val name: String,
    val currency: String,
    /** The six letters and digits someone types (or scans) to join. */
    val code: String,
    /** Who is in the group now. */
    val members: List<Member>,
    /** People who left. Kept so old expenses still show a name. */
    val past: List<Member> = emptyList(),
    val createdBy: String = "",
    val createdAt: Long = 0,
) {
    fun member(uid: String): Member? = members.firstOrNull { it.uid == uid } ?: past.firstOrNull { it.uid == uid }

    /** A name to show for this person; "You" for the person holding the phone. */
    fun nameOf(uid: String, me: String? = null): String = if (uid == me) "You" else member(uid)?.name ?: "Someone"
}

/**
 * One line in a Mandli: an expense somebody paid for the group, or a payment between two
 * members that settles a debt.
 *
 * An expense: `paidBy` paid `amount`, and `shares` says how much of it each person used.
 * A payment (`settle = true`): `paidBy` handed `amount` to the one person in `shares`.
 * Both move the balances the same way, which is why they share one class.
 */
data class MandliEntry(
    val id: String = "",
    val settle: Boolean = false,
    val note: String = "",
    /** Whole minor units (paise), like every amount in Kharcha. */
    val amount: Long = 0,
    val paidBy: String = "",
    val shares: Map<String, Long> = emptyMap(),
    val at: Long = 0,
    /** Who wrote this entry down (not always the one who paid). */
    val by: String = "",
    val editedAt: Long = 0,
    val deleted: Boolean = false,
    /** True while this phone has not reached the cloud yet: the entry is saved here and will be sent. */
    val waiting: Boolean = false,
)

/** "This person should pay that person this much." */
data class Transfer(val from: String, val to: String, val amount: Long)
