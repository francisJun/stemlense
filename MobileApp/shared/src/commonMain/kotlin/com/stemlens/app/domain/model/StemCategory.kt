package com.stemlens.app.domain.model

enum class StemCategory(val displayName: String) {
    BIOLOGY("Biology"),
    PHYSICS("Physics"),
    CHEMISTRY("Chemistry"),
    MATHEMATICS("Mathematics"),
    ENGINEERING("Engineering"),
    GENERAL_SCIENCE("General Science"),
    ;

    companion object {
        fun fromWireName(value: String?): StemCategory {
            if (value.isNullOrBlank()) return GENERAL_SCIENCE
            val normalized = value.trim().uppercase().replace(" ", "_").replace("-", "_")
            return entries.firstOrNull { it.name == normalized }
                ?: when {
                    normalized.contains("BIO") || normalized.contains("ANATOMY") || normalized.contains("PLANT") -> BIOLOGY
                    normalized.contains("PHYS") || normalized.contains("OPTIC") || normalized.contains("ELECTRIC") -> PHYSICS
                    normalized.contains("CHEM") || normalized.contains("MOLEC") || normalized.contains("ATOM") -> CHEMISTRY
                    normalized.contains("MATH") || normalized.contains("GEOM") || normalized.contains("ALGEBRA") -> MATHEMATICS
                    normalized.contains("ENG") || normalized.contains("MECH") || normalized.contains("CIRCUIT") -> ENGINEERING
                    else -> GENERAL_SCIENCE
                }
        }
    }
}
