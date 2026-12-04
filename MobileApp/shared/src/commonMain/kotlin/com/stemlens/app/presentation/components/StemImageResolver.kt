package com.stemlens.app.presentation.components

import com.stemlens.app.data.source.local.PreScannedSubject
import com.stemlens.app.generated.resources.Res
import org.jetbrains.compose.resources.ExperimentalResourceApi

/**
 * Resolves a stored STEMLens image path into a Coil-compatible model:
 * - `"bundled:<name>"` → Compose Multiplatform resource URI (`Res.getUri("drawable/<name>.png")`)
 * - Any local filesystem path → returned directly for Coil to load from disk.
 */
@OptIn(ExperimentalResourceApi::class)
fun resolveStemImageModel(path: String?): Any? {
    if (path.isNullOrBlank()) return null
    return if (path.startsWith(PreScannedSubject.BUNDLED_IMAGE_PREFIX)) {
        val drawableName = path.removePrefix(PreScannedSubject.BUNDLED_IMAGE_PREFIX)
        Res.getUri("drawable/$drawableName.png")
    } else {
        path
    }
}
