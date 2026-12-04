package com.stemlens.app.util

import com.mmk.kmpnotifier.KMPNotifier
import com.mmk.kmpnotifier.notification.configuration.NotificationPlatformConfiguration
import com.mmk.kmpnotifier.push.firebase.FirebasePush
import com.mmk.kmpnotifier.push.firebase.onApplicationDidReceiveRemoteNotification
import com.stemlens.app.data.source.ai.IosStemAiService
import com.stemlens.app.data.source.ai.StemAiService
import com.stemlens.app.data.source.featureflag.FeatureFlagManager
import com.stemlens.app.data.source.local.DatabaseProvider
import com.stemlens.app.data.source.local.DatabaseProviderImpl
import com.stemlens.app.data.source.local.databaseModule
import com.stemlens.app.data.source.preferences.PreferencesDataStoreProvider
import com.stemlens.app.data.source.preferences.PreferencesDataStoreProviderImpl
import com.stemlens.app.data.source.segmentation.IosSubjectSegmenter
import com.stemlens.app.data.source.segmentation.SubjectSegmenter
import com.stemlens.app.data.source.speech.IosSpeechToTextEngine
import com.stemlens.app.data.source.speech.IosTextToSpeechEngine
import com.stemlens.app.data.source.speech.SpeechToTextEngine
import com.stemlens.app.data.source.speech.TextToSpeechEngine
import com.stemlens.app.presentation.components.ads.AdsManager
import com.stemlens.app.presentation.components.ads.IosAdsDisplayer
import com.stemlens.app.util.analytics.Analytics
import com.stemlens.app.util.file.FileManager
import com.stemlens.app.util.file.FileManagerImpl
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import org.koin.core.module.Module
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module
import kotlin.experimental.ExperimentalNativeApi

internal actual val platformModule: Module = module {
    includes(databaseModule)
    singleOf(::DatabaseProviderImpl) bind DatabaseProvider::class
    singleOf(::PreferencesDataStoreProviderImpl) bind PreferencesDataStoreProvider::class
    factory<FileManager> { FileManagerImpl() }
    factoryOf(::AppUtilImpl) bind AppUtil::class
    singleOf(::IosTextToSpeechEngine) bind TextToSpeechEngine::class
    singleOf(::IosSpeechToTextEngine) bind SpeechToTextEngine::class
}

internal fun swiftLibDependenciesModule(factory: SwiftLibDependencyFactory): Module = module {
    single { factory.provideFeatureFlagManagerImpl() } bind FeatureFlagManager::class
    single { factory.provideFirebaseAnalyticsImpl() } bind Analytics::class
    single { factory.provideAdsManagerImpl() } bind AdsManager::class
    single { factory.provideIosAdsDisplayer() } bind IosAdsDisplayer::class
    single<StemAiService> { IosStemAiService(factory.provideStemAiBridge()) }
    single<SubjectSegmenter> { IosSubjectSegmenter(factory.provideVisionSegmenterBridge()) }
}

internal actual fun onApplicationStartPlatformSpecific() {
    KMPNotifier.initialize(NotificationPlatformConfiguration.Ios(askNotificationPermissionOnStart = false), FirebasePush)
}

// Bridge so the iOS app forwards remote-notification callbacks without the Swift side
// (or the exported framework) depending on KMPNotifier types directly.
object IosPushNotificationHandler {
    fun onApplicationDidReceiveRemoteNotification(userInfo: Map<Any?, *>) {
        KMPNotifier.onApplicationDidReceiveRemoteNotification(userInfo)
    }
}

actual fun getPlatform(): Platform = Platform.Ios

internal actual val isAndroid = false

@OptIn(ExperimentalNativeApi::class)
internal actual val isDebug = kotlin.native.Platform.isDebugBinary

actual val defaultAsyncDispatcher: CoroutineDispatcher = Dispatchers.IO
