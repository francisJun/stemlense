package com.stemlens.app.root

import com.stemlens.app.common.BuildConfig
import com.stemlens.app.data.BackgroundExecutor
import com.stemlens.app.data.repository.CreditRepository
import com.stemlens.app.data.repository.GenerationRepository
import com.stemlens.app.data.repository.StemChatRepository
import com.stemlens.app.data.repository.StemPreferencesRepository
import com.stemlens.app.data.repository.StemQuizRepository
import com.stemlens.app.data.repository.StemSessionRepository
import com.stemlens.app.data.repository.SubscriptionRepository
import com.stemlens.app.data.repository.UserRepository
import com.stemlens.app.data.source.ai.ReplicateGenerationProvider
import com.stemlens.app.data.source.preferences.PreferencesDataStoreProvider
import com.stemlens.app.data.source.preferences.UserPreferences
import com.stemlens.app.data.source.preferences.UserPreferencesImpl
import com.stemlens.app.data.source.remote.HttpClientFactory
import com.stemlens.app.data.source.remote.apiservices.ApiService
import com.stemlens.app.data.source.remote.apiservices.TemporaryFileUploadApiService
import com.stemlens.app.data.source.remote.apiservices.ai.AiTransport
import com.stemlens.app.data.source.remote.apiservices.ai.OpenAiApiService
import com.stemlens.app.data.source.remote.apiservices.ai.ReplicateApiService
import com.stemlens.app.domain.model.credit.creditSystemConfig
import com.stemlens.app.domain.usecase.AiGenerationProvider
import com.stemlens.app.presentation.screens.explore.ExploreViewModel
import com.stemlens.app.presentation.screens.history.HistoryViewModel
import com.stemlens.app.presentation.screens.learning.LearningExperienceViewModel
import com.stemlens.app.presentation.screens.scan.CameraScanViewModel
import com.stemlens.app.presentation.screens.settings.SettingsViewModel
import com.stemlens.app.presentation.screens.stemhome.StemHomeViewModel
import com.stemlens.app.subscription.api.MockSubscriptionProvider
import com.stemlens.app.subscription.api.NoOpSubscriptionProviderUi
import com.stemlens.app.subscription.api.SubscriptionProvider
import com.stemlens.app.subscription.api.SubscriptionProviderFactory
import com.stemlens.app.subscription.api.SubscriptionProviderUi
import com.stemlens.app.util.ApplicationScope
import com.stemlens.app.util.Constants
import com.stemlens.app.util.defaultAsyncDispatcher
import com.stemlens.app.util.extensions.nowEpochMillis
import com.stemlens.app.util.isAndroid
import com.stemlens.app.util.logging.Logger
import com.stemlens.app.util.logging.NapierLogger
import com.stemlens.app.util.logging.TelegramLogger
import com.stemlens.app.util.platformModule
import org.koin.core.module.Module
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.core.qualifier.named
import org.koin.dsl.bind
import org.koin.dsl.module
import kotlin.coroutines.CoroutineContext

/**
 * Koin module graph for the shared app. [AppInitializer] loads [appModules] at startup.
 * Layered by concern: [domainModule] (pure, empty), [dataModule] (infra + repositories),
 * [presentationModule] (ViewModels), plus the per-target expect/actual `platformModule`.
 */

// Empty by design — the domain layer is pure (models/exceptions), nothing to inject.
private val domainModule = module {
}

// Infrastructure + repositories: scopes/dispatchers, preferences, network, auth & subscription
// providers (selected via Constants), repositories, loggers, AI provider, and the credit system.
private val dataModule = module {
    singleOf(::ApplicationScope)
    factory { defaultAsyncDispatcher } bind CoroutineContext::class
    factory { BackgroundExecutor.IO } bind BackgroundExecutor::class

    // Preferences Source. The DataStore instance stays out of the Koin graph on
    // purpose — generic types erase to `DataStore`, so a second DataStore<T>
    // registered later would silently collide with this one.
    single { UserPreferencesImpl(get<PreferencesDataStoreProvider>().providePreferencesDataStore()) } bind UserPreferences::class

    // Remote source
    single { HttpClientFactory.default() }
    single(named("aiDirectClient")) { HttpClientFactory.noAuth() }
    single { AiTransport(proxyClient = get(), directClient = get(named("aiDirectClient"))) }
    single { TemporaryFileUploadApiService(HttpClientFactory.fileUpload()) }

    factoryOf(::ApiService)
    factoryOf(::OpenAiApiService)
    factoryOf(::ReplicateApiService)

    // Subscription Provider. When no real SDK key is set (isSubscriptionMockActive), swap in the
    // MockSubscriptionProvider so the paywall/purchase/unlock flow is explorable with zero keys.
    // Auto-reverts to the real provider (Adapty/RevenueCat) the moment a key is configured.
    factory { AppConfiguration.subscriptionProviderFactory } bind SubscriptionProviderFactory::class
    single {
        if (isSubscriptionMockActive()) {
            val userPreferences = get<UserPreferences>()
            MockSubscriptionProvider(
                readPremiumPurchased = {
                    userPreferences.getBoolean(MockSubscriptionProvider.KEY_MOCK_PREMIUM_PURCHASED, false)
                },
                writePremiumPurchased = {
                    userPreferences.putBoolean(MockSubscriptionProvider.KEY_MOCK_PREMIUM_PURCHASED, it)
                },
                premiumAccessId = Constants.PAYWALL_PREMIUM_ACCESS,
                creditPackPrefix = Constants.CREDIT_PACK_PRODUCT_ID_PREFIX,
                creditPackPlacementId = Constants.PAYWALL_PLACEMENT_CREDITS_PACK,
                currentTimeMillis = ::nowEpochMillis,
            )
        } else {
            get<SubscriptionProviderFactory>().createProvider()
        }
    } bind SubscriptionProvider::class
    factory {
        if (isSubscriptionMockActive()) {
            NoOpSubscriptionProviderUi
        } else {
            get<SubscriptionProviderFactory>().createProviderUi()
        }
    } bind SubscriptionProviderUi::class

    // Repositories
    single { UserRepository(get(), get(), get(), get()) }
    single { SubscriptionRepository(get(), get(), get(), get()) }
    single { GenerationRepository(get(), get(), get(), get(), get(), get(), get()) }
    single { StemPreferencesRepository(get(), get()) }
    single { StemChatRepository(get(), get(), get()) }
    single { StemQuizRepository(get(), get(), get(), get()) }
    single { StemSessionRepository(get(), get(), get(), get(), get(), get(), get(), get()) }

    // Loggers
    factory { TelegramLogger(get(), get(), get()) } bind Logger::class
    factory { NapierLogger() } bind Logger::class

//    factory<AiGenerationProvider> { OpenAiImageGenerationProvider(get(), get()) }
    factory<AiGenerationProvider> { ReplicateGenerationProvider(get(), get()) }

    initializeCreditSystem()
}

// ViewModels, scoped per NavEntry.
private val presentationModule = module {
    viewModelOf(::StemHomeViewModel)
    viewModelOf(::ExploreViewModel)
    viewModelOf(::HistoryViewModel)
    viewModelOf(::SettingsViewModel)
    viewModel { (initialHint: String?) ->
        CameraScanViewModel(
            initialHint = initialHint,
            sessionRepository = get(),
            preferencesRepository = get(),
        )
    }
    viewModel { (sessionId: String) ->
        LearningExperienceViewModel(
            sessionId = sessionId,
            sessionRepository = get(),
            chatRepository = get(),
            quizRepository = get(),
            preferencesRepository = get(),
            ttsEngine = get(),
            sttEngine = get(),
        )
    }

    // Add new view models below — generate_screen.sh inserts here.
}

private fun Module.initializeCreditSystem() {
    single {
        val subscriptionRepository = get<SubscriptionRepository>()
        val appCreditSystemConfig = creditSystemConfig {
            oneTimeBonus("welcome_bonus_credit", 1)
//            val userPreferences = get<UserPreferences>()
//            oneTimeBonus(
//                id = "referral_bonus",
//                amount = 1,
//                condition = {
//                    userPreferences.getBoolean(UserPreferences.KEY_REFERRAL_COMPLETED)
//                }
//            )
//            recurringWeekly(
//                id = "free_plan_weekly",
//                amount = 2,
//                condition = {
//                    !subscriptionRepository.hasPremiumAccess()
//                }
//            )

            recurringWeekly(
                id = "premium_plan_weekly", // Gives all premium users 10 credits per week
                amount = 10,
                condition = {
                    subscriptionRepository.hasPremiumAccess()
                },
            )
        }

        CreditRepository(appCreditSystemConfig, get(), get(), get(), get())
    }
}

/**
 * True when the active-platform subscription SDK key is still a placeholder, i.e. no real
 * Adapty/RevenueCat account is wired yet. While true the app runs [MockSubscriptionProvider] so the
 * whole paywall → purchase → unlock flow is explorable with zero keys. Auto-off once a real key is set.
 */
private fun isSubscriptionMockActive(): Boolean {
    val key =
        if (isAndroid) {
            BuildConfig.SUBSCRIPTION_PROVIDER_ANDROID_API_KEY
        } else {
            BuildConfig.SUBSCRIPTION_PROVIDER_IOS_API_KEY
        }
    return key.isBlank() || key == MockSubscriptionProvider.PLACEHOLDER_KEY
}

// All Koin modules loaded at startup. platformModule is the expect/actual per-target module.
internal val appModules: List<Module> get() = platformModule + domainModule + dataModule + presentationModule
