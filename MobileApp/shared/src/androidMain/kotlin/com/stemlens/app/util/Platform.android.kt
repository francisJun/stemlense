package com.stemlens.app.util

import com.google.firebase.Firebase
import com.google.firebase.analytics.analytics
import com.google.firebase.remoteconfig.remoteConfig
import com.google.firebase.remoteconfig.remoteConfigSettings
import com.mmk.kmpnotifier.KMPNotifier
import com.mmk.kmpnotifier.notification.configuration.NotificationPlatformConfiguration
import com.mmk.kmpnotifier.push.firebase.FirebasePush
import com.stemlens.app.common.BuildConfig
import com.stemlens.app.data.source.ai.FirebaseAiStemService
import com.stemlens.app.data.source.ai.StemAiService
import com.stemlens.app.data.source.featureflag.FeatureFlagManager
import com.stemlens.app.data.source.featureflag.FeatureFlagManagerImpl
import com.stemlens.app.data.source.local.DatabaseProvider
import com.stemlens.app.data.source.local.DatabaseProviderImpl
import com.stemlens.app.data.source.local.databaseModule
import com.stemlens.app.data.source.preferences.PreferencesDataStoreProvider
import com.stemlens.app.data.source.preferences.PreferencesDataStoreProviderImpl
import com.stemlens.app.data.source.segmentation.MlKitSubjectSegmenter
import com.stemlens.app.data.source.segmentation.SubjectSegmenter
import com.stemlens.app.data.source.speech.AndroidSpeechToTextEngine
import com.stemlens.app.data.source.speech.AndroidTextToSpeechEngine
import com.stemlens.app.data.source.speech.SpeechToTextEngine
import com.stemlens.app.data.source.speech.TextToSpeechEngine
import com.stemlens.app.presentation.components.ads.AdsManager
import com.stemlens.app.presentation.components.ads.AdsManagerImpl
import com.stemlens.app.shared.R
import com.stemlens.app.util.analytics.Analytics
import com.stemlens.app.util.analytics.FirebaseAnalyticsImpl
import com.stemlens.app.util.file.FileManager
import com.stemlens.app.util.file.FileManagerImpl
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import org.koin.core.module.Module
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

internal actual val platformModule: Module = module {

    includes(databaseModule)
    singleOf(::DatabaseProviderImpl) bind DatabaseProvider::class
    singleOf(::PreferencesDataStoreProviderImpl) bind PreferencesDataStoreProvider::class
    factory<FileManager> { FileManagerImpl() }
    factoryOf(::AppUtilImpl) bind AppUtil::class
    single<FeatureFlagManagerImpl> {
        val remoteConfig = Firebase.remoteConfig.apply {
            setConfigSettingsAsync(
                remoteConfigSettings {
                    // set minimumFetchIntervalInSeconds to 0 to get fresh updates in debug mode for testing
                    if (BuildConfig.DEBUG) minimumFetchIntervalInSeconds = 3600
                },
            )
            setDefaultsAsync(FeatureFlagManager.DEFAULT_VALUES)
        }
        FeatureFlagManagerImpl(remoteConfig = remoteConfig)
    } bind FeatureFlagManager::class
    single { FirebaseAnalyticsImpl(firebaseAnalytics = Firebase.analytics) } bind Analytics::class
    singleOf(::AdsManagerImpl) bind AdsManager::class
    singleOf(::FirebaseAiStemService) bind StemAiService::class
    singleOf(::MlKitSubjectSegmenter) bind SubjectSegmenter::class
    single { AndroidTextToSpeechEngine(get(), get(), get()) } bind TextToSpeechEngine::class
    single { AndroidSpeechToTextEngine(get()) } bind SpeechToTextEngine::class
}

internal actual fun onApplicationStartPlatformSpecific() {
    KMPNotifier.initialize(
        NotificationPlatformConfiguration.Android(
            notificationIconResId = R.drawable.ic_notification,
        ),
        FirebasePush,
    )
}

actual fun getPlatform(): Platform = Platform.Android

internal actual val isAndroid = true
internal actual val isDebug = BuildConfig.DEBUG
actual val defaultAsyncDispatcher: CoroutineDispatcher = Dispatchers.IO
