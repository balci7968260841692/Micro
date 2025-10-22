package com.example.microgoal

import android.content.Context
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import java.time.Duration
import java.time.Instant
import java.time.ZonedDateTime
import java.util.concurrent.TimeUnit

object ResetScheduler {
    private const val UNIQUE_WORK_NAME = "micro_goal_reset"

    fun scheduleNext(context: Context) {
        val zone = DateUtils.dayZone()
        val now = ZonedDateTime.now(zone)
        var next = now.withHour(0).withMinute(5).withSecond(0).withNano(0)
        if (!next.isAfter(now)) {
            next = next.plusDays(1)
        }
        val delay = Duration.between(Instant.now(), next.toInstant())
        val delayMillis = if (delay.isNegative) 0L else delay.toMillis()

        val request = OneTimeWorkRequestBuilder<ResetWorker>()
            .setInitialDelay(delayMillis, TimeUnit.MILLISECONDS)
            .build()

        WorkManager.getInstance(context).enqueueUniqueWork(
            UNIQUE_WORK_NAME,
            ExistingWorkPolicy.REPLACE,
            request
        )
    }
}
