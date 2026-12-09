package com.example.ternakkuucp2.modeldata

data class FieldErrorDto(
    val msg: String? = null,
    val path: String? = null
)

data class ErrorResponse(
    val success: Boolean? = null,
    val message: String? = null,
    val errors: List<FieldErrorDto>? = null
)
