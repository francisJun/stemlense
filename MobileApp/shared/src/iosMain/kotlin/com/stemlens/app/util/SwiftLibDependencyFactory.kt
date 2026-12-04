package com.stemlens.app.util

import com.stemlens.app.data.source.featureflag.FeatureFlagManager
import com.stemlens.app.presentation.components.ads.AdsManager
import com.stemlens.app.presentation.components.ads.IosAdsDisplayer
import com.stemlens.app.util.analytics.Analytics

/**
 * Bridge for Swift-only Apple/Firebase SDKs into KMP (Firebase AI Logic Swift SDK,
 * Apple Vision foreground subject segmentation, etc.).
 */
interface IosStemAiBridge {
    fun generateContent(
        modelName: String,
        prompt: String,
        systemInstruction: String?,
        responseMimeType: String?,
        imageBase64: String?,
        onResult: (responseText: String?, errorMessage: String?) -> Unit,
    )
}

interface IosVisionSegmenterBridge {
    fun segmentSubject(
        sourceImagePath: String,
        outputCutoutPath: String,
        onComplete: (succeeded: Boolean, failureReason: String?) -> Unit,
    )
}

/**
 * This factory is used to help to use swift libraries in KMP. Actual implementations are provided in swift.
 */
interface SwiftLibDependencyFactory {
    fun provideFeatureFlagManagerImpl(): FeatureFlagManager
    fun provideFirebaseAnalyticsImpl(): Analytics
    fun provideAdsManagerImpl(): AdsManager
    fun provideIosAdsDisplayer(): IosAdsDisplayer
    fun provideStemAiBridge(): IosStemAiBridge
    fun provideVisionSegmenterBridge(): IosVisionSegmenterBridge
}
