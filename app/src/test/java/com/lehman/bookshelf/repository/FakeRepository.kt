package com.lehman.bookshelf.repository

import com.lehman.bookshelf.model.Book
import com.lehman.bookshelf.model.repository.BookList
import com.lehman.bookshelf.model.repository.BookRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

class FakeRepository : BookRepository {
    var resultsByPage: Map<Int, BookList> = emptyMap()
    var lookupError: Throwable? = null
    val lookupRequests = mutableListOf< Pair<String, Int>>()
    private val collection = MutableStateFlow<List<Book>>(emptyList())

    override fun getBooks(): Flow<List<Book>> = collection

    override suspend fun lookupBook(query: String, page: Int): BookList {
        lookupRequests += query to page
        lookupError?.let { throw it}
        return resultsByPage[page] ?: BookList(emptyList(), 0)
    }

    override suspend fun addBook(book: Book) {
        collection.update { books ->
            if (books.any { it.id == book.id}) books
            else books + book.copy(isCompleted = false)
        }
    }

    override suspend fun removeBook(book: Book) {
        collection.update { books -> books.filterNot { it.id == book.id} }
    }

    override suspend fun updateBook(book: Book) {
        collection.update { books ->
            books.map { existing ->
                if (existing.id == book.id) book else existing
            }
        }
    }
}