package com.lehman.bookshelf.model

data class Book(
    val id: String,
    val title: String,
    val author: String,
    val coverUrl: String?,
    val isCompleted: Boolean
)