package com.lehman.bookshelf.model.network.dto

import com.lehman.bookshelf.model.Book
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class LookupResponseDto(
    @SerialName("numFound") val count: Int = 0,
    @SerialName("docs") val items: List<BookItemDto> = emptyList()
)

@Serializable
data class BookItemDto(
    val key: String,
    val title: String = "",
    @SerialName("author_name") val authorNames: List<String> = emptyList(),
    @SerialName("cover_i") val coverId: Long? = null
)

fun BookItemDto.toBook(): Book = Book(
    id = key,
    title = title.ifBlank { "Untitled" },
    author = authorNames.joinToString(", ").ifBlank { "Unknown author" },
    coverUrl = coverId?.let { "https://covers.openlibrary.org/b/id/$it-M.jpg" },
    isCompleted = false
)