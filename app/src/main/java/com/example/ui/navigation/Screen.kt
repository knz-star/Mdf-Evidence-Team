package com.example.ui.navigation

import kotlinx.serialization.Serializable

sealed interface Screen {
    @Serializable
    data object Welcome : Screen

    @Serializable
    data object Home : Screen

    @Serializable
    data object Tasks : Screen

    @Serializable
    data object Links : Screen

    @Serializable
    data object Evidence : Screen

    @Serializable
    data object Settings : Screen

    @Serializable
    data object CreateTask : Screen

    @Serializable
    data class TaskDetail(val taskId: Long) : Screen

    @Serializable
    data class LinkVerification(val linkId: Long) : Screen

    @Serializable
    data object StorageManagement : Screen

    @Serializable
    data object CompletedTasks : Screen
}
