package com.example.opendash.dash

import android.content.SharedPreferences

internal enum class ReconnectMode(val label:String) {
    AUTOMATIC("Automático (padrão)"), GRADUAL("Gradual"), CUSTOM("Personalizável")
}

internal object BikeConnectionOptions {
    const val MODE="bike-reconnect-mode"
    const val SECONDS="bike-reconnect-seconds"
    const val AUTO_STOP="bike-auto-stop"
    const val MINUTES="bike-auto-stop-minutes"
    val secondsRange=2..32
    val minutesRange=2..30
    fun mode(p:SharedPreferences)=ReconnectMode.entries.firstOrNull { it.name==p.getString(MODE,null) } ?: ReconnectMode.AUTOMATIC
    fun seconds(p:SharedPreferences)=p.getInt(SECONDS,2).coerceIn(secondsRange)
    fun minutes(p:SharedPreferences)=p.getInt(MINUTES,5).coerceIn(minutesRange)
}

internal data class RetryPolicy(val mode:ReconnectMode=ReconnectMode.AUTOMATIC,val seconds:Int=2) {
    fun delayMs(attempt:Int,automatic:Long=2000L):Long = when(mode) {
        ReconnectMode.AUTOMATIC -> automatic
        ReconnectMode.CUSTOM -> seconds.coerceIn(BikeConnectionOptions.secondsRange)*1000L
        ReconnectMode.GRADUAL -> when(attempt) {
            in 1..10 -> 2000L
            in 11..14 -> 8000L
            15 -> 16000L
            else -> 32000L
        }
    }
}

/** Retry a known bike indefinitely with bounded backoff; a dismissed chooser stays dismissed. */
internal class ConnectionRecovery {
    private var policy=RetryPolicy()
    private var attempts=0
    private var losses=0
    private var timeouts=0
    fun configure(newMode:ReconnectMode,seconds:Int) {
        policy=RetryPolicy(newMode,seconds)
        reset()
    }
    fun reset() { losses=0; timeouts=0; attempts=0 }
    fun lostDelay():Long {
        val wait=listOf(1500L,3000L,6000L,12000L,20000L)[losses]
        losses=(losses+1).coerceAtMost(4)
        return nextDelay(wait)
    }
    fun unavailableRetry(prefix:Boolean):Long? {
        if(prefix) return null
        val wait=listOf(2000L,5000L,10000L)[timeouts]
        timeouts=(timeouts+1).coerceAtMost(2)
        return nextDelay(wait)
    }
    private fun nextDelay(fast:Long):Long {
        attempts=(attempts+1).coerceAtMost(16)
        return policy.delayMs(attempts,fast)
    }
}
