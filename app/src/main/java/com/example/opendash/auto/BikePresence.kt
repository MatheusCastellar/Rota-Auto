package com.example.opendash.auto

import android.Manifest
import android.annotation.SuppressLint
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.location.LocationManager
import android.net.wifi.WifiManager
import android.os.Build
import android.os.SystemClock
import com.example.opendash.dash.DashConfig
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

internal class BikeAbsenceTimer {
    private var absentSince:Long?=null
    fun reset() { absentSince=null }

    fun confirmedAbsent(now:Long,minutes:Int):Boolean {
        val start=absentSince ?: now.also { absentSince=it }
        return now-start >= minutes*60_000L
    }

    fun remaining(now:Long,minutes:Int):Long? = absentSince?.let { it+minutes*60_000L-now }

    companion object {
        fun matches(name:String,saved:String):Boolean =
            if(saved.isNotBlank()) name==saved else name.startsWith("RE_") && name.length>3
    }
}

internal fun Context.canScanForBike():Boolean =
    checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION)==PackageManager.PERMISSION_GRANTED &&
        getSystemService(LocationManager::class.java).isLocationEnabled

/** Active only while the optional timer is enabled. All events run on the main thread. */
internal class BikePresence(
    private val context:Context,
    private val scope:CoroutineScope,
    private val connected:()->Boolean,
    private val minutes:()->Int,
    private val stopAll:()->Unit
) {
    private val wifi=context.applicationContext.getSystemService(WifiManager::class.java)
    private val timer=BikeAbsenceTimer()
    private var monitor:Job?=null
    private var nextScan=0L
    private var saved=""
    private val receiver=object:BroadcastReceiver() {
        override fun onReceive(c:Context,intent:Intent) {
            if(intent.getBooleanExtra(WifiManager.EXTRA_RESULTS_UPDATED,false)) checkPresence(true)
        }
    }

    fun enable(enabled:Boolean) {
        if(!enabled) {
            if(monitor!=null) context.unregisterReceiver(receiver)
            monitor?.cancel()
            monitor=null
            reset()
            return
        }
        if(monitor!=null) return
        val filter=IntentFilter(WifiManager.SCAN_RESULTS_AVAILABLE_ACTION)
        if(Build.VERSION.SDK_INT>=33) context.registerReceiver(receiver,filter,Context.RECEIVER_NOT_EXPORTED)
        else context.registerReceiver(receiver,filter)
        monitor=scope.launch {
            while(isActive) {
                checkPresence(false)
                delay(2_000)
            }
        }
    }

    fun reset() {
        timer.reset()
        nextScan=0L
    }

    @Suppress("DEPRECATION")
    @SuppressLint("MissingPermission")
    private fun checkPresence(freshScan:Boolean) {
        if(connected()) { reset(); return }
        val now=SystemClock.elapsedRealtime()
        val target=DashConfig.get(context).ssid
        if(saved!=target) { saved=target; reset() }
        if(!wifi.isWifiEnabled) {
            if(timer.confirmedAbsent(now,minutes())) stopAll()
            nextScan=0L
            return
        }
        if(!context.canScanForBike()) { reset(); return }
        if(!freshScan && now<nextScan) return
        try {
            val current=wifi.connectionInfo?.ssid.orEmpty().trim('"')
            val seen=BikeAbsenceTimer.matches(current,target) || wifi.scanResults.any {
                now-it.timestamp/1000L in 0..45_000L && BikeAbsenceTimer.matches(it.SSID.orEmpty(),target)
            }
            if(seen) timer.reset()
            // A rejected scan or an old cache cannot establish absence.
            if(freshScan) {
                if(!seen && timer.confirmedAbsent(now,minutes())) stopAll()
                return
            }
            // Leave room for Android's scan quota and recheck near expiry.
            val remaining=timer.remaining(now,minutes())
            val wait=if(remaining!=null && remaining in 1..35_000L) remaining else 35_000L
            nextScan=now+if(wifi.startScan()) wait else 15_000L
        } catch(_:SecurityException) {
            reset()
        }
    }
}
