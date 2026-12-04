package com.stemlens.app.subscription.adapty

import com.stemlens.app.subscription.api.SubscriptionProvider
import com.stemlens.app.subscription.api.SubscriptionProviderFactory
import com.stemlens.app.subscription.api.SubscriptionProviderUi

internal actual val subscriptionProviderFactory: SubscriptionProviderFactory
    get() =
        object : SubscriptionProviderFactory {
            override fun createProvider(): SubscriptionProvider = AdaptySubscriptionProvider()

            override fun createProviderUi(): SubscriptionProviderUi = AdaptySubscriptionProviderUi()
        }
