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

    @Test fun lostInitialReplyIsRetriedAfterTwoSecondsAndStopsOnConfirmation() = runBlocking {
        var time = 0L
        var confirmed = false
        val retries = mutableListOf<Long>()
        assertTrue(awaitDashAuthentication({ RetryPolicy() }, { time }, { time += it }, { true }, { confirmed }) {
            retries += time
            confirmed = true
        })
        assertEquals(listOf(2_000L), retries)
    }

    @Test fun silentDashContinuesAtThirtyTwoSecondsUntilLateConfirmation() = runBlocking {
        var time = 0L
        val retries = mutableListOf<Long>()
        val policy=RetryPolicy(ReconnectMode.GRADUAL)
        assertTrue(awaitDashAuthentication({ policy }, { time }, { time += it }, { true }, { retries.size==30 }) {
            retries += time
        })
        assertEquals(List(10){2000L}+List(4){8000L}+16000L+List(15){32000L},(listOf(0L)+retries).zipWithNext { a,b -> b-a })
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
