package com.lehman.bookshelf.viewModel

import com.lehman.bookshelf.MainDispatcherRule
import com.lehman.bookshelf.model.Book
import com.lehman.bookshelf.repository.FakeRepository
import com.lehman.bookshelf.ui.viewmodel.shelf.ViewModelCatalog
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ViewModelCatalogTest {

    @get:Rule
    val mainDispatcher = MainDispatcherRule()

    private val repo = FakeRepository()
    private fun testBook(id: String = "one-piece") = Book(
        id = id,
        title = "One Piece",
        author = "Oda",
        coverUrl = null,
        isCompleted = false
    )
    @Test
    fun booksReflectUpdates() =
        runTest(mainDispatcher.dispatcher) {
            val viewModel = ViewModelCatalog(repo)
            backgroundScope.launch { viewModel.bookList.collect {} }
            runCurrent()
            assertTrue(viewModel.bookList.value.isEmpty())
            repo.addBook(testBook())
            runCurrent()
            assertEquals(
                listOf("one-piece"),
                viewModel.bookList.value.map { it.id }
            )
        }
    @Test
    fun completedToggleUpdates() =
        runTest(mainDispatcher.dispatcher) {
            repo.addBook(testBook())
            val viewModel = ViewModelCatalog(repo)
            backgroundScope.launch {
                viewModel.bookList.collect {}
            }
            runCurrent()
            val savedBook = viewModel.bookList.value.single()
            assertEquals(false, savedBook.isCompleted)
            viewModel.setCompleted(savedBook, isCompleted = true)
            runCurrent()
            assertEquals(true, viewModel.bookList.value.single().isCompleted)
        }
    @Test
    fun removeFromCollection() =
        runTest(mainDispatcher.dispatcher) {
            repo.addBook(testBook())
            val viewModel = ViewModelCatalog(repo)
            backgroundScope.launch {
                viewModel.bookList.collect {}
            }
            runCurrent()
            viewModel.deleteBook(viewModel.bookList.value.single())
            runCurrent()
            assertTrue(viewModel.bookList.value.isEmpty())
        }
}