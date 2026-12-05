package com.lehman.bookshelf.viewModel

import com.lehman.bookshelf.MainDispatcherRule
import com.lehman.bookshelf.model.Book
import com.lehman.bookshelf.model.repository.BookList
import com.lehman.bookshelf.repository.FakeRepository
import com.lehman.bookshelf.ui.viewmodel.search.UiStateBrowse
import com.lehman.bookshelf.ui.viewmodel.search.ViewModelBrowse
import java.io.IOException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ViewModelBrowseTest {
    private fun testBook(id: String) = Book(
        id = id,
        title = "One Piece",
        author = "Oda",
        coverUrl = null,
        isCompleted = false
    )

    @get:Rule
    val mainDispatcher = MainDispatcherRule()

    @Test
    fun lookupSuccess() =
        runTest(mainDispatcher.dispatcher) {
            val book = testBook("book-1")
            val repo = FakeRepository().apply {
                resultsByPage = mapOf(
                    1 to BookList(books = listOf(book), count = 1)
                )
            }
            val viewModel = ViewModelBrowse(repo)
            assertEquals(UiStateBrowse.Idle, viewModel.uiState.value)
            viewModel.onQueryChange("One Piece")
            viewModel.lookup()
            assertEquals(UiStateBrowse.Loading, viewModel.uiState.value)
            runCurrent()
            assertEquals(
                UiStateBrowse.Success(catalog = listOf(book), count = 1),
                viewModel.uiState.value
            )
            assertEquals(listOf("One Piece" to 1), repo.lookupRequests)
        }

    @Test
    fun lookupFailure() =
        runTest(mainDispatcher.dispatcher) {
            val book = testBook("book-1")
            val repo = FakeRepository().apply {
                lookupError = IOException("Offline")
                resultsByPage = mapOf(1 to BookList(books = listOf(book), count = 1))
            }
            val viewModel = ViewModelBrowse(repo)
            viewModel.onQueryChange("Naruto")
            viewModel.lookup()
            runCurrent()
            assertEquals(UiStateBrowse.Error("Offline"), viewModel.uiState.value)
            repo.lookupError = null
            viewModel.retry()
            runCurrent()
            assertEquals(
                UiStateBrowse.Success(catalog = listOf(book), count = 1),
                viewModel.uiState.value
            )
            assertEquals(listOf("Naruto" to 1, "Naruto" to 1), repo.lookupRequests)
        }

    @Test
    fun loadMoreAppends() =
        runTest(mainDispatcher.dispatcher) {
            val firstBook = testBook("book-1")
            val secondBook = testBook("book-2")
            val repository = FakeRepository().apply {
                resultsByPage = mapOf(
                    1 to BookList(books = listOf(firstBook), count = 2),
                    2 to BookList(books = listOf(secondBook), count = 2)
                )
            }
            val viewModel = ViewModelBrowse(repository)
            viewModel.onQueryChange("One Piece")
            viewModel.lookup()
            runCurrent()
            viewModel.loadMore()
            runCurrent()
            assertEquals(
                UiStateBrowse.Success(catalog = listOf(firstBook, secondBook), count = 2),
                viewModel.uiState.value
            )
            assertEquals(listOf("One Piece" to 1, "One Piece" to 2), repository.lookupRequests)
        }
}