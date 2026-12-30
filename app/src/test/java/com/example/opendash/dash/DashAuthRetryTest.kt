package com.example.opendash.dash

import com.example.opendash.dash.protocol.DashCommands
import com.example.opendash.dash.protocol.Tlv
import java.security.KeyPairGenerator
import java.security.interfaces.RSAPublicKey
import kotlinx.coroutines.*
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.ConscryptMode

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
@ConscryptMode(ConscryptMode.Mode.OFF) // Host JCE avoids Windows signed-provider verification failure.
class DashAuthRetryTest {
    @Test fun switchingToCustomCancelsWindowAndBackStartsAFreshOne() = runBlocking {
        var time=0L
        val sent=mutableListOf<Pair<Long,Boolean>>()
        assertFalse(awaitDashAuthentication({
            if(time in 4000L until 26000L) RetryPolicy(ReconnectMode.CUSTOM,20) else RetryPolicy()
        },{time},{time+=it},{true},{false}) { sent+=time to it })
        assertEquals(41000L,time)
        assertEquals(listOf(3000L to true,23000L to false,26000L to true),sent.take(3))
    }
    @Test fun customIntervalCanExceedTheOldDeadlineAndChangeWhileWaiting() = runBlocking {
        var time=0L
        var policy=RetryPolicy(ReconnectMode.CUSTOM,32)
        val retries=mutableListOf<Long>()
        assertTrue(awaitDashAuthentication({policy},{time},{time+=it},{true},{retries.size==3}) {
            retries+=time
            if(retries.size==2) policy=RetryPolicy(ReconnectMode.CUSTOM,7)
        })
        assertEquals(listOf(32000L,64000L,71000L),retries)
    }
    @Test fun retryKeepsPartialPublicKeyAndResendsTheSameEncryptedSessionKey() {
        val publicKey = KeyPairGenerator.getInstance("RSA").apply { initialize(1024) }
            .generateKeyPair().public as RSAPublicKey
        val auth = DashAuth("RE_TEST")
        assertArrayEquals(DashCommands.authRequest(), auth.retryPacket())
        assertEquals(AuthEvent.None, auth.ingest(Tlv(7, 0, publicKey.modulus.toByteArray())))
        assertArrayEquals(DashCommands.authRequest(), auth.retryPacket())
        val event = auth.ingest(Tlv(7, 3, publicKey.publicExponent.toByteArray())) as AuthEvent.SendKey
        val sessionKey = auth.sessionKey!!.copyOf()
        assertArrayEquals(event.packet, auth.retryPacket())
        auth.retryPacket().fill(0)
        assertArrayEquals(event.packet, auth.retryPacket())
        assertArrayEquals(sessionKey, auth.sessionKey)
        assertEquals(AuthEvent.None, auth.ingest(Tlv(7, 0, publicKey.modulus.toByteArray())))
        assertEquals(AuthEvent.Rejected, auth.ingest(Tlv(7, 1, byteArrayOf(0))))
        auth.reset()
        assertArrayEquals(DashCommands.authRequest(), auth.retryPacket())
        auth.ingest(Tlv(7, 0, publicKey.modulus.toByteArray()))
        assertTrue(auth.ingest(Tlv(7, 3, publicKey.publicExponent.toByteArray())) is AuthEvent.SendKey)
        assertFalse(sessionKey.contentEquals(auth.sessionKey!!))
    }

    @Test fun lostInitialReplyIsRetriedAfterThreeSecondsAndStopsOnConfirmation() = runBlocking {
        var time = 0L
        var confirmed = false
        val retries = mutableListOf<Long>()
        assertTrue(awaitDashAuthentication({ RetryPolicy() }, { time }, { time += it }, { true }, { confirmed }) {
            retries += time
            confirmed = true
        })
        assertEquals(listOf(3_000L), retries)
    }

    @Test fun defaultRenewsSilentSessionAfterFourGreetings() = runBlocking {
        var time = 0L
        val retries = mutableListOf<Long>()
        assertFalse(awaitDashAuthentication({ RetryPolicy() }, { time }, { time += it }, { true }, { false }) {
            assertTrue(it)
            retries += time
        })
        assertEquals(listOf(3000L,6000L,9000L,12000L),retries)
        assertEquals(15000L,time)
    }
    @Test fun startingPanelRetriesAtTwoSecondsThenImmediatelyOnReadiness() = runBlocking {
        var time=0L
        val events=PanelStartup()
        val sent=mutableListOf<Long>()
        events.receive(1,1,byteArrayOf(75,49,71,0,21),0)
        assertEquals(20000L,events.windowEnd(0))
        assertTrue(awaitDashAuthentication({RetryPolicy()},{time},{time+=it},{true},{sent.size==4},events){
            sent+=time
        })
        assertEquals(listOf(2000L,4000L,5000L,8000L),sent)
    }
    @Test fun noticeIsUsedOnceAndPartialReplyStopsGreetings() = runBlocking {
        var time=0L
        val events=PanelStartup()
        val sent=mutableListOf<Long>()
        events.receive(1,1,byteArrayOf(75,49,71,0,1),0)
        assertEquals(30000L,events.windowEnd(0))
        assertTrue(awaitDashAuthentication({RetryPolicy()},{time},{
            time+=it
            if(time in 500L..800L) events.receive(9,6,byteArrayOf(85),time)
            if(time==1000L) events.receive(7,0,byteArrayOf(1),time)
        },{true},{time>=20000},events){sent+=time})
        assertEquals(listOf(500L),sent)
    }

    @Test fun replacedTransportCannotRetryOrSucceedFromOldConfirmation() = runBlocking {
        var time = 0L
        assertFalse(awaitDashAuthentication({ RetryPolicy() }, { time }, { time += it }, { time < 1_000 }, { time >= 1_000 }) {
            fail("Old transport retried")
        })
        assertEquals(1_000L, time)
    }

    @Test fun cancellationDoesNotRetryOrBecomeAnAuthenticationFailure() = runBlocking {
        var cancelled = false
        val task = launch(start = CoroutineStart.UNDISPATCHED) {
            try {
                awaitDashAuthentication({ RetryPolicy() }, { 0L }, { delay(it) }, { true }, { false }) {
                    fail("Cancelled session retried")
                }
                fail("Cancellation treated as auth result")
            } catch (_: CancellationException) { cancelled = true }
        }
        task.cancelAndJoin()
        assertTrue(cancelled)
    }
}
