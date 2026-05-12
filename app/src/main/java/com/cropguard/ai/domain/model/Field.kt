package com.cropguard.ai.domain.model

data class Field(
    val id: String,
    val name: String,
    val cropType: String,
    val sizeHectares: Double,
    val plantingDate: Long? = null,
    val userId: String = ""
) {
    fun getHarvestDurationDays(): Int {
        return when (cropType.lowercase()) {
            "maize" -> 90
            "tomato" -> 70
            "rice" -> 120
            "cassava" -> 300
            "yam" -> 240
            else -> 90
        }
    }

    fun getDaysRemaining(): Int? {
        if (plantingDate == null) return null
        val elapsed = (System.currentTimeMillis() - plantingDate) / (24 * 60 * 60 * 1000)
        val remaining = getHarvestDurationDays() - elapsed.toInt()
        return if (remaining > 0) remaining else 0
    }
}
