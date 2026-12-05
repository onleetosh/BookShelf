package com.lehman.bookshelf.ui.viewmodel.search

import com.lehman.bookshelf.model.Book

sealed interface UiStateBrowse {
    data object Idle: UiStateBrowse
    data object Loading: UiStateBrowse
    data class Success(
        val books: List<Book>,
        val count: Int = books.size,
        val isLoadingMore: Boolean = false,
        val loadMoreError: String? = null
    ) : UiStateBrowse {
        val canLoadMore: Boolean
            get() = books.size < count
    }
    data class Error(val msg: String) : UiStateBrowse
}