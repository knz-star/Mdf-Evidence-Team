package com.example.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tasks")
data class Task(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val taskName: String,
    val dateCreated: Long = System.currentTimeMillis(),
    val zipStatus: String = "NONE" // NONE, PROCESSING, COMPLETED
)
