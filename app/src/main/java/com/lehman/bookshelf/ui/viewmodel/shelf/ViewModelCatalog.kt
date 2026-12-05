package com.lehman.bookshelf.ui.viewmodel.shelf

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lehman.bookshelf.model.Book
import com.lehman.bookshelf.model.repository.BookRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ViewModelCatalog(private val repo: BookRepository) : ViewModel() {
    val bookList: StateFlow<List<Book>> = repo.getBooks()
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            emptyList()
        )
    fun setCompleted(book: Book, isCompleted: Boolean) {
        viewModelScope.launch { repo.updateBook(book.copy(isCompleted = isCompleted)) }
    }
    fun deleteBook(book: Book) { viewModelScope.launch { repo.removeBook(book) }
    }
}