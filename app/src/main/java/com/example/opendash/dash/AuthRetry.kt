package com.example.opendash.dash

import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive

/** Observations belong to a single panel socket. Readiness timing follows REau DashReadiness. */
internal class PanelStartup {
    @Volatile private var readyAt:Long?=null
    @Volatile private var notice=false
    @Volatile var responding=false
        private set
    @Volatile var refusals=0
        private set

    fun receive(type:Int,sub:Int,data:ByteArray,now:Long) {
        when {
            type==1 && sub==1 && readyAt==null && data.size>=5 &&
                data[0].toInt()==75 && data[1].toInt()==49 && data[2].toInt()==71 -> {
                val seconds=(data[3].toInt() and 255)*256+(data[4].toInt() and 255)
                readyAt=now+(26-seconds).coerceAtLeast(0)*1000L
            }
            type==9 && sub==6 && data.firstOrNull()==0x55.toByte() -> notice=true
            type==7 && (sub==0 || sub==3) -> responding=true
        }
    }

    fun rejected() { responding=false; refusals++ }
    fun clockNotice()=notice
    fun warmingUp(now:Long)=now<(readyAt ?: now)
    fun windowEnd(start:Long)=maxOf(start,readyAt ?: start).coerceAtMost(start+15_000L)+15_000L
}

/** The default renews only this session when its window ends. Custom waits on the same socket. */
internal suspend fun awaitDashAuthentication(
    policy: () -> RetryPolicy,
    now: () -> Long,
    pause: suspend (Long) -> Unit,
    current: () -> Boolean,
    confirmed: () -> Boolean,
    startup:PanelStartup=PanelStartup(),
    retry: suspend (fullGreeting:Boolean) -> Unit,
): Boolean {
    var lastRequest=now()
    var start=lastRequest
    var wasStarting=startup.warmingUp(start)
    var noticeHandled=false
    var handledRejections=0
    var custom=policy().customMs!=null
    while (true) {
        currentCoroutineContext().ensureActive()
        if (!current()) return false
        if (confirmed()) return true
        val time=now()
        val interval=policy().customMs
        if(interval!=null) {
            custom=true
            if(time-lastRequest>=interval) {
                retry(false)
                lastRequest=time
            }
        } else {
            if(custom) {
                custom=false
                start=time
                handledRejections=startup.refusals
                noticeHandled=startup.clockNotice()
            }
            if(time>=startup.windowEnd(start)) return false
            val waiting=startup.warmingUp(time)
            val ready=wasStarting && !waiting
            wasStarting=waiting
            val notice=startup.clockNotice() && !noticeHandled
            if(notice) noticeHandled=true
            val rejects=startup.refusals
            if(rejects!=handledRejections) {
                if(rejects>5) return false
                handledRejections=rejects
                if(!startup.responding) {
                    retry(false)
                    lastRequest=time
                }
            } else if(!startup.responding && (ready || notice || time-lastRequest >= (if(waiting) 2000L else 3000L))) {
                retry(true)
                lastRequest=time
            }
        }
        pause(100L)
    }
}
