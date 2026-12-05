package com.lehman.bookshelf.model.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "books")
data class Entity(
    @PrimaryKey val id: String,
    val title: String,
    val author: String,
    val coverUrl: String?,
    val isCompleted: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)