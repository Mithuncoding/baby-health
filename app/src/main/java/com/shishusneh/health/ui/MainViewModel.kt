package com.shishusneh.health.ui

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import com.shishusneh.health.data.AppDatabase
import com.shishusneh.health.data.Baby
import com.shishusneh.health.data.DoctorVisit
import com.shishusneh.health.data.GrowthEntry
import com.shishusneh.health.data.MotherCheckIn
import com.shishusneh.health.data.MilestoneEntry
import com.shishusneh.health.data.Repository
import com.shishusneh.health.data.SymptomEntry
import com.shishusneh.health.data.VaccineDose
import com.shishusneh.health.util.PreferenceStore
import com.shishusneh.health.worker.VaccineScheduler
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = Repository(AppDatabase.getInstance(application))
    private val scheduler = VaccineScheduler(application)
    private val preferences = PreferenceStore(application)

    var selectedBabyId by mutableStateOf<Long?>(null)
        private set

    var onboardingAccepted by mutableStateOf(false)
        private set

    var languageTag by mutableStateOf("en")
        private set

    val babies: Flow<List<Baby>> = repository.babies()

    fun selectBaby(id: Long) {
        selectedBabyId = id
    }

    fun growthEntries(babyId: Long): Flow<List<GrowthEntry>> = repository.growthEntries(babyId)
    fun vaccines(babyId: Long): Flow<List<VaccineDose>> = repository.vaccines(babyId)
    fun milestones(babyId: Long): Flow<List<MilestoneEntry>> = repository.milestones(babyId)
    fun doctorVisits(babyId: Long): Flow<List<DoctorVisit>> = repository.doctorVisits(babyId)
    fun symptoms(babyId: Long): Flow<List<SymptomEntry>> = repository.symptoms(babyId)
    fun motherCheckIns(babyId: Long): Flow<List<MotherCheckIn>> = repository.motherCheckIns(babyId)

    init {
        onboardingAccepted = preferences.isOnboardingAccepted()
        languageTag = preferences.getLanguageTag()
        applyLocale(languageTag)
    }

    fun addBaby(name: String, dob: Long, gender: String?) {
        viewModelScope.launch {
            val babyId = repository.addBaby(name, dob, gender)
            selectedBabyId = babyId
            val doses = repository.getVaccinesOnce(babyId)
            doses.forEach { dose ->
                scheduler.scheduleDose(dose.id, dose.dueDate)
            }
        }
    }

    fun addGrowth(babyId: Long, weight: Float, height: Float, date: Long) {
        viewModelScope.launch {
            repository.addGrowthEntry(babyId, weight, height, date)
        }
    }

    fun addSampleGrowth(babyId: Long, dob: Long) {
        viewModelScope.launch {
            repository.addSampleGrowth(babyId, dob)
        }
    }

    fun markVaccine(dose: VaccineDose, done: Boolean) {
        viewModelScope.launch {
            repository.markVaccineDone(dose, done)
        }
    }

    fun toggleMilestone(entry: MilestoneEntry, achieved: Boolean) {
        viewModelScope.launch {
            repository.toggleMilestone(entry, achieved)
        }
    }

    fun addDoctorVisit(babyId: Long, date: Long, doctorName: String, reason: String, notes: String?, nextVisit: Long?) {
        viewModelScope.launch {
            repository.addDoctorVisit(
                DoctorVisit(
                    babyId = babyId,
                    date = date,
                    doctorName = doctorName,
                    reason = reason,
                    notes = notes,
                    nextVisitDate = nextVisit
                )
            )
        }
    }

    fun addSymptom(babyId: Long, date: Long, symptom: String, severity: Int, notes: String?) {
        viewModelScope.launch {
            repository.addSymptom(
                SymptomEntry(
                    babyId = babyId,
                    date = date,
                    symptom = symptom,
                    severity = severity,
                    notes = notes
                )
            )
        }
    }

    fun addMotherCheckIn(babyId: Long, date: Long, mood: Int, waterCups: Int, notes: String?) {
        viewModelScope.launch {
            repository.addMotherCheckIn(
                MotherCheckIn(
                    babyId = babyId,
                    date = date,
                    mood = mood,
                    waterCups = waterCups,
                    notes = notes
                )
            )
        }
    }

    fun acceptOnboarding() {
        onboardingAccepted = true
        preferences.setOnboardingAccepted(true)
    }

    fun setLanguage(tag: String) {
        languageTag = tag
        preferences.setLanguageTag(tag)
        applyLocale(tag)
    }

    private fun applyLocale(tag: String) {
        val locales = LocaleListCompat.forLanguageTags(tag)
        AppCompatDelegate.setApplicationLocales(locales)
    }
}
