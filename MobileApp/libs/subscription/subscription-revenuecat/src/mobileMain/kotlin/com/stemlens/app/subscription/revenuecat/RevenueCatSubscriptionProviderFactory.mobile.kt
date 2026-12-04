package com.stemlens.app.subscription.revenuecat

import com.stemlens.app.subscription.api.SubscriptionProvider
import com.stemlens.app.subscription.api.SubscriptionProviderFactory
import com.stemlens.app.subscription.api.SubscriptionProviderUi

internal actual val subscriptionProviderFactory: SubscriptionProviderFactory
    get() =
        object : SubscriptionProviderFactory {
            override fun createProvider(): SubscriptionProvider = RevenueCatSubscriptionProvider()

            override fun createProviderUi(): SubscriptionProviderUi = RevenueCatSubscriptionProviderUi()
        }
