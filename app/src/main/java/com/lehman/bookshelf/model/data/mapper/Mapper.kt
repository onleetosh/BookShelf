package com.lehman.bookshelf.model.data.mapper

import com.lehman.bookshelf.model.Book
import com.lehman.bookshelf.model.data.db.Entity

fun Entity.toDomain(): Book = Book(
    id = id,
    title = title,
    author = author,
    coverUrl = coverUrl,
    isCompleted = isCompleted
)

fun Book.toEntity(): Entity = Entity(
    id = id,
    title = title,
    author = author,
    coverUrl = coverUrl,
    isCompleted = isCompleted
)
