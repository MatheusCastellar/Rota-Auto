package com.example.opendash.dash

import android.content.SharedPreferences

internal enum class ReconnectMode(val label:String) {
    DEFAULT("Padrão"), CUSTOM("Personalizável")
}

internal object BikeConnectionOptions {
    const val MODE="bike-reconnect-mode"
    const val SECONDS="bike-reconnect-seconds"
    const val AUTO_STOP="bike-auto-stop"
    const val MINUTES="bike-auto-stop-minutes"
    val secondsRange=2..32
    val minutesRange=2..30
    fun mode(p:SharedPreferences)=if(p.getString(MODE,null)=="CUSTOM") ReconnectMode.CUSTOM else ReconnectMode.DEFAULT
    fun seconds(p:SharedPreferences)=p.getInt(SECONDS,2).coerceIn(secondsRange)
    fun minutes(p:SharedPreferences)=p.getInt(MINUTES,5).coerceIn(minutesRange)
}

internal data class RetryPolicy(val mode:ReconnectMode=ReconnectMode.DEFAULT,val seconds:Int=2) {
    val customMs:Long? get() = if(mode==ReconnectMode.CUSTOM) seconds.coerceIn(2,32)*1000L else null
}

// Timing reference: murkiriel/reau 07ddd0a, ReconnectPace, DashJoin and ProjectionMachine.
// Android owns the outstanding Wi-Fi request. Its lifetime is separate from the retry pause.
internal class ConnectionRecovery {
    var policy=RetryPolicy()
        private set
    private var awaySince:Long?=null
    private var refusals=0
    private var lastSeen:Long?=null
    private var joined=false
    private var slowRestarts=0
    private var lastRestart:Long?=null
    private var requestAt=0L
    private var lastFailure=0L
    private var visibleAtStart=false

    fun configure(mode:ReconnectMode,seconds:Int) {
        policy=RetryPolicy(mode,seconds)
    }
    fun reset(connected:Boolean=false) {
        joined=connected
        awaySince=null
        lastSeen=null
        refusals=0
        slowRestarts=0
        lastRestart=null
        lastFailure=0L
        requestAt=0L
    }

    fun requestTimeoutMs(picker:Boolean):Int = when {
        picker -> 120_000
        policy.customMs!=null -> 40_000 // preserve 0.1.54's Android request in custom mode
        joined -> 10_000
        else -> 30_000
    }

    fun requesting(now:Long,visible:Boolean) {
        requestAt=now
        visibleAtStart=visible
    }

    fun failed(now:Long, strongSeenAt:Long?=null) {
        lastFailure=now
        if(awaySince==null) awaySince=now
        if(strongSeenAt!=null && policy.customMs==null) {
            seenAfterGap(strongSeenAt)
            refusals=(refusals+1).coerceAtMost(6)
        }
    }

    fun waitMs(now:Long):Long {
        policy.customMs?.let { return it }
        if(now-(awaySince ?: now)>=180_000L) return 35_000L
        return when(refusals) {
            4 -> 8_000L
            5 -> 16_000L
            6 -> 30_000L
            else -> 4_000L
        }
    }

    private fun seenAfterGap(stamp:Long) {
        if(stamp<=(lastSeen ?: 0L)) return
        if(stamp-(lastSeen ?: stamp)>=20_000L) refusals=0
        lastSeen=stamp
    }

    // Never restart a picker, an association in progress or a request on stale scan data.
    fun expedite(now:Long,stamp:Long,paused:Boolean,joining:Boolean,strong:Boolean=false):Boolean {
        if(policy.customMs!=null || stamp !in 1..now || now-stamp>15_000L) return false
        seenAfterGap(stamp)
        if(joining || refusals>3 || lastRestart?.let { now-it<4_000L }==true) return false
        val since=awaySince
        val ready=when {
            paused -> since!=null && stamp>maxOf(lastFailure,requestAt)
            !joined && visibleAtStart -> now-requestAt>=8_000L && slowRestarts<2
            else -> stamp>requestAt && now-requestAt>=2_000L
        }
        if(!ready) return false
        // Frequent scans of a visible but unresponsive bike must not starve the Android request.
        if(!paused && strong && joined) failed(now,stamp)
        if(!paused && !joined && visibleAtStart) slowRestarts++
        lastRestart=now
        return true
    }
}

internal class PanelRecovery {
    private var firstFailure:Long?=null
    private var next=2_000L
    fun reset() { firstFailure=null; next=2_000L }
    fun delayMs(now:Long,policy:RetryPolicy):Long {
        policy.customMs?.let { return it }
        val start=firstFailure ?: now.also { firstFailure=it }
        if(now-start>=300_000L) return 60_000L
        return next.also { next=(it*2).coerceAtMost(30_000L) }
    }
}
