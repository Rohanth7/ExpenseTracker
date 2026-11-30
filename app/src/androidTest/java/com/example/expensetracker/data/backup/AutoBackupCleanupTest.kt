package com.example.expensetracker.data.backup

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.Worker
import androidx.work.WorkerParameters
import com.example.expensetracker.data.preferences.PreferencesManager
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.util.concurrent.TimeUnit

/** Automatic backup moved to Pro: what an older build left behind is stopped when the app starts. */
@RunWith(AndroidJUnit4::class)
class AutoBackupCleanupTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()

    class IdleWorker(context: Context, params: WorkerParameters) : Worker(context, params) {
        override fun doWork() = Result.success()
    }

    @Test fun anOlderBuildsDailyBackupIsCancelledAndTurnedOff() {
        context.deleteSharedPreferences("auto_backup_cleanup_test")
        val prefs = PreferencesManager(context, "auto_backup_cleanup_test")
        prefs.autoBackupEnabled = true
        val workManager = WorkManager.getInstance(context)
        workManager.enqueueUniquePeriodicWork(
            "daily_backup", ExistingPeriodicWorkPolicy.REPLACE,
            PeriodicWorkRequestBuilder<IdleWorker>(24, TimeUnit.HOURS).setInitialDelay(1, TimeUnit.HOURS).build()
        ).result.get()

        BackupManager(context, preferences = { prefs }).cancelAutoBackup().result.get()

        assertFalse(prefs.autoBackupEnabled)
        val work = workManager.getWorkInfosForUniqueWork("daily_backup").get()
        assertTrue("daily_backup still scheduled: ${work.map { it.state }}", work.all { it.state.isFinished })
    }
}
