package com.shishusneh.health.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        Baby::class,
        GrowthEntry::class,
        VaccineDose::class,
        MilestoneEntry::class,
        DoctorVisit::class,
        SymptomEntry::class,
        MotherCheckIn::class
    ],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun babyDao(): BabyDao
    abstract fun growthDao(): GrowthDao
    abstract fun vaccineDao(): VaccineDao
    abstract fun milestoneDao(): MilestoneDao
    abstract fun doctorVisitDao(): DoctorVisitDao
    abstract fun symptomDao(): SymptomDao
    abstract fun motherHealthDao(): MotherHealthDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "shishu_sneh.db"
                ).fallbackToDestructiveMigration().build()
                INSTANCE = instance
                instance
            }
        }
    }
}
