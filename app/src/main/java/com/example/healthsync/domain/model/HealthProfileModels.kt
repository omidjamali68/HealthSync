package com.example.healthsync.domain.model

import com.example.healthsync.R
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

enum class GenderOption(val value: Int, val titleRes: Int) {
    MALE(1, R.string.gender_male),
    FEMALE(2, R.string.gender_female),
    OTHER(3, R.string.gender_other);

    companion object {
        fun fromValue(value: Int?): GenderOption? {
            return entries.find { it.value == value }
        }
    }
}

@Serializable
data class HealthProfileViewModel(
    @SerialName("id")
    val id: String? = null,
    @SerialName("userId")
    val userId: String? = null,
    @SerialName("gender")
    val gender: Int? = null,
    @SerialName("birthDate")
    val birthDate: String? = null,
    @SerialName("heightCm")
    val heightCm: Double? = null,
    @SerialName("weightKg")
    val weightKg: Double? = null,
    @SerialName("healthStatusDescription")
    val healthStatusDescription: String? = null
)

@Serializable
data class UpsertHealthProfileDto(
    @SerialName("gender")
    val gender: Int? = null,
    @SerialName("birthDate")
    val birthDate: String? = null,
    @SerialName("heightCm")
    val heightCm: Double? = null,
    @SerialName("weightKg")
    val weightKg: Double? = null,
    @SerialName("healthStatusDescription")
    val healthStatusDescription: String? = null
)
