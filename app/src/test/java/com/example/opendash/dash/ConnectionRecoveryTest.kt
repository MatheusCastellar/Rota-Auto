package com.example.opendash.dash
import org.junit.Assert.*
import org.junit.Test

class ConnectionRecoveryTest {
    @Test fun gradualCountsEveryRetryIncludingInitialLossAndResetsOnSuccess() {
        val p=ConnectionRecovery()
        p.configure(ReconnectMode.GRADUAL,2)
        assertNull(p.unavailableRetry(true))
        val expected=List(10){2000L}+List(4){8000L}+16000L+List(8){32000L}
        assertEquals(expected,listOf(p.lostDelay())+List(expected.size-1){p.unavailableRetry(false)})
        p.reset()
        assertEquals(expected,List(expected.size){p.lostDelay()})
    }
    @Test fun customDelayIsBoundedAndConstant() {
        val p=ConnectionRecovery()
        for(seconds in listOf(1,2,17,32,50)) {
            p.configure(ReconnectMode.CUSTOM,seconds)
            repeat(21) {
                assertEquals(seconds.coerceIn(2,32)*1000L,p.lostDelay())
                assertEquals(seconds.coerceIn(2,32)*1000L,p.unavailableRetry(false))
            }
        }
    }
    @Test fun chooserCancellationDoesNotLoopAndSavedTimeoutsKeepRetrying() {
        val p=ConnectionRecovery()
        assertNull(p.unavailableRetry(true))
        assertEquals(listOf(2000L,5000L,10000L,10000L),(0..3).map { p.unavailableRetry(false) })
        repeat(1000) { assertEquals(10000L,p.unavailableRetry(false)) }
        p.reset(); assertEquals(2000L,p.unavailableRetry(false))
    }
    @Test fun repeatedNetworkLossBacksOffAndResetsAfterSuccess() {
        val p=ConnectionRecovery()
        assertEquals(listOf(1500L,3000L,6000L,12000L,20000L,20000L),(0..5).map { p.lostDelay() })
        p.reset(); assertEquals(1500L,p.lostDelay())
    }
}
