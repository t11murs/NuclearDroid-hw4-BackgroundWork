package com.example.nucleardroidhw4backgroundwork

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.core.content.PermissionChecker
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.OverwritingInputMerger
import androidx.work.WorkManager
import androidx.work.setInputMerger
import com.example.nucleardroidhw4backgroundwork.workers.AnalyzeWorker
import com.example.nucleardroidhw4backgroundwork.workers.FilterWorker
import com.example.nucleardroidhw4backgroundwork.workers.GeneratorWorker
class MainActivity : ComponentActivity() {

    private val requestNotifPermission = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) startPipeline()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ensurePermissionAndRun()
    }

    private fun ensurePermissionAndRun() {
        if (Build.VERSION.SDK_INT >= 33) {
            val granted = ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PermissionChecker.PERMISSION_GRANTED
            if (!granted) {
                requestNotifPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
                return
            }
        }
        startPipeline()
    }

    private fun startPipeline() {
        val a = OneTimeWorkRequestBuilder<GeneratorWorker>()
            .addTag("PIPE")
            .build()

        val b = OneTimeWorkRequestBuilder<FilterWorker>()
            .setInputMerger(OverwritingInputMerger::class)
            .addTag("PIPE")
            .build()

        val c = OneTimeWorkRequestBuilder<AnalyzeWorker>()
            .setInputMerger(OverwritingInputMerger::class)
            .addTag("PIPE")
            .build()

        WorkManager.getInstance(this)
            .beginWith(a)
            .then(b)
            .then(c)
            .enqueue()
    }
}