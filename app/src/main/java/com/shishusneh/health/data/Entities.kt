package com.shishusneh.health.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "babies")
data class Baby(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val dob: Long,
    val gender: String? = null,
    val motherName: String? = null
)

@Entity(
    tableName = "growth_entries",
    foreignKeys = [
        ForeignKey(
            entity = Baby::class,
            parentColumns = ["id"],
            childColumns = ["babyId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("babyId")]
)
data class GrowthEntry(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val babyId: Long,
    val date: Long,
    val weightKg: Float,
    val heightCm: Float
)

@Entity(
    tableName = "vaccine_doses",
    foreignKeys = [
        ForeignKey(
            entity = Baby::class,
            parentColumns = ["id"],
            childColumns = ["babyId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("babyId")]
)
data class VaccineDose(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val babyId: Long,
    val vaccine: String,
    val disease: String,
    val dueDate: Long,
    val given: Boolean = false
)

@Entity(
    tableName = "milestones",
    foreignKeys = [
        ForeignKey(
            entity = Baby::class,
            parentColumns = ["id"],
            childColumns = ["babyId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("babyId")]
)
data class MilestoneEntry(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val babyId: Long,
    val title: String,
    val month: Int,
    val achieved: Boolean = false
)

@Entity(
    tableName = "doctor_visits",
    foreignKeys = [
        ForeignKey(
            entity = Baby::class,
            parentColumns = ["id"],
            childColumns = ["babyId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("babyId")]
)
data class DoctorVisit(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val babyId: Long,
    val date: Long,
    val doctorName: String,
    val reason: String,
    val notes: String? = null,
    val nextVisitDate: Long? = null
)

@Entity(
    tableName = "symptom_entries",
    foreignKeys = [
        ForeignKey(
            entity = Baby::class,
            parentColumns = ["id"],
            childColumns = ["babyId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("babyId")]
)
data class SymptomEntry(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val babyId: Long,
    val date: Long,
    val symptom: String,
    val severity: Int,
    val notes: String? = null
)

@Entity(
    tableName = "mother_checkins",
    foreignKeys = [
        ForeignKey(
            entity = Baby::class,
            parentColumns = ["id"],
            childColumns = ["babyId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("babyId")]
)
data class MotherCheckIn(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val babyId: Long,
    val date: Long,
    val mood: Int,
    val waterCups: Int,
    val notes: String? = null
)
