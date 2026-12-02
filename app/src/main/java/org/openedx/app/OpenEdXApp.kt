package org.openedx.app

import android.app.Application
import com.braze.Braze
import com.braze.configuration.BrazeConfig
import com.braze.ui.BrazeDeeplinkHandler
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.remoteconfig.remoteConfig
import com.google.firebase.remoteconfig.remoteConfigSettings
import io.branch.referral.Branch
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner
import org.koin.android.ext.android.inject
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.loadKoinModules
import org.koin.core.context.startKoin
import org.openedx.app.deeplink.BranchBrazeDeeplinkHandler
import org.openedx.app.di.appModule
import org.openedx.app.di.networkingModule
import org.openedx.app.di.screenModule
import org.openedx.core.config.Config
import org.openedx.core.system.AppSessionTracker
import org.openedx.featuremanagement.di.FeatureModuleProvider
import org.openedx.notifications.di.NotificationsModuleProvider
import kotlin.getValue
class OpenEdXApp : Application() {

    private val config by inject<Config>()
    private val appSessionTracker by inject<AppSessionTracker>()

    override fun onCreate() {
        super.onCreate()
        initializeKoinModules()
        registerAppForegroundObserver()

        if (config.getFirebaseConfig().enabled) {
            FirebaseApp.initializeApp(this)
            fetchFirebaseRemoteConfig()
        }

        if (config.getBranchConfig().enabled) {
            if (BuildConfig.DEBUG) {
                Branch.enableTestMode()
                Branch.enableLogging()
            }
            Branch.expectDelayedSessionInitialization(true)
            Branch.getAutoInstance(this)
        }

        if (config.getBrazeConfig().isEnabled && config.getFirebaseConfig().enabled) {
            val isCloudMessagingEnabled = config.getFirebaseConfig().isCloudMessagingEnabled &&
                    config.getBrazeConfig().isPushNotificationsEnabled

            val brazeConfig = BrazeConfig.Builder()
                .setIsFirebaseCloudMessagingRegistrationEnabled(isCloudMessagingEnabled)
                .setFirebaseCloudMessagingSenderIdKey(config.getFirebaseConfig().projectNumber)
                .setHandlePushDeepLinksAutomatically(true)
                .setIsFirebaseMessagingServiceOnNewTokenRegistrationEnabled(true)
                .build()
            Braze.configure(this, brazeConfig)

            if (config.getBranchConfig().enabled) {
                BrazeDeeplinkHandler.setBrazeDeeplinkHandler(BranchBrazeDeeplinkHandler())
            }
        }
    }

    private fun registerAppForegroundObserver() {
        ProcessLifecycleOwner.get().lifecycle.addObserver(object : DefaultLifecycleObserver {
            override fun onStart(owner: LifecycleOwner) {
                appSessionTracker.onAppForegrounded()
            }

            override fun onStop(owner: LifecycleOwner) {
                appSessionTracker.onAppBackgrounded()
            }
        })
    }

    private fun fetchFirebaseRemoteConfig() {
        val remoteConfig = Firebase.remoteConfig
        val settings = remoteConfigSettings {
            minimumFetchIntervalInSeconds = 0
        }
        remoteConfig.setConfigSettingsAsync(settings)
            .continueWithTask { remoteConfig.fetchAndActivate() }
            .addOnSuccessListener { config.onRemoteConfigActivated() }
    }

    private fun initializeKoinModules() {
        startKoin {
            androidContext(this@OpenEdXApp)
            modules(
                appModule,
                networkingModule,
                screenModule
            )
        }

        val koinModules = listOfNotNull(
            NotificationsModuleProvider()
                .takeIf { config.isPushNotificationsEnabled() }
                ?.getModules(),
            FeatureModuleProvider()
                .takeIf { config.getOptimizelyConfig().enabled }
                ?.getModules()
        ).flatten()
        loadKoinModules(koinModules)
    }
}
