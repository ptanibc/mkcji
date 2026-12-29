package com.rctv.iptv

import android.content.Context
import android.util.Log
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import java.util.concurrent.TimeUnit

/**
 * 6 GHANTE BACKGROUND AUTO-SYNC (#33 ka implementation).
 *
 * Har 6 ghante playlist servers se dobara fetch hogi (Jio token URL me exp=6h hai,
 * isliye 6h cycle perfect match hai). Net na ho to cache chalti rahegi.
 */
class IptvSyncWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        return try {
            val count = IptvRepository.get(applicationContext).refreshNow()
            Log.i("IptvSync", "background sync done: $count channels")
            Result.success()
        } catch (e: Exception) {
            Log.w("IptvSync", "background sync fail (cache chalega)", e)
            Result.retry()
        }
    }

    companion object {
        /** App ke main Application.onCreate() me EK BAAR call karo. */
        fun schedule(context: Context) {
            val request = PeriodicWorkRequestBuilder<IptvSyncWorker>(
                IptvRepository.SYNC_INTERVAL_HOURS, TimeUnit.HOURS
            )
                .setConstraints(
                    Constraints.Builder()
                        .setRequiredNetworkType(NetworkType.CONNECTED)
                        .build()
                )
                .build()
            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                "rctv_iptv_sync",
                ExistingPeriodicWorkPolicy.KEEP,
                request
            )
        }
    }
}
