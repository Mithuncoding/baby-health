package com.shishusneh.health.worker

import android.content.Context
import androidx.work.Data
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

class VaccineScheduler(private val context: Context) {
    private val workManager = WorkManager.getInstance(context)

    fun scheduleDose(doseId: Long, dueDateMillis: Long) {
        val now = System.currentTimeMillis()
        val delay = dueDateMillis - now
        if (delay <= 0L) return

        val data = Data.Builder()
            .putLong(VaccineReminderWorker.KEY_DOSE_ID, doseId)
            .build()

        val work = OneTimeWorkRequestBuilder<VaccineReminderWorker>()
            .setInitialDelay(delay, TimeUnit.MILLISECONDS)
            .setInputData(data)
            .build()

        workManager.enqueueUniqueWork("vaccine_$doseId", ExistingWorkPolicy.REPLACE, work)
    }
}
