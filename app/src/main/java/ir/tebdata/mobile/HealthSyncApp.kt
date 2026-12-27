package ir.tebdata.mobile

import android.app.Application
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import ir.tebdata.mobile.sync.SyncScheduler
import ir.tebdata.mobile.data.local.SecureConfigStore
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class HealthSyncApp : Application(), Configuration.Provider {

    @Inject lateinit var workerFactory: HiltWorkerFactory
    @Inject lateinit var syncScheduler: SyncScheduler
    @Inject lateinit var configStore: SecureConfigStore

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .build()

    override fun onCreate() {
        super.onCreate()
        syncScheduler.ensureScheduled()

        // Always force Persian ("fa") by default on first run, ignoring phone language
        if (!configStore.isLanguageInitialized) {
            configStore.appLanguage = "fa"
            configStore.isLanguageInitialized = true
            AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags("fa"))
        } else {
            val targetLang = configStore.appLanguage
            val currentLocales = AppCompatDelegate.getApplicationLocales()
            if (currentLocales.isEmpty || currentLocales.toLanguageTags() != targetLang) {
                AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(targetLang))
            }
        }
    }
}
