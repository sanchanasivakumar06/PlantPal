package com.plantpal.app

import android.app.Application
import com.plantpal.app.data.db.PlantDatabase
import com.plantpal.app.data.repository.PlantRepository
import com.plantpal.app.data.repository.WeatherRepository
import com.plantpal.app.ml.PlantClassifier
import com.plantpal.app.notifications.NotificationHelper
import com.plantpal.app.notifications.ReminderWorker
import com.plantpal.app.ui.settings.SettingsStore

/**
 * PlantPalApp: Global application class managing database, repositories, and notification channels.
 */
class PlantPalApp : Application() {

    val database by lazy { PlantDatabase.getInstance(this) }
    val plantRepository by lazy { PlantRepository(database) }
    val weatherRepository by lazy { WeatherRepository() }
    val settingsStore by lazy { SettingsStore(this) }
    val notificationHelper by lazy { NotificationHelper(this) }
    val classifier by lazy { PlantClassifier(this) }

    override fun onCreate() {
        super.onCreate()

        // Schedule periodic daily care scout reminders via WorkManager
        ReminderWorker.scheduleDailyReminder(this)
    }

    override fun onTerminate() {
        classifier.close()
        super.onTerminate()
    }
}
