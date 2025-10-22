package com.example.microgoal

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters

class ResetWorker(appContext: Context, workerParams: WorkerParameters) : CoroutineWorker(appContext, workerParams) {
    override suspend fun doWork(): Result {
        val repository = GoalRepository(applicationContext)
        repository.ensureDayInitialized(DateUtils.todayKey())
        ResetScheduler.scheduleNext(applicationContext)
        return Result.success()
    }
}
