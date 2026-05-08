package com.shishusneh.health.data

import java.util.concurrent.TimeUnit

private data class VaccineTemplate(
    val name: String,
    val disease: String,
    val weeksFromBirth: Int
)

private data class MilestoneTemplate(
    val title: String,
    val month: Int
)

private val vaccineTemplates = listOf(
    VaccineTemplate("BCG", "Tuberculosis", 0),
    VaccineTemplate("OPV-0", "Polio", 0),
    VaccineTemplate("Hepatitis B-0", "Hepatitis B", 0),
    VaccineTemplate("Pentavalent-1", "DPT, Hepatitis B, Hib", 6),
    VaccineTemplate("OPV-1", "Polio", 6),
    VaccineTemplate("IPV-1", "Polio", 6),
    VaccineTemplate("Rotavirus-1", "Diarrhea (Rotavirus)", 6),
    VaccineTemplate("PCV-1", "Pneumococcal disease", 6),
    VaccineTemplate("Pentavalent-2", "DPT, Hepatitis B, Hib", 10),
    VaccineTemplate("OPV-2", "Polio", 10),
    VaccineTemplate("Rotavirus-2", "Diarrhea (Rotavirus)", 10),
    VaccineTemplate("Pentavalent-3", "DPT, Hepatitis B, Hib", 14),
    VaccineTemplate("OPV-3", "Polio", 14),
    VaccineTemplate("IPV-2", "Polio", 14),
    VaccineTemplate("Rotavirus-3", "Diarrhea (Rotavirus)", 14),
    VaccineTemplate("PCV-2", "Pneumococcal disease", 14),
    VaccineTemplate("MR-1", "Measles, Rubella", 39),
    VaccineTemplate("PCV Booster", "Pneumococcal disease", 39)
)

private val milestoneTemplates = listOf(
    MilestoneTemplate("Smiles at familiar faces", 1),
    MilestoneTemplate("Holds head steady", 2),
    MilestoneTemplate("Rolls over", 4),
    MilestoneTemplate("Sits with support", 6),
    MilestoneTemplate("Crawls or scoots", 9),
    MilestoneTemplate("First steps", 12)
)

fun buildVaccineDoses(babyId: Long, dob: Long): List<VaccineDose> {
    return vaccineTemplates.map { template ->
        val dueDate = dob + TimeUnit.DAYS.toMillis(template.weeksFromBirth.toLong() * 7)
        VaccineDose(
            babyId = babyId,
            vaccine = template.name,
            disease = template.disease,
            dueDate = dueDate
        )
    }
}

fun buildMilestones(babyId: Long): List<MilestoneEntry> {
    return milestoneTemplates.map { template ->
        MilestoneEntry(
            babyId = babyId,
            title = template.title,
            month = template.month
        )
    }
}
