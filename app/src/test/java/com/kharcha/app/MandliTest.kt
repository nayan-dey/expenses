package com.kharcha.app

import com.kharcha.app.core.model.MandliEntry
import com.kharcha.app.core.model.Transfer
import com.kharcha.app.domain.equalShares
import com.kharcha.app.domain.mandliBalances
import com.kharcha.app.domain.mandliMonth
import com.kharcha.app.domain.settlePlan
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** The sums of a Mandli: equal shares, who stands where, and the payments that settle it. */
class MandliTest {

    private val four = listOf("asha", "bala", "chitra", "dev")

    private fun expense(amount: Long, paidBy: String, among: List<String>, at: Long = 1000) =
        MandliEntry(id = "e$amount$paidBy", amount = amount, paidBy = paidBy, shares = equalShares(amount, among), at = at)

    private fun payment(amount: Long, from: String, to: String) =
        MandliEntry(id = "p$amount$from", settle = true, amount = amount, paidBy = from, shares = mapOf(to to amount), at = 2000)

    @Test
    fun equalSharesAlwaysAddUpToTheBill() {
        assertEquals(mapOf("asha" to 300L, "bala" to 300L, "chitra" to 300L, "dev" to 300L), equalShares(1200, four))
        // 100 paise between three: the spare paisa goes to the first person in id order.
        val three = equalShares(100, listOf("chitra", "asha", "bala"))
        assertEquals(mapOf("asha" to 34L, "bala" to 33L, "chitra" to 33L), three)
        for (amount in listOf(1L, 7L, 99L, 1001L, 123457L)) {
            assertEquals(amount, equalShares(amount, four).values.sum())
        }
        assertTrue(equalShares(500, emptyList()).isEmpty())
        assertTrue(equalShares(0, four).isEmpty())
    }

    @Test
    fun aBillForAllFourLeavesThePayerOwedThreeParts() {
        val balances = mandliBalances(listOf(expense(1200, "asha", four)))
        assertEquals(900L, balances["asha"])
        assertEquals(-300L, balances["bala"])
        assertEquals(0L, balances.values.sum())
    }

    @Test
    fun aBillForThreeLeavesTheFourthOut() {
        val balances = mandliBalances(listOf(expense(900, "asha", listOf("asha", "bala", "chitra"))))
        assertEquals(600L, balances["asha"])
        assertEquals(null, balances["dev"])
    }

    @Test
    fun someoneCanPayForABillTheyHadNoPartIn() {
        val balances = mandliBalances(listOf(expense(600, "dev", listOf("asha", "bala"))))
        assertEquals(600L, balances["dev"])
        assertEquals(-300L, balances["asha"])
        assertEquals(-300L, balances["bala"])
    }

    @Test
    fun aPaymentBetweenTwoMembersSettlesTheirDebt() {
        val entries = listOf(expense(1200, "asha", four), payment(300, "bala", "asha"))
        val balances = mandliBalances(entries)
        assertEquals(600L, balances["asha"])
        assertEquals(null, balances["bala"])
        assertEquals(0L, balances.values.sum())
    }

    @Test
    fun deletedEntriesCountForNothing() {
        val gone = expense(1200, "asha", four).copy(deleted = true)
        assertTrue(mandliBalances(listOf(gone)).isEmpty())
    }

    @Test
    fun thePlanSquaresEveryoneInFewPayments() {
        val entries = listOf(
            expense(1200, "asha", four),
            expense(800, "bala", four),
            expense(400, "chitra", listOf("chitra", "dev")),
        )
        val balances = mandliBalances(entries)
        val plan = settlePlan(balances)
        // At most one payment fewer than the number of people.
        assertTrue(plan.size <= 3)
        // Applying the plan leaves nobody owing anything.
        val after = HashMap(balances)
        for (step in plan) {
            assertTrue(step.amount > 0)
            after[step.from] = (after[step.from] ?: 0L) + step.amount
            after[step.to] = (after[step.to] ?: 0L) - step.amount
        }
        assertTrue(after.values.all { it == 0L })
    }

    @Test
    fun thePlanIsTheSameOnEveryPhone() {
        val balances = mapOf("dev" to -500L, "asha" to 700L, "bala" to -200L)
        val expected = listOf(Transfer("dev", "asha", 500), Transfer("bala", "asha", 200))
        assertEquals(expected, settlePlan(balances))
        assertEquals(expected, settlePlan(balances.toList().reversed().toMap()))
        assertTrue(settlePlan(emptyMap()).isEmpty())
    }

    @Test
    fun theMonthCountsExpensesButNotPayments() {
        val entries = listOf(
            expense(1200, "asha", four, at = 1500),
            payment(300, "bala", "asha"),
            expense(500, "bala", four, at = 9000),
        )
        val month = mandliMonth(entries, from = 1000, to = 5000)
        assertEquals(1200L, month.total)
        assertEquals(1, month.count)
        assertEquals(1200L, month.paid["asha"])
        assertEquals(300L, month.used["dev"])
    }
}
