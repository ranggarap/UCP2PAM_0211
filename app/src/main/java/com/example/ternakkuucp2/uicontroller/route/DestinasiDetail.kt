package com.example.ternakkuucp2.uicontroller.route

object DestinasiDetail {
    const val ARG_ID = "id"
    const val route = "detail/{$ARG_ID}"

    fun createRoute(id: Int): String = "detail/$id"
}
