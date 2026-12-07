package com.mdwc.attendancetracker
import com.mdwc.attendancetracker.helpers.SummaryStatus
import com.mdwc.attendancetracker.helpers.SummaryUiState
import com.mdwc.attendancetracker.helpers.summarize
import org.junit.Assert.*
import org.junit.Test

class SummaryTest {

    @Test
    fun `below target needs 6 more to reach 75 percent`() {
        val s = summarize(attended = 12, total = 18, target = 75)
        assertEquals(SummaryStatus.BELOW_TARGET, s.status)
        assertEquals(6, s.mustAttend)
        assertNull(s.canSkip)
    }

    @Test
    fun `no lectures recorded means no data`() {
        val s = summarize(attended = 0, total = 0, target = 75)
        assertEquals(SummaryStatus.NO_DATA, s.status)
        assertNull(s.percent)
    }

    @Test
    fun `target is equal to attended`() {
        val s = summarize(attended = 3, total = 4, target = 75)
        assertEquals(SummaryStatus.ON_TRACK, s.status)
        assertEquals(0, s.canSkip)
    }

    @Test
    fun `zero attended`() {
        val s = summarize(attended = 0, total = 5, target = 75)
        assertEquals(SummaryStatus.BELOW_TARGET, s.status)
    }

    @Test
    fun `unreachable edge case`() {
        val s = summarize(attended = 17, total = 18, target = 100)
        assertEquals(SummaryStatus.BELOW_TARGET, s.status)
    }
    @Test
    fun `below target needs 4 more`() {
        val s = summarize(attended = 149, total = 200, target = 75)
        assertEquals(SummaryStatus.BELOW_TARGET, s.status)
        assertEquals(4, s.mustAttend)
    }

    @Test
    fun `skip and attend counts are exactly the largest and smallest that work`() {
        for (target in 1..99) for (total in 1..60) for (attended in 0..total) {
            val s = summarize(attended, total, target)
            when (s.status) {
                SummaryStatus.ON_TRACK -> {
                    val k = s.canSkip!!
                    assertTrue(100 * attended >= target * (total + k))
                    assertFalse(100 * attended >= target * (total + k + 1))
                }
                SummaryStatus.BELOW_TARGET -> {
                    val m = s.mustAttend!!
                    assertTrue(100 * (attended+m) >= target * (total + m))
                    assertFalse(100 * (attended + m - 1) >= target * (total + m - 1))
                }
                else -> {}
            }
        }
    }

}