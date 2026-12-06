package com.example.ternakku.app.navigation

/** Satu sumber kebenaran untuk seluruh route Navigation Compose. */
object Routes {
    const val SPLASH = "splash"
    const val LOGIN = "login"
    const val REGISTER = "register"

    const val DASHBOARD = "dashboard"
    const val HEWAN_LIST = "hewan"
    const val PROFILE = "profile"

    const val HEWAN_DETAIL = "hewan/detail/{hewanId}"
    const val HEWAN_FORM = "hewan/form?hewanId={hewanId}"

    const val ARG_HEWAN_ID = "hewanId"
    const val NO_ID = -1

    fun hewanDetail(id: Int): String = "hewan/detail/$id"

    fun hewanForm(id: Int? = null): String = "hewan/form?hewanId=${id ?: NO_ID}"
}
