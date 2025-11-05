package com.example.nucleardroidhw4backgroundwork.workers

import android.Manifest
import android.content.Context
import android.util.Log
import androidx.annotation.RequiresPermission
import androidx.work.CoroutineWorker
import androidx.work.Data
import androidx.work.WorkerParameters
import com.example.nucleardroidhw4backgroundwork.pipeline.Constants
import com.example.nucleardroidhw4backgroundwork.pipeline.notify
import kotlinx.coroutines.delay
import java.io.File

class FilterWorker(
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
        val evens = nums.filter { it % 2 == 0 }
        file.writeText(evens.joinToString("\n"))
        delay(3000)
        notify(applicationContext, Constants.NOTIF_FILTER, "Фильтр", "Данные отфильтрованы")

        val out = Data.Builder()
            .putString(Constants.KEY_FILE_PATH, file.absolutePath)
            .build()

        Result.success(out)
    } catch (e: Exception) {
        Log.e("PIPE", "B failed. inputData=$inputData", e)
        Result.failure()
    }
}