package com.example.opendash.dash

import org.junit.Assert.*
import org.junit.Test

class ConnectionRecoveryTest {
    @Test fun cachedSightingBeforeFailureDoesNotImmediatelyRetry() {
        val p=ConnectionRecovery()
        p.failed(2000)
        p.requesting(6000,false)
        p.failed(10000,9500)
        assertFalse(p.expedite(11000,9500,true,false))
        assertTrue(p.expedite(11000,10500,true,false))
    }
    @Test fun frequentStrongScansLeaveRoomForOneCompleteRequest() {
        val p=ConnectionRecovery()
        p.reset(true)
        p.failed(1000)
        repeat(5) {
            val t=it*4100L+5000L
            p.requesting(t,false)
            assertEquals(it<4,p.expedite(t+3000L,t+2000L,false,false,true))
        }
    }
    @Test fun firstApprovalSavedAndRejoiningHaveDifferentWindows() {
        val p=ConnectionRecovery()
        assertEquals(120000,p.requestTimeoutMs(true))
        assertEquals(30000,p.requestTimeoutMs(false))
        p.reset(true)
        assertEquals(10000,p.requestTimeoutMs(false))
        p.failed(0)
        assertEquals(4000L,p.waitMs(179999))
        repeat(1000) { assertEquals(35000L,p.waitMs(180000L+it)) }
        p.reset(true)
        assertEquals(4000L,p.waitMs(300000))
    }
    @Test fun visibleBikeThatKeepsRefusingGetsLongerBreaksUntilItDisappears() {
        val p=ConnectionRecovery()
        assertEquals(listOf(4,4,4,8,16,30,30), (1..7).map {
            p.failed(it*1000L,it*1000L)
            (p.waitMs(it*1000L)/1000).toInt()
        })
        assertFalse(p.expedite(8000,8000,true,false))
        assertTrue(p.expedite(28000,28000,true,false))
        assertEquals(4000L,p.waitMs(28000))
    }
    @Test fun onlyFreshSightingsCanCutShortAWaitAndNeverDuringAssociation() {
        val p=ConnectionRecovery()
        p.failed(1000)
        p.requesting(2000,false)
        assertFalse(p.expedite(3000,2900,false,false))
        assertFalse(p.expedite(4000,3900,false,true))
        assertFalse(p.expedite(4000,1999,false,false))
        assertTrue(p.expedite(4000,3900,false,false))
        assertFalse(p.expedite(5000,4900,true,false))
        assertFalse(p.expedite(30000,4900,true,false))
        assertTrue(p.expedite(30000,29000,true,false))
    }
    @Test fun slowFirstRequestCanBeRenewedOnlyTwice() {
        val p=ConnectionRecovery()
        for(i in 0..2) {
            val t=i*8000L
            p.requesting(t,true)
            assertFalse(p.expedite(t+7000,t+6000,false,false))
            assertEquals(i<2,p.expedite(t+8000,t+7000,false,false))
        }
    }
    @Test fun customDelayBypassesAllAutomaticRules() {
        val p=ConnectionRecovery()
        for(seconds in listOf(0,2,17,32,35)) {
            p.configure(ReconnectMode.CUSTOM,seconds)
            p.failed(0)
            val delay=seconds.coerceIn(2,32)*1000L
            assertEquals(delay,p.waitMs(999999))
            assertEquals(delay,PanelRecovery().delayMs(999999,p.policy))
            assertFalse(p.expedite(5000,4900,true,false))
        }
    }
    @Test fun panelSessionRenewalsHaveTheirOwnBackoff() {
        val panel=PanelRecovery()
        assertEquals(listOf(2,4,8,16,30,30,60),listOf(0,1,2,3,4,5,300000).map {
            (panel.delayMs(it.toLong(),RetryPolicy())/1000).toInt()
        })
        panel.reset()
        assertEquals(2000L,panel.delayMs(600000,RetryPolicy()))
    }
}
