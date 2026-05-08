package com.shishusneh.health.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface BabyDao {
    @Query("SELECT * FROM babies ORDER BY name")
    fun getBabies(): Flow<List<Baby>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBaby(baby: Baby): Long
}

@Dao
interface GrowthDao {
    @Query("SELECT * FROM growth_entries WHERE babyId = :babyId ORDER BY date")
    fun getGrowthEntries(babyId: Long): Flow<List<GrowthEntry>>

    @Insert
    suspend fun insertGrowth(entry: GrowthEntry)

    @Query("SELECT COUNT(*) FROM growth_entries WHERE babyId = :babyId")
    suspend fun countEntries(babyId: Long): Int
}

@Dao
interface VaccineDao {
    @Query("SELECT * FROM vaccine_doses WHERE babyId = :babyId ORDER BY dueDate")
    fun getVaccines(babyId: Long): Flow<List<VaccineDose>>

    @Query("SELECT * FROM vaccine_doses WHERE babyId = :babyId ORDER BY dueDate")
    suspend fun getVaccinesOnce(babyId: Long): List<VaccineDose>

    @Insert
    suspend fun insertAll(doses: List<VaccineDose>)

    @Update
    suspend fun updateDose(dose: VaccineDose)

    @Query("SELECT * FROM vaccine_doses WHERE id = :doseId")
    suspend fun getDose(doseId: Long): VaccineDose?
}

@Dao
interface MilestoneDao {
    @Query("SELECT * FROM milestones WHERE babyId = :babyId ORDER BY month")
    fun getMilestones(babyId: Long): Flow<List<MilestoneEntry>>

    @Insert
    suspend fun insertAll(entries: List<MilestoneEntry>)

    @Update
    suspend fun update(entry: MilestoneEntry)
}

@Dao
interface DoctorVisitDao {
    @Query("SELECT * FROM doctor_visits WHERE babyId = :babyId ORDER BY date DESC")
    fun getVisits(babyId: Long): Flow<List<DoctorVisit>>

    @Insert
    suspend fun insert(visit: DoctorVisit)
}

@Dao
interface SymptomDao {
    @Query("SELECT * FROM symptom_entries WHERE babyId = :babyId ORDER BY date DESC")
    fun getSymptoms(babyId: Long): Flow<List<SymptomEntry>>

    @Insert
    suspend fun insert(entry: SymptomEntry)
}

@Dao
interface MotherHealthDao {
    @Query("SELECT * FROM mother_checkins WHERE babyId = :babyId ORDER BY date DESC")
    fun getCheckIns(babyId: Long): Flow<List<MotherCheckIn>>

    @Insert
    suspend fun insert(entry: MotherCheckIn)
}
