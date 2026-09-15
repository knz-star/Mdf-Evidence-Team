package com.example.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "screenshots",
    foreignKeys = [
        ForeignKey(
            entity = Link::class,
            parentColumns = ["id"],
            childColumns = ["linkId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("linkId")]
)
data class Screenshot(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val linkId: Long,
    val fileName: String,
    val filePath: String,
    val dateAdded: Long = System.currentTimeMillis()
)
