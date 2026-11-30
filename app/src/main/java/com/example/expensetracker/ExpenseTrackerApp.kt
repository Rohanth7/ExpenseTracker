package com.example.expensetracker

import android.app.AlarmManager
import android.app.Application
import android.app.PendingIntent
import android.content.Intent
import com.example.expensetracker.data.db.AppDatabase
import com.example.expensetracker.data.privacy.CapturedTextRetention
import com.example.expensetracker.data.mapping.MappingCleanup
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import com.example.expensetracker.notification.BudgetAlertHelper
import com.example.expensetracker.notification.NotificationHelper
import android.app.NotificationManager

class ExpenseTrackerApp : Application() {
    override fun onCreate() {
        super.onCreate()
        NotificationHelper.createChannel(this)
        BudgetAlertHelper.createChannel(this)
        // Price-change alerts moved to Pro; drop their channel on phones that had it.
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O)
            getSystemService(NotificationManager::class.java).deleteNotificationChannel("subscription_alerts")
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            runCatching { com.example.expensetracker.data.backup.BackupManager(this@ExpenseTrackerApp).cancelAutoBackup() }
            runCatching { MappingCleanup.runOnce(this@ExpenseTrackerApp) }
            // After the cleanup above, which reads captured text. Runs whenever the process starts,
            // including for an incoming SMS, so it happens even if the app is never opened.
            runCatching { CapturedTextRetention.purge(AppDatabase.getInstance(this@ExpenseTrackerApp)) }

            // The home screen widget moved to Pro. A phone that had it may still hold its midnight
            // alarm, aimed at a receiver this build doesn't have.
            runCatching {
                val alarm = Intent("com.thriftpot.app.action.WIDGET_NEW_DAY")
                    .setClassName(this@ExpenseTrackerApp, "com.example.expensetracker.widget.BudgetPulseWidgetReceiver")
                PendingIntent.getBroadcast(this@ExpenseTrackerApp, 0, alarm, PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE)
                    ?.let { getSystemService(AlarmManager::class.java).cancel(it); it.cancel() }
            }
        }
    }
}
