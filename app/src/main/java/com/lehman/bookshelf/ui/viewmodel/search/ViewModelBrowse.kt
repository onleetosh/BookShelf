package com.lehman.bookshelf.ui.viewmodel.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lehman.bookshelf.model.Book
import com.lehman.bookshelf.model.repository.BookRepository
import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

class ViewModelBrowse(private val repo: BookRepository) : ViewModel() {
    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()
    private val _uiState = MutableStateFlow<UiStateBrowse>(UiStateBrowse.Idle)
    val uiState: StateFlow<UiStateBrowse> = _uiState.asStateFlow()
    val bookIds: StateFlow<Set<String>> = repo.getBooks()
        .map { books -> books.mapTo(mutableSetOf()) { it.id } }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            emptySet()
        )
    private var previousQuery: String? = null
    private var lookupJob: Job? = null
    private var lookupMoreJob: Job? = null
    private var currentPage = 0
    fun onQueryChange(newQuery: String) { _query.value = newQuery }
    fun lookup() {
        val queryStr = _query.value.trim()
        if (queryStr.isEmpty()) return
        previousQuery = queryStr
        executeLookup(queryStr)
    }
    fun retry() { previousQuery?.let(::executeLookup) }
    fun addBook(book: Book) { viewModelScope.launch { repo.addBook(book) } }
    fun loadMore() {
        val state = _uiState.value as? UiStateBrowse.Success ?: return
        val request = previousQuery ?: return
        if (!state.canLoadMore || state.isLoadingMore) return

        val nextPage = currentPage + 1
        _uiState.value = state.copy(isLoadingMore = true, loadMoreError = null)
        lookupMoreJob = viewModelScope.launch {
            try {
                val nextResult = repo.lookupBook(request, nextPage)
                currentPage = nextPage
                val currentState = _uiState.value as? UiStateBrowse.Success ?: return@launch
                _uiState.value = currentState.copy(
                    catalog = (currentState.catalog + nextResult.books).distinctBy { it.id },
                    count = maxOf(currentState.count, nextResult.count),
                    isLoadingMore = false,
                    loadMoreError = null
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                updateLoadMoreError(e.message ?: "Could not load more books.")
            }
        }
    }
    private fun executeLookup(query: String) {
        lookupJob?.cancel()
        lookupMoreJob?.cancel()
        currentPage = 0
        _uiState.value = UiStateBrowse.Loading
        lookupJob = viewModelScope.launch {
            try {
                val result = repo.lookupBook(query)
                currentPage = 1
                _uiState.value = UiStateBrowse.Success(
                    catalog = result.books,
                    count = result.count
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: IOException) {
                _uiState.value = UiStateBrowse.Error(
                    e.message ?: "Network connection failed."
                )
            } catch (e: Exception) {
                _uiState.value = UiStateBrowse.Error(
                    e.message ?: "Book search failed"
                )
            }
        }
    }
    private fun updateLoadMoreError(message: String) {
        val state = _uiState.value as? UiStateBrowse.Success ?: return
        _uiState.value = state.copy(isLoadingMore = false, loadMoreError = message)
    }
}