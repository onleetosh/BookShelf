package com.lehman.bookshelf.model.repository

import com.lehman.bookshelf.model.Book
import com.lehman.bookshelf.model.data.dao.Dao
import com.lehman.bookshelf.model.data.mapper.toEntity
import com.lehman.bookshelf.model.data.mapper.toDomain
import com.lehman.bookshelf.model.network.api.ApiService
import com.lehman.bookshelf.model.network.dto.toBook
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

data class BookList(val books: List<Book>, val count: Int)

interface BookRepository {
    suspend fun lookupBook(query: String, page: Int = 1): BookList
    fun getBooks(): Flow<List<Book>>
    suspend fun addBook(book: Book)
    suspend fun updateBook(book: Book)
    suspend fun removeBook(book: Book)
}

class DefaultRepository(
    private val api: ApiService,
    private val dao: Dao,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : BookRepository {

    override fun getBooks(): Flow<List<Book>> =
        dao.getAllEntries().map { entries -> entries.map { it.toDomain() } }

    override suspend fun lookupBook(query: String, page: Int): BookList =
        withContext(ioDispatcher) {
            val response = api.requestBooks(
                query = query,
                fields = "key,title,author_name,cover_i",
                page = page
            )
            BookList(
                books = response.items.map { it.toBook() },
                count = response.count
            )
        }

    override suspend fun addBook(book: Book) {
        withContext(ioDispatcher) {
            dao.add(book.toEntity())
        }
    }

    override suspend fun updateBook(book: Book) {
        withContext(ioDispatcher) {
            dao.update(book.toEntity())
        }
    }

    override suspend fun removeBook(book: Book) {
        withContext(ioDispatcher) {
            dao.remove(book.toEntity())
        }
    }
}