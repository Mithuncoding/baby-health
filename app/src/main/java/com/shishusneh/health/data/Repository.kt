package com.shishusneh.health.data
import kotlinx.coroutines.flow.Flow
import java.util.concurrent.TimeUnit

class Repository(private val db: AppDatabase) {
    fun babies(): Flow<List<Baby>> = db.babyDao().getBabies()
    fun growthEntries(babyId: Long): Flow<List<GrowthEntry>> = db.growthDao().getGrowthEntries(babyId)
    fun vaccines(babyId: Long): Flow<List<VaccineDose>> = db.vaccineDao().getVaccines(babyId)
    fun milestones(babyId: Long): Flow<List<MilestoneEntry>> = db.milestoneDao().getMilestones(babyId)
    fun doctorVisits(babyId: Long): Flow<List<DoctorVisit>> = db.doctorVisitDao().getVisits(babyId)
    fun symptoms(babyId: Long): Flow<List<SymptomEntry>> = db.symptomDao().getSymptoms(babyId)
    fun motherCheckIns(babyId: Long): Flow<List<MotherCheckIn>> = db.motherHealthDao().getCheckIns(babyId)

    suspend fun addBaby(name: String, dob: Long, gender: String?): Long {
        val babyId = db.babyDao().insertBaby(Baby(name = name, dob = dob, gender = gender))
        db.vaccineDao().insertAll(buildVaccineDoses(babyId, dob))
        db.milestoneDao().insertAll(buildMilestones(babyId))
        return babyId
    }

    suspend fun getVaccinesOnce(babyId: Long): List<VaccineDose> =
        db.vaccineDao().getVaccinesOnce(babyId)

    suspend fun addGrowthEntry(babyId: Long, weightKg: Float, heightCm: Float, date: Long) {
        db.growthDao().insertGrowth(
            GrowthEntry(
                babyId = babyId,
                date = date,
                weightKg = weightKg,
                heightCm = heightCm
            )
        )
    }

    suspend fun addSampleGrowth(babyId: Long, dob: Long) {
        if (db.growthDao().countEntries(babyId) > 0) return
        val sample = listOf(3.2f, 4.1f, 5.2f, 6.0f, 6.7f, 7.4f)
        val sampleHeight = listOf(50f, 54f, 58f, 61f, 64f, 66f)
        sample.forEachIndexed { index, weight ->
            val date = dob + TimeUnit.DAYS.toMillis((index * 30).toLong())
            db.growthDao().insertGrowth(
                GrowthEntry(
                    babyId = babyId,
                    date = date,
                    weightKg = weight,
                    heightCm = sampleHeight[index]
                )
            )
        }
    }

    suspend fun markVaccineDone(dose: VaccineDose, done: Boolean) {
        db.vaccineDao().updateDose(dose.copy(given = done))
    }

    suspend fun toggleMilestone(entry: MilestoneEntry, achieved: Boolean) {
        db.milestoneDao().update(entry.copy(achieved = achieved))
    }

    suspend fun addDoctorVisit(visit: DoctorVisit) {
        db.doctorVisitDao().insert(visit)
    }

    suspend fun addSymptom(entry: SymptomEntry) {
        db.symptomDao().insert(entry)
    }

    suspend fun addMotherCheckIn(entry: MotherCheckIn) {
        db.motherHealthDao().insert(entry)
    }

    suspend fun getDoseById(doseId: Long): VaccineDose? = db.vaccineDao().getDose(doseId)
}
