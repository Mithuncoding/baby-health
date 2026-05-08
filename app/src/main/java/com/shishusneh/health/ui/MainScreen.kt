package com.shishusneh.health.ui

import android.Manifest
import android.app.DatePickerDialog
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.formatter.ValueFormatter
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import com.shishusneh.health.R
import com.shishusneh.health.data.Baby
import com.shishusneh.health.data.DoctorVisit
import com.shishusneh.health.data.GrowthEntry
import com.shishusneh.health.data.MotherCheckIn
import com.shishusneh.health.data.MilestoneEntry
import com.shishusneh.health.data.SymptomEntry
import com.shishusneh.health.data.VaccineDose
import com.shishusneh.health.ui.theme.Blush
import com.shishusneh.health.ui.theme.Clay
import com.shishusneh.health.ui.theme.Sage
import com.shishusneh.health.util.exportGrowthCsv
import com.shishusneh.health.util.formatDate
import com.shishusneh.health.util.monthsBetween
import java.util.Calendar

private enum class TabItem(val labelRes: Int) {
    Growth(R.string.nav_growth),
    Vaccines(R.string.nav_vaccines),
    Feeding(R.string.nav_feeding),
    Milestones(R.string.nav_milestones),
    Care(R.string.nav_care)
}

@Composable
fun MainScreen(viewModel: MainViewModel = viewModel()) {
    val context = LocalContext.current
    val babies by viewModel.babies.collectAsState(initial = emptyList())
    var selectedTab by remember { mutableStateOf(TabItem.Growth) }
    var showSettings by remember { mutableStateOf(false) }

    if (!viewModel.onboardingAccepted) {
        OnboardingScreen(onAccept = viewModel::acceptOnboarding)
        return
    }

    LaunchedEffect(babies) {
        if (viewModel.selectedBabyId == null && babies.isNotEmpty()) {
            viewModel.selectBaby(babies.first().id)
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) {}

    Scaffold(
        bottomBar = {
            NavigationBar {
                TabItem.values().forEach { item ->
                    val icon = when (item) {
                        TabItem.Growth -> Icons.Default.ShowChart
                        TabItem.Vaccines -> Icons.Default.CalendarToday
                        TabItem.Feeding -> Icons.Default.Favorite
                        TabItem.Milestones -> Icons.Default.List
                        TabItem.Care -> Icons.Default.CheckCircle
                    }
                    NavigationBarItem(
                        selected = selectedTab == item,
                        onClick = { selectedTab = item },
                        icon = { Icon(icon, contentDescription = null) },
                        label = { Text(stringResource(item.labelRes)) }
                    )
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Blush.copy(alpha = 0.25f), MaterialTheme.colorScheme.background)
                    )
                )
                .padding(innerPadding)
        ) {
            TopHeader(
                babies = babies,
                selectedId = viewModel.selectedBabyId,
                onSelect = viewModel::selectBaby,
                onAddBaby = viewModel::addBaby,
                onSettings = { showSettings = true }
            )

            if (viewModel.selectedBabyId == null) {
                EmptyState()
                return@Column
            }

            val baby = babies.firstOrNull { it.id == viewModel.selectedBabyId }
            if (baby == null) {
                EmptyState()
                return@Column
            }

            val shouldAskNotifications = Build.VERSION.SDK_INT >= 33
            val hasPermission = if (shouldAskNotifications) {
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
            } else {
                true
            }

            if (!hasPermission && shouldAskNotifications) {
                Button(
                    onClick = {
                        permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    },
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
                ) {
                    Text(stringResource(R.string.enable_notifications))
                }
            }

            when (selectedTab) {
                TabItem.Growth -> GrowthScreen(viewModel, baby)
                TabItem.Vaccines -> VaccineScreen(viewModel, baby)
                TabItem.Feeding -> FeedingScreen()
                TabItem.Milestones -> MilestoneScreen(viewModel, baby)
                TabItem.Care -> CareScreen(viewModel, baby)
            }
        }
    }

    if (showSettings) {
        SettingsDialog(
            currentLanguage = viewModel.languageTag,
            onDismiss = { showSettings = false },
            onLanguageSelected = { tag ->
                viewModel.setLanguage(tag)
                showSettings = false
            }
        )
    }
}

@Composable
private fun EmptyState() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(stringResource(R.string.no_baby), style = MaterialTheme.typography.titleLarge)
    }
}

@Composable
private fun OnboardingScreen(onAccept: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Blush.copy(alpha = 0.35f), MaterialTheme.colorScheme.background)
                )
            )
            .padding(24.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text(stringResource(R.string.onboarding_title), style = MaterialTheme.typography.headlineLarge)
        Spacer(modifier = Modifier.height(8.dp))
        Text(stringResource(R.string.onboarding_subtitle), style = MaterialTheme.typography.bodyLarge)
        Spacer(modifier = Modifier.height(20.dp))
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("• ${stringResource(R.string.onboarding_bullet_growth)}")
                Text("• ${stringResource(R.string.onboarding_bullet_vaccines)}")
                Text("• ${stringResource(R.string.onboarding_bullet_care)}")
            }
        }
        Spacer(modifier = Modifier.height(20.dp))
        Text(stringResource(R.string.privacy_title), style = MaterialTheme.typography.titleLarge)
        Text(stringResource(R.string.privacy_body))
        Spacer(modifier = Modifier.height(20.dp))
        Button(onClick = onAccept) {
            Text(stringResource(R.string.agree_continue))
        }
        Spacer(modifier = Modifier.height(12.dp))
        Text(stringResource(R.string.built_by), style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun SettingsDialog(
    currentLanguage: String,
    onDismiss: () -> Unit,
    onLanguageSelected: (String) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.settings)) },
        text = {
            Column {
                Text(stringResource(R.string.language), style = MaterialTheme.typography.labelLarge)
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Button(
                        onClick = { onLanguageSelected("en") },
                        enabled = currentLanguage != "en"
                    ) {
                        Text(stringResource(R.string.language_english))
                    }
                    Button(
                        onClick = { onLanguageSelected("kn") },
                        enabled = currentLanguage != "kn"
                    ) {
                        Text(stringResource(R.string.language_kannada))
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text(stringResource(R.string.built_by), style = MaterialTheme.typography.bodyMedium)
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel))
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TopHeader(
    babies: List<Baby>,
    selectedId: Long?,
    onSelect: (Long) -> Unit,
    onAddBaby: (String, Long, String?) -> Unit,
    onSettings: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    var showDialog by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text("Shishu-Sneh", style = MaterialTheme.typography.headlineLarge)
            Text(stringResource(R.string.baby_guide), style = MaterialTheme.typography.bodyMedium)
        }
        IconButton(onClick = onSettings) {
            Icon(Icons.Default.Settings, contentDescription = stringResource(R.string.settings))
        }
        IconButton(onClick = { showDialog = true }) {
            Icon(Icons.Default.Add, contentDescription = stringResource(R.string.add_baby))
        }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = !expanded }) {
            val selectedName = babies.firstOrNull { it.id == selectedId }?.name
                ?: stringResource(R.string.select_baby)
            OutlinedTextField(
                value = selectedName,
                onValueChange = {},
                readOnly = true,
                label = { Text(stringResource(R.string.select_baby)) },
                modifier = Modifier.menuAnchor().weight(1f),
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) }
            )
            ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                babies.forEach { baby ->
                    DropdownMenuItem(
                        text = { Text(baby.name) },
                        onClick = {
                            onSelect(baby.id)
                            expanded = false
                        }
                    )
                }
            }
        }
        Spacer(modifier = Modifier.width(12.dp))
        Button(onClick = { showDialog = true }) {
            Text(stringResource(R.string.add_baby))
        }
    }

    if (showDialog) {
        AddBabyDialog(
            onDismiss = { showDialog = false },
            onSave = { name, dob, gender ->
                onAddBaby(name, dob, gender)
                showDialog = false
            }
        )
    }
}

@Composable
private fun AddBabyDialog(onDismiss: () -> Unit, onSave: (String, Long, String?) -> Unit) {
    val context = LocalContext.current
    var name by remember { mutableStateOf("") }
    var gender by remember { mutableStateOf("") }
    var dobMillis by remember { mutableStateOf(System.currentTimeMillis()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.add_baby)) },
        text = {
            Column {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(stringResource(R.string.baby_name)) },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = gender,
                    onValueChange = { gender = it },
                    label = { Text(stringResource(R.string.gender)) },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                Button(onClick = {
                    val calendar = Calendar.getInstance().apply { timeInMillis = dobMillis }
                    DatePickerDialog(
                        context,
                        { _, year, month, day ->
                            val picked = Calendar.getInstance().apply {
                                set(year, month, day)
                            }
                            dobMillis = picked.timeInMillis
                        },
                        calendar.get(Calendar.YEAR),
                        calendar.get(Calendar.MONTH),
                        calendar.get(Calendar.DAY_OF_MONTH)
                    ).show()
                }) {
                    Text("${stringResource(R.string.dob)}: ${formatDate(dobMillis)}")
                }
            }
        },
        confirmButton = {
            Button(onClick = { if (name.isNotBlank()) onSave(name, dobMillis, gender.ifBlank { null }) }) {
                Text(stringResource(R.string.save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel))
            }
        }
    )
}

@Composable
private fun GrowthScreen(viewModel: MainViewModel, baby: Baby) {
    val context = LocalContext.current
    val entries by viewModel.growthEntries(baby.id).collectAsState(initial = emptyList())
    var showDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(stringResource(R.string.growth_trend), style = MaterialTheme.typography.titleLarge)
                    Spacer(modifier = Modifier.height(12.dp))
                    GrowthChart(entries, baby.dob)
                }
            }
        }
        item { Spacer(modifier = Modifier.height(12.dp)) }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(onClick = { showDialog = true }) {
                    Text(stringResource(R.string.add_entry))
                }
                Button(onClick = {
                    viewModel.addSampleGrowth(baby.id, baby.dob)
                }) {
                    Text(stringResource(R.string.add_sample))
                }
                Button(onClick = {
                    exportGrowthCsv(context, baby.name, entries)
                }) {
                    Text(stringResource(R.string.export_csv))
                }
            }
        }
        item { Spacer(modifier = Modifier.height(12.dp)) }
        items(entries.reversed()) { entry ->
            GrowthEntryRow(entry)
        }
    }

    if (showDialog) {
        AddGrowthDialog(
            onDismiss = { showDialog = false },
            onSave = { weight, height, date ->
                viewModel.addGrowth(baby.id, weight, height, date)
                showDialog = false
            }
        )
    }

}

@Composable
private fun GrowthChart(entries: List<GrowthEntry>, dob: Long) {
    val context = LocalContext.current
    val chartData = remember(entries) {
        entries.sortedBy { it.date }.mapIndexed { index, entry ->
            Entry(index.toFloat(), entry.weightKg)
        }
    }
    val labels = remember(entries) {
        entries.sortedBy { it.date }.map { entry ->
            "M${monthsBetween(dob, entry.date)}"
        }
    }

    AndroidView(
        factory = {
            LineChart(context).apply {
                description.isEnabled = false
                legend.isEnabled = false
                axisRight.isEnabled = false
                axisLeft.axisMinimum = 0f
                xAxis.position = XAxis.XAxisPosition.BOTTOM
                xAxis.granularity = 1f
                setTouchEnabled(true)
            }
        },
        update = { chart ->
            val dataSet = LineDataSet(chartData, "Weight").apply {
                color = Clay.toArgb()
                setCircleColor(Sage.toArgb())
                lineWidth = 3f
                circleRadius = 5f
                valueTextSize = 10f
                setDrawValues(false)
            }
            chart.data = LineData(dataSet)
            chart.xAxis.valueFormatter = object : ValueFormatter() {
                override fun getAxisLabel(value: Float, axis: com.github.mikephil.charting.components.AxisBase?): String {
                    return labels.getOrNull(value.toInt()) ?: ""
                }
            }
            chart.invalidate()
        },
        modifier = Modifier
            .fillMaxWidth()
            .height(220.dp)
    )
}

@Composable
private fun GrowthEntryRow(entry: GrowthEntry) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.ShowChart, contentDescription = null, tint = Clay)
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(formatDate(entry.date), style = MaterialTheme.typography.titleLarge)
                Text("${entry.weightKg} kg • ${entry.heightCm} cm")
            }
        }
    }
}

@Composable
private fun AddGrowthDialog(onDismiss: () -> Unit, onSave: (Float, Float, Long) -> Unit) {
    val context = LocalContext.current
    var weight by remember { mutableStateOf("") }
    var height by remember { mutableStateOf("") }
    var dateMillis by remember { mutableStateOf(System.currentTimeMillis()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.add_entry)) },
        text = {
            Column {
                OutlinedTextField(
                    value = weight,
                    onValueChange = { weight = it },
                    label = { Text(stringResource(R.string.weight_kg)) },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = height,
                    onValueChange = { height = it },
                    label = { Text(stringResource(R.string.height_cm)) },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                Button(onClick = {
                    val calendar = Calendar.getInstance().apply { timeInMillis = dateMillis }
                    DatePickerDialog(
                        context,
                        { _, year, month, day ->
                            val picked = Calendar.getInstance().apply {
                                set(year, month, day)
                            }
                            dateMillis = picked.timeInMillis
                        },
                        calendar.get(Calendar.YEAR),
                        calendar.get(Calendar.MONTH),
                        calendar.get(Calendar.DAY_OF_MONTH)
                    ).show()
                }) {
                    Text("${stringResource(R.string.date_label)}: ${formatDate(dateMillis)}")
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                val w = weight.toFloatOrNull()
                val h = height.toFloatOrNull()
                if (w != null && h != null) {
                    onSave(w, h, dateMillis)
                }
            }) {
                Text(stringResource(R.string.save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel))
            }
        }
    )
}

@Composable
private fun VaccineScreen(viewModel: MainViewModel, baby: Baby) {
    val doses by viewModel.vaccines(baby.id).collectAsState(initial = emptyList())

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    stringResource(R.string.vaccine_note),
                    modifier = Modifier.padding(16.dp)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
        }
        items(doses) { dose ->
            VaccineRow(dose, onToggle = { done -> viewModel.markVaccine(dose, done) })
        }
    }
}

@Composable
private fun VaccineRow(dose: VaccineDose, onToggle: (Boolean) -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(dose.vaccine, style = MaterialTheme.typography.titleLarge)
                Text("${stringResource(R.string.disease_prevents)}: ${dose.disease}")
                Text("${stringResource(R.string.due_label)}: ${formatDate(dose.dueDate)}")
            }
            Checkbox(checked = dose.given, onCheckedChange = onToggle)
        }
    }
}

@Composable
private fun FeedingScreen() {
    val tips = listOf(
        "Continue exclusive breastfeeding for the first 6 months.",
        "Add iron-rich foods after 6 months: mashed dal, eggs, or ragi.",
        "Offer clean water in small sips after 6 months.",
        "Feed the mother: leafy greens, lentils, and seasonal fruits.",
        "Watch for steady weight gain and wet diapers daily."
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        items(tips) { tip ->
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp)
            ) {
                Text(tip, modifier = Modifier.padding(16.dp))
            }
        }
    }
}

@Composable
private fun MilestoneScreen(viewModel: MainViewModel, baby: Baby) {
    val milestones by viewModel.milestones(baby.id).collectAsState(initial = emptyList())

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        items(milestones) { milestone ->
            MilestoneRow(milestone, onToggle = { done -> viewModel.toggleMilestone(milestone, done) })
        }
    }
}

@Composable
private fun MilestoneRow(entry: MilestoneEntry, onToggle: (Boolean) -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Default.CheckCircle,
                contentDescription = null,
                tint = if (entry.achieved) Sage else Clay
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text("Month ${entry.month}", style = MaterialTheme.typography.labelLarge)
                Text(entry.title)
            }
            Checkbox(checked = entry.achieved, onCheckedChange = onToggle)
        }
    }
}

@Composable
private fun CareScreen(viewModel: MainViewModel, baby: Baby) {
    val visits by viewModel.doctorVisits(baby.id).collectAsState(initial = emptyList())
    val symptoms by viewModel.symptoms(baby.id).collectAsState(initial = emptyList())
    val checkIns by viewModel.motherCheckIns(baby.id).collectAsState(initial = emptyList())

    var showVisitDialog by remember { mutableStateOf(false) }
    var showSymptomDialog by remember { mutableStateOf(false) }
    var showCheckInDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        item {
            SectionHeader(
                title = stringResource(R.string.doctor_visits),
                actionLabel = stringResource(R.string.add_visit),
                onAction = { showVisitDialog = true }
            )
        }
        items(visits) { visit ->
            DoctorVisitRow(visit)
        }
        item { Spacer(modifier = Modifier.height(16.dp)) }
        item {
            SectionHeader(
                title = stringResource(R.string.symptom_diary),
                actionLabel = stringResource(R.string.add_symptom),
                onAction = { showSymptomDialog = true }
            )
        }
        items(symptoms) { entry ->
            SymptomRow(entry)
        }
        item { Spacer(modifier = Modifier.height(16.dp)) }
        item {
            SectionHeader(
                title = stringResource(R.string.mother_health),
                actionLabel = stringResource(R.string.add_checkin),
                onAction = { showCheckInDialog = true }
            )
        }
        items(checkIns) { entry ->
            MotherCheckInRow(entry)
        }
    }

    if (showVisitDialog) {
        AddDoctorVisitDialog(
            onDismiss = { showVisitDialog = false },
            onSave = { date, doctor, reason, notes, nextVisit ->
                viewModel.addDoctorVisit(baby.id, date, doctor, reason, notes, nextVisit)
                showVisitDialog = false
            }
        )
    }

    if (showSymptomDialog) {
        AddSymptomDialog(
            onDismiss = { showSymptomDialog = false },
            onSave = { date, symptom, severity, notes ->
                viewModel.addSymptom(baby.id, date, symptom, severity, notes)
                showSymptomDialog = false
            }
        )
    }

    if (showCheckInDialog) {
        AddCheckInDialog(
            onDismiss = { showCheckInDialog = false },
            onSave = { date, mood, water, notes ->
                viewModel.addMotherCheckIn(baby.id, date, mood, water, notes)
                showCheckInDialog = false
            }
        )
    }
}

@Composable
private fun SectionHeader(title: String, actionLabel: String, onAction: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
        Button(onClick = onAction) {
            Text(actionLabel)
        }
    }
    Spacer(modifier = Modifier.height(8.dp))
}

@Composable
private fun DoctorVisitRow(visit: DoctorVisit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(formatDate(visit.date), style = MaterialTheme.typography.titleLarge)
            Text("${stringResource(R.string.doctor_name)}: ${visit.doctorName}")
            Text("${stringResource(R.string.reason)}: ${visit.reason}")
            visit.notes?.takeIf { it.isNotBlank() }?.let { Text(it) }
            visit.nextVisitDate?.let { date ->
                Text("${stringResource(R.string.next_visit)}: ${formatDate(date)}")
            }
        }
    }
}

@Composable
private fun SymptomRow(entry: SymptomEntry) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(formatDate(entry.date), style = MaterialTheme.typography.titleLarge)
            Text("${stringResource(R.string.symptom)}: ${entry.symptom}")
            Text("${stringResource(R.string.severity)}: ${entry.severity}")
            entry.notes?.takeIf { it.isNotBlank() }?.let { Text(it) }
        }
    }
}

@Composable
private fun MotherCheckInRow(entry: MotherCheckIn) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(formatDate(entry.date), style = MaterialTheme.typography.titleLarge)
            Text("${stringResource(R.string.mood)}: ${entry.mood}")
            Text("${stringResource(R.string.water_cups)}: ${entry.waterCups}")
            entry.notes?.takeIf { it.isNotBlank() }?.let { Text(it) }
        }
    }
}

@Composable
private fun AddDoctorVisitDialog(
    onDismiss: () -> Unit,
    onSave: (Long, String, String, String?, Long?) -> Unit
) {
    val context = LocalContext.current
    var doctor by remember { mutableStateOf("") }
    var reason by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var dateMillis by remember { mutableStateOf(System.currentTimeMillis()) }
    var nextVisitMillis by remember { mutableStateOf<Long?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.add_visit)) },
        text = {
            Column {
                OutlinedTextField(
                    value = doctor,
                    onValueChange = { doctor = it },
                    label = { Text(stringResource(R.string.doctor_name)) },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = reason,
                    onValueChange = { reason = it },
                    label = { Text(stringResource(R.string.reason)) },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text(stringResource(R.string.notes)) },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                Button(onClick = {
                    val calendar = Calendar.getInstance().apply { timeInMillis = dateMillis }
                    DatePickerDialog(
                        context,
                        { _, year, month, day ->
                            val picked = Calendar.getInstance().apply { set(year, month, day) }
                            dateMillis = picked.timeInMillis
                        },
                        calendar.get(Calendar.YEAR),
                        calendar.get(Calendar.MONTH),
                        calendar.get(Calendar.DAY_OF_MONTH)
                    ).show()
                }) {
                    Text("${stringResource(R.string.date_label)}: ${formatDate(dateMillis)}")
                }
                Spacer(modifier = Modifier.height(8.dp))
                Button(onClick = {
                    val calendar = Calendar.getInstance()
                    DatePickerDialog(
                        context,
                        { _, year, month, day ->
                            val picked = Calendar.getInstance().apply { set(year, month, day) }
                            nextVisitMillis = picked.timeInMillis
                        },
                        calendar.get(Calendar.YEAR),
                        calendar.get(Calendar.MONTH),
                        calendar.get(Calendar.DAY_OF_MONTH)
                    ).show()
                }) {
                    val label = nextVisitMillis?.let { formatDate(it) } ?: "--"
                    Text("${stringResource(R.string.next_visit)}: $label")
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                if (doctor.isNotBlank() && reason.isNotBlank()) {
                    onSave(dateMillis, doctor, reason, notes.ifBlank { null }, nextVisitMillis)
                }
            }) {
                Text(stringResource(R.string.save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel))
            }
        }
    )
}

@Composable
private fun AddSymptomDialog(
    onDismiss: () -> Unit,
    onSave: (Long, String, Int, String?) -> Unit
) {
    val context = LocalContext.current
    var symptom by remember { mutableStateOf("") }
    var severity by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var dateMillis by remember { mutableStateOf(System.currentTimeMillis()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.add_symptom)) },
        text = {
            Column {
                OutlinedTextField(
                    value = symptom,
                    onValueChange = { symptom = it },
                    label = { Text(stringResource(R.string.symptom)) },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = severity,
                    onValueChange = { severity = it },
                    label = { Text(stringResource(R.string.severity)) },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text(stringResource(R.string.notes)) },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                Button(onClick = {
                    val calendar = Calendar.getInstance().apply { timeInMillis = dateMillis }
                    DatePickerDialog(
                        context,
                        { _, year, month, day ->
                            val picked = Calendar.getInstance().apply { set(year, month, day) }
                            dateMillis = picked.timeInMillis
                        },
                        calendar.get(Calendar.YEAR),
                        calendar.get(Calendar.MONTH),
                        calendar.get(Calendar.DAY_OF_MONTH)
                    ).show()
                }) {
                    Text("${stringResource(R.string.date_label)}: ${formatDate(dateMillis)}")
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                val severityValue = severity.toIntOrNull()
                if (symptom.isNotBlank() && severityValue != null && severityValue in 1..5) {
                    onSave(dateMillis, symptom, severityValue, notes.ifBlank { null })
                }
            }) {
                Text(stringResource(R.string.save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel))
            }
        }
    )
}

@Composable
private fun AddCheckInDialog(
    onDismiss: () -> Unit,
    onSave: (Long, Int, Int, String?) -> Unit
) {
    val context = LocalContext.current
    var mood by remember { mutableStateOf("") }
    var water by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var dateMillis by remember { mutableStateOf(System.currentTimeMillis()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.add_checkin)) },
        text = {
            Column {
                OutlinedTextField(
                    value = mood,
                    onValueChange = { mood = it },
                    label = { Text(stringResource(R.string.mood)) },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = water,
                    onValueChange = { water = it },
                    label = { Text(stringResource(R.string.water_cups)) },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text(stringResource(R.string.notes)) },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                Button(onClick = {
                    val calendar = Calendar.getInstance().apply { timeInMillis = dateMillis }
                    DatePickerDialog(
                        context,
                        { _, year, month, day ->
                            val picked = Calendar.getInstance().apply { set(year, month, day) }
                            dateMillis = picked.timeInMillis
                        },
                        calendar.get(Calendar.YEAR),
                        calendar.get(Calendar.MONTH),
                        calendar.get(Calendar.DAY_OF_MONTH)
                    ).show()
                }) {
                    Text("${stringResource(R.string.date_label)}: ${formatDate(dateMillis)}")
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                val moodValue = mood.toIntOrNull()
                val waterValue = water.toIntOrNull()
                if (moodValue != null && moodValue in 1..5 && waterValue != null && waterValue >= 0) {
                    onSave(dateMillis, moodValue, waterValue, notes.ifBlank { null })
                }
            }) {
                Text(stringResource(R.string.save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel))
            }
        }
    )
}
