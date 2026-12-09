package com.example.ternakkuucp2.modeldata

data class LoginRequest(
    val email: String,
    val password: String
)

data class LoginResponse(
    val message: String? = null,
    val token: String? = null,
    val user: UserDto? = null
)

data class RegisterRequest(
    val username: String,
    val email: String,
    val password: String
)

data class RegisterResponse(
    val message: String? = null,
    val data: UserDto? = null
)

data class UserDto(
    val id: String = "",
    val username: String = "",
    val email: String? = null
)

data class SessionUser(
    val id: String = "",
    val username: String = "",
    val email: String = ""
)
