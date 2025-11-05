package com.example.nucleardroidhw4backgroundwork.pipeline

import android.Manifest
import android.R
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.Context.NOTIFICATION_SERVICE
import android.os.Build
import androidx.annotation.RequiresPermission
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.nucleardroidhw4backgroundwork.pipeline.Constants.CHANNEL_ID

fun ensureChannel(context: Context){
    if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.O){
        val ch = NotificationChannel(
            Constants.CHANNEL_ID,
            Constants.CHANNEL_NAME,
            NotificationManager.IMPORTANCE_DEFAULT
        )
        val notificationManager = context.getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.createNotificationChannel(ch)
    }
}

@RequiresPermission(Manifest.permission.POST_NOTIFICATIONS)
fun notify(context: Context, id: Int, title: String, text: String){
    ensureChannel(context)
    val builder = NotificationCompat.Builder(context, CHANNEL_ID)
        .setSmallIcon(R.drawable.stat_notify_more)
        .setContentTitle(title)
        .setContentText(text)
        .setPriority(NotificationCompat.COLOR_DEFAULT)
    val notification = builder.build()
    NotificationManagerCompat.from(context).notify(id, notification)
}
