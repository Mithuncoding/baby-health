package com.shishusneh.health.util

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import com.shishusneh.health.data.GrowthEntry
import java.io.File

fun exportGrowthCsv(context: Context, babyName: String, entries: List<GrowthEntry>) {
    val file = File(context.cacheDir, "${babyName}_growth.csv")
    file.bufferedWriter().use { writer ->
        writer.appendLine("date,weightKg,heightCm")
        entries.forEach { entry ->
            writer.appendLine("${formatDate(entry.date)},${entry.weightKg},${entry.heightCm}")
        }
    }

    val uri = FileProvider.getUriForFile(
        context,
        "${context.packageName}.fileprovider",
        file
    )

    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/csv"
        putExtra(Intent.EXTRA_STREAM, uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(Intent.createChooser(intent, "Share growth data"))
}
