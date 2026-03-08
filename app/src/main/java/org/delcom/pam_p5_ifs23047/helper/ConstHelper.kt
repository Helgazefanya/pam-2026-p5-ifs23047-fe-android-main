package org.delcom.pam_p5_ifs23047.helper

import org.delcom.pam_p5_ifs23047.BuildConfig

object ConstHelper {
    const val BASE_URL = BuildConfig.BASE_URL

    // Route Names
    enum class RouteNames(val path: String) {
        AuthLogin(path = "auth/login"),
        AuthRegister(path = "auth/register"),

        Home(path = "home"),

        Profile(path = "profile"),
        Todos(path = "todos"),
        TodosAdd(path = "todos/add"),
        TodosDetail(path = "todos/{todoId}"),
        TodosEdit(path = "todos/{todoId}/edit"),
    }
}