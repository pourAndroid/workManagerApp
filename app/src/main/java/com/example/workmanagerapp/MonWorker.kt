package com.example.workmanagerapp

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.work.Worker
import androidx.work.WorkerParameters

class MonWorker(context: Context, workerParams: WorkerParameters) : Worker(context, workerParams) {

    override fun doWork(): Result {
        Log.d("TP_WORKER", "=== DÉBUT DE LA TÂCHE ===")
        sendNotification("Tâche commencée", "Traitement en cours...")

        try {
            // Simulation de tâche
            for (i in 1..5) {
                Log.d("TP_WORKER", "Traitement en cours... $i s")
                Thread.sleep(1000)
            }
        } catch (e: InterruptedException) {
            return Result.failure()
        }

        Log.d("TP_WORKER", "=== FIN DE LA TÂCHE ===")
        sendNotification("Tâche terminée", "Le traitement est fini !")

        return Result.success()
    }

    private fun sendNotification(title: String, message: String) {
        val manager = applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channelId = "work_channel"

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(channelId, "Work Notifications", NotificationManager.IMPORTANCE_HIGH)
            manager.createNotificationChannel(channel)
        }

        val notification = NotificationCompat.Builder(applicationContext, channelId)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .build()

        try {
            manager.notify((System.currentTimeMillis() % 10000).toInt(), notification)
        } catch (e: SecurityException) {
            Log.e("TP_WORKER", "Permission de notification manquante !")
        }
    }
}