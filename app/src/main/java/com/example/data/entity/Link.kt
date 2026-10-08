package com.example.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "links",
    foreignKeys = [
        ForeignKey(
            entity = Task::class,
            parentColumns = ["id"],
            childColumns = ["taskId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("taskId")]
)
data class Link(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val taskId: Long,
    val mdfId: String,
    val url: String,
    val platform: String,
    val dateAdded: Long = System.currentTimeMillis(),
    val status: String = "PENDING", // PENDING, OPENED, WORKING, NOT_WORKING
    val category: String? = null,
    val notes: String? = null,
    val postUrl: String? = null,
    val notWorkingReason: String? = null,
    val completionDate: Long? = null,
    val screenshotCount: Int = 0,
    val workingReason: String? = null
) {
    val displayReason: String?
        get() = when (status) {
            "WORKING" -> workingReason ?: notes
            "NOT_WORKING" -> notWorkingReason
            else -> null
        }
}
