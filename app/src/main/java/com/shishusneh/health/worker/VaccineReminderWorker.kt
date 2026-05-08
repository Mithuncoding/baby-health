package com.shishusneh.health.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.shishusneh.health.data.AppDatabase
import com.shishusneh.health.util.showVaccineNotification

class VaccineReminderWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val doseId = inputData.getLong(KEY_DOSE_ID, -1L)
        if (doseId <= 0L) return Result.failure()

        val db = AppDatabase.getInstance(applicationContext)
        val dose = db.vaccineDao().getDose(doseId) ?: return Result.failure()
        if (dose.given) return Result.success()

        val title = "Vaccine due: ${dose.vaccine}"
        val message = "Prevents ${dose.disease}. Please visit your clinic today."
        showVaccineNotification(applicationContext, title, message)

        return Result.success()
    }

    companion object {
        const val KEY_DOSE_ID = "dose_id"
    }
}
