package com.stemlens.app.presentation.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Biotech
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.PrecisionManufacturing
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Science
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.stemlens.app.domain.model.StemCategory

fun StemCategory.accentColor(): Color = when (this) {
    StemCategory.BIOLOGY -> Color(0xFF15803D)

    // Botanical Forest Green
    StemCategory.PHYSICS -> Color(0xFF1D4ED8)

    // Deep Cobalt
    StemCategory.CHEMISTRY -> Color(0xFF6D28D9)

    // Reagent Violet
    StemCategory.MATHEMATICS -> Color(0xFFB45309)

    // Warm Ochre
    StemCategory.ENGINEERING -> Color(0xFFBE185D)

    // Industrial Crimson
    StemCategory.GENERAL_SCIENCE -> Color(0xFF0F5C6E) // Scientific Teal
}

fun StemCategory.icon(): ImageVector = when (this) {
    StemCategory.BIOLOGY -> Icons.Rounded.Biotech
    StemCategory.PHYSICS -> Icons.Rounded.Bolt
    StemCategory.CHEMISTRY -> Icons.Rounded.Science
    StemCategory.MATHEMATICS -> Icons.Rounded.Calculate
    StemCategory.ENGINEERING -> Icons.Rounded.PrecisionManufacturing
    StemCategory.GENERAL_SCIENCE -> Icons.Rounded.Public
}

fun StemCategory.tagline(): String = when (this) {
    StemCategory.BIOLOGY -> "Organs, plants, cells & living systems"
    StemCategory.PHYSICS -> "Forces, optics, circuits & energy"
    StemCategory.CHEMISTRY -> "Molecules, lab glassware & reactions"
    StemCategory.MATHEMATICS -> "Geometry, graphs & spatial models"
    StemCategory.ENGINEERING -> "Gears, bridges, sensors & machines"
    StemCategory.GENERAL_SCIENCE -> "Everyday phenomena & Earth science"
}
