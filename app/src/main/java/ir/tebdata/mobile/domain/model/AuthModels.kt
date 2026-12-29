package ir.tebdata.mobile.domain.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

@Serializable
data class RegisterOrLoginDto(
    @SerialName("userName")
    val userName: String,
    @SerialName("verificationCode")
    val verificationCode: Long
)

@Serializable
data class LoginResponseDto(
    @SerialName("id")
    val id: String,
    @SerialName("mobile")
    val mobile: String,
    @SerialName("tenantId")
    val tenantId: String,
    @SerialName("token")
    val token: String
)

@Serializable
data class SendCodeResponse(
    @SerialName("isUserRegistered")
    val isUserRegistered: JsonElement? = null
)

@Serializable
data class ResponseDto<T>(
    @SerialName("isSuccess")
    val isSuccess: Boolean = false,
    @SerialName("success")
    val success: Boolean = false,
    @SerialName("message")
    val message: String? = null,
    @SerialName("data")
    val data: T? = null
) {
    val isSuccessful: Boolean
        get() = isSuccess || success
}

@Serializable
data class CompleteUserInfoViewModel(
    @SerialName("userId")
    val userId: String? = null,
    @SerialName("fullName")
    val fullName: String? = null,
    @SerialName("email")
    val email: String? = null,
    @SerialName("nationalCode")
    val nationalCode: String? = null,
    @SerialName("password")
    val password: String? = null,
    @SerialName("confirmPassword")
    val confirmPassword: String? = null
)
