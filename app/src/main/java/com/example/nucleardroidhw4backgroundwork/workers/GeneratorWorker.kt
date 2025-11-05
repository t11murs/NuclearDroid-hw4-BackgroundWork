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
import java.util.Random

class GeneratorWorker(
    context: Context,
    params: WorkerParameters,
): CoroutineWorker(context, params){
    private val rng = Random()

    @RequiresPermission(Manifest.permission.POST_NOTIFICATIONS)
    override suspend fun doWork(): Result = try {
        val file = File(applicationContext.cacheDir, "numbers.txt")
        val values = List(10) { rng.nextInt(100) }
        file.writeText(values.joinToString("\n"))
        delay(2000)
        notify(applicationContext, Constants.NOTIF_GEN, "Генератор", "Данные сгенерированы")
        val out = Data.Builder()
            .putString(Constants.KEY_FILE_PATH, file.absolutePath)
            .build()
        Result.success(out)
    } catch (e: Exception) {
        Log.e("PIPE", "A failed", e)
        Result.failure()
    }
}