package com.example.nucleardroidhw4backgroundwork.workers

import android.Manifest
import android.content.Context
import android.util.Log
import androidx.annotation.RequiresPermission
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.nucleardroidhw4backgroundwork.pipeline.Constants
import com.example.nucleardroidhw4backgroundwork.pipeline.notify
import java.io.File

class AnalyzeWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    @RequiresPermission(Manifest.permission.POST_NOTIFICATIONS)
    override suspend fun doWork(): Result = try {
        val path = inputData.getString(Constants.KEY_FILE_PATH)
        require(!path.isNullOrBlank()) { "no KEY_FILE_PATH" }
        val file = File(path)
        require(file.exists()) { "file not found: $path" }

        val nums = file.readLines().mapNotNull { it.trim().toIntOrNull() }
        val avg = if (nums.isNotEmpty()) nums.average() else null
        val text = avg?.let { "Среднее = ${"%.2f".format(it)}" } ?: "Данных нет"
        notify(applicationContext, Constants.NOTIF_ANALYZE, "Анализ", text)

        file.delete()
        Result.success()
    } catch (e: Exception) {
        Log.e("PIPE", "C failed. inputData=$inputData", e)
        Result.failure()
    }
}