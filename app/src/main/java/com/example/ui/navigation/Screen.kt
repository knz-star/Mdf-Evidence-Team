package com.example.ui.navigation

import kotlinx.serialization.Serializable

sealed interface Screen {
    @Serializable
    data object Home : Screen

    @Serializable
    data object Packages : Screen

    @Serializable
    data object Settings : Screen

    @Serializable
    data object CreatePackage : Screen

    @Serializable
    data class PackageWorkflow(val taskId: Long, val initialIndex: Int = 0) : Screen
}
