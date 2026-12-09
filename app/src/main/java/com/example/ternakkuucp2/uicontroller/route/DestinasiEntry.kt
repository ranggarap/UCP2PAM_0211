package com.example.ternakkuucp2.uicontroller.route

object DestinasiEntry {
    const val ARG_ID = "hewanId"

    /** -1 berarti mode tambah, nilai lain berarti mode ubah. */
    const val ID_TAMBAH = -1

    const val route = "entry?$ARG_ID={$ARG_ID}"

    fun createRoute(id: Int? = null): String =
        "entry?$ARG_ID=${id ?: ID_TAMBAH}"
}
